package at.gastroflow.backend.model;

import java.util.List;
import java.util.UUID;

public class Recipe {
    private UUID productId;
    private List<RecipeItem> items;

    public Recipe(UUID productId, List<RecipeItem> items) {
        this.productId = productId;
        this.items = items;
    }

    public UUID getProductId() {
        return productId;
    }

    public List<RecipeItem> getItems() {
        return items;
    }
}
