package ru.tsj.client.ui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ru.tsj.client.api.ApiClient;
import ru.tsj.client.dto.ApartmentDto;
import ru.tsj.client.dto.BuildingDto;
import ru.tsj.client.dto.ChargeDto;
import ru.tsj.client.dto.OwnerDto;
import ru.tsj.client.dto.PaymentDto;
import ru.tsj.client.dto.RequestDto;
import ru.tsj.client.dto.RequestStatus;

public class StatsView extends BorderPane {

    private final ApiClient api = new ApiClient();

    private final ComboBox<BuildingDto> buildingCombo = new ComboBox<>();
    private final ComboBox<ApartmentDto> apartmentCombo = new ComboBox<>();
    private final TextField monthField = new TextField(); // YYYY-MM (например 2026-01)
    private final Button refreshBtn = new Button("Refresh");

    private final Label chargesTotalLbl = new Label("-");
    private final Label chargesUnpaidLbl = new Label("-");
    private final Label paymentsTotalLbl = new Label("-");
    private final Label balanceLbl = new Label("-");

    private final TableView<Row> requestsTable = new TableView<>();

    public StatsView(Stage stage) {
        setPadding(new Insets(10));

        Label title = new Label("Reports / Stats");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Button back = new Button("Back");
        back.setOnAction(e -> stage.setScene(new Scene(new MainView(stage), 900, 600)));
        setTop(new ToolBar(title, new Separator(), back));

        setLeft(buildLeft());
        setCenter(buildCenter());
        setRight(buildRight());

        buildRequestsTable();
        loadCombos();
        hookActions();
    }

    private VBox buildLeft() {
        VBox left = new VBox(8);
        left.setPadding(new Insets(10));
        left.setPrefWidth(320);

        buildingCombo.setPromptText("Select building");
        apartmentCombo.setPromptText("Select apartment");
        monthField.setPromptText("Month (YYYY-MM)");
        monthField.setText(LocalDate.now().withDayOfMonth(1).toString().substring(0, 7)); // текущий месяц

        left.getChildren().addAll(
                new Label("Inputs"),
                new Label("Building:"), buildingCombo,
                new Label("Apartment:"), apartmentCombo,
                new Label("Month:"), monthField,
                refreshBtn,
                new Separator(),
                new Label("Uses existing API:"),
                new Label("/api/apartments?buildingId=..."),
                new Label("/api/charges?apartmentId=..."),
                new Label("/api/payments?ownerId=..."),
                new Label("/api/requests?status=...")
        );
        return left;
    }

    private VBox buildCenter() {
        VBox center = new VBox(10);
        center.setPadding(new Insets(10));

        Label block1 = new Label("Apartment balance for selected month");
        block1.setStyle("-fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);

        grid.add(new Label("Charges total:"), 0, 0);  grid.add(chargesTotalLbl, 1, 0);
        grid.add(new Label("Charges unpaid:"), 0, 1); grid.add(chargesUnpaidLbl, 1, 1);
        grid.add(new Label("Payments total:"), 0, 2); grid.add(paymentsTotalLbl, 1, 2);
        grid.add(new Label("Balance (charges - payments):"), 0, 3); grid.add(balanceLbl, 1, 3);

        center.getChildren().addAll(block1, grid, new Separator(), new Label("Requests count by status"), requestsTable);
        VBox.setVgrow(requestsTable, Priority.ALWAYS);
        return center;
    }

    private VBox buildRight() {
        VBox right = new VBox(10);
        right.setPadding(new Insets(10));
        right.setPrefWidth(260);

        Label hint = new Label(
                "Notes:\n" +
                "• Charges month = periodMonth starts with YYYY-MM\n" +
                "• Payments month = paymentDate starts with YYYY-MM\n" +
                "• Payments summed for ALL owners linked to apartment"
        );
        hint.setWrapText(true);

        right.getChildren().addAll(hint);
        return right;
    }

    private void buildRequestsTable() {
        TableColumn<Row, String> cStatus = new TableColumn<>("Status");
        cStatus.setCellValueFactory(v -> v.getValue().statusProp);
        cStatus.setPrefWidth(140);

        TableColumn<Row, String> cCount = new TableColumn<>("Count");
        cCount.setCellValueFactory(v -> v.getValue().countProp);
        cCount.setPrefWidth(80);

        requestsTable.getColumns().addAll(cStatus, cCount);
        requestsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }

    private void loadCombos() {
        BuildingDto[] buildings = api.get("/api/buildings", BuildingDto[].class);
        buildingCombo.setItems(FXCollections.observableArrayList(Arrays.asList(buildings)));
        if (!buildingCombo.getItems().isEmpty()) buildingCombo.getSelectionModel().select(0);

        reloadApartments();
        refreshAll();
    }

    private void hookActions() {
        buildingCombo.setOnAction(e -> {
            reloadApartments();
            refreshAll();
        });
        apartmentCombo.setOnAction(e -> refreshAll());
        refreshBtn.setOnAction(e -> refreshAll());
    }

    private void reloadApartments() {
        BuildingDto b = buildingCombo.getValue();
        if (b == null || b.id == null) {
            apartmentCombo.setItems(FXCollections.observableArrayList());
            return;
        }
        ApartmentDto[] apts = api.get("/api/apartments?buildingId=" + b.id, ApartmentDto[].class);
        apartmentCombo.setItems(FXCollections.observableArrayList(Arrays.asList(apts)));
        if (!apartmentCombo.getItems().isEmpty()) apartmentCombo.getSelectionModel().select(0);
    }

    private void refreshAll() {
        try {
            String ym = monthField.getText().trim();
            if (!ym.matches("\\d{4}-\\d{2}")) throw new IllegalArgumentException("Month must be YYYY-MM");

            ApartmentDto apt = apartmentCombo.getValue();
            if (apt == null || apt.id == null) throw new IllegalArgumentException("Select apartment");

            ChargeDto[] charges = api.get("/api/charges?apartmentId=" + apt.id, ChargeDto[].class);
            List<ChargeDto> chargesMonth = Arrays.stream(charges)
                    .filter(c -> c.periodMonth != null && c.periodMonth.startsWith(ym))
                    .toList();

            BigDecimal chargesTotal = chargesMonth.stream()
                    .map(c -> c.amount == null ? BigDecimal.ZERO : c.amount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal chargesUnpaid = chargesMonth.stream()
                    .filter(c -> !c.paid)
                    .map(c -> c.amount == null ? BigDecimal.ZERO : c.amount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            List<Long> ownerIds = (apt.owners == null ? List.<OwnerDto>of() : apt.owners).stream()
                    .filter(o -> o != null && o.id != null)
                    .map(o -> o.id)
                    .distinct()
                    .toList();

            BigDecimal paymentsTotal = BigDecimal.ZERO;
            for (Long ownerId : ownerIds) {
                PaymentDto[] pays = api.get("/api/payments?ownerId=" + ownerId, PaymentDto[].class);
                BigDecimal sumOwner = Arrays.stream(pays)
                        .filter(p -> p.paymentDate != null && p.paymentDate.startsWith(ym))
                        .map(p -> p.amount == null ? BigDecimal.ZERO : p.amount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                paymentsTotal = paymentsTotal.add(sumOwner);
            }

            BigDecimal balance = chargesTotal.subtract(paymentsTotal);

            chargesTotalLbl.setText(fmt(chargesTotal));
            chargesUnpaidLbl.setText(fmt(chargesUnpaid));
            paymentsTotalLbl.setText(fmt(paymentsTotal));
            balanceLbl.setText(fmt(balance));

            List<Row> rows = new ArrayList<>();
            for (RequestStatus st : RequestStatus.values()) {
                RequestDto[] reqs = api.get("/api/requests?status=" + st.name(), RequestDto[].class);
                rows.add(Row.of(st.name(), String.valueOf(reqs.length)));
            }
            requestsTable.setItems(FXCollections.observableArrayList(rows));

        } catch (Exception ex) {
            chargesTotalLbl.setText("Error");
            chargesUnpaidLbl.setText("-");
            paymentsTotalLbl.setText("-");
            balanceLbl.setText(ex.getMessage());

            requestsTable.setItems(FXCollections.observableArrayList());
        }
    }

    private String fmt(BigDecimal v) {
        if (v == null) return "0.00";
        return v.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }

    public static class Row {
        public final javafx.beans.property.SimpleStringProperty statusProp;
        public final javafx.beans.property.SimpleStringProperty countProp;

        private Row(String s, String c) {
            statusProp = new javafx.beans.property.SimpleStringProperty(s);
            countProp = new javafx.beans.property.SimpleStringProperty(c);
        }

        public static Row of(String s, String c) { return new Row(s, c); }
    }
}
