package at.gastroflow.frontend.management;

import at.gastroflow.backend.dto.OrderDTO;
import at.gastroflow.backend.dto.OrderItemDTO;
import at.gastroflow.backend.model.OrderStatus;
import at.gastroflow.frontend.api.OrderClient;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class OrdersView {

    private static final String ALL = "Alle";
    private static final int DELAY_MINUTES = 30;

    private final VBox content = new VBox(24);
    private String filter = ALL;

    public Node build() {
        render();
        return Ui.page(content);
    }

    private void render() {
        LocalDateTime now = LocalDateTime.now();

        List<OrderDTO> orders = new ArrayList<>();
        String loadError = null;

        try {
            List<OrderDTO> allOrders = OrderClient.getAllOrders();

            for (OrderDTO order : allOrders) {
                if (isOpen(order)
                        || order.getCreatedAt().toLocalDate()
                        .equals(LocalDate.now())) {

                    orders.add(order);
                }
            }

        } catch (IllegalStateException e) {
            loadError = "Bestellungen nicht verfügbar: "
                    + e.getMessage();
        }

        orders.sort(
                Comparator.comparing(OrderDTO::getCreatedAt)
                        .reversed()
        );

        boolean loaded = loadError == null;

        int delayed = 0;

        for (OrderDTO order : orders) {
            if (isDelayed(order, now)) {
                delayed++;
            }
        }

        List<String> options = new ArrayList<>();
        options.add(ALL);

        for (OrderStatus status : OrderStatus.values()) {
            options.add(status.toString());
        }

        VBox rows = new VBox();

        List<OrderDTO> visible = new ArrayList<>();

        for (OrderDTO order : orders) {
            if (filter.equals(ALL)
                    || order.getStatus().toString().equals(filter)) {

                visible.add(order);
            }
        }

        if (loadError != null) {
            rows.getChildren().add(Ui.muted(loadError));

        } else if (visible.isEmpty()) {
            rows.getChildren().add(
                    Ui.muted("Keine Bestellungen in diesem Bereich.")
            );
        }

        for (OrderDTO order : visible) {
            rows.getChildren().add(orderRow(order, now));
        }

        content.getChildren().setAll(

                Ui.header(
                        "Bestellungen",
                        "Offene Bestellungen und alle Bestellungen von heute",
                        Ui.secondary("Aktualisieren", this::render)
                ),

                Ui.cards(
                        Ui.statCard(
                                "NEU",
                                loaded ? count(orders, OrderStatus.NEU) : "–",
                                "Warten auf die Küche"
                        ),
                        Ui.statCard(
                                "IN ZUBEREITUNG",
                                loaded ? count(orders, OrderStatus.IN_ZUBEREITUNG) : "–",
                                "Werden gerade zubereitet"
                        ),
                        Ui.statCard(
                                "FERTIG",
                                loaded ? count(orders, OrderStatus.FERTIG) : "–",
                                "Bereit zum Servieren"
                        ),
                        Ui.statCard(
                                "ABGESCHLOSSEN",
                                loaded ? count(orders, OrderStatus.ABGESCHLOSSEN) : "–",
                                "Erledigte Bestellungen"
                        ),
                        Ui.statCard(
                                "VERZÖGERT",
                                loaded ? String.valueOf(delayed) : "–",
                                "Länger als " + DELAY_MINUTES
                                        + " Minuten offen"
                        )
                ),

                Ui.panel(
                        null,

                        Ui.segment(
                                options,
                                filter,
                                option -> {
                                    filter = option;
                                    render();
                                }
                        ),

                        Ui.muted(
                                "Rot markiert: offene Bestellungen, "
                                        + "die länger als "
                                        + DELAY_MINUTES
                                        + " Minuten warten."
                        ),

                        Ui.headingRow(
                                Ui.cell("NR.", 60),
                                Ui.cell("TISCH", 42),
                                Ui.cell("KELLNER", 110),
                                Ui.cell("ZEIT", 46),
                                Ui.growCell("PRODUKTE"),
                                Ui.cell("GESAMT", 80),
                                Ui.cell("STATUS", 112),
                                Ui.cell("WARTEZEIT", 78),
                                Ui.cell("", 90)
                        ),

                        rows
                )
        );
    }

    private HBox orderRow(OrderDTO order, LocalDateTime now) {

        Label number = Ui.cell(
                "#" + order.getNumber(), 60
        );

        number.getStyleClass().add("strong");

        Label total = Ui.cell(
                Ui.money(order.getTotal().doubleValue()), 80
        );

        total.getStyleClass().add("strong");

        Label duration;

        if (!isOpen(order)) {
            duration = Ui.cell("–", 78);

        } else if (isDelayed(order, now)) {
            duration = Ui.cell(
                    "⚠ " + getMinutesSinceCreated(order, now)
                            + " min",
                    78
            );

            duration.getStyleClass().add("delay-text");

        } else {
            duration = Ui.cell(
                    getMinutesSinceCreated(order, now) + " min",
                    78
            );
        }

        Label items = new Label(getItemsText(order));
        items.setWrapText(true);

        VBox productBox = new VBox(3, items);
        productBox.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(productBox, Priority.ALWAYS);

        HBox action = new HBox();
        action.setMinWidth(90);

        if (isOpen(order) && order.getPaidAt() == null) {
            action.getChildren().add(
                    Ui.small(
                            "Stornieren",
                            () -> cancel(order)
                    )
            );
        }

        HBox row = Ui.row(
                number,

                Ui.cell(
                        String.valueOf(order.getTableNumber()), 42
                ),

                Ui.cell(order.getWaiter(), 110),

                Ui.cell(
                        order.getCreatedAt().format(Ui.TIME), 46
                ),

                productBox,

                total,

                Ui.cellBox(
                        Ui.badge(
                                order.getStatus().toString(),
                                Ui.orderColor(order.getStatus())
                        ),
                        112
                ),

                duration,

                action
        );

        if (isDelayed(order, now)) {
            row.getStyleClass().add("row-delayed");
        }

        return row;
    }

    private void cancel(OrderDTO order) {
        String text = "Bestellung #"
                + order.getNumber()
                + " stornieren?";

        if (!Ui.confirm(text, "Stornieren")) {
            return;
        }

        try {
            OrderClient.cancel(order.getId());

            Ui.info("Bestellung wurde storniert.");

        } catch (IllegalStateException e) {
            Ui.error(e.getMessage());
        }

        render();
    }

    private boolean isOpen(OrderDTO order) {
        if (order.getStatus() == OrderStatus.ABGESCHLOSSEN) {
            return false;
        }

        if (order.getStatus() == OrderStatus.STORNIERT) {
            return false;
        }

        return true;
    }

    private long getMinutesSinceCreated(
            OrderDTO order,
            LocalDateTime now
    ) {
        long minutes = Duration.between(
                order.getCreatedAt(), now
        ).toMinutes();

        return Math.max(0, minutes);
    }

    private boolean isDelayed(
            OrderDTO order,
            LocalDateTime now
    ) {
        return isOpen(order)
                && getMinutesSinceCreated(order, now)
                > DELAY_MINUTES;
    }

    private String getItemsText(OrderDTO order) {
        String text = "";

        for (OrderItemDTO item : order.getItems()) {
            if (!text.isEmpty()) {
                text += ", ";
            }

            text += item.getQuantity() + "× "
                    + item.getProductName();

            if (item.getNote() != null
                    && !item.getNote().isBlank()) {

                text += " (" + item.getNote() + ")";
            }
        }

        return text;
    }

    private String count(
            List<OrderDTO> orders,
            OrderStatus status
    ) {
        int count = 0;

        for (OrderDTO order : orders) {
            if (order.getStatus() == status) {
                count++;
            }
        }

        return String.valueOf(count);
    }
}