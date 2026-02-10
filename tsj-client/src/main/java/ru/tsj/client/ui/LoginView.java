package ru.tsj.client.ui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ru.tsj.client.Session;
import ru.tsj.client.api.ApiClient;

public class LoginView extends VBox {

    public LoginView(Stage stage) {
        setPadding(new Insets(16));
        setSpacing(10);

        Label title = new Label("TSJ System Login");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TextField baseUrl = new TextField(Session.baseUrl);
        baseUrl.setPromptText("http://localhost:8080");

        TextField username = new TextField("admin");
        PasswordField password = new PasswordField();
        password.setText("admin");

        Label status = new Label();
        status.setWrapText(true);

        Button btn = new Button("Login");
        btn.setDefaultButton(true);

        btn.setOnAction(e -> {
            try {
                Session.baseUrl = baseUrl.getText().trim();
                Session.username = username.getText().trim();
                Session.password = password.getText();

                ApiClient api = new ApiClient();

                api.healthCheck();

                api.getRaw("/api/services", true);

                status.setText("OK: login successful");
                stage.setScene(new Scene(new MainView(stage), 900, 600));
            } catch (Exception ex) {
                status.setText("Login error: " + ex.getMessage());
            }
        });

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Base URL:"), 0, 0);
        grid.add(baseUrl, 1, 0);

        grid.add(new Label("Username:"), 0, 1);
        grid.add(username, 1, 1);

        grid.add(new Label("Password:"), 0, 2);
        grid.add(password, 1, 2);

        ColumnConstraints c0 = new ColumnConstraints();
        c0.setMinWidth(80);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c0, c1);

        getChildren().addAll(title, grid, btn, new Separator(), status);
    }
}
