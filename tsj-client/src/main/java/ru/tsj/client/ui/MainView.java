package ru.tsj.client.ui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import ru.tsj.client.Session;

public class MainView extends BorderPane {

    public MainView(Stage stage) {
        setPadding(new Insets(10));

        Label header = new Label("TSJ Main Menu");
        header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Button services = new Button("Services");
        Button buildings = new Button("Buildings");
        Button owners = new Button("Owners");
        Button apartments = new Button("Apartments");
        Button charges = new Button("Charges");
        Button payments = new Button("Payments");
        Button requests = new Button("Requests");
        Button stats = new Button("Reports/Stats");
        Button logout = new Button("Logout");

        services.setOnAction(e -> stage.setScene(new Scene(new ServicesView(stage), 1100, 650)));
        buildings.setOnAction(e -> stage.setScene(new Scene(new BuildingsView(stage), 1200, 650)));
        owners.setOnAction(e -> stage.setScene(new Scene(new OwnersView(stage), 1100, 650)));
        apartments.setOnAction(e -> stage.setScene(new Scene(new ApartmentsView(stage), 1400, 700)));
        charges.setOnAction(e -> stage.setScene(new Scene(new ChargesView(stage), 1400, 700)));
        payments.setOnAction(e -> stage.setScene(new Scene(new PaymentsView(stage), 1400, 700)));
        requests.setOnAction(e -> stage.setScene(new Scene(new RequestsView(stage), 1400, 700)));
        stats.setOnAction(e -> stage.setScene(new Scene(new StatsView(stage), 1400, 700)));

        logout.setOnAction(e -> {
            Session.clear();
            stage.setScene(new Scene(new LoginView(stage), 520, 320));
        });

        setTop(new ToolBar(
                header, new Label("   "),
                services, buildings, owners, apartments, charges, payments, requests, stats, logout
        ));
        setCenter(new Label("Choose a section to get started"));
    }
}
