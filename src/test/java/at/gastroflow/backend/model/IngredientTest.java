
package at.gastroflow.backend.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class IngredientTest {

    @Test
    public void testNewIngredient() {
        Ingredient ingredient = new Ingredient("Tomaten", "Gemüse", IngredientUnit.KG,
                new BigDecimal("5.5"), new BigDecimal("2"));

        assertNotNull(ingredient.getId());
        assertNotNull(ingredient.getUpdatedAt());
        assertFalse(ingredient.isArchived());
        assertEquals("Tomaten", ingredient.getName());
        assertEquals("Gemüse", ingredient.getCategory());
        assertEquals    (IngredientUnit.KG, ingredient.getUnit());
        assertEquals(new BigDecimal("5.5"), ingredient.getStock());
        assertEquals(new BigDecimal("2"), ingredient.getMinStock());
    }

    @Test
    public void testSetArchived() {
        Ingredient ingredient = new Ingredient("Tomaten", "Gemüse", IngredientUnit.KG,
                BigDecimal.ONE, BigDecimal.ONE);

        ingredient.setArchived(true);

        assertTrue(ingredient.isArchived());
    }

    @Test
    public void testUnitText() {
        assertEquals("Stück", IngredientUnit.STUECK.toString());
        assertEquals("STUECK", IngredientUnit.STUECK.name());
    }
}
