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
import ru.tsj.client.dto.OwnerDto;

public class OwnersView extends BorderPane {

    private final ApiClient api = new ApiClient();
    private final TableView<OwnerDto> table = new TableView<>();

    private final TextField fullName = new TextField();
    private final TextField phone = new TextField();
    private final TextField email = new TextField();

    public OwnersView(Stage stage) {
        setPadding(new Insets(10));

        Label title = new Label("Owners (CRUD)");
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
        TableColumn<OwnerDto, Long> cId = new TableColumn<>("ID");
        cId.setCellValueFactory(v -> new javafx.beans.property.SimpleObjectProperty<>(v.getValue().id));
        cId.setPrefWidth(60);

        TableColumn<OwnerDto, String> cName = new TableColumn<>("Full name");
        cName.setCellValueFactory(v -> new javafx.beans.property.SimpleStringProperty(v.getValue().fullName));
        cName.setPrefWidth(220);

        TableColumn<OwnerDto, String> cPhone = new TableColumn<>("Phone");
        cPhone.setCellValueFactory(v -> new javafx.beans.property.SimpleStringProperty(v.getValue().phone));
        cPhone.setPrefWidth(140);

        TableColumn<OwnerDto, String> cEmail = new TableColumn<>("Email");
        cEmail.setCellValueFactory(v -> new javafx.beans.property.SimpleStringProperty(v.getValue().email));
        cEmail.setPrefWidth(200);

        table.getColumns().addAll(cId, cName, cPhone, cEmail);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }

    private VBox buildForm() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(10));
        box.setPrefWidth(340);

        fullName.setPromptText("Full name (required)");
        phone.setPromptText("Phone");
        email.setPromptText("Email");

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
            OwnerDto dto = readForm(null);
            OwnerDto created = api.post("/api/owners", dto, OwnerDto.class);
            status.setText("Created id=" + created.id);
            refresh();
            selectById(created.id);
        }));

        update.setOnAction(e -> safe(status, () -> {
            OwnerDto selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) throw new IllegalArgumentException("Select a row first");
            OwnerDto dto = readForm(selected.id);
            OwnerDto saved = api.put("/api/owners/" + selected.id, dto, OwnerDto.class);
            status.setText("Updated id=" + saved.id);
            refresh();
            selectById(saved.id);
        }));

        delete.setOnAction(e -> safe(status, () -> {
            OwnerDto selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) throw new IllegalArgumentException("Select a row first");
            api.delete("/api/owners/" + selected.id);
            status.setText("Deleted id=" + selected.id);
            refresh();
            clearForm();
        }));

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);

        form.add(new Label("Full name:"), 0, 0); form.add(fullName, 1, 0);
        form.add(new Label("Phone:"), 0, 1);     form.add(phone, 1, 1);
        form.add(new Label("Email:"), 0, 2);     form.add(email, 1, 2);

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
            fullName.setText(v.fullName == null ? "" : v.fullName);
            phone.setText(v.phone == null ? "" : v.phone);
            email.setText(v.email == null ? "" : v.email);
        });
    }

    private void refresh() {
        OwnerDto[] arr = api.get("/api/owners", OwnerDto[].class);
        table.setItems(FXCollections.observableArrayList(Arrays.asList(arr)));
    }

    private void clearForm() {
        fullName.clear();
        phone.clear();
        email.clear();
        table.getSelectionModel().clearSelection();
    }

    private OwnerDto readForm(Long id) {
        OwnerDto dto = new OwnerDto();
        dto.id = id;

        dto.fullName = fullName.getText().trim();
        dto.phone = phone.getText().trim().isEmpty() ? null : phone.getText().trim();
        dto.email = email.getText().trim().isEmpty() ? null : email.getText().trim();

        if (dto.fullName.isEmpty()) throw new IllegalArgumentException("Full name is required");
        return dto;
    }

    private void selectById(Long id) {
        if (id == null) return;
        for (OwnerDto o : table.getItems()) {
            if (id.equals(o.id)) {
                table.getSelectionModel().select(o);
                table.scrollTo(o);
                break;
            }
        }
    }

    private void safe(Label status, Runnable r) {
        try { r.run(); status.setText("OK"); }
        catch (Exception ex) { status.setText("Error: " + ex.getMessage()); }
    }
}
