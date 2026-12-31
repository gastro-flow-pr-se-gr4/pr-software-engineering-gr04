package at.gastroflow.backend.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class RecipeTest {

    @Test
    public void testNewRecipeItem() {
        UUID ingredientId = UUID.randomUUID();
        RecipeItem item = new RecipeItem(ingredientId, new BigDecimal("0.25"));

        assertEquals(ingredientId, item.getIngredientId());
        assertEquals(new BigDecimal("0.25"), item.getAmount());
        assertNull(item.getIngredientName());
        assertNull(item.getUnit());
    }

    @Test
    public void testRecipe() {
        UUID productId = UUID.randomUUID();
        RecipeItem item = new RecipeItem(UUID.randomUUID(), "Mehl", IngredientUnit.KG, new BigDecimal("0.25"));
        Recipe recipe = new Recipe(productId, List.of(item));

        assertEquals(productId, recipe.getProductId());
        assertEquals(1, recipe.getItems().size());
        assertEquals("Mehl", recipe.getItems().get(0).getIngredientName());
        assertEquals(IngredientUnit.KG, recipe.getItems().get(0).getUnit());
    }
}
