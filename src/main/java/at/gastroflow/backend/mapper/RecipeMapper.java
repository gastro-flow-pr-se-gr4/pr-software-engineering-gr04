package at.gastroflow.backend.mapper;

import at.gastroflow.backend.dto.RecipeDTO;
import at.gastroflow.backend.dto.RecipeItemDTO;
import at.gastroflow.backend.model.Recipe;
import at.gastroflow.backend.model.RecipeItem;

import java.util.ArrayList;
import java.util.List;

public class RecipeMapper {

    public static RecipeDTO toDTO(Recipe recipe) {
        RecipeDTO dto = new RecipeDTO();
        dto.productId = recipe.getProductId();
        dto.items = new ArrayList<>();

        for (RecipeItem item : recipe.getItems()) {
            RecipeItemDTO itemDTO = new RecipeItemDTO();
            itemDTO.ingredientId = item.getIngredientId();
            itemDTO.ingredientName = item.getIngredientName();
            itemDTO.unit = item.getUnit().name();
            itemDTO.amount = item.getAmount();
            dto.items.add(itemDTO);
        }
        return dto;
    }

    public static Recipe toModel(RecipeDTO dto) {
        List<RecipeItem> items = new ArrayList<>();

        if (dto.items != null) {
            for (RecipeItemDTO itemDTO : dto.items) {
                if (itemDTO == null) {
                    throw new IllegalArgumentException("Zutat fehlt!");
                }
                items.add(new RecipeItem(itemDTO.ingredientId, itemDTO.amount));
            }
        }
        return new Recipe(dto.productId, items);
    }
}
