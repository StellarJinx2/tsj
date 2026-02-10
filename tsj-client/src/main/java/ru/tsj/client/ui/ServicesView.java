package ru.tsj.client.ui;

import java.math.BigDecimal;
import java.util.Arrays;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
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
import ru.tsj.client.dto.ServiceDto;

public class ServicesView extends BorderPane {

    private final ApiClient api = new ApiClient();
    private final TableView<ServiceDto> table = new TableView<>();

    private final TextField name = new TextField();
    private final TextField unit = new TextField();
    private final TextField tariffRate = new TextField();
    private final CheckBox mandatory = new CheckBox("Mandatory");
    private final TextArea description = new TextArea();

    public ServicesView(Stage stage) {
        setPadding(new Insets(10));

        Label title = new Label("Services (CRUD)");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Button back = new Button("Back");
        back.setOnAction(e -> stage.setScene(new Scene(new MainView(stage), 900, 600)));

        ToolBar top = new ToolBar(title, new Separator(), back);
        setTop(top);

        buildTable();
        setCenter(table);

        var right = buildForm();
        setRight(right);

        refresh();
        hookSelection();
    }

    private void buildTable() {
        TableColumn<ServiceDto, Long> cId = new TableColumn<>("ID");
        cId.setCellValueFactory(v -> new javafx.beans.property.SimpleObjectProperty<>(v.getValue().id));
        cId.setPrefWidth(60);

        TableColumn<ServiceDto, String> cName = new TableColumn<>("Name");
        cName.setCellValueFactory(v -> new javafx.beans.property.SimpleStringProperty(v.getValue().name));
        cName.setPrefWidth(180);

        TableColumn<ServiceDto, String> cUnit = new TableColumn<>("Unit");
        cUnit.setCellValueFactory(v -> new javafx.beans.property.SimpleStringProperty(v.getValue().unit));
        cUnit.setPrefWidth(80);

        TableColumn<ServiceDto, BigDecimal> cRate = new TableColumn<>("Tariff");
        cRate.setCellValueFactory(v -> new javafx.beans.property.SimpleObjectProperty<>(v.getValue().tariffRate));
        cRate.setPrefWidth(100);

        TableColumn<ServiceDto, Boolean> cMand = new TableColumn<>("Mandatory");
        cMand.setCellValueFactory(v -> new javafx.beans.property.SimpleBooleanProperty(v.getValue().mandatory));
        cMand.setCellFactory(tc -> new CheckBoxTableCell<>());
        cMand.setPrefWidth(90);

        table.getColumns().addAll(cId, cName, cUnit, cRate, cMand);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }

    private VBox buildForm() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(10));
        box.setPrefWidth(320);

        name.setPromptText("Name");
        unit.setPromptText("Unit (m2, m3, kWh...)");
        tariffRate.setPromptText("Tariff (e.g. 38.50)");
        description.setPromptText("Description");
        description.setWrapText(true);
        description.setPrefRowCount(6);

        Button refresh = new Button("Refresh");
        Button clear = new Button("Clear");
        Button add = new Button("Add");
        Button update = new Button("Update");
        Button delete = new Button("Delete");

        Label status = new Label();
        status.setWrapText(true);

        refresh.setOnAction(e -> {
            try { refresh(); status.setText("OK"); }
            catch (Exception ex) { status.setText(ex.getMessage()); }
        });

        clear.setOnAction(e -> clearForm());

        add.setOnAction(e -> {
            try {
                ServiceDto dto = readForm(null);
                ServiceDto created = api.post("/api/services", dto, ServiceDto.class);
                status.setText("Created id=" + created.id);
                refresh();
                selectById(created.id);
            } catch (Exception ex) {
                status.setText(ex.getMessage());
            }
        });

        update.setOnAction(e -> {
            ServiceDto selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { status.setText("Select a row first"); return; }
            try {
                ServiceDto dto = readForm(selected.id);
                ServiceDto saved = api.put("/api/services/" + selected.id, dto, ServiceDto.class);
                status.setText("Updated id=" + saved.id);
                refresh();
                selectById(saved.id);
            } catch (Exception ex) {
                status.setText(ex.getMessage());
            }
        });

        delete.setOnAction(e -> {
            ServiceDto selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { status.setText("Select a row first"); return; }
            try {
                api.delete("/api/services/" + selected.id);
                status.setText("Deleted id=" + selected.id);
                refresh();
                clearForm();
            } catch (Exception ex) {
                status.setText(ex.getMessage());
            }
        });

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);

        form.add(new Label("Name:"), 0, 0); form.add(name, 1, 0);
        form.add(new Label("Unit:"), 0, 1); form.add(unit, 1, 1);
        form.add(new Label("Tariff:"), 0, 2); form.add(tariffRate, 1, 2);
        form.add(new Label(""), 0, 3); form.add(mandatory, 1, 3);
        form.add(new Label("Desc:"), 0, 4); form.add(description, 1, 4);

        ColumnConstraints c0 = new ColumnConstraints();
        c0.setMinWidth(70);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(c0, c1);

        HBox buttons1 = new HBox(8, refresh, clear);
        HBox buttons2 = new HBox(8, add, update, delete);

        box.getChildren().addAll(
                new Label("Form"),
                form,
                buttons1,
                buttons2,
                new Separator(),
                status
        );

        return box;
    }

    private void hookSelection() {
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, v) -> {
            if (v == null) return;
            name.setText(v.name);
            unit.setText(v.unit == null ? "" : v.unit);
            tariffRate.setText(v.tariffRate == null ? "" : v.tariffRate.toPlainString());
            mandatory.setSelected(v.mandatory);
            description.setText(v.description == null ? "" : v.description);
        });
    }

    private void refresh() {
        ServiceDto[] arr = api.get("/api/services", ServiceDto[].class);
        table.setItems(FXCollections.observableArrayList(Arrays.asList(arr)));
    }

    private void clearForm() {
        name.clear();
        unit.clear();
        tariffRate.clear();
        mandatory.setSelected(true);
        description.clear();
        table.getSelectionModel().clearSelection();
    }

    private ServiceDto readForm(Long id) {
        ServiceDto dto = new ServiceDto();
        dto.id = id;
        dto.name = name.getText().trim();
        dto.unit = unit.getText().trim().isEmpty() ? null : unit.getText().trim();
        dto.mandatory = mandatory.isSelected();
        dto.description = description.getText().trim().isEmpty() ? null : description.getText().trim();

        String rate = tariffRate.getText().trim();
        if (dto.name == null || dto.name.isEmpty()) throw new IllegalArgumentException("Name is required");
        if (rate.isEmpty()) throw new IllegalArgumentException("Tariff is required");
        dto.tariffRate = new BigDecimal(rate.replace(',', '.'));

        return dto;
    }

    private void selectById(Long id) {
        if (id == null) return;
        for (ServiceDto s : table.getItems()) {
            if (id.equals(s.id)) {
                table.getSelectionModel().select(s);
                table.scrollTo(s);
                break;
            }
        }
    }
}
