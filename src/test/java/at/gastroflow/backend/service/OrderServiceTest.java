package at.gastroflow.backend.service;

import at.gastroflow.backend.model.Order;
import at.gastroflow.backend.model.OrderItem;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
    void testCalculateTotal() {
        List<OrderItem> items = new ArrayList<>();
        items.add(createItem("14.50", 2));
        items.add(createItem("3.50", 1));

        Order order = createOrder(items);
        assertEquals(new BigDecimal("32.50"), orderService.calculateTotal(order));
    }

    @Test
    void testCalculateEmptyTotal() {
        Order order = createOrder(new ArrayList<>());
        assertEquals(BigDecimal.ZERO, orderService.calculateTotal(order));
    }

    @Test
    void testEmptyOrder() {
        Order order = createOrder(new ArrayList<>());
        assertThrows(IllegalArgumentException.class, () -> orderService.save(order));
    }

    @Test
    void testInvalidTableNumber() {
        Order order = new Order(
                UUID.randomUUID(),
                0,
                "Service",
                2,
                List.of(createItem("14.50", 1))
        );
        assertThrows(IllegalArgumentException.class, () -> orderService.save(order));
    }

    @Test
    void testMissingWaiter() {
        Order order = new Order(
                UUID.randomUUID(),
                4,
                "",
                2,
                List.of(createItem("14.50", 1))
        );

        assertThrows(IllegalArgumentException.class, () -> orderService.save(order));
    }

    @Test
    void testInvalidGuests() {
        Order order = new Order(
                UUID.randomUUID(),
                4,
                "Service",
                0,
                List.of(createItem("14.50", 1))
        );
        assertThrows(IllegalArgumentException.class, () -> orderService.save(order));
    }

    @Test
    void testInvalidQuantity() {
        Order order = createOrder(
                List.of(createItem("14.50", 0))
        );
        assertThrows(IllegalArgumentException.class, () -> orderService.save(order));
    }

    @Test
    void testQuantityTooHigh() {
        Order order = createOrder(
                List.of(createItem("14.50", 100))
        );
        assertThrows(IllegalArgumentException.class, () -> orderService.save(order));
    }

    @Test
    void testNgativePrice() {
        Order order = createOrder(
                List.of(createItem("-5.00", 1))
        );
        assertThrows(IllegalArgumentException.class, () -> orderService.save(order));
    }

    @Test
    void testMissingProductId() {
        OrderItem item = new OrderItem(
                null,
                "Wiener Schnitzel",
                "Speisen",
                new BigDecimal("14.50"),
                1,
                ""
        );

        Order order = createOrder(List.of(item));
        assertThrows(IllegalArgumentException.class, () -> orderService.save(order));
    }

    @Test
    void testMissingProductName() {
        OrderItem item = new OrderItem(
                UUID.randomUUID(),
                "",
                "Speisen",
                new BigDecimal("14.50"),
                1,
                ""
        );

        Order order = createOrder(List.of(item));
        assertThrows(IllegalArgumentException.class, () -> orderService.save(order));
    }

    @Test
    void testNoteTooLong() {
        OrderItem item = new OrderItem(
                UUID.randomUUID(),
                "Wiener Schnitzel",
                "Speisen",
                new BigDecimal("14.50"),
                1,
                "a".repeat(121)
        );

        Order order = createOrder(List.of(item));
        assertThrows(IllegalArgumentException.class, () -> orderService.save(order));
    }

    @Test
    void testEmptyProductName() {
        OrderItem item = new OrderItem(
                UUID.randomUUID(),
                "   ",
                "Speisen",
                new BigDecimal("14.50"),
                1,
                ""
        );

        Order order = createOrder(List.of(item));
        assertThrows(IllegalArgumentException.class, () -> orderService.save(order));
    }

    @Test
    void testMissingCategory() {
        OrderItem item = new OrderItem(
                UUID.randomUUID(),
                "Wiener Schnitzel",
                null,
                new BigDecimal("14.50"),
                1,
                ""
        );

        Order order = createOrder(List.of(item));
        assertThrows(IllegalArgumentException.class, () -> orderService.save(order));
    }

    @Test
    void testEmptyCategory() {
        OrderItem item = new OrderItem(
                UUID.randomUUID(),
                "Wiener Schnitzel",
                "   ",
                new BigDecimal("14.50"),
                1,
                ""
        );

        Order order = createOrder(List.of(item));
        assertThrows(IllegalArgumentException.class, () -> orderService.save(order));
    }

    @Test
    void testMissingOrderItem() {
        List<OrderItem> items = new ArrayList<>();
        items.add(null);

        Order order = createOrder(items);
        assertThrows(IllegalArgumentException.class, () -> orderService.save(order));
    }

    @Test
    void testMissingOrder() {
        assertThrows(IllegalArgumentException.class, () -> orderService.save(null));
    }

    @Test
    void testMissingPrice() {
        OrderItem item = new OrderItem(
                UUID.randomUUID(),
                "Wiener Schnitzel",
                "Speisen",
                null,
                1,
                ""
        );

        Order order = createOrder(List.of(item));
        assertThrows(IllegalArgumentException.class, () -> orderService.save(order));
    }
}
