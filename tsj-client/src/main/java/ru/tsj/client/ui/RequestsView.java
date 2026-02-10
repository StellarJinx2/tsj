package ru.tsj.client.ui;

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
import javafx.scene.control.TextArea;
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
import ru.tsj.client.dto.RequestDto;
import ru.tsj.client.dto.RequestStatus;

public class RequestsView extends BorderPane {

    private final ApiClient api = new ApiClient();

    private final ComboBox<RequestStatus> statusFilter = new ComboBox<>();
    private final Button refreshBtn = new Button("Refresh");

    private final TableView<RequestDto> table = new TableView<>();

    private final ComboBox<ApartmentDto> apartmentCombo = new ComboBox<>();
    private final ComboBox<OwnerDto> ownerCombo = new ComboBox<>();
    private final TextField title = new TextField();
    private final TextArea description = new TextArea();
    private final ComboBox<RequestStatus> status = new ComboBox<>();

    public RequestsView(Stage stage) {
        setPadding(new Insets(10));

        Label t = new Label("Requests (CRUD)");
        t.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Button back = new Button("Back");
        back.setOnAction(e -> stage.setScene(new Scene(new MainView(stage), 900, 600)));
        setTop(new ToolBar(t, new Separator(), back));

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
        left.setPrefWidth(300);

        statusFilter.setItems(FXCollections.observableArrayList(RequestStatus.values()));
        statusFilter.setPromptText("Status filter");

        left.getChildren().addAll(
                new Label("Filters"),
                new Label("Status:"), statusFilter,
                refreshBtn,
                new Separator(),
                new Label("Tip: list uses status filter")
        );
        return left;
    }

    private VBox buildRight() {
        VBox right = new VBox(10);
        right.setPadding(new Insets(10));
        right.setPrefWidth(380);

        apartmentCombo.setPromptText("Apartment");
        ownerCombo.setPromptText("Owner");

        title.setPromptText("Title");
        description.setPromptText("Description");
        description.setWrapText(true);
        description.setPrefRowCount(7);

        status.setItems(FXCollections.observableArrayList(RequestStatus.values()));
        status.setPromptText("Status");

        Button clear = new Button("Clear");
        Button add = new Button("Add");
        Button update = new Button("Update");
        Button delete = new Button("Delete");

        Label info = new Label();
        info.setWrapText(true);

        clear.setOnAction(e -> clearForm());
        add.setOnAction(e -> safe(info, this::addRequest));
        update.setOnAction(e -> safe(info, this::updateRequest));
        delete.setOnAction(e -> safe(info, this::deleteRequest));

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);

        form.add(new Label("Apartment:"), 0, 0); form.add(apartmentCombo, 1, 0);
        form.add(new Label("Owner:"),     0, 1); form.add(ownerCombo, 1, 1);
        form.add(new Label("Title:"),     0, 2); form.add(title, 1, 2);
        form.add(new Label("Status:"),    0, 3); form.add(status, 1, 3);
        form.add(new Label("Desc:"),      0, 4); form.add(description, 1, 4);

        ColumnConstraints c0 = new ColumnConstraints();
        c0.setMinWidth(80);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(c0, c1);

        HBox buttons = new HBox(8, clear, add, update, delete);

        right.getChildren().addAll(new Label("Request form"), form, buttons, new Separator(), info);
        return right;
    }

    private void buildTable() {
        TableColumn<RequestDto, Long> cId = new TableColumn<>("ID");
        cId.setCellValueFactory(v -> new javafx.beans.property.SimpleObjectProperty<>(v.getValue().id));
        cId.setPrefWidth(60);

        TableColumn<RequestDto, String> cTitle = new TableColumn<>("Title");
        cTitle.setCellValueFactory(v -> new javafx.beans.property.SimpleStringProperty(v.getValue().title));
        cTitle.setPrefWidth(260);

        TableColumn<RequestDto, RequestStatus> cStatus = new TableColumn<>("Status");
        cStatus.setCellValueFactory(v -> new javafx.beans.property.SimpleObjectProperty<>(v.getValue().status));
        cStatus.setPrefWidth(120);

        TableColumn<RequestDto, String> cCreated = new TableColumn<>("Created");
        cCreated.setCellValueFactory(v -> new javafx.beans.property.SimpleStringProperty(v.getValue().createdAt));
        cCreated.setPrefWidth(180);

        table.getColumns().addAll(cId, cTitle, cStatus, cCreated);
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

            title.setText(v.title == null ? "" : v.title);
            description.setText(v.description == null ? "" : v.description);
            status.setValue(v.status);
        });
    }

    private void loadCombos() {
        statusFilter.getSelectionModel().select(RequestStatus.NEW);

        OwnerDto[] owners = api.get("/api/owners", OwnerDto[].class);
        ownerCombo.setItems(FXCollections.observableArrayList(Arrays.asList(owners)));
        if (!ownerCombo.getItems().isEmpty()) ownerCombo.getSelectionModel().select(0);

        BuildingDto[] buildings = api.get("/api/buildings", BuildingDto[].class);
        if (buildings.length > 0) {
            ApartmentDto[] apts = api.get("/api/apartments?buildingId=" + buildings[0].id, ApartmentDto[].class);
            apartmentCombo.setItems(FXCollections.observableArrayList(Arrays.asList(apts)));
            if (!apartmentCombo.getItems().isEmpty()) apartmentCombo.getSelectionModel().select(0);
        }

        status.setValue(RequestStatus.NEW);

        refresh();
    }

    private void hookActions() {
        refreshBtn.setOnAction(e -> refresh());
        statusFilter.setOnAction(e -> refresh());
    }

    private void refresh() {
        RequestStatus st = statusFilter.getValue();
        if (st == null) {
            table.setItems(FXCollections.observableArrayList());
            return;
        }
        RequestDto[] arr = api.get("/api/requests?status=" + st.name(), RequestDto[].class);
        table.setItems(FXCollections.observableArrayList(Arrays.asList(arr)));
    }

    private void clearForm() {
        title.clear();
        description.clear();
        status.setValue(RequestStatus.NEW);
        table.getSelectionModel().clearSelection();
    }

    private RequestDto readForm(Long id) {
        ApartmentDto apt = apartmentCombo.getValue();
        if (apt == null || apt.id == null) throw new IllegalArgumentException("Select apartment");

        OwnerDto owner = ownerCombo.getValue();
        if (owner == null || owner.id == null) throw new IllegalArgumentException("Select owner");

        String t = title.getText().trim();
        if (t.isEmpty()) throw new IllegalArgumentException("Title is required");

        RequestStatus st = status.getValue();
        if (st == null) throw new IllegalArgumentException("Status is required");

        RequestDto dto = new RequestDto();
        dto.id = id;
        dto.apartment = new RequestDto.ApartmentRef(apt.id);
        dto.owner = new RequestDto.OwnerRef(owner.id);
        dto.title = t;
        dto.description = description.getText().trim().isEmpty() ? null : description.getText().trim();
        dto.status = st;
        return dto;
    }

    private void addRequest() {
        RequestDto dto = readForm(null);
        RequestDto created = api.post("/api/requests", dto, RequestDto.class);
        refresh();
        selectById(created.id);
    }

    private void updateRequest() {
        RequestDto selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) throw new IllegalArgumentException("Select request row first");
        RequestDto dto = readForm(selected.id);
        RequestDto saved = api.put("/api/requests/" + selected.id, dto, RequestDto.class);
        refresh();
        selectById(saved.id);
    }

    private void deleteRequest() {
        RequestDto selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) throw new IllegalArgumentException("Select request row first");
        api.delete("/api/requests/" + selected.id);
        refresh();
        clearForm();
    }

    private void selectById(Long id) {
        if (id == null) return;
        for (RequestDto r : table.getItems()) {
            if (id.equals(r.id)) {
                table.getSelectionModel().select(r);
                table.scrollTo(r);
                break;
            }
        }
    }

    private void safe(Label status, Runnable r) {
        try { r.run(); status.setText("OK"); }
        catch (Exception ex) { status.setText("Error: " + ex.getMessage()); }
    }
}
