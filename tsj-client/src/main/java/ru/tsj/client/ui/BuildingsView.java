package ru.tsj.client.ui;

import java.util.Arrays;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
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
import ru.tsj.client.dto.BuildingDto;

public class BuildingsView extends BorderPane {

    private final ApiClient api = new ApiClient();
    private final TableView<BuildingDto> table = new TableView<>();

    private final TextField address = new TextField();
    private final TextField totalFloors = new TextField();
    private final TextField totalApartments = new TextField();
    private final TextField yearBuilt = new TextField();
    private final TextField managementStartDate = new TextField();
    private final TextArea description = new TextArea();

    public BuildingsView(Stage stage) {
        setPadding(new Insets(10));

        Label title = new Label("Buildings (CRUD)");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Button back = new Button("Back");
        back.setOnAction(e -> stage.setScene(new Scene(new MainView(stage), 900, 600)));

        setTop(new ToolBar(title, new Separator(), back));

        buildTable();
        setCenter(table);

        setRight(buildForm());

        refresh();
        hookSelection();
    }

    private void buildTable() {
        TableColumn<BuildingDto, Long> cId = new TableColumn<>("ID");
        cId.setCellValueFactory(v -> new javafx.beans.property.SimpleObjectProperty<>(v.getValue().id));
        cId.setPrefWidth(60);

        TableColumn<BuildingDto, String> cAddress = new TableColumn<>("Address");
        cAddress.setCellValueFactory(v -> new javafx.beans.property.SimpleStringProperty(v.getValue().address));
        cAddress.setPrefWidth(300);

        TableColumn<BuildingDto, Integer> cFloors = new TableColumn<>("Floors");
        cFloors.setCellValueFactory(v -> new javafx.beans.property.SimpleObjectProperty<>(v.getValue().totalFloors));
        cFloors.setPrefWidth(80);

        TableColumn<BuildingDto, Integer> cApts = new TableColumn<>("Apts");
        cApts.setCellValueFactory(v -> new javafx.beans.property.SimpleObjectProperty<>(v.getValue().totalApartments));
        cApts.setPrefWidth(80);

        TableColumn<BuildingDto, Integer> cYear = new TableColumn<>("Year");
        cYear.setCellValueFactory(v -> new javafx.beans.property.SimpleObjectProperty<>(v.getValue().yearBuilt));
        cYear.setPrefWidth(80);

        table.getColumns().addAll(cId, cAddress, cFloors, cApts, cYear);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }

    private VBox buildForm() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(10));
        box.setPrefWidth(360);

        address.setPromptText("Address");
        totalFloors.setPromptText("Total floors (e.g. 9)");
        totalApartments.setPromptText("Total apartments (e.g. 72)");
        yearBuilt.setPromptText("Year built (e.g. 1998)");
        managementStartDate.setPromptText("Management start (YYYY-MM-DD)");

        description.setPromptText("Description");
        description.setWrapText(true);
        description.setPrefRowCount(7);

        Button refresh = new Button("Refresh");
        Button clear = new Button("Clear");
        Button add = new Button("Add");
        Button update = new Button("Update");
        Button delete = new Button("Delete");

        Label status = new Label();
        status.setWrapText(true);

        refresh.setOnAction(e -> safe(status, this::refresh));
        clear.setOnAction(e -> clearForm());

        add.setOnAction(e -> safe(status, () -> {
            BuildingDto dto = readForm(null);
            BuildingDto created = api.post("/api/buildings", dto, BuildingDto.class);
            status.setText("Created id=" + created.id);
            refresh();
            selectById(created.id);
        }));

        update.setOnAction(e -> safe(status, () -> {
            BuildingDto selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) throw new IllegalArgumentException("Select a row first");
            BuildingDto dto = readForm(selected.id);
            BuildingDto saved = api.put("/api/buildings/" + selected.id, dto, BuildingDto.class);
            status.setText("Updated id=" + saved.id);
            refresh();
            selectById(saved.id);
        }));

        delete.setOnAction(e -> safe(status, () -> {
            BuildingDto selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) throw new IllegalArgumentException("Select a row first");
            api.delete("/api/buildings/" + selected.id);
            status.setText("Deleted id=" + selected.id);
            refresh();
            clearForm();
        }));

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);

        form.add(new Label("Address:"), 0, 0); form.add(address, 1, 0);
        form.add(new Label("Floors:"), 0, 1); form.add(totalFloors, 1, 1);
        form.add(new Label("Apts:"), 0, 2); form.add(totalApartments, 1, 2);
        form.add(new Label("Year:"), 0, 3); form.add(yearBuilt, 1, 3);
        form.add(new Label("Start:"), 0, 4); form.add(managementStartDate, 1, 4);
        form.add(new Label("Desc:"), 0, 5); form.add(description, 1, 5);

        ColumnConstraints c0 = new ColumnConstraints();
        c0.setMinWidth(80);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(c0, c1);

        HBox buttons1 = new HBox(8, refresh, clear);
        HBox buttons2 = new HBox(8, add, update, delete);

        box.getChildren().addAll(new Label("Form"), form, buttons1, buttons2, new Separator(), status);
        return box;
    }

    private void hookSelection() {
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, v) -> {
            if (v == null) return;
            address.setText(v.address == null ? "" : v.address);
            totalFloors.setText(v.totalFloors == null ? "" : String.valueOf(v.totalFloors));
            totalApartments.setText(v.totalApartments == null ? "" : String.valueOf(v.totalApartments));
            yearBuilt.setText(v.yearBuilt == null ? "" : String.valueOf(v.yearBuilt));
            managementStartDate.setText(v.managementStartDate == null ? "" : v.managementStartDate);
            description.setText(v.description == null ? "" : v.description);
        });
    }

    private void refresh() {
        BuildingDto[] arr = api.get("/api/buildings", BuildingDto[].class);
        table.setItems(FXCollections.observableArrayList(Arrays.asList(arr)));
    }

    private void clearForm() {
        address.clear();
        totalFloors.clear();
        totalApartments.clear();
        yearBuilt.clear();
        managementStartDate.clear();
        description.clear();
        table.getSelectionModel().clearSelection();
    }

    private BuildingDto readForm(Long id) {
        BuildingDto dto = new BuildingDto();
        dto.id = id;

        dto.address = address.getText().trim();
        dto.managementStartDate = managementStartDate.getText().trim();
        dto.description = description.getText().trim().isEmpty() ? null : description.getText().trim();

        if (dto.address.isEmpty()) throw new IllegalArgumentException("Address is required");
        if (dto.managementStartDate.isEmpty()) throw new IllegalArgumentException("Start date is required (YYYY-MM-DD)");

        dto.totalFloors = parseInt(totalFloors.getText(), "Floors");
        dto.totalApartments = parseInt(totalApartments.getText(), "Apartments");
        dto.yearBuilt = parseInt(yearBuilt.getText(), "Year built");

        return dto;
    }

    private Integer parseInt(String s, String field) {
        String v = s.trim();
        if (v.isEmpty()) throw new IllegalArgumentException(field + " is required");
        try { return Integer.parseInt(v); }
        catch (Exception e) { throw new IllegalArgumentException(field + " must be integer"); }
    }

    private void selectById(Long id) {
        if (id == null) return;
        for (BuildingDto b : table.getItems()) {
            if (id.equals(b.id)) {
                table.getSelectionModel().select(b);
                table.scrollTo(b);
                break;
            }
        }
    }

    private void safe(Label status, Runnable r) {
        try { r.run(); status.setText("OK"); }
        catch (Exception ex) { status.setText("Error: " + ex.getMessage()); }
    }
}
