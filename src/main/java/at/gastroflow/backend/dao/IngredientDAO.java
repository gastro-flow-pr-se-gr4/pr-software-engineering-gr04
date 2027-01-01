package at.gastroflow.backend.dao;

import at.gastroflow.backend.database.DatabaseConnection;
import at.gastroflow.backend.model.Ingredient;
import at.gastroflow.backend.model.IngredientUnit;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class IngredientDAO {

    public void createTables() throws SQLException {
        try (InputStream input = IngredientDAO.class.getResourceAsStream("/db/ingredients.sql")) {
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

    public List<Ingredient> findAll() throws SQLException {
        List<Ingredient> ingredients = new ArrayList<>();
        String sql = "SELECT * FROM ingredients ORDER BY name";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet result = preparedStatement.executeQuery()) {

            while (result.next()) {
                ingredients.add(readIngredient(result));
            }
        }
        return ingredients;
    }

    public Ingredient findById(UUID id) throws SQLException {
        String sql = "SELECT * FROM ingredients WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setObject(1, id);

            try (ResultSet result = preparedStatement.executeQuery()) {
                if (result.next()) {
                    return readIngredient(result);
                }
            }
        }
        return null;
    }

    public void save(Ingredient ingredient) throws SQLException {
        String sql = "INSERT INTO ingredients " +
                "(id, name, category, unit, stock, min_stock, archived, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setObject(1, ingredient.getId());
            preparedStatement.setString(2, ingredient.getName());
            preparedStatement.setString(3, ingredient.getCategory());
            preparedStatement.setString(4, ingredient.getUnit().name());
            preparedStatement.setBigDecimal(5, ingredient.getStock());
            preparedStatement.setBigDecimal(6, ingredient.getMinStock());
            preparedStatement.setBoolean(7, ingredient.isArchived());
            preparedStatement.setObject(8, ingredient.getUpdatedAt());
            preparedStatement.executeUpdate();
        }
    }

    public void update(Ingredient ingredient) throws SQLException {
        String sql = "UPDATE ingredients SET " +
                "name = ?, category = ?, unit = ?, stock = ?, " +
                "min_stock = ?, archived = ?, updated_at = ? " +
                "WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, ingredient.getName());
            preparedStatement.setString(2, ingredient.getCategory());
            preparedStatement.setString(3, ingredient.getUnit().name());
            preparedStatement.setBigDecimal(4, ingredient.getStock());
            preparedStatement.setBigDecimal(5, ingredient.getMinStock());
            preparedStatement.setBoolean(6, ingredient.isArchived());
            preparedStatement.setObject(7, ingredient.getUpdatedAt());
            preparedStatement.setObject(8, ingredient.getId());
            preparedStatement.executeUpdate();
        }
    }

    //Wird nur zum Aufräumen in Tests verwendet, in der App wird archiviert
    public void delete(UUID id) throws SQLException {
        String sql = "DELETE FROM ingredients WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setObject(1, id);
            preparedStatement.executeUpdate();
        }
    }

    public List<Ingredient> reduceStock(Connection connection, UUID orderId) throws SQLException {
        List<Ingredient> ingredients = new ArrayList<>();
        String sql = "SELECT r.ingredient_id, SUM(r.amount * o.quantity) AS needed " +
                "FROM order_items o JOIN recipe_items r ON r.product_id = o.product_id " +
                "WHERE o.order_id = ? GROUP BY r.ingredient_id ORDER BY r.ingredient_id";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setObject(1, orderId);

            try (ResultSet result = preparedStatement.executeQuery()) {
                while (result.next()) {
                    ingredients.add(reduceIngredient(connection,
                            result.getObject("ingredient_id", UUID.class),
                            result.getBigDecimal("needed")));
                }
            }
        }
        return ingredients;
    }

    private Ingredient reduceIngredient(Connection connection, UUID id, BigDecimal needed) throws SQLException {
        String sql = "UPDATE ingredients SET stock = stock - ?, updated_at = ? " +
                "WHERE id = ? AND stock >= ? RETURNING *";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setBigDecimal(1, needed);
            preparedStatement.setObject(2, LocalDateTime.now());
            preparedStatement.setObject(3, id);
            preparedStatement.setBigDecimal(4, needed);

            try (ResultSet result = preparedStatement.executeQuery()) {
                if (result.next()) {
                    return readIngredient(result);
                }
            }
        }
        throw new IllegalStateException("Nicht genug " + findById(id).getName() + " im Lager!");
    }

    private Ingredient readIngredient(ResultSet result) throws SQLException {
        return new Ingredient(
                result.getObject("id", UUID.class),
                result.getString("name"),
                result.getString("category"),
                IngredientUnit.valueOf(result.getString("unit")),
                result.getBigDecimal("stock"),
                result.getBigDecimal("min_stock"),
                result.getBoolean("archived"),
                result.getObject("updated_at", LocalDateTime.class)
        );
    }
}
