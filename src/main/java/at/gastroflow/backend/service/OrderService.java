package at.gastroflow.backend.service;

import at.gastroflow.backend.dao.OrderDAO;
import at.gastroflow.backend.model.Order;
import at.gastroflow.backend.model.OrderItem;
import at.gastroflow.backend.model.OrderStatus;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class OrderService {

    private final OrderDAO orderDAO = new OrderDAO();

    public List<Order> findAll() throws SQLException {
        return orderDAO.findAll();
    }

    public Order findById(UUID id) throws SQLException {
        return orderDAO.findById(id);
    }

    private void checkOrder(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Bestellung fehlt!");
        }

        if (order.getTableNumber() <= 0) {
            throw new IllegalArgumentException("Ungültige Tischnummer!");
        }

        if (order.getWaiter() == null || order.getWaiter().isEmpty()) {
            throw new IllegalArgumentException("Kellner fehlt!");
        }

        if (order.getGuests() <= 0) {
            throw new IllegalArgumentException("Ungültige Gästeanzahl!");
        }

        if (order.getItems().isEmpty()) {
            throw new IllegalArgumentException("Bestellung ist leer!");
        }

        for (OrderItem item : order.getItems()) {
            if (item.getQuantity() <= 0) {
                throw new IllegalArgumentException("Ungültige Menge!");
            }

            if (item.getPrice() == null || item.getPrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Ungültiger Preis!");
            }
        }
    }

    public BigDecimal calculateTotal(Order order) {
        BigDecimal total = BigDecimal.ZERO;

        for (OrderItem item : order.getItems()) {
            BigDecimal price = item.getPrice();
            int quantity = item.getQuantity();
            BigDecimal totalPrice = price.multiply(BigDecimal.valueOf(quantity));
            total = total.add(totalPrice);
        }
        return total;
    }

    public void changeStatus(UUID id, OrderStatus newStatus) throws SQLException {
        Order order = orderDAO.findById(id);

        if (order == null) {
            throw new IllegalArgumentException("Bestellung nicht gefunden!");
        }

        OrderStatus currentStatus = order.getStatus();

        if (currentStatus == OrderStatus.NEU && newStatus == OrderStatus.IN_ZUBEREITUNG) {
            order.setStatus(newStatus);
        } else if (currentStatus == OrderStatus.IN_ZUBEREITUNG && newStatus == OrderStatus.FERTIG) {
            order.setStatus(newStatus);
        } else if (currentStatus == OrderStatus.FERTIG && newStatus == OrderStatus.SERVIERT) {
            order.setStatus(newStatus);
        } else if (currentStatus == OrderStatus.SERVIERT && newStatus == OrderStatus.ABGESCHLOSSEN) {
            order.setStatus(newStatus);
        } else {
            throw new IllegalArgumentException("Ungültiger Statusübergang!");
        }
        orderDAO.update(order);
    }

    public void cancelOrder(UUID id) throws SQLException {
        Order order = orderDAO.findById(id);

        if (order == null) {
            throw new IllegalArgumentException("Bestellung nicht gefunden!");
        }
        if (order.getStatus() == OrderStatus.ABGESCHLOSSEN) {
            throw new IllegalArgumentException("Bestellung ist bereits abgeschlossen!");
        }
        if (order.getStatus() == OrderStatus.STORNIERT) {
            throw new IllegalArgumentException("Bestellung ist bereits storniert!");
        }
        if (order.getPaidAt() != null) {
            throw new IllegalArgumentException("Bestellung wurde bereits bezahlt!");
        }
        order.setStatus(OrderStatus.STORNIERT);
        orderDAO.update(order);
    }

    public void payOrder(UUID id) throws SQLException {
        Order order = orderDAO.findById(id);

        if (order == null) {
            throw new IllegalArgumentException("Bestellung nicht gefunden!");
        }
        if (order.getStatus() == OrderStatus.STORNIERT) {
            throw new IllegalArgumentException("Bestellung wurde storniert!");
        }
        if (order.getPaidAt() != null) {
            throw new IllegalArgumentException("Bestellung wurde bereits bezahlt!");
        }

        LocalDateTime paidAt = LocalDateTime.now();

        order.setPaidAt(paidAt);
        orderDAO.update(order);
    }

    public void save(Order order) throws SQLException {
        checkOrder(order);

        Order existingOrder = orderDAO.findById(order.getId());

        if (existingOrder != null) {
            throw new IllegalArgumentException("Bestellung wurde bereits gespeichert!");
        }

        orderDAO.save(order);
    }
}