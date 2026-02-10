package ru.tsj.client;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ru.tsj.client.ui.LoginView;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("TSJ");

        var root = new LoginView(stage);
        var scene = new Scene(root, 520, 320);

        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
