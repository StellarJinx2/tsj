package ru.tsj.client.ui;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToolBar;
import javafx.scene.control.cell.CheckBoxTableCell;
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
import ru.tsj.client.dto.ChargeDto;
import ru.tsj.client.dto.ServiceDto;

public class ChargesView extends BorderPane {

    private final ApiClient api = new ApiClient();

    private Map<Long, String> serviceNameById = new HashMap<>();

    private final ComboBox<BuildingDto> buildingCombo = new ComboBox<>();
    private final ComboBox<ApartmentDto> apartmentCombo = new ComboBox<>();
    private final Button refreshBtn = new Button("Refresh");

    private final TableView<ChargeDto> table = new TableView<>();

    private final ComboBox<ServiceDto> serviceCombo = new ComboBox<>();
    private final TextField periodMonth = new TextField();
    private final TextField amount = new TextField();
    private final CheckBox paid = new CheckBox("Paid");

    public ChargesView(Stage stage) {
        setPadding(new Insets(10));

        Label title = new Label("Charges (CRUD)");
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

        buildingCombo.setPromptText("Select building");
        apartmentCombo.setPromptText("Select apartment");

        left.getChildren().addAll(
                new Label("Filters"),
                new Label("Building:"), buildingCombo,
                new Label("Apartment:"), apartmentCombo,
                refreshBtn,
                new Separator(),
                new Label("Tip: charges list uses apartmentId filter")
        );
        return left;
    }

    private VBox buildRight() {
        VBox right = new VBox(10);
        right.setPadding(new Insets(10));
        right.setPrefWidth(360);

        serviceCombo.setPromptText("Service");
        periodMonth.setPromptText("Period month (YYYY-MM-01)");
        amount.setPromptText("Amount (e.g. 2182.50)");
        paid.setSelected(false);

        Button clear = new Button("Clear");
        Button add = new Button("Add");
        Button update = new Button("Update");
        Button delete = new Button("Delete");

        Label status = new Label();
        status.setWrapText(true);

        clear.setOnAction(e -> clearForm());
        add.setOnAction(e -> safe(status, this::addCharge));
        update.setOnAction(e -> safe(status, this::updateCharge));
        delete.setOnAction(e -> safe(status, this::deleteCharge));

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);

        form.add(new Label("Service:"), 0, 0); form.add(serviceCombo, 1, 0);
        form.add(new Label("Period:"),  0, 1); form.add(periodMonth, 1, 1);
        form.add(new Label("Amount:"),  0, 2); form.add(amount, 1, 2);
        form.add(new Label(""),        0, 3); form.add(paid, 1, 3);

        ColumnConstraints c0 = new ColumnConstraints();
        c0.setMinWidth(70);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(c0, c1);

        HBox buttons = new HBox(8, clear, add, update, delete);

        right.getChildren().addAll(new Label("Charge form"), form, buttons, new Separator(), status);
        return right;
    }

    private void buildTable() {
        TableColumn<ChargeDto, Long> cId = new TableColumn<>("ID");
        cId.setCellValueFactory(v -> new javafx.beans.property.SimpleObjectProperty<>(v.getValue().id));
        cId.setPrefWidth(60);

        TableColumn<ChargeDto, String> cService = new TableColumn<>("Service");
        cService.setCellValueFactory(v -> {
            Long sid = v.getValue().service == null ? null : v.getValue().service.id;
            String name = sid == null ? "" : serviceNameById.getOrDefault(sid, ("#" + sid));
            return new javafx.beans.property.SimpleStringProperty(name);
        });
        cService.setPrefWidth(220);

        TableColumn<ChargeDto, String> cPeriod = new TableColumn<>("Period");
        cPeriod.setCellValueFactory(v -> new javafx.beans.property.SimpleStringProperty(v.getValue().periodMonth));
        cPeriod.setPrefWidth(120);

        TableColumn<ChargeDto, BigDecimal> cAmount = new TableColumn<>("Amount");
        cAmount.setCellValueFactory(v -> new javafx.beans.property.SimpleObjectProperty<>(v.getValue().amount));
        cAmount.setPrefWidth(120);

        TableColumn<ChargeDto, Boolean> cPaid = new TableColumn<>("Paid");
        cPaid.setCellValueFactory(v -> new javafx.beans.property.SimpleBooleanProperty(v.getValue().paid));
        cPaid.setCellFactory(tc -> new CheckBoxTableCell<>());
        cPaid.setPrefWidth(80);

        table.getColumns().addAll(cId, cService, cPeriod, cAmount, cPaid);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, v) -> {
            if (v == null) return;

            if (v.service != null && v.service.id != null) {
                for (ServiceDto s : serviceCombo.getItems()) {
                    if (v.service.id.equals(s.id)) { serviceCombo.setValue(s); break; }
                }
            } else {
                serviceCombo.setValue(null);
            }

            periodMonth.setText(v.periodMonth == null ? "" : v.periodMonth);
            amount.setText(v.amount == null ? "" : v.amount.toPlainString());
            paid.setSelected(v.paid);
        });
    }

    private void loadCombos() {
        BuildingDto[] buildings = api.get("/api/buildings", BuildingDto[].class);
        buildingCombo.setItems(FXCollections.observableArrayList(Arrays.asList(buildings)));
        if (!buildingCombo.getItems().isEmpty()) buildingCombo.getSelectionModel().select(0);

        ServiceDto[] services = api.get("/api/services", ServiceDto[].class);
        List<ServiceDto> serviceList = Arrays.asList(services);
        serviceCombo.setItems(FXCollections.observableArrayList(serviceList));
        serviceNameById = serviceList.stream().filter(s -> s.id != null)
                .collect(Collectors.toMap(s -> s.id, s -> s.name, (a,b)->a));

        reloadApartmentsByBuilding();
        refresh();
    }

    private void hookActions() {
        buildingCombo.setOnAction(e -> {
            reloadApartmentsByBuilding();
            refresh();
        });
        apartmentCombo.setOnAction(e -> refresh());
        refreshBtn.setOnAction(e -> refresh());
    }

    private void reloadApartmentsByBuilding() {
        BuildingDto b = buildingCombo.getValue();
        if (b == null || b.id == null) {
            apartmentCombo.setItems(FXCollections.observableArrayList());
            return;
        }
        ApartmentDto[] apts = api.get("/api/apartments?buildingId=" + b.id, ApartmentDto[].class);
        apartmentCombo.setItems(FXCollections.observableArrayList(Arrays.asList(apts)));
        if (!apartmentCombo.getItems().isEmpty()) apartmentCombo.getSelectionModel().select(0);
    }

    private void refresh() {
        ApartmentDto apt = apartmentCombo.getValue();
        if (apt == null || apt.id == null) {
            table.setItems(FXCollections.observableArrayList());
            return;
        }

        ChargeDto[] arr = api.get("/api/charges?apartmentId=" + apt.id, ChargeDto[].class);
        table.setItems(FXCollections.observableArrayList(Arrays.asList(arr)));
    }

    private void clearForm() {
        serviceCombo.setValue(null);
        periodMonth.clear();
        amount.clear();
        paid.setSelected(false);
        table.getSelectionModel().clearSelection();
    }

    private ChargeDto readForm(Long id) {
        ApartmentDto apt = apartmentCombo.getValue();
        if (apt == null || apt.id == null) throw new IllegalArgumentException("Select apartment first");

        ServiceDto service = serviceCombo.getValue();
        if (service == null || service.id == null) throw new IllegalArgumentException("Select service");

        String period = periodMonth.getText().trim();
        if (period.isEmpty()) throw new IllegalArgumentException("Period is required (YYYY-MM-01)");

        String a = amount.getText().trim();
        if (a.isEmpty()) throw new IllegalArgumentException("Amount is required");

        ChargeDto dto = new ChargeDto();
        dto.id = id;
        dto.apartment = new ChargeDto.ApartmentRef(apt.id);
        dto.service = new ChargeDto.ServiceRef(service.id);
        dto.periodMonth = period;
        dto.amount = new BigDecimal(a.replace(',', '.'));
        dto.paid = paid.isSelected();
        return dto;
    }

    private void addCharge() {
        ChargeDto dto = readForm(null);
        ChargeDto created = api.post("/api/charges", dto, ChargeDto.class);
        refresh();
        selectById(created.id);
    }

    private void updateCharge() {
        ChargeDto selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) throw new IllegalArgumentException("Select charge row first");
        ChargeDto dto = readForm(selected.id);
        ChargeDto saved = api.put("/api/charges/" + selected.id, dto, ChargeDto.class);
        refresh();
        selectById(saved.id);
    }

    private void deleteCharge() {
        ChargeDto selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) throw new IllegalArgumentException("Select charge row first");
        api.delete("/api/charges/" + selected.id);
        refresh();
        clearForm();
    }

    private void selectById(Long id) {
        if (id == null) return;
        for (ChargeDto c : table.getItems()) {
            if (id.equals(c.id)) {
                table.getSelectionModel().select(c);
                table.scrollTo(c);
                break;
            }
        }
    }

    private void safe(Label status, Runnable r) {
        try { r.run(); status.setText("OK"); }
        catch (Exception ex) { status.setText("Error: " + ex.getMessage()); }
    }
}
