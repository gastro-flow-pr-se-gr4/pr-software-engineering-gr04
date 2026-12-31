package at.gastroflow.backend.model;

import java.math.BigDecimal;
import java.util.UUID;

public class RecipeItem {
    private UUID ingredientId;
    private String ingredientName;
    private IngredientUnit unit;
    private BigDecimal amount;

    public RecipeItem(UUID ingredientId, BigDecimal amount) {
        this.ingredientId = ingredientId;
        this.amount = amount;
    }

    public RecipeItem(UUID ingredientId, String ingredientName, IngredientUnit unit, BigDecimal amount) {
        this.ingredientId = ingredientId;
        this.ingredientName = ingredientName;
        this.unit = unit;
        this.amount = amount;
    }

    public UUID getIngredientId() {
        return ingredientId;
    }

    public String getIngredientName() {
        return ingredientName;
    }

    public IngredientUnit getUnit() {
        return unit;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
