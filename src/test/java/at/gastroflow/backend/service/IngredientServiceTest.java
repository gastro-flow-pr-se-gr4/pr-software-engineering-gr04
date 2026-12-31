package at.gastroflow.backend.service;

import at.gastroflow.backend.dao.IngredientDAO;
import at.gastroflow.backend.model.Ingredient;
import at.gastroflow.backend.model.IngredientUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.NoSuchElementException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class IngredientServiceTest {

    private final IngredientService ingredientService = new IngredientService();
    private final IngredientDAO ingredientDAO = new IngredientDAO();
    private Ingredient ingredient;

    @BeforeEach
    public void setUp() throws SQLException {
        ingredientDAO.createTables();
        ingredient = createIngredient("Testzutat " + UUID.randomUUID(), "5");
        ingredientService.saveIngredient(ingredient);
    }

    @AfterEach
    public void cleanUp() throws SQLException {
        ingredientDAO.delete(ingredient.getId());
    }

    private Ingredient createIngredient(String name, String stock) {
        return new Ingredient(name, "Gemüse", IngredientUnit.KG,
                new BigDecimal(stock), new BigDecimal("2"));
    }

    private void assertInvalid(Ingredient invalid) {
        assertThrows(IllegalArgumentException.class, () -> ingredientService.checkIngredient(invalid));
    }

    @Test
    public void testInvalidValues() {
        BigDecimal one = BigDecimal.ONE;

        assertInvalid(null);
        assertInvalid(createIngredient(null, "1"));
        assertInvalid(createIngredient(" ", "1"));
        assertInvalid(createIngredient("a".repeat(101), "1"));
        assertInvalid(createIngredient("Tomaten", "-1"));
        assertInvalid(new Ingredient("Tomaten", "", IngredientUnit.KG, one, one));
        assertInvalid(new Ingredient("Tomaten", "a".repeat(51), IngredientUnit.KG, one, one));
        assertInvalid(new Ingredient("Tomaten", "Gemüse", null, one, one));
        assertInvalid(new Ingredient("Tomaten", "Gemüse", IngredientUnit.KG, null, one));
        assertInvalid(new Ingredient("Tomaten", "Gemüse", IngredientUnit.KG, one, null));
        assertInvalid(new Ingredient("Tomaten", "Gemüse", IngredientUnit.KG, one, new BigDecimal("-1")));
    }

    @Test
    public void testZeroStockIsAllowed() {
        assertDoesNotThrow(() -> ingredientService.checkIngredient(createIngredient("Tomaten", "0")));
    }

    @Test
    public void testDuplicateName() {
        Ingredient duplicate = createIngredient(ingredient.getName().toUpperCase(), "1");

        assertThrows(IllegalArgumentException.class, () -> ingredientService.saveIngredient(duplicate));
    }

    //Beim Bearbeiten darf die Zutat nicht mit sich selbst kollidieren
    @Test
    public void testUpdateIngredient() throws SQLException {
        Ingredient updated = new Ingredient(ingredient.getId(), ingredient.getName(), "Gemüse",
                IngredientUnit.KG, new BigDecimal("8"), new BigDecimal("2"),
                false, ingredient.getUpdatedAt());

        ingredientService.updateIngredient(updated);

        assertEquals(new BigDecimal("8"),
                ingredientService.getIngredientById(ingredient.getId()).getStock());
    }

    @Test
    public void testArchiveAndRestore() throws SQLException {
        UUID id = ingredient.getId();

        ingredientService.archiveIngredient(id);
        assertTrue(ingredientService.getIngredientById(id).isArchived());
        assertThrows(IllegalArgumentException.class, () -> ingredientService.archiveIngredient(id));
        assertThrows(IllegalArgumentException.class, () -> ingredientService.updateIngredient(ingredient));

        ingredientService.restoreIngredient(id);
        assertFalse(ingredientService.getIngredientById(id).isArchived());
        assertThrows(IllegalArgumentException.class, () -> ingredientService.restoreIngredient(id));
    }

    @Test
    public void testUnknownIngredient() {
        assertThrows(NoSuchElementException.class,
                () -> ingredientService.getIngredientById(UUID.randomUUID()));
    }
}
