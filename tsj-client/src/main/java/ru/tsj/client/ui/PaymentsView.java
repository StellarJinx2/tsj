package ru.tsj.client.ui;

import java.math.BigDecimal;
import java.util.Arrays;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ru.tsj.client.api.ApiClient;
import ru.tsj.client.dto.ApartmentDto;
import ru.tsj.client.dto.BuildingDto;
import ru.tsj.client.dto.OwnerDto;
import ru.tsj.client.dto.PaymentDto;

public class PaymentsView extends BorderPane {

    private final ApiClient api = new ApiClient();

    private final ComboBox<OwnerDto> ownerFilter = new ComboBox<>();
    private final Button refreshBtn = new Button("Refresh");

    private final TableView<PaymentDto> table = new TableView<>();

    private final ComboBox<ApartmentDto> apartmentCombo = new ComboBox<>();
    private final ComboBox<OwnerDto> ownerCombo = new ComboBox<>();
    private final TextField paymentDate = new TextField();
    private final TextField amount = new TextField();
    private final TextField method = new TextField();

    public PaymentsView(Stage stage) {
        setPadding(new Insets(10));

        Label title = new Label("Payments (CRUD)");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Button back = new Button("Back");
        back.setOnAction(e -> stage.setScene(new Scene(new MainView(stage), 900, 600)));
        setTop(new ToolBar(title, new Separator(), back));

        setLeft(buildLeft());
        buildTable();
        setCenter(table);
        setRight(buildRight());

        loadCombos();
        hookActions();
    }

    private VBox buildLeft() {
        VBox left = new VBox(8);
        left.setPadding(new Insets(10));
        left.setPrefWidth(320);

        ownerFilter.setPromptText("Filter by owner");

        left.getChildren().addAll(
                new Label("Filters"),
                new Label("Owner:"), ownerFilter,
                refreshBtn,
                new Separator(),
                new Label("Tip: list uses ownerId filter")
        );
        return left;
    }

    private VBox buildRight() {
        VBox right = new VBox(10);
        right.setPadding(new Insets(10));
        right.setPrefWidth(360);

        apartmentCombo.setPromptText("Apartment");
        ownerCombo.setPromptText("Owner");
        paymentDate.setPromptText("Payment date (YYYY-MM-DD)");
        amount.setPromptText("Amount (e.g. 1000.00)");
        method.setPromptText("Method (cash/card/transfer)");

        Button clear = new Button("Clear");
        Button add = new Button("Add");
        Button update = new Button("Update");
        Button delete = new Button("Delete");

        Label status = new Label();
        status.setWrapText(true);

        clear.setOnAction(e -> clearForm());
        add.setOnAction(e -> safe(status, this::addPayment));
        update.setOnAction(e -> safe(status, this::updatePayment));
        delete.setOnAction(e -> safe(status, this::deletePayment));

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);

        form.add(new Label("Apartment:"), 0, 0); form.add(apartmentCombo, 1, 0);
        form.add(new Label("Owner:"),     0, 1); form.add(ownerCombo, 1, 1);
        form.add(new Label("Date:"),      0, 2); form.add(paymentDate, 1, 2);
        form.add(new Label("Amount:"),    0, 3); form.add(amount, 1, 3);
        form.add(new Label("Method:"),    0, 4); form.add(method, 1, 4);

        ColumnConstraints c0 = new ColumnConstraints();
        c0.setMinWidth(80);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(c0, c1);

        HBox buttons = new HBox(8, clear, add, update, delete);

        right.getChildren().addAll(new Label("Payment form"), form, buttons, new Separator(), status);
        return right;
    }

    private void buildTable() {
        TableColumn<PaymentDto, Long> cId = new TableColumn<>("ID");
        cId.setCellValueFactory(v -> new javafx.beans.property.SimpleObjectProperty<>(v.getValue().id));
        cId.setPrefWidth(60);

        TableColumn<PaymentDto, String> cDate = new TableColumn<>("Date");
        cDate.setCellValueFactory(v -> new javafx.beans.property.SimpleStringProperty(v.getValue().paymentDate));
        cDate.setPrefWidth(120);

        TableColumn<PaymentDto, BigDecimal> cAmount = new TableColumn<>("Amount");
        cAmount.setCellValueFactory(v -> new javafx.beans.property.SimpleObjectProperty<>(v.getValue().amount));
        cAmount.setPrefWidth(120);

        TableColumn<PaymentDto, String> cMethod = new TableColumn<>("Method");
        cMethod.setCellValueFactory(v -> new javafx.beans.property.SimpleStringProperty(v.getValue().method));
        cMethod.setPrefWidth(140);

        table.getColumns().addAll(cId, cDate, cAmount, cMethod);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, v) -> {
            if (v == null) return;

            if (v.apartment != null && v.apartment.id != null) {
                for (ApartmentDto a : apartmentCombo.getItems()) {
                    if (v.apartment.id.equals(a.id)) { apartmentCombo.setValue(a); break; }
                }
            }

            if (v.owner != null && v.owner.id != null) {
                for (OwnerDto o : ownerCombo.getItems()) {
                    if (v.owner.id.equals(o.id)) { ownerCombo.setValue(o); break; }
                }
            }

            paymentDate.setText(v.paymentDate == null ? "" : v.paymentDate);
            amount.setText(v.amount == null ? "" : v.amount.toPlainString());
            method.setText(v.method == null ? "" : v.method);
        });
    }

    private void loadCombos() {
        OwnerDto[] owners = api.get("/api/owners", OwnerDto[].class);
        ownerFilter.setItems(FXCollections.observableArrayList(Arrays.asList(owners)));
        ownerCombo.setItems(FXCollections.observableArrayList(Arrays.asList(owners)));
        if (!ownerCombo.getItems().isEmpty()) ownerCombo.getSelectionModel().select(0);
        if (!ownerFilter.getItems().isEmpty()) ownerFilter.getSelectionModel().select(0);

        BuildingDto[] buildings = api.get("/api/buildings", BuildingDto[].class);
        if (buildings.length > 0) {
            ApartmentDto[] apts = api.get("/api/apartments?buildingId=" + buildings[0].id, ApartmentDto[].class);
            apartmentCombo.setItems(FXCollections.observableArrayList(Arrays.asList(apts)));
            if (!apartmentCombo.getItems().isEmpty()) apartmentCombo.getSelectionModel().select(0);
        }

        refresh();
    }

    private void hookActions() {
        refreshBtn.setOnAction(e -> refresh());
        ownerFilter.setOnAction(e -> refresh());
    }

    private void refresh() {
        OwnerDto owner = ownerFilter.getValue();
        if (owner == null || owner.id == null) {
            table.setItems(FXCollections.observableArrayList());
            return;
        }
        PaymentDto[] arr = api.get("/api/payments?ownerId=" + owner.id, PaymentDto[].class);
        table.setItems(FXCollections.observableArrayList(Arrays.asList(arr)));
    }

    private void clearForm() {
        paymentDate.clear();
        amount.clear();
        method.clear();
        table.getSelectionModel().clearSelection();
    }

    private PaymentDto readForm(Long id) {
        ApartmentDto apt = apartmentCombo.getValue();
        if (apt == null || apt.id == null) throw new IllegalArgumentException("Select apartment");

        OwnerDto owner = ownerCombo.getValue();
        if (owner == null || owner.id == null) throw new IllegalArgumentException("Select owner");

        String date = paymentDate.getText().trim();
        if (date.isEmpty()) throw new IllegalArgumentException("Payment date is required (YYYY-MM-DD)");

        String a = amount.getText().trim();
        if (a.isEmpty()) throw new IllegalArgumentException("Amount is required");

        PaymentDto dto = new PaymentDto();
        dto.id = id;
        dto.apartment = new PaymentDto.ApartmentRef(apt.id);
        dto.owner = new PaymentDto.OwnerRef(owner.id);
        dto.paymentDate = date;
        dto.amount = new BigDecimal(a.replace(',', '.'));
        dto.method = method.getText().trim().isEmpty() ? null : method.getText().trim();
        return dto;
    }

    private void addPayment() {
        PaymentDto dto = readForm(null);
        PaymentDto created = api.post("/api/payments", dto, PaymentDto.class);
        refresh();
        selectById(created.id);
    }

    private void updatePayment() {
        PaymentDto selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) throw new IllegalArgumentException("Select payment row first");
        PaymentDto dto = readForm(selected.id);
        PaymentDto saved = api.put("/api/payments/" + selected.id, dto, PaymentDto.class);
        refresh();
        selectById(saved.id);
    }

    private void deletePayment() {
        PaymentDto selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) throw new IllegalArgumentException("Select payment row first");
        api.delete("/api/payments/" + selected.id);
        refresh();
        clearForm();
    }

    private void selectById(Long id) {
        if (id == null) return;
        for (PaymentDto p : table.getItems()) {
            if (id.equals(p.id)) {
                table.getSelectionModel().select(p);
                table.scrollTo(p);
                break;
            }
        }
    }

    private void safe(Label status, Runnable r) {
        try { r.run(); status.setText("OK"); }
        catch (Exception ex) { status.setText("Error: " + ex.getMessage()); }
    }
}
