package at.gastroflow.backend.service;

import at.gastroflow.backend.dao.IngredientDAO;
import at.gastroflow.backend.dao.OrderDAO;
import at.gastroflow.backend.dao.ProductDAO;
import at.gastroflow.backend.dao.RecipeDAO;
import at.gastroflow.backend.model.Order;
import at.gastroflow.backend.model.OrderItem;
import at.gastroflow.backend.model.OrderStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class OrderStatusTest {

    private OrderDAO orderDAO;
    private OrderService orderService;
    private Order order;

    @BeforeEach
    public void setUp() throws SQLException {
        orderDAO = new OrderDAO();
        orderDAO.createTables();
        new ProductDAO().createTables();
        new IngredientDAO().createTables();
        new RecipeDAO().createTables();
        orderService = new OrderService();

        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem(
                UUID.randomUUID(),
                "Wiener Schnitzel",
                "Speisen",
                new BigDecimal("14.90"),
                1,
                ""
        ));

        order = new Order(UUID.randomUUID(), 4, "Service", 2, items);
        orderDAO.save(order);
    }

    @AfterEach
    public void cleanUp() throws SQLException {
        orderDAO.delete(order.getId());
    }

    @Test
    public void testRightOrder() throws SQLException {
        orderService.changeStatus(order.getId(), OrderStatus.IN_ZUBEREITUNG);
        orderService.changeStatus(order.getId(), OrderStatus.FERTIG);
        orderService.changeStatus(order.getId(), OrderStatus.SERVIERT);

        Order found = orderDAO.findById(order.getId());
        assertEquals(OrderStatus.SERVIERT, found.getStatus());
    }

    @Test
    public void testNewToFinished() {
        assertThrows(IllegalStateException.class, () -> {
            orderService.changeStatus(order.getId(), OrderStatus.FERTIG);
        });
    }

    @Test
    public void testNewToServed() {
        assertThrows(IllegalStateException.class, () -> {
            orderService.changeStatus(order.getId(), OrderStatus.SERVIERT);
        });
    }

    @Test
    public void testBackToNew() throws SQLException {
        orderService.changeStatus(order.getId(), OrderStatus.IN_ZUBEREITUNG);

        assertThrows(IllegalStateException.class, () -> {
            orderService.changeStatus(order.getId(), OrderStatus.NEU);
        });
    }

    @Test
    public void testChangeCanceledOrder() throws SQLException {
        orderService.cancelOrder(order.getId());

        assertThrows(IllegalStateException.class, () -> {
            orderService.changeStatus(order.getId(), OrderStatus.IN_ZUBEREITUNG);
        });
    }

    @Test
    public void testCancelTwice() throws SQLException {
        orderService.cancelOrder(order.getId());

        assertThrows(IllegalStateException.class, () -> {
            orderService.cancelOrder(order.getId());
        });
    }

    @Test
    public void testPayCanceledOrder() throws SQLException {
        orderService.cancelOrder(order.getId());

        assertThrows(IllegalStateException.class, () -> {
            orderService.payOrder(order.getId());
        });
    }

    @Test
    public void testPayTwice() throws SQLException {
        orderService.payOrder(order.getId());

        assertThrows(IllegalStateException.class, () -> {
            orderService.payOrder(order.getId());
        });
    }

    @Test
    public void testCancelPaidOrder() throws SQLException {
        orderService.payOrder(order.getId());

        assertThrows(IllegalStateException.class, () -> {
            orderService.cancelOrder(order.getId());
        });
    }

    @Test
    public void testChangeClosedOrder() throws SQLException {
        orderService.changeStatus(order.getId(), OrderStatus.IN_ZUBEREITUNG);
        orderService.changeStatus(order.getId(), OrderStatus.FERTIG);
        orderService.changeStatus(order.getId(), OrderStatus.SERVIERT);
        orderService.payOrder(order.getId());

        // nach bezahlen ist sie abgeschlossen
        Order found = orderDAO.findById(order.getId());
        assertEquals(OrderStatus.ABGESCHLOSSEN, found.getStatus());

        assertThrows(IllegalStateException.class, () -> {
            orderService.changeStatus(order.getId(), OrderStatus.SERVIERT);
        });
    }
}
