package at.gastroflow.backend.dto;

import java.util.List;
import java.util.UUID;

public class RecipeDTO {
    public UUID productId;
    public List<RecipeItemDTO> items;
}
