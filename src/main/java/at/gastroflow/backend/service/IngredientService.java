package at.gastroflow.backend.service;

import at.gastroflow.backend.dao.IngredientDAO;
import at.gastroflow.backend.dao.RecipeDAO;
import at.gastroflow.backend.model.Ingredient;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

public class IngredientService {
    private final IngredientDAO ingredientDAO = new IngredientDAO();
    private final RecipeDAO recipeDAO = new RecipeDAO();

    public List<Ingredient> getAllIngredients() throws SQLException {
        return ingredientDAO.findAll();
    }

    public Ingredient getIngredientById(UUID id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("Zutaten-ID fehlt!");
        }
        Ingredient ingredient = ingredientDAO.findById(id);
        if (ingredient == null) {
            throw new NoSuchElementException("Zutat nicht gefunden!");
        }
        return ingredient;
    }

    public synchronized void saveIngredient(Ingredient ingredient) throws SQLException {
        checkIngredient(ingredient);
        checkDuplicateName(ingredient);
        ingredientDAO.save(ingredient);
    }

    public synchronized void updateIngredient(Ingredient ingredient) throws SQLException {
        checkIngredient(ingredient);
        Ingredient savedIngredient = getIngredientById(ingredient.getId());
        if (savedIngredient.isArchived()) {
            throw new IllegalArgumentException("Archivierte Zutaten können nicht bearbeitet werden!");
        }
        checkDuplicateName(ingredient);
        checkUnitChange(savedIngredient, ingredient);
        ingredientDAO.update(ingredient);
    }

    public synchronized Ingredient archiveIngredient(UUID id) throws SQLException {
        Ingredient ingredient = getIngredientById(id);
        if (ingredient.isArchived()) {
            throw new IllegalArgumentException("Zutat ist bereits archiviert!");
        }
        ingredient.setArchived(true);
        ingredientDAO.update(ingredient);
        return ingredient;
    }

    public synchronized Ingredient restoreIngredient(UUID id) throws SQLException {
        Ingredient ingredient = getIngredientById(id);
        if (!ingredient.isArchived()) {
            throw new IllegalArgumentException("Zutat ist nicht archiviert!");
        }
        ingredient.setArchived(false);
        ingredientDAO.update(ingredient);
        return ingredient;
    }

    public void checkIngredient(Ingredient ingredient) {
        if (ingredient == null) {
            throw new IllegalArgumentException("Zutat fehlt!");
        }
        if (ingredient.getName() == null || ingredient.getName().isBlank()) {
            throw new IllegalArgumentException("Name fehlt!");
        }
        if (ingredient.getName().length() > 100) {
            throw new IllegalArgumentException("Name ist zu lang!");
        }
        if (ingredient.getCategory() == null || ingredient.getCategory().isBlank()) {
            throw new IllegalArgumentException("Kategorie fehlt!");
        }
        if (ingredient.getCategory().length() > 50) {
            throw new IllegalArgumentException("Kategorie ist zu lang!");
        }
        if (ingredient.getUnit() == null) {
            throw new IllegalArgumentException("Einheit fehlt!");
        }
        if (ingredient.getStock() == null || ingredient.getStock().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Ungültiger Bestand!");
        }
        if (ingredient.getMinStock() == null || ingredient.getMinStock().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Ungültiger Mindestbestand!");
        }
    }

    private void checkUnitChange(Ingredient savedIngredient, Ingredient ingredient) throws SQLException {
        if (savedIngredient.getUnit() != ingredient.getUnit()
                && recipeDAO.isIngredientUsed(ingredient.getId())) {
            throw new IllegalStateException(
                    "Die Einheit kann nicht geändert werden, weil die Zutat in einem Rezept verwendet wird!");
        }
    }

    public void checkDuplicateName(Ingredient ingredient) throws SQLException {
        for (Ingredient savedIngredient : ingredientDAO.findAll()) {
            if (savedIngredient.getId().equals(ingredient.getId())) {
                continue;
            }
            if (savedIngredient.getName().trim().equalsIgnoreCase(ingredient.getName().trim())) {
                throw new IllegalArgumentException("Eine Zutat mit diesem Namen existiert bereits!");
            }
        }
    }
}
