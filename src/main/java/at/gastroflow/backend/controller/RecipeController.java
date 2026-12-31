package at.gastroflow.backend.controller;

import at.gastroflow.backend.dto.RecipeDTO;
import at.gastroflow.backend.mapper.RecipeMapper;
import at.gastroflow.backend.service.RecipeService;

import java.sql.SQLException;
import java.util.UUID;

public class RecipeController {
    private final RecipeService recipeService = new RecipeService();

    public RecipeDTO getRecipe(UUID productId) throws SQLException {
        return RecipeMapper.toDTO(recipeService.getRecipe(productId));
    }

    public RecipeDTO saveRecipe(UUID productId, RecipeDTO dto) throws SQLException {
        if (dto == null) {
            throw new IllegalArgumentException("Rezept fehlt!");
        }

        dto.productId = productId;
        return RecipeMapper.toDTO(recipeService.saveRecipe(RecipeMapper.toModel(dto)));
    }

    public void deleteRecipe(UUID productId) throws SQLException {
        recipeService.deleteRecipe(productId);
    }
}
