package at.gastroflow.frontend.controller;

import at.gastroflow.backend.dto.OrderDTO;
import at.gastroflow.backend.dto.OrderItemDTO;
import at.gastroflow.backend.model.OrderStatus;
import at.gastroflow.frontend.api.OrderClient;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.List;

public class KitchenController {

    @FXML
    private VBox newColumn;

    @FXML
    private VBox preparingColumn;

    @FXML
    private VBox finishedColumn;

    @FXML
    private Label newCount;

    @FXML
    private Label preparingCount;

    @FXML
    private Label finishedCount;

    @FXML
    private void initialize() {
        showOrders();
    }

    private void showOrders() {
        newColumn.getChildren().clear();
        preparingColumn.getChildren().clear();
        finishedColumn.getChildren().clear();

        try {
            List<OrderDTO> orders = OrderClient.getOpenOrders();

            for (OrderDTO order : orders) {
                if (order.getStatus() == OrderStatus.NEU) {
                    newColumn.getChildren().add(createCard(order));

                } else if (order.getStatus() == OrderStatus.IN_ZUBEREITUNG) {
                    preparingColumn.getChildren().add(createCard(order));

                } else if (order.getStatus() == OrderStatus.FERTIG) {
                    finishedColumn.getChildren().add(createCard(order));
                }
            }

        } catch (IllegalStateException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }

        finish(newColumn, newCount, "Keine neuen Bestellungen.");
        finish(preparingColumn, preparingCount, "Nichts in Zubereitung.");
        finish(finishedColumn, finishedCount, "Nichts zur Abholung bereit.");
    }

    private VBox createCard(OrderDTO order) {
        VBox card = new VBox(12);
        card.getStyleClass().add("order-card");

        Label title = new Label("Tisch " + order.getTableNumber());
        title.getStyleClass().add("order-title");

        Label number = new Label("Bestellung #" + order.getNumber());

        card.getChildren().addAll(title, number);

        for (OrderItemDTO item : order.getItems()) {
            Label itemLabel = new Label(
                    item.getQuantity() + "× " + item.getProductName()
            );

            itemLabel.getStyleClass().add("order-items");
            itemLabel.setWrapText(true);

            card.getChildren().add(itemLabel);

            if (item.getNote() != null && !item.getNote().isBlank()) {
                Label note = new Label("Sonderwunsch: " + item.getNote());
                note.getStyleClass().add("order-note");
                note.setWrapText(true);

                card.getChildren().add(note);
            }
        }

        if (order.getStatus() == OrderStatus.NEU) {
            Button button = new Button("Zubereitung starten");
            button.getStyleClass().add("primary-button");
            button.setMaxWidth(Double.MAX_VALUE);

            button.setOnAction(event ->
                    changeStatus(order, OrderStatus.IN_ZUBEREITUNG));

            card.getChildren().add(button);

        } else if (order.getStatus() == OrderStatus.IN_ZUBEREITUNG) {
            Button button = new Button("Fertig");
            button.getStyleClass().add("primary-button");
            button.setMaxWidth(Double.MAX_VALUE);

            button.setOnAction(event ->
                    changeStatus(order, OrderStatus.FERTIG));

            card.getChildren().add(button);

        } else if (order.getStatus() == OrderStatus.FERTIG) {
            Label waiting = new Label("Wartet auf den Service");
            waiting.getStyleClass().add("ready-hint");

            card.getChildren().add(waiting);
        }

        return card;
    }

    private void changeStatus(OrderDTO order, OrderStatus status) {
        try {
            OrderClient.changeStatus(order.getId(), status);
            showOrders();

        } catch (IllegalStateException e) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    private void finish(VBox column, Label counter, String emptyText) {
        counter.setText(String.valueOf(column.getChildren().size()));

        if (column.getChildren().isEmpty()) {
            Label empty = new Label(emptyText);
            empty.getStyleClass().add("empty-column");
            empty.setWrapText(true);

            column.getChildren().add(empty);
        }
    }

    @FXML
    private void handleLogout() {
        Navigation.toLogin(newColumn);
    }
}