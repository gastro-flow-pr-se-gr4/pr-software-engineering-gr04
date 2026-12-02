package at.gastroflow.backend.service;

import at.gastroflow.backend.model.Order;
import at.gastroflow.backend.model.OrderItem;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {

    private final OrderService orderService = new OrderService();

    private OrderItem createItem(String price, int quantity) {
        return new OrderItem(
                UUID.randomUUID(),
                "Wiener Schnitzel",
                "Speisen",
                new BigDecimal(price),
                quantity,
                ""
        );
    }

    private Order createOrder(List<OrderItem> items) {
        return new Order(
                UUID.randomUUID(),
                4,
                "Service",
                2,
                items
        );
    }

    @Test
    void calculateTotal() {
        List<OrderItem> items = new ArrayList<>();
        items.add(createItem("14.50", 2));
        items.add(createItem("3.50", 1));

        Order order = createOrder(items);

        assertEquals(new BigDecimal("32.50"),
                orderService.calculateTotal(order));
    }

    @Test
    void calculateEmptyTotal() {
        Order order = createOrder(new ArrayList<>());

        assertEquals(BigDecimal.ZERO,
                orderService.calculateTotal(order));
    }

    @Test
    void emptyOrder() {
        Order order = createOrder(new ArrayList<>());

        assertThrows(IllegalArgumentException.class,
                () -> orderService.save(order));
    }

    @Test
    void invalidTableNumber() {
        Order order = new Order(
                UUID.randomUUID(),
                0,
                "Service",
                2,
                List.of(createItem("14.50", 1))
        );

        assertThrows(IllegalArgumentException.class,
                () -> orderService.save(order));
    }

    @Test
    void missingWaiter() {
        Order order = new Order(
                UUID.randomUUID(),
                4,
                "",
                2,
                List.of(createItem("14.50", 1))
        );

        assertThrows(IllegalArgumentException.class,
                () -> orderService.save(order));
    }

    @Test
    void invalidGuests() {
        Order order = new Order(
                UUID.randomUUID(),
                4,
                "Service",
                0,
                List.of(createItem("14.50", 1))
        );

        assertThrows(IllegalArgumentException.class,
                () -> orderService.save(order));
    }

    @Test
    void invalidQuantity() {
        Order order = createOrder(
                List.of(createItem("14.50", 0))
        );

        assertThrows(IllegalArgumentException.class,
                () -> orderService.save(order));
    }

    @Test
    void quantityTooHigh() {
        Order order = createOrder(
                List.of(createItem("14.50", 100))
        );

        assertThrows(IllegalArgumentException.class,
                () -> orderService.save(order));
    }

    @Test
    void negativePrice() {
        Order order = createOrder(
                List.of(createItem("-5.00", 1))
        );

        assertThrows(IllegalArgumentException.class,
                () -> orderService.save(order));
    }

    @Test
    void missingProductId() {
        OrderItem item = new OrderItem(
                null,
                "Wiener Schnitzel",
                "Speisen",
                new BigDecimal("14.50"),
                1,
                ""
        );

        Order order = createOrder(List.of(item));

        assertThrows(IllegalArgumentException.class,
                () -> orderService.save(order));
    }

    @Test
    void missingProductName() {
        OrderItem item = new OrderItem(
                UUID.randomUUID(),
                "",
                "Speisen",
                new BigDecimal("14.50"),
                1,
                ""
        );

        Order order = createOrder(List.of(item));

        assertThrows(IllegalArgumentException.class,
                () -> orderService.save(order));
    }

    @Test
    void noteTooLong() {
        OrderItem item = new OrderItem(
                UUID.randomUUID(),
                "Wiener Schnitzel",
                "Speisen",
                new BigDecimal("14.50"),
                1,
                "a".repeat(121)
        );

        Order order = createOrder(List.of(item));

        assertThrows(IllegalArgumentException.class,
                () -> orderService.save(order));
    }
}
