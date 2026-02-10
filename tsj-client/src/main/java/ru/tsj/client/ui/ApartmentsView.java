package ru.tsj.client.ui;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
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
import ru.tsj.client.dto.ApartmentStatus;
import ru.tsj.client.dto.BuildingDto;
import ru.tsj.client.dto.OwnerDto;

public class ApartmentsView extends BorderPane {

    private final ApiClient api = new ApiClient();

    private final ComboBox<BuildingDto> buildingCombo = new ComboBox<>();
    private final ComboBox<ApartmentStatus> statusCombo = new ComboBox<>();
    private final Button refreshBtn = new Button("Refresh");
    private final TableView<ApartmentDto> table = new TableView<>();

    private final TextField apartmentNumber = new TextField();
    private final TextField totalArea = new TextField();
    private final TextField livingArea = new TextField();
    private final TextField roomsCount = new TextField();
    private final ComboBox<ApartmentStatus> formStatus = new ComboBox<>();
    private final CheckBox active = new CheckBox("Active");

    private final ListView<OwnerDto> ownersInApartment = new ListView<>();
    private final ComboBox<OwnerDto> allOwnersCombo = new ComboBox<>();
    private final Button addOwnerBtn = new Button("Add Owner");
    private final Button removeOwnerBtn = new Button("Remove Owner");

    public ApartmentsView(Stage stage) {
        setPadding(new Insets(10));

        Label title = new Label("Apartments (CRUD + Owners link)");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Button back = new Button("Back");
        back.setOnAction(e -> stage.setScene(new Scene(new MainView(stage), 900, 600)));

        setTop(new ToolBar(title, new Separator(), back));

        setLeft(buildLeft());
        setCenter(table);
        setRight(buildRight());

        buildTable();
        loadCombos();
        hookActions();
    }

    private VBox buildLeft() {
        VBox left = new VBox(8);
        left.setPadding(new Insets(10));
        left.setPrefWidth(320);

        buildingCombo.setPromptText("Select building");
        statusCombo.setItems(FXCollections.observableArrayList((ApartmentStatus[]) ApartmentStatus.values()));
        statusCombo.setPromptText("Status filter (optional)");

        left.getChildren().addAll(
                new Label("Filters"),
                new Label("Building:"), buildingCombo,
                new Label("Status:"), statusCombo,
                refreshBtn,
                new Separator()
        );
        return left;
    }

    private VBox buildRight() {
        VBox right = new VBox(10);
        right.setPadding(new Insets(10));
        right.setPrefWidth(380);

        apartmentNumber.setPromptText("Apartment number");
        totalArea.setPromptText("Total area (e.g. 56.70)");
        livingArea.setPromptText("Living area (e.g. 34.20)");
        roomsCount.setPromptText("Rooms count (e.g. 2)");
        formStatus.setItems(FXCollections.observableArrayList(ApartmentStatus.values()));
        active.setSelected(true);

        Button clear = new Button("Clear");
        Button add = new Button("Add");
        Button update = new Button("Update");
        Button delete = new Button("Soft delete");

        Label status = new Label();
        status.setWrapText(true);

        clear.setOnAction(e -> clearForm());
        add.setOnAction(e -> safe(status, this::addApartment));
        update.setOnAction(e -> safe(status, this::updateApartment));
        delete.setOnAction(e -> safe(status, this::softDelete));

        ownersInApartment.setPrefHeight(140);
        allOwnersCombo.setPromptText("Select owner to add");

        addOwnerBtn.setOnAction(e -> safe(status, this::addOwner));
        removeOwnerBtn.setOnAction(e -> safe(status, this::removeOwner));

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);

        form.add(new Label("Number:"), 0, 0); form.add(apartmentNumber, 1, 0);
        form.add(new Label("Total area:"), 0, 1); form.add(totalArea, 1, 1);
        form.add(new Label("Living area:"), 0, 2); form.add(livingArea, 1, 2);
        form.add(new Label("Rooms:"), 0, 3); form.add(roomsCount, 1, 3);
        form.add(new Label("Status:"), 0, 4); form.add(formStatus, 1, 4);
        form.add(new Label(""), 0, 5); form.add(active, 1, 5);

        ColumnConstraints c0 = new ColumnConstraints();
        c0.setMinWidth(90);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(c0, c1);

        HBox buttons = new HBox(8, clear, add, update, delete);

        right.getChildren().addAll(
                new Label("Apartment form"),
                form,
                buttons,
                new Separator(),
                new Label("Owners in apartment"),
                ownersInApartment,
                new Label("Add owner"),
                allOwnersCombo,
                new HBox(8, addOwnerBtn, removeOwnerBtn),
                new Separator(),
                status
        );

        return right;
    }

    private void buildTable() {
        TableColumn<ApartmentDto, Long> cId = new TableColumn<>("ID");
        cId.setCellValueFactory(v -> new javafx.beans.property.SimpleObjectProperty<>(v.getValue().id));
        cId.setPrefWidth(60);

        TableColumn<ApartmentDto, String> cNum = new TableColumn<>("Number");
        cNum.setCellValueFactory(v -> new javafx.beans.property.SimpleStringProperty(v.getValue().apartmentNumber));
        cNum.setPrefWidth(90);

        TableColumn<ApartmentDto, Integer> cRooms = new TableColumn<>("Rooms");
        cRooms.setCellValueFactory(v -> new javafx.beans.property.SimpleObjectProperty<>(v.getValue().roomsCount));
        cRooms.setPrefWidth(70);

        TableColumn<ApartmentDto, ApartmentStatus> cStatus = new TableColumn<>("Status");
        cStatus.setCellValueFactory(v -> new javafx.beans.property.SimpleObjectProperty<>(v.getValue().status));
        cStatus.setPrefWidth(100);

        TableColumn<ApartmentDto, Boolean> cActive = new TableColumn<>("Active");
        cActive.setCellValueFactory(v -> new javafx.beans.property.SimpleBooleanProperty(v.getValue().active));
        cActive.setCellFactory(tc -> new CheckBoxTableCell<>());
        cActive.setPrefWidth(70);

        table.getColumns().addAll(cId, cNum, cRooms, cStatus, cActive);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, v) -> {
            if (v == null) return;
            apartmentNumber.setText(v.apartmentNumber == null ? "" : v.apartmentNumber);
            totalArea.setText(v.totalArea == null ? "" : v.totalArea.toPlainString());
            livingArea.setText(v.livingArea == null ? "" : v.livingArea.toPlainString());
            roomsCount.setText(v.roomsCount == null ? "" : String.valueOf(v.roomsCount));
            formStatus.setValue(v.status);
            active.setSelected(v.active);

            ownersInApartment.setItems(FXCollections.observableArrayList(
                    v.owners == null ? List.of() : v.owners
            ));
        });
    }

    private void loadCombos() {
        BuildingDto[] buildings = api.get("/api/buildings", BuildingDto[].class);
        buildingCombo.setItems(FXCollections.observableArrayList(Arrays.asList(buildings)));
        if (!buildingCombo.getItems().isEmpty()) buildingCombo.getSelectionModel().select(0);

        OwnerDto[] owners = api.get("/api/owners", OwnerDto[].class);
        allOwnersCombo.setItems(FXCollections.observableArrayList(Arrays.asList(owners)));

        refresh();
    }

    private void hookActions() {
        refreshBtn.setOnAction(e -> refresh());

        buildingCombo.setOnAction(e -> refresh());
        statusCombo.setOnAction(e -> refresh());
    }

    private void refresh() {
        BuildingDto b = buildingCombo.getValue();
        if (b == null || b.id == null) {
            table.setItems(FXCollections.observableArrayList());
            return;
        }

        ApartmentStatus st = statusCombo.getValue();
        String url = "/api/apartments?buildingId=" + b.id;
        if (st != null) url += "&status=" + st.name();

        ApartmentDto[] arr = api.get(url, ApartmentDto[].class);
        table.setItems(FXCollections.observableArrayList(Arrays.asList(arr)));
    }

    private void clearForm() {
        apartmentNumber.clear();
        totalArea.clear();
        livingArea.clear();
        roomsCount.clear();
        formStatus.setValue(null);
        active.setSelected(true);
        ownersInApartment.setItems(FXCollections.observableArrayList());
        table.getSelectionModel().clearSelection();
    }

    private ApartmentDto readForm(Long id) {
        BuildingDto b = buildingCombo.getValue();
        if (b == null || b.id == null) throw new IllegalArgumentException("Select building first");

        ApartmentDto dto = new ApartmentDto();
        dto.id = id;
        dto.building = new ApartmentDto.BuildingRef(b.id);

        dto.apartmentNumber = apartmentNumber.getText().trim();
        if (dto.apartmentNumber.isEmpty()) throw new IllegalArgumentException("Apartment number is required");

        dto.totalArea = parseDecimal(totalArea.getText(), "Total area");
        dto.livingArea = parseDecimal(livingArea.getText(), "Living area");
        dto.roomsCount = parseInt(roomsCount.getText(), "Rooms count");

        ApartmentStatus st = formStatus.getValue();
        if (st == null) throw new IllegalArgumentException("Status is required");
        dto.status = st;

        dto.active = active.isSelected();
        return dto;
    }

    private BigDecimal parseDecimal(String s, String field) {
        String v = s.trim();
        if (v.isEmpty()) throw new IllegalArgumentException(field + " is required");
        try { return new BigDecimal(v.replace(',', '.')); }
        catch (Exception e) { throw new IllegalArgumentException(field + " must be number"); }
    }

    private Integer parseInt(String s, String field) {
        String v = s.trim();
        if (v.isEmpty()) throw new IllegalArgumentException(field + " is required");
        try { return Integer.parseInt(v); }
        catch (Exception e) { throw new IllegalArgumentException(field + " must be integer"); }
    }

    private void addApartment() {
        ApartmentDto dto = readForm(null);
        ApartmentDto created = api.post("/api/apartments", dto, ApartmentDto.class);
        refresh();
        selectById(created.id);
    }

    private void updateApartment() {
        ApartmentDto selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) throw new IllegalArgumentException("Select apartment row first");
        ApartmentDto dto = readForm(selected.id);
        ApartmentDto saved = api.put("/api/apartments/" + selected.id, dto, ApartmentDto.class);
        refresh();
        selectById(saved.id);
    }

    private void softDelete() {
        ApartmentDto selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) throw new IllegalArgumentException("Select apartment row first");
        api.delete("/api/apartments/" + selected.id);
        refresh();
        clearForm();
    }

    private void addOwner() {
        ApartmentDto apt = table.getSelectionModel().getSelectedItem();
        if (apt == null) throw new IllegalArgumentException("Select apartment row first");

        OwnerDto owner = allOwnersCombo.getValue();
        if (owner == null || owner.id == null) throw new IllegalArgumentException("Select owner to add");

        ApartmentDto updated = api.postNoBody("/api/apartments/" + apt.id + "/owners/" + owner.id, ApartmentDto.class);

        refresh();
        selectById(updated.id);
    }

    private void removeOwner() {
        ApartmentDto apt = table.getSelectionModel().getSelectedItem();
        if (apt == null) throw new IllegalArgumentException("Select apartment row first");

        OwnerDto owner = ownersInApartment.getSelectionModel().getSelectedItem();
        if (owner == null || owner.id == null) throw new IllegalArgumentException("Select owner in apartment list");

        api.delete("/api/apartments/" + apt.id + "/owners/" + owner.id);
        refresh();
    }

    private void selectById(Long id) {
        if (id == null) return;
        for (ApartmentDto a : table.getItems()) {
            if (id.equals(a.id)) {
                table.getSelectionModel().select(a);
                table.scrollTo(a);
                break;
            }
        }
    }

    private void safe(Label status, Runnable r) {
        try { r.run(); status.setText("OK"); }
        catch (Exception ex) { status.setText("Error: " + ex.getMessage()); }
    }
}
