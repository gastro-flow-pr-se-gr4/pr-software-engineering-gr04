package at.gastroflow.backend.dao;

import at.gastroflow.backend.database.DatabaseConnection;
import at.gastroflow.backend.model.IngredientUnit;
import at.gastroflow.backend.model.Recipe;
import at.gastroflow.backend.model.RecipeItem;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RecipeDAO {

    public void createTables() throws SQLException {
        try (InputStream input = RecipeDAO.class.getResourceAsStream("/db/recipes.sql")) {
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

    public Recipe findByProductId(UUID productId) throws SQLException {
        List<RecipeItem> items = new ArrayList<>();
        String sql = "SELECT r.ingredient_id, i.name, i.unit, r.amount " +
                "FROM recipe_items r JOIN ingredients i ON i.id = r.ingredient_id " +
                "WHERE r.product_id = ? ORDER BY i.name";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setObject(1, productId);

            try (ResultSet result = preparedStatement.executeQuery()) {
                while (result.next()) {
                    items.add(new RecipeItem(
                            result.getObject("ingredient_id", UUID.class),
                            result.getString("name"),
                            IngredientUnit.valueOf(result.getString("unit")),
                            result.getBigDecimal("amount")
                    ));
                }
            }
        }

        if (items.isEmpty()) {
            return null;
        }
        return new Recipe(productId, items);
    }

    public boolean isIngredientUsed(UUID ingredientId) throws SQLException {
        String sql = "SELECT 1 FROM recipe_items WHERE ingredient_id = ? LIMIT 1";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setObject(1, ingredientId);

            try (ResultSet result = preparedStatement.executeQuery()) {
                return result.next();
            }
        }
    }

    public void save(Recipe recipe) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                deleteItems(connection, recipe.getProductId());
                saveItems(connection, recipe);
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public void delete(UUID productId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            deleteItems(connection, productId);
        }
    }

    private void saveItems(Connection connection, Recipe recipe) throws SQLException {
        String sql = "INSERT INTO recipe_items (product_id, ingredient_id, amount) VALUES (?, ?, ?)";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            for (RecipeItem item : recipe.getItems()) {
                preparedStatement.setObject(1, recipe.getProductId());
                preparedStatement.setObject(2, item.getIngredientId());
                preparedStatement.setBigDecimal(3, item.getAmount());
                preparedStatement.executeUpdate();
            }
        }
    }

    private void deleteItems(Connection connection, UUID productId) throws SQLException {
        String sql = "DELETE FROM recipe_items WHERE product_id = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setObject(1, productId);
            preparedStatement.executeUpdate();
        }
    }
}
