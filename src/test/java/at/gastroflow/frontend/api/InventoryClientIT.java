package at.gastroflow.frontend.api;

import at.gastroflow.backend.api.ApiServer;
import at.gastroflow.backend.dao.IngredientDAO;
import at.gastroflow.backend.dao.ProductDAO;
import at.gastroflow.backend.dto.IngredientDTO;
import at.gastroflow.backend.dto.RecipeDTO;
import at.gastroflow.backend.dto.RecipeItemDTO;
import at.gastroflow.backend.model.Product;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class InventoryClientIT {

    private final IngredientClient ingredientClient = new IngredientClient();
    private final RecipeClient recipeClient = new RecipeClient();
    private final ProductDAO productDAO = new ProductDAO();
    private final String name = "Testmehl " + UUID.randomUUID();
    private ApiServer apiServer;
    private Product pizza;
    private IngredientDTO flour;

    @BeforeEach
    public void setUp() throws Exception {
        apiServer = new ApiServer();
        apiServer.start(ApiServer.DEFAULT_PORT);

        pizza = new Product("Testpizza", new BigDecimal("9.90"), "", true, "Speisen");
        productDAO.save(pizza);

        IngredientDTO ingredient = new IngredientDTO();
        ingredient.name = name;
        ingredient.category = "Trockenware";
        ingredient.unit = "KG";
        ingredient.stock = BigDecimal.TEN;
        ingredient.minStock = BigDecimal.ONE;
        ingredientClient.saveIngredient(ingredient);

        for (IngredientDTO savedIngredient : ingredientClient.getAllIngredients()) {
            if (savedIngredient.name.equals(name)) {
                flour = savedIngredient;
            }
        }
    }

    @AfterEach
    public void cleanUp() throws Exception {
        if (pizza != null) {
            productDAO.delete(pizza.getId());
        }
        if (flour != null) {
            new IngredientDAO().delete(flour.id);
        }
        apiServer.stop();
    }

    @Test
    public void testUpdateArchiveAndRestore() throws Exception {
        flour.stock = new BigDecimal("7.5");
        ingredientClient.updateIngredient(flour);
        assertEquals(new BigDecimal("7.5"), ingredientClient.getIngredient(flour.id).stock);

        ingredientClient.archiveIngredient(flour.id);
        assertTrue(ingredientClient.getIngredient(flour.id).archived);

        ingredientClient.restoreIngredient(flour.id);
        assertFalse(ingredientClient.getIngredient(flour.id).archived);
    }

    @Test
    public void testErrorMessageFromBackend() {
        flour.name = "";

        RuntimeException error = assertThrows(RuntimeException.class,
                () -> ingredientClient.updateIngredient(flour));
        assertEquals("Name fehlt!", error.getMessage());
    }

    @Test
    public void testRecipe() throws Exception {
        assertNull(recipeClient.getRecipe(pizza.getId()));

        RecipeItemDTO item = new RecipeItemDTO();
        item.ingredientId = flour.id;
        item.amount = new BigDecimal("0.25");
        RecipeDTO recipe = new RecipeDTO();
        recipe.productId = pizza.getId();
        recipe.items = List.of(item);
        recipeClient.saveRecipe(recipe);

        assertEquals(name, recipeClient.getRecipe(pizza.getId()).items.get(0).ingredientName);

        recipeClient.deleteRecipe(pizza.getId());
        assertNull(recipeClient.getRecipe(pizza.getId()));
    }
}
