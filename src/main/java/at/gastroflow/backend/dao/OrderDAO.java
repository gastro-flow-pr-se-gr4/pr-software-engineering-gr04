package at.gastroflow.backend.dao;

import at.gastroflow.backend.database.DatabaseConnection;
import at.gastroflow.backend.model.Ingredient;
import at.gastroflow.backend.model.Order;
import at.gastroflow.backend.model.OrderItem;
import at.gastroflow.backend.model.OrderStatus;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OrderDAO {

    private final IngredientDAO ingredientDAO = new IngredientDAO();

    public void createTables() throws SQLException {
        try (InputStream input = OrderDAO.class.getResourceAsStream("/db/orders.sql")) {
            if (input == null) {
                throw new SQLException("SQL-Datei nicht gefunden!");
            }

            byte[] data = input.readAllBytes();
            String sql = new String(data, StandardCharsets.UTF_8);

            try (Connection connection = DatabaseConnection.getConnection();
                 Statement statement = connection.createStatement()) {
                statement.execute(sql);
            }
        } catch (IOException e) {
            throw new SQLException("SQL-Datei konnte nicht gelesen werden!", e);
        }
    }

    private List<OrderItem> findItems(UUID orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();

        String sql = "SELECT * FROM order_items WHERE order_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setObject(1, orderId);

            try (ResultSet result = preparedStatement.executeQuery()) {

                while (result.next()) {
                    OrderItem item = new OrderItem(
                            result.getObject("id", UUID.class),
                            result.getObject("product_id", UUID.class),
                            result.getString("product_name"),
                            result.getString("category"),
                            result.getBigDecimal("price"),
                            result.getInt("quantity"),
                            result.getString("note")
                    );

                    items.add(item);
                }
            }
        }

        return items;
    }

    public List<Order> findAll() throws SQLException {
        List<Order> orders = new ArrayList<>();

        String sql = "SELECT * FROM orders";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet result = preparedStatement.executeQuery()) {

            while (result.next()) {
                UUID id = result.getObject("id", UUID.class);

                List<OrderItem> items = findItems(id);

                Order order = new Order(
                        id,
                        result.getInt("number"),
                        result.getInt("table_number"),
                        result.getString("waiter"),
                        result.getTimestamp("created_at").toLocalDateTime(),
                        result.getInt("guests"),
                        items,
                        OrderStatus.valueOf(result.getString("status")),
                        result.getObject("paid_at", LocalDateTime.class)
                );

                orders.add(order);
            }
        }

        return orders;
    }

    public Order findById(UUID id) throws SQLException {

        String sql = "SELECT * FROM orders WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setObject(1, id);

            try (ResultSet result = preparedStatement.executeQuery()) {

                if (result.next()) {
                    List<OrderItem> items = findItems(id);

                    return new Order(
                            id,
                            result.getInt("number"),
                            result.getInt("table_number"),
                            result.getString("waiter"),
                            result.getTimestamp("created_at").toLocalDateTime(),
                            result.getInt("guests"),
                            items,
                            OrderStatus.valueOf(result.getString("status")),
                            result.getObject("paid_at", LocalDateTime.class)
                    );
                }
            }
        }

        return null;
    }

    public List<Ingredient> save(Order order) throws SQLException {

        String sql = "INSERT INTO orders (id, table_number, waiter, created_at, guests, status, paid_at) VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING number";

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

                preparedStatement.setObject(1, order.getId());
                preparedStatement.setInt(2, order.getTableNumber());
                preparedStatement.setString(3, order.getWaiter());
                preparedStatement.setObject(4, order.getCreatedAt());
                preparedStatement.setInt(5, order.getGuests());
                preparedStatement.setString(6, order.getStatus().name());
                preparedStatement.setObject(7, order.getPaidAt());

                try (ResultSet result = preparedStatement.executeQuery()) {
                    if (result.next()) {
                        order.setNumber(result.getInt("number"));
                    }
                }

                saveItems(connection, order);
                List<Ingredient> ingredients = ingredientDAO.reduceStock(connection, order.getId());

                connection.commit();
                return ingredients;

            } catch (SQLException | IllegalStateException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private void saveItems(Connection connection, Order order) throws SQLException {

        String sql = "INSERT INTO order_items (id, order_id, product_id, product_name, category, price, quantity, note) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            for (OrderItem item : order.getItems()) {

                preparedStatement.setObject(1, item.getId());
                preparedStatement.setObject(2, order.getId());
                preparedStatement.setObject(3, item.getProductId());
                preparedStatement.setString(4, item.getProductName());
                preparedStatement.setString(5, item.getCategory());
                preparedStatement.setBigDecimal(6, item.getPrice());
                preparedStatement.setInt(7, item.getQuantity());
                preparedStatement.setString(8, item.getNote());

                preparedStatement.executeUpdate();
            }
        }
    }

    public void update(Order order) throws SQLException {

        String sql = "UPDATE orders SET status = ?, paid_at = ? WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, order.getStatus().name());
            preparedStatement.setObject(2, order.getPaidAt());
            preparedStatement.setObject(3, order.getId());

            preparedStatement.executeUpdate();
        }
    }

    public void delete(UUID id) throws SQLException {

        String sql = "DELETE FROM orders WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setObject(1, id);

            preparedStatement.executeUpdate();
        }
    }

    public int payTable(int tableNumber) throws SQLException {
        String sql = "UPDATE orders SET paid_at = ?, " +
                "status = CASE WHEN status = ? THEN ? ELSE status END " +
                "WHERE table_number = ? AND paid_at IS NULL AND status != ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setObject(1, LocalDateTime.now());
            preparedStatement.setString(2, OrderStatus.SERVIERT.name());
            preparedStatement.setString(3, OrderStatus.ABGESCHLOSSEN.name());
            preparedStatement.setInt(4, tableNumber);
            preparedStatement.setString(5, OrderStatus.STORNIERT.name());

            return preparedStatement.executeUpdate();
        }
    }
}
