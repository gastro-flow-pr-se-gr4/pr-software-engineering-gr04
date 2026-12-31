package at.gastroflow.backend.dao;

import at.gastroflow.backend.model.Ingredient;
import at.gastroflow.backend.model.IngredientUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class IngredientDAOTest {

    private IngredientDAO ingredientDAO;
    private Ingredient ingredient;

    @BeforeEach
    public void setUp() throws SQLException {
        ingredientDAO = new IngredientDAO();
        ingredientDAO.createTables();

        ingredient = new Ingredient("Testzutat " + UUID.randomUUID(), "Gemüse",
                IngredientUnit.KG, new BigDecimal("5.5"), new BigDecimal("2"));
        ingredientDAO.save(ingredient);
    }

    @AfterEach
    public void cleanUp() throws SQLException {
        ingredientDAO.delete(ingredient.getId());
    }

    @Test
    public void testSaveAndFindById() throws SQLException {
        Ingredient found = ingredientDAO.findById(ingredient.getId());

        assertNotNull(found);
        assertEquals(ingredient.getId(), found.getId());
        assertEquals(ingredient.getName(), found.getName());
        assertEquals("Gemüse", found.getCategory());
        assertEquals(IngredientUnit.KG, found.getUnit());
        assertEquals(new BigDecimal("5.5"), found.getStock());
        assertEquals(new BigDecimal("2"), found.getMinStock());
        assertFalse(found.isArchived());
        assertNotNull(found.getUpdatedAt());
    }

    @Test
    public void testFindUnknownIngredient() throws SQLException {
        assertNull(ingredientDAO.findById(UUID.randomUUID()));
    }

    @Test
    public void testFindAll() throws SQLException {
        assertTrue(ingredientDAO.findAll().stream()
                .anyMatch(i -> i.getId().equals(ingredient.getId())));
    }

    @Test
    public void testUpdateIngredient() throws SQLException {
        Ingredient updated = new Ingredient(ingredient.getId(), ingredient.getName(), "Obst",
                IngredientUnit.STUECK, new BigDecimal("12"), new BigDecimal("3"),
                true, ingredient.getUpdatedAt());

        ingredientDAO.update(updated);

        Ingredient found = ingredientDAO.findById(ingredient.getId());
        assertEquals("Obst", found.getCategory());
        assertEquals(IngredientUnit.STUECK, found.getUnit());
        assertEquals(new BigDecimal("12"), found.getStock());
        assertEquals(new BigDecimal("3"), found.getMinStock());
        assertTrue(found.isArchived());
    }

    @Test
    public void testDeleteIngredient() throws SQLException {
        ingredientDAO.delete(ingredient.getId());

        assertNull(ingredientDAO.findById(ingredient.getId()));
    }

    @Test
    public void testNegativeStock() {
        Ingredient invalid = new Ingredient("Testzutat " + UUID.randomUUID(), "Gemüse",
                IngredientUnit.KG, new BigDecimal("-1"), BigDecimal.ZERO);

        assertThrows(SQLException.class, () -> ingredientDAO.save(invalid));
    }
}
