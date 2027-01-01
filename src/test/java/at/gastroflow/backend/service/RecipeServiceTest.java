package at.gastroflow.backend.service;

import at.gastroflow.backend.dao.IngredientDAO;
import at.gastroflow.backend.dao.ProductDAO;
import at.gastroflow.backend.dao.RecipeDAO;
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
import java.util.NoSuchElementException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class RecipeServiceTest {

    private final RecipeService recipeService = new RecipeService();
    private final IngredientService ingredientService = new IngredientService();
    private final ProductDAO productDAO = new ProductDAO();
    private final IngredientDAO ingredientDAO = new IngredientDAO();
    private Product product;
    private Ingredient flour;

    @BeforeEach
    public void setUp() throws SQLException {
        productDAO.createTables();
        ingredientDAO.createTables();
        new RecipeDAO().createTables();

        product = new Product("Testpizza", new BigDecimal("9.90"), "", true, "Speisen");
        flour = new Ingredient("Testmehl " + UUID.randomUUID(), "Trockenware",
                IngredientUnit.KG, BigDecimal.TEN, BigDecimal.ONE);
        productDAO.save(product);
        ingredientDAO.save(flour);
    }

    @AfterEach
    public void cleanUp() throws SQLException {
        productDAO.delete(product.getId());
        ingredientDAO.delete(flour.getId());
    }

    private Recipe createRecipe(UUID ingredientId, String amount) {
        return new Recipe(product.getId(), List.of(new RecipeItem(ingredientId, new BigDecimal(amount))));
    }

    private Ingredient changeFlour(IngredientUnit unit, String stock) {
        return new Ingredient(flour.getId(), flour.getName(), flour.getCategory(), unit,
                new BigDecimal(stock), flour.getMinStock(), false, flour.getUpdatedAt());
    }

    private void assertInvalid(Recipe invalid) {
        assertThrows(IllegalArgumentException.class, () -> recipeService.checkRecipe(invalid));
    }

    @Test
    public void testInvalidValues() {
        UUID productId = product.getId();
        RecipeItem item = new RecipeItem(flour.getId(), BigDecimal.ONE);

        assertInvalid(null);
        assertInvalid(new Recipe(productId, null));
        assertInvalid(new Recipe(productId, List.of()));
        assertInvalid(createRecipe(null, "1"));
        assertInvalid(createRecipe(flour.getId(), "0"));
        assertInvalid(createRecipe(flour.getId(), "-1"));
        assertInvalid(new Recipe(productId, List.of(new RecipeItem(flour.getId(), null))));
        assertInvalid(new Recipe(productId, List.of(item, item)));
    }

    @Test
    public void testSaveAndGetRecipe() throws SQLException {
        Recipe saved = recipeService.saveRecipe(createRecipe(flour.getId(), "0.25"));

        assertEquals(flour.getName(), saved.getItems().get(0).getIngredientName());
        assertEquals(new BigDecimal("0.25"),
                recipeService.getRecipe(product.getId()).getItems().get(0).getAmount());
    }

    @Test
    public void testUnknownProductAndIngredient() {
        Recipe unknownProduct = new Recipe(UUID.randomUUID(),
                List.of(new RecipeItem(flour.getId(), BigDecimal.ONE)));

        assertThrows(NoSuchElementException.class, () -> recipeService.saveRecipe(unknownProduct));
        assertThrows(NoSuchElementException.class,
                () -> recipeService.saveRecipe(createRecipe(UUID.randomUUID(), "1")));
    }

    @Test
    public void testArchivedIngredient() throws SQLException {
        recipeService.saveRecipe(createRecipe(flour.getId(), "0.25"));
        ingredientService.archiveIngredient(flour.getId());

        assertThrows(IllegalArgumentException.class,
                () -> recipeService.saveRecipe(createRecipe(flour.getId(), "1")));
        assertEquals(1, recipeService.getRecipe(product.getId()).getItems().size());
    }

    @Test
    public void testUnitIsLockedWhileUsedInRecipe() throws SQLException {
        recipeService.saveRecipe(createRecipe(flour.getId(), "0.25"));

        assertThrows(IllegalStateException.class,
                () -> ingredientService.updateIngredient(changeFlour(IngredientUnit.G, "10")));
        assertEquals(IngredientUnit.KG, ingredientService.getIngredientById(flour.getId()).getUnit());
    }

    @Test
    public void testOtherValuesCanChangeWhileUsedInRecipe() throws SQLException {
        recipeService.saveRecipe(createRecipe(flour.getId(), "0.25"));

        ingredientService.updateIngredient(changeFlour(IngredientUnit.KG, "7"));

        assertEquals(new BigDecimal("7"), ingredientService.getIngredientById(flour.getId()).getStock());
    }

    @Test
    public void testUnitCanChangeWithoutRecipe() throws SQLException {
        recipeService.saveRecipe(createRecipe(flour.getId(), "0.25"));
        recipeService.deleteRecipe(product.getId());

        ingredientService.updateIngredient(changeFlour(IngredientUnit.G, "10000"));

        assertEquals(IngredientUnit.G, ingredientService.getIngredientById(flour.getId()).getUnit());
    }

    @Test
    public void testDeleteRecipe() throws SQLException {
        recipeService.saveRecipe(createRecipe(flour.getId(), "0.25"));

        recipeService.deleteRecipe(product.getId());

        assertThrows(NoSuchElementException.class, () -> recipeService.getRecipe(product.getId()));
        assertThrows(NoSuchElementException.class, () -> recipeService.deleteRecipe(product.getId()));
    }
}
