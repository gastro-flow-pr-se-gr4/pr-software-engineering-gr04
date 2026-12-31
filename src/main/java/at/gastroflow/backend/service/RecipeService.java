package at.gastroflow.backend.service;

import at.gastroflow.backend.dao.RecipeDAO;
import at.gastroflow.backend.model.Ingredient;
import at.gastroflow.backend.model.Recipe;
import at.gastroflow.backend.model.RecipeItem;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;

public class RecipeService {
    private final RecipeDAO recipeDAO = new RecipeDAO();
    private final ProductService productService = new ProductService();
    private final IngredientService ingredientService = new IngredientService();

    public Recipe getRecipe(UUID productId) throws SQLException {
        checkProductExists(productId);
        Recipe recipe = recipeDAO.findByProductId(productId);
        if (recipe == null) {
            throw new NoSuchElementException("Rezept nicht gefunden!");
        }
        return recipe;
    }

    public synchronized Recipe saveRecipe(Recipe recipe) throws SQLException {
        checkRecipe(recipe);
        checkProductExists(recipe.getProductId());
        checkIngredients(recipe);
        recipeDAO.save(recipe);
        return getRecipe(recipe.getProductId());
    }

    public synchronized void deleteRecipe(UUID productId) throws SQLException {
        getRecipe(productId);
        recipeDAO.delete(productId);
    }

    public void checkRecipe(Recipe recipe) {
        if (recipe == null) {
            throw new IllegalArgumentException("Rezept fehlt!");
        }
        if (recipe.getItems() == null || recipe.getItems().isEmpty()) {
            throw new IllegalArgumentException("Das Rezept braucht mindestens eine Zutat!");
        }

        Set<UUID> ingredientIds = new HashSet<>();
        for (RecipeItem item : recipe.getItems()) {
            if (item.getIngredientId() == null) {
                throw new IllegalArgumentException("Zutaten-ID fehlt!");
            }
            if (item.getAmount() == null || item.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Ungültige Menge!");
            }
            if (!ingredientIds.add(item.getIngredientId())) {
                throw new IllegalArgumentException("Eine Zutat kommt im Rezept doppelt vor!");
            }
        }
    }

    private void checkProductExists(UUID productId) throws SQLException {
        if (productId == null) {
            throw new IllegalArgumentException("Produkt-ID fehlt!");
        }
        if (productService.getProductById(productId) == null) {
            throw new NoSuchElementException("Produkt nicht gefunden!");
        }
    }

    private void checkIngredients(Recipe recipe) throws SQLException {
        for (RecipeItem item : recipe.getItems()) {
            Ingredient ingredient = ingredientService.getIngredientById(item.getIngredientId());
            if (ingredient.isArchived()) {
                throw new IllegalArgumentException("Archivierte Zutaten können nicht verwendet werden!");
            }
        }
    }
}
