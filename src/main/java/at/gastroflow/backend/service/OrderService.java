package at.gastroflow.backend.service;

import at.gastroflow.backend.dao.OrderDAO;
import at.gastroflow.backend.model.Ingredient;
import at.gastroflow.backend.model.Order;
import at.gastroflow.backend.model.OrderItem;
import at.gastroflow.backend.model.OrderStatus;
import at.gastroflow.backend.model.Product;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

public class OrderService {

    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductService productService = new ProductService();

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

        if (order.getId() == null) {
            throw new IllegalArgumentException("Bestell-ID fehlt!");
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

        if (order.getItems() == null || order.getItems().isEmpty()) {
            throw new IllegalArgumentException("Bestellung ist leer!");
        }

        for (OrderItem item : order.getItems()) {
            if (item == null) {
                throw new IllegalArgumentException("Bestellposition fehlt!");
            }

            if (item.getQuantity() <= 0) {
                throw new IllegalArgumentException("Ungültige Menge!");
            }

            if (item.getQuantity() > 99) {
                throw new IllegalArgumentException("Maximal 99 Stück erlaubt!");
            }

            if (item.getPrice() == null || item.getPrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Ungültiger Preis!");
            }

            if (item.getProductId() == null) {
                throw new IllegalArgumentException("Produkt-ID fehlt!");
            }

            if (item.getProductName() == null || item.getProductName().isEmpty()) {
                throw new IllegalArgumentException("Produktname fehlt!");
            }

            if (item.getCategory() == null || item.getCategory().isEmpty()) {
                throw new IllegalArgumentException("Produktkategorie fehlt!");
            }

            if (item.getNote() != null && item.getNote().length() > 120) {
                throw new IllegalArgumentException("Sonderwunsch ist zu lang!");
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
            throw new NoSuchElementException("Bestellung nicht gefunden!");
        }
        OrderStatus currentStatus = order.getStatus();
        if (currentStatus == OrderStatus.NEU && newStatus == OrderStatus.IN_ZUBEREITUNG) {
            order.setStatus(newStatus);
        } else if (currentStatus == OrderStatus.IN_ZUBEREITUNG && newStatus == OrderStatus.FERTIG) {
            order.setStatus(newStatus);
        } else if (currentStatus == OrderStatus.FERTIG && newStatus == OrderStatus.SERVIERT) {
            order.setStatus(newStatus);
        } else {
            throw new IllegalStateException("Ungültiger Statusübergang!");
        }
        if (order.isPaidAndServed()) {
            order.setStatus(OrderStatus.ABGESCHLOSSEN);
        }

        orderDAO.update(order);
    }

    public void cancelOrder(UUID id) throws SQLException {
        Order order = orderDAO.findById(id);

        if (order == null) {
            throw new NoSuchElementException("Bestellung nicht gefunden!");
        }
        if (order.getStatus() == OrderStatus.ABGESCHLOSSEN) {
            throw new IllegalStateException("Bestellung ist bereits abgeschlossen!");
        }
        if (order.getStatus() == OrderStatus.STORNIERT) {
            throw new IllegalStateException("Bestellung ist bereits storniert!");
        }
        if (order.getPaidAt() != null) {
            throw new IllegalStateException("Bestellung wurde bereits bezahlt!");
        }
        order.setStatus(OrderStatus.STORNIERT);
        orderDAO.update(order);
    }

    public void payOrder(UUID id) throws SQLException {
        Order order = orderDAO.findById(id);

        if (order == null) {
            throw new NoSuchElementException("Bestellung nicht gefunden!");
        }
        if (order.getStatus() == OrderStatus.STORNIERT) {
            throw new IllegalStateException("Bestellung wurde storniert!");
        }
        if (order.isPaid()) {
            throw new IllegalStateException("Bestellung wurde bereits bezahlt!");
        }
        LocalDateTime paidAt = LocalDateTime.now();
        order.setPaidAt(paidAt);

        if (order.isPaidAndServed()) {
            order.setStatus(OrderStatus.ABGESCHLOSSEN);
        }
        orderDAO.update(order);
    }

    public List<Ingredient> save(Order order) throws SQLException {
        checkOrder(order);

        Order existingOrder = orderDAO.findById(order.getId());

        if (existingOrder != null) {
            throw new IllegalStateException("Bestellung wurde bereits gespeichert!");
        }
        checkProducts(order);
        return findLowStock(orderDAO.save(order));
    }

    private List<Ingredient> findLowStock(List<Ingredient> ingredients) {
        List<Ingredient> lowStock = new ArrayList<>();

        for (Ingredient ingredient : ingredients) {
            if (ingredient.getStock().compareTo(ingredient.getMinStock()) < 0) {
                lowStock.add(ingredient);
            }
        }
        return lowStock;
    }

    private void checkProducts(Order order) throws SQLException {
        for (OrderItem item : order.getItems()) {
            Product product = productService.getProductById(item.getProductId());

            if (product == null) {
                throw new IllegalArgumentException("Produkt nicht gefunden!");
            }
            if (!product.isAvailable()) {
                throw new IllegalStateException("Produkt ist nicht verfügbar!");
            }
            if (item.getPrice().compareTo(product.getPrice()) != 0) {
                throw new IllegalArgumentException("Produktpreis stimmt nicht überein!");
            }
            if (!product.getName().equals(item.getProductName())) {
                throw new IllegalArgumentException("Produktname stimmt nicht überein!");
            }
            if (!product.getCategory().equals(item.getCategory())) {
                throw new IllegalArgumentException("Produktkategorie stimmt nicht überein!");
            }
        }
    }

    public int payTable(int tableNumber) throws SQLException {
        if (tableNumber <= 0) {
            throw new IllegalArgumentException("Ungültige Tischnummer!");
        }

        int paidOrders = orderDAO.payTable(tableNumber);

        if (paidOrders == 0) {
            throw new IllegalStateException("Keine offenen Rechnungen vorhanden!");
        }

        return paidOrders;
    }

    public List<Order> getUnpaidOrders(int tableNumber) throws SQLException {
        List<Order> orders = orderDAO.findAll();
        List<Order> unpaidOrders = new ArrayList<>();

        for (Order order : orders) {
            if (order.getTableNumber() == tableNumber
                    && order.isPaymentDue()) {
                unpaidOrders.add(order);
            }
        }

        return unpaidOrders;
    }

    public BigDecimal getAmount(int tableNumber) throws SQLException {
        BigDecimal total = BigDecimal.ZERO;
        List<Order> orders = getUnpaidOrders(tableNumber);

        for (Order order : orders) {
            total = total.add(calculateTotal(order));
        }
        return total;
    }

    public BigDecimal getDailyRevenue(LocalDate date) throws SQLException {
        List<Order> orders = orderDAO.findAll();
        BigDecimal revenue = BigDecimal.ZERO;

        for (Order order : orders) {
            if (order.isPaid()) {
                LocalDate paidDay = order.getPaidAt().toLocalDate();

                if (paidDay.equals(date)) {
                    BigDecimal total = calculateTotal(order);
                    revenue = revenue.add(total);
                }
            }
        }
        return revenue;
    }

    public List<Order> findOpenOrders() throws SQLException {
        List<Order> orders = orderDAO.findAll();
        List<Order> openOrders = new ArrayList<>();

        for (Order order : orders) {
            if (order.isOpen()) {
                openOrders.add(order);
            }
        }
        return openOrders;
    }

    public List<Order> findActiveOrders() throws SQLException {
        List<Order> orders = orderDAO.findAll();
        List<Order> activeOrders = new ArrayList<>();

        for (Order order : orders) {
            if (order.isActive()) {
                activeOrders.add(order);
            }
        }
        return activeOrders;
    }

    public List<Order> findOrdersByDate(LocalDate date) throws SQLException {
        List<Order> orders = orderDAO.findAll();
        List<Order> dailyOrders = new ArrayList<>();

        for (Order order : orders) {
            if (order.getCreatedAt().toLocalDate().equals(date)) {
                dailyOrders.add(order);
            }
        }
        return dailyOrders;
    }

    public List<Order> findOrdersForOverview() throws SQLException {
        List<Order> orders = orderDAO.findAll();
        List<Order> overviewOrders = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (Order order : orders) {
            if (order.isOpen()
                    || order.getCreatedAt().toLocalDate().equals(today)) {
                overviewOrders.add(order);
            }
        }
        return overviewOrders;
    }

    public List<Integer> getOccupiedTables() throws SQLException {
        List<Order> orders = findActiveOrders();
        List<Integer> occupiedTables = new ArrayList<>();

        for (Order order : orders) {
            int tableNumber = order.getTableNumber();

            if (!occupiedTables.contains(tableNumber)) {
                occupiedTables.add(tableNumber);
            }
        }
        return occupiedTables;
    }


}