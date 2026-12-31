package at.gastroflow.backend.dao;

import at.gastroflow.backend.model.Ingredient;
import at.gastroflow.backend.model.IngredientUnit;
import at.gastroflow.backend.model.Product;
import at.gastroflow.backend.model.Recipe;
import at.gastroflow.backend.model.RecipeItem;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class RecipeDAOTest {

    private final RecipeDAO recipeDAO = new RecipeDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final IngredientDAO ingredientDAO = new IngredientDAO();
    private Product product;
    private Ingredient flour;
    private Ingredient cheese;

    @BeforeEach
    public void setUp() throws SQLException {
        productDAO.createTables();
        ingredientDAO.createTables();
        recipeDAO.createTables();

        product = new Product("Testpizza", new BigDecimal("9.90"), "", true, "Speisen");
        flour = new Ingredient("A Testmehl " + UUID.randomUUID(), "Trockenware",
                IngredientUnit.KG, BigDecimal.TEN, BigDecimal.ONE);
        cheese = new Ingredient("B Testkäse " + UUID.randomUUID(), "Milchprodukte",
                IngredientUnit.KG, BigDecimal.TEN, BigDecimal.ONE);

        productDAO.save(product);
        ingredientDAO.save(flour);
        ingredientDAO.save(cheese);

        recipeDAO.save(new Recipe(product.getId(), List.of(
                new RecipeItem(cheese.getId(), new BigDecimal("0.125")),
                new RecipeItem(flour.getId(), new BigDecimal("0.25")))));
    }

    @AfterEach
    public void cleanUp() throws SQLException {
        productDAO.delete(product.getId());
        ingredientDAO.delete(flour.getId());
        ingredientDAO.delete(cheese.getId());
    }

    @Test
    public void testSaveAndFind() throws SQLException {
        Recipe found = recipeDAO.findByProductId(product.getId());

        assertNotNull(found);
        assertEquals(product.getId(), found.getProductId());
        assertEquals(2, found.getItems().size());

        RecipeItem first = found.getItems().get(0);
        assertEquals(flour.getId(), first.getIngredientId());
        assertEquals(flour.getName(), first.getIngredientName());
        assertEquals(IngredientUnit.KG, first.getUnit());
        assertEquals(new BigDecimal("0.25"), first.getAmount());
    }

    @Test
    public void testFindUnknownRecipe() throws SQLException {
        assertNull(recipeDAO.findByProductId(UUID.randomUUID()));
    }

    @Test
    public void testSaveReplacesOldRecipe() throws SQLException {
        recipeDAO.save(new Recipe(product.getId(), List.of(
                new RecipeItem(flour.getId(), new BigDecimal("0.3")))));

        Recipe found = recipeDAO.findByProductId(product.getId());
        assertEquals(1, found.getItems().size());
        assertEquals(new BigDecimal("0.3"), found.getItems().get(0).getAmount());
    }

    @Test
    public void testFailedSaveKeepsOldRecipe() throws SQLException {
        Recipe invalid = new Recipe(product.getId(), List.of(
                new RecipeItem(flour.getId(), BigDecimal.ONE),
                new RecipeItem(cheese.getId(), BigDecimal.ZERO)));

        assertThrows(SQLException.class, () -> recipeDAO.save(invalid));

        Recipe found = recipeDAO.findByProductId(product.getId());
        assertEquals(2, found.getItems().size());
        assertEquals(new BigDecimal("0.25"), found.getItems().get(0).getAmount());
    }

    @Test
    public void testDeleteRecipe() throws SQLException {
        recipeDAO.delete(product.getId());

        assertNull(recipeDAO.findByProductId(product.getId()));
        assertNotNull(productDAO.findById(product.getId()));
        assertNotNull(ingredientDAO.findById(flour.getId()));
    }

    @Test
    public void testIsIngredientUsed() throws SQLException {
        assertTrue(recipeDAO.isIngredientUsed(flour.getId()));
        assertFalse(recipeDAO.isIngredientUsed(UUID.randomUUID()));

        recipeDAO.delete(product.getId());

        assertFalse(recipeDAO.isIngredientUsed(flour.getId()));
    }

    @Test
    public void testDeleteProductDeletesRecipe() throws SQLException {
        productDAO.delete(product.getId());

        assertNull(recipeDAO.findByProductId(product.getId()));
    }
}
