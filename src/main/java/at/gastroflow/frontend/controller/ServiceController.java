package at.gastroflow.frontend.controller;

import at.gastroflow.backend.dto.OrderDTO;
import at.gastroflow.backend.dto.OrderItemDTO;
import at.gastroflow.backend.dto.ProductDTO;
import at.gastroflow.backend.model.OrderStatus;
import at.gastroflow.frontend.api.OrderClient;
import at.gastroflow.frontend.api.ProductClient;
import at.gastroflow.frontend.management.ReservationView;
import at.gastroflow.frontend.model.OrderDraft;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ServiceController {

    @FXML private GridPane tablesPane;
    @FXML private FlowPane productsPane;
    @FXML private VBox currentItems, paidItems;
    @FXML private Label currentTitle, totalLabel, paidTitle;
    @FXML private Label paidTotal, sendError;
    @FXML private Button discardButton, sendButton, payButton;
    @FXML private FlowPane categoryTabs;
    @FXML private VBox reservationsBox;
    @FXML private ScrollPane reservationPage;
    @FXML private Label reservationSummary;
    @FXML private Button orderTab, reservationTab;
    @FXML private ScrollPane pageScroll;
    @FXML private FlowPane contentLayout;
    @FXML private VBox orderPanel, rightPanel;

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");

    private static final int TABLES_PER_ROW = 3;

    private static final List<Integer> TABLE_CAPACITIES =
            List.of(4, 4, 4, 4, 4, 4, 6, 6, 6, 6, 8, 8);

    private int selectedTable = 4;
    private String selectedCategory = "Alle";

    private final ProductClient productClient = new ProductClient();
    private List<OrderDTO> activeOrders = new ArrayList<>();
    private List<Integer> occupiedTables = new ArrayList<>();
    private final Map<Integer, OrderDraft> drafts = new HashMap<>();
    private boolean ordersAvailable = false;

    @FXML
    private void initialize() {
        pageScroll.viewportBoundsProperty().addListener(
                (obs, oldBounds, bounds) ->
                        updateLayout(bounds.getWidth())
        );

        Platform.runLater(() ->
                updateLayout(pageScroll.getViewportBounds().getWidth())
        );

        showTables();
        showTabs();
        showProducts();
        refresh();
        showOrderPage();
    }

    private OrderDraft getCurrentDraft() {
        OrderDraft draft = drafts.get(selectedTable);

        if (draft == null) {
            draft = new OrderDraft(selectedTable);
            drafts.put(selectedTable, draft);
        }

        return draft;
    }

    @FXML
    private void showOrderPage() {
        switchPage(true);
    }

    @FXML
    private void showReservationPage() {
        showReservations();
        switchPage(false);
    }

    private void switchPage(boolean orders) {
        pageScroll.setVisible(orders);
        reservationPage.setVisible(!orders);

        orderTab.getStyleClass().remove("service-tab-active");
        reservationTab.getStyleClass().remove("service-tab-active");

        if (orders) {
            orderTab.getStyleClass().add("service-tab-active");
        } else {
            reservationTab.getStyleClass().add("service-tab-active");
        }
    }

    @FXML
    private void refreshReservations() {
        showReservations();
        showTables();
    }

    private void showReservations() {
        ReservationView reservationView = new ReservationView(false);

        reservationPage.setContent(
                reservationView.buildContent()
        );
    }

    private void selectTable(int table) {
        selectedTable = table;


        showTables();
        refresh();
    }

    @FXML
    private void newReservation() {
        warning("Die Reservierungsverwaltung ist noch nicht angebunden.");
    }

    private void updateLayout(double viewportWidth) {
        if (viewportWidth <= 0) {
            return;
        }

        double available = Math.max(320, viewportWidth - 44);
        double panelWidth;

        if (available >= 1080) {
            panelWidth = Math.floor((available - 24) / 2);
        } else {
            panelWidth = available;
        }

        orderPanel.setPrefWidth(panelWidth);
        rightPanel.setPrefWidth(panelWidth);

        contentLayout.setPrefWrapLength(available);

        productsPane.setPrefWrapLength(
                Math.max(200, panelWidth - 52)
        );
    }

    private void showTables() {
        tablesPane.getChildren().clear();

        loadActiveOrders();

        for (int i = 1; i <= TABLE_CAPACITIES.size(); i++) {
            final int table = i;

            int seats = TABLE_CAPACITIES.get(i - 1);
            String status = tableStatus(table);

            String text = String.format("%02d", i)
                    + "\n" + seats + " Plätze";

            for (OrderDTO order : activeOrders) {
                if (order.getTableNumber() == table
                        && order.getStatus() == OrderStatus.FERTIG) {

                    text += "\n● fertig";
                    break;
                }
            }

            Button button = new Button(text);

            button.getStyleClass().addAll(
                    "table-tile",
                    sizeClass(seats),
                    "table-" + status
            );

            if (i == selectedTable) {
                button.getStyleClass().add("selected-table");
            }

            button.setTooltip(new Tooltip(
                    "Tisch " + table + " · " + seats + " Plätze"
            ));

            button.setOnAction(event -> selectTable(table));

            GridPane.setHalignment(button, HPos.CENTER);

            tablesPane.add(
                    button,
                    (i - 1) % TABLES_PER_ROW,
                    (i - 1) / TABLES_PER_ROW
            );
        }
    }

    private void loadActiveOrders() {
        activeOrders = new ArrayList<>();
        occupiedTables = new ArrayList<>();

        try {
            activeOrders = OrderClient.getActiveOrders();
            occupiedTables = OrderClient.getOccupiedTables();
            ordersAvailable = true;

        } catch (IllegalStateException e) {
            activeOrders.clear();
            occupiedTables.clear();
            ordersAvailable = false;
        }
    }

    private String tableStatus(int table) {
        if (!ordersAvailable) {
            return "unknown";
        }

        if (occupiedTables.contains(table)) {
            return "besetzt";
        } else {
            return "frei";
        }
    }

    private String sizeClass(int seats) {
        if (seats <= 4) {
            return "table-small";
        } else if (seats <= 6) {
            return "table-medium";
        } else {
            return "table-large";
        }
    }

    private void showTabs() {
        categoryTabs.getChildren().clear();

        String[] categories = {
                "Alle",
                "Speisen",
                "Getränke",
                "Desserts"
        };

        for (String category : categories) {
            Button button = new Button(category);

            button.getStyleClass().add("product-category");

            if (selectedCategory.equals(category)) {
                button.getStyleClass().add("product-category-active");
            }

            button.setOnAction(event -> {
                selectedCategory = category;
                showTabs();
                showProducts();
            });

            categoryTabs.getChildren().add(button);
        }
    }

    private void showProducts() {
        productsPane.getChildren().clear();

        try {
            List<ProductDTO> products = productClient.getAllProducts();

            for (ProductDTO product : products) {
                if (!product.isAvailable()) {
                    continue;
                }

                if (!selectedCategory.equals("Alle")
                        && !selectedCategory.equals(product.getCategory())) {
                    continue;
                }

                Label name = new Label(product.getName());
                name.getStyleClass().add("product-name");
                name.setWrapText(true);

                Label price = new Label(
                        formatPrice(product.getPrice())
                );

                price.getStyleClass().add("product-price");

                VBox productContent = new VBox(8, name, price);
                productContent.setAlignment(Pos.CENTER_LEFT);

                Button button = new Button();

                button.setGraphic(productContent);
                button.setPrefWidth(160);
                button.setPrefHeight(95);
                button.getStyleClass().add("product-tile");

                button.setOnAction(event -> {
                    OrderDraft draft = getCurrentDraft();

                    draft.add(product);

                    refresh();
                });

                productsPane.getChildren().add(button);
            }

            if (productsPane.getChildren().isEmpty()) {
                Label empty = new Label("Keine verfügbaren Produkte.");

                empty.getStyleClass().add("muted");
                productsPane.getChildren().add(empty);
            }

        } catch (Exception e) {
            Label error = new Label(
                    "Produkte konnten nicht geladen werden."
            );

            error.getStyleClass().add("error-text");
            productsPane.getChildren().add(error);
        }
    }

    private void refresh() {
        currentTitle.setText(String.format(
                "Aktuelle Bestellung · Tisch %02d", selectedTable
        ));

        paidTitle.setText(String.format(
                "Tisch abrechnen · Tisch %02d", selectedTable
        ));

        currentItems.getChildren().clear();

        OrderDraft draft = getCurrentDraft();

        if (draft.isEmpty()) {
            Label empty = new Label("Noch keine Produkte ausgewählt.");

            empty.getStyleClass().add("muted");
            currentItems.getChildren().add(empty);

        } else {
            for (OrderDraft.Line line : draft.getLines()) {
                currentItems.getChildren().add(createItemRow(line));
            }
        }

        totalLabel.setText(formatPrice(draft.getTotal()));

        discardButton.setDisable(draft.isEmpty());
        sendButton.setDisable(draft.isEmpty() || draft.isSent());


        showSendError(null);
        showBill();
    }

    private VBox createItemRow(OrderDraft.Line line) {
        OrderDraft draft = getCurrentDraft();

        VBox box = new VBox(6);
        box.getStyleClass().add("item-row");

        Label name = new Label(line.getProduct().getName());

        name.setWrapText(true);
        name.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(name, Priority.ALWAYS);

        Label price = new Label(formatPrice(line.getTotal()));
        price.getStyleClass().add("line-price");

        HBox heading = new HBox(10, name, price);
        heading.setAlignment(Pos.CENTER_LEFT);

        Button minus = new Button("-");
        Button plus = new Button("+");
        Button remove = new Button("Entfernen");
        Button note = new Button("Sonderwunsch");

        Label quantity = new Label(
                String.valueOf(line.getQuantity())
        );

        minus.setDisable(line.getQuantity() <= 1);

        plus.setDisable(
                line.getQuantity() >= OrderDraft.MAX_QUANTITY
        );

        minus.setOnAction(event -> {
            draft.decrease(line);
            refresh();
        });

        plus.setOnAction(event -> {
            draft.increase(line);
            refresh();
        });

        remove.setOnAction(event -> {
            draft.remove(line);


            refresh();
        });


        HBox buttons = new HBox(
                8, minus, quantity, plus, remove, note
        );

        buttons.setAlignment(Pos.CENTER_LEFT);

        Label noteLabel = new Label();
        noteLabel.getStyleClass().add("muted");
        noteLabel.setWrapText(true);
        showSavedNote(noteLabel, line);

        TextArea noteInput = new TextArea();
        noteInput.setPromptText("Sonderwunsch eingeben...");
        noteInput.setPrefRowCount(3);
        noteInput.setWrapText(true);
        noteInput.getStyleClass().add("note-area");

        Label counter = new Label("0/120");
        counter.getStyleClass().add("counter");

        noteInput.textProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue.length() > 120) {
                noteInput.setText(newValue.substring(0, 120));
            }
            counter.setText(noteInput.getText().length() + "/120");
        });

        Button confirm = new Button("Bestätigen");
        confirm.getStyleClass().add("primary-button");

        Button cancel = new Button("Abbrechen");
        cancel.getStyleClass().add("secondary-button");

        HBox noteButtons = new HBox(8, cancel, confirm);
        noteButtons.setAlignment(Pos.CENTER_RIGHT);

        VBox noteBox = new VBox(8, noteInput, counter, noteButtons);
        noteBox.setVisible(false);
        noteBox.setManaged(false);

        note.setOnAction(event -> {
            if (!noteBox.isVisible()) {
                noteInput.setText(line.getNote());
                noteBox.setVisible(true);
                noteBox.setManaged(true);
                noteInput.requestFocus();
            }
        });

        confirm.setOnAction(event -> {
            line.setNote(noteInput.getText());
            showSavedNote(noteLabel, line);
            noteBox.setVisible(false);
            noteBox.setManaged(false);
        });

        cancel.setOnAction(event -> {
            noteBox.setVisible(false);
            noteBox.setManaged(false);
        });

        box.getChildren().addAll(heading, buttons, noteLabel, noteBox);
        return box;
    }

    private void showSavedNote(Label label, OrderDraft.Line line) {
        if (line.getNote().isEmpty()) {
            label.setText("");
            label.setVisible(false);
            label.setManaged(false);
        } else {
            label.setText("Sonderwunsch: " + line.getNote());
            label.setVisible(true);
            label.setManaged(true);
        }
    }

    private void showSendError(String message) {
        if (message == null) {
            sendError.setText("");
            sendError.setVisible(false);
            sendError.setManaged(false);

        } else {
            sendError.setText(message);
            sendError.setWrapText(true);
            sendError.setVisible(true);
            sendError.setManaged(true);
        }
    }

    @FXML
    private void discard() {
        OrderDraft draft = getCurrentDraft();

        if (draft.isEmpty()) {
            return;
        }

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Möchtest du die Bestellung verwerfen?",
                ButtonType.YES,
                ButtonType.NO
        );

        ButtonType result = alert.showAndWait()
                .orElse(ButtonType.NO);

        if (result == ButtonType.YES) {
            drafts.remove(selectedTable);


            refresh();
        }
    }

    @FXML
    private void send() {
        OrderDraft draft = getCurrentDraft();

        if (draft.isEmpty()) {
            showSendError("Die Bestellung ist leer!");
            return;
        }

        if (draft.isSent()) {
            showSendError("Bestellung wurde bereits abgesendet!");
            return;
        }

        sendButton.setDisable(true);

        try {
            OrderDTO dto = draft.toRequest("Service", 1);

            OrderDTO savedOrder = OrderClient.create(dto);

            draft.markSent();

            drafts.remove(selectedTable);


            showTables();
            refresh();

            if (!savedOrder.getWarnings().isEmpty()) {
                warning("Bestellung gesendet. Der Bestand wird knapp:\n\n"
                        + String.join("\n", savedOrder.getWarnings()));
            }

        } catch (IllegalStateException e) {
            showSendError(e.getMessage());
            sendButton.setDisable(false);
        }
    }

    private void showBill() {
        paidItems.getChildren().clear();

        boolean found = false;
        boolean unpaid = false;

        try {
            if (!ordersAvailable) {
                throw new IllegalStateException("Bestellungen konnten nicht geladen werden!");
            }

            for (OrderDTO order : activeOrders) {
                if (order.getTableNumber() == selectedTable) {
                    paidItems.getChildren().add(billOrder(order));
                    found = true;

                    if (order.getPaidAt() == null) {
                        unpaid = true;
                    }
                }
            }

            if (!found) {
                Label empty = new Label(
                        "Für diesen Tisch gibt es keine laufenden Bestellungen."
                );

                empty.getStyleClass().add("muted");
                empty.setWrapText(true);
                paidItems.getChildren().add(empty);
            }

            BigDecimal amount = OrderClient.getAmount(selectedTable);

            paidTotal.setText(formatPrice(amount));
            payButton.setDisable(!unpaid);

        } catch (IllegalStateException e) {
            paidItems.getChildren().clear();

            Label error = new Label(e.getMessage());
            error.getStyleClass().add("error-text");
            error.setWrapText(true);

            paidItems.getChildren().add(error);
            paidTotal.setText("–");
            payButton.setDisable(true);
        }
    }

    private VBox billOrder(OrderDTO order) {
        Label title = new Label(
                "Bestellung #" + order.getNumber()
                        + " · "
                        + order.getCreatedAt().format(TIME_FORMAT)
                        + " Uhr"
        );

        title.getStyleClass().add("res-name");

        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);

        HBox heading = new HBox(10, title, space);
        heading.setAlignment(Pos.CENTER_LEFT);

        if (order.getPaidAt() != null) {
            heading.getChildren().add(new Label("Bezahlt"));
        }

        heading.getChildren().add(
                new Label(order.getStatus().toString())
        );

        VBox box = new VBox(6, heading);
        box.getStyleClass().add("item-row");

        for (OrderItemDTO item : order.getItems()) {
            Label name = new Label(
                    item.getQuantity() + "× " + item.getProductName()
            );

            name.setWrapText(true);
            name.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(name, Priority.ALWAYS);
            BigDecimal itemTotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())
            );

            Label price = new Label(formatPrice(itemTotal));
            price.getStyleClass().add("line-price");
            box.getChildren().add(new HBox(12, name, price));

            if (item.getNote() != null && !item.getNote().isBlank()) {
                Label note = new Label("↳ " + item.getNote());

                note.getStyleClass().add("muted");
                note.setWrapText(true);
                box.getChildren().add(note);
            }
        }

        if (order.getStatus() == OrderStatus.FERTIG) {
            Button served = new Button("Serviert");
            served.getStyleClass().add("primary-button");
            served.setOnAction(event -> {
                try {
                    OrderClient.changeStatus(
                            order.getId(),
                            OrderStatus.SERVIERT
                    );
                    showTables();
                    refresh();
                } catch (IllegalStateException e) {
                    warning(e.getMessage());
                }
            });

            box.getChildren().add(served);
        }

        if (order.getPaidAt() == null && order.getStatus() != OrderStatus.STORNIERT && order.getStatus() != OrderStatus.ABGESCHLOSSEN) {

            Button cancel = new Button("Stornieren");
            cancel.getStyleClass().add("secondary-button");
            cancel.setOnAction(event -> cancelOrder(order));
            box.getChildren().add(cancel);
        }
        return box;
    }

    private void cancelOrder(OrderDTO order) {
        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Möchtest du Bestellung #" + order.getNumber()
                        + " wirklich stornieren?",
                ButtonType.YES,
                ButtonType.NO
        );

        ButtonType result = alert.showAndWait().orElse(ButtonType.NO);

        if (result == ButtonType.YES) {
            try {
                OrderClient.cancel(order.getId());

                showTables();
                refresh();

            } catch (IllegalStateException e) {
                warning(e.getMessage());
            }
        }
    }

    private String formatPrice(BigDecimal price) {
        return String.format("%.2f €", price).replace('.', ',');
    }

    @FXML
    private void pay() {
        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Möchtest du Tisch " + selectedTable + " abrechnen?",
                ButtonType.YES,
                ButtonType.NO
        );

        ButtonType result = alert.showAndWait().orElse(ButtonType.NO);

        if (result == ButtonType.YES) {
            try {
                OrderClient.payTable(selectedTable);

                showTables();
                refresh();

            } catch (IllegalStateException e) {
                warning(e.getMessage());
            }
        }
    }

    private void warning(String message) {
        Alert alert = new Alert(
                Alert.AlertType.WARNING,
                message,
                ButtonType.OK
        );

        alert.setTitle("Hinweis");
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        Navigation.toLogin((Node) event.getSource());
    }
}
