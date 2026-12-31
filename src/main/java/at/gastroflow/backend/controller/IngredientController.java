package at.gastroflow.backend.controller;

import at.gastroflow.backend.dto.IngredientDTO;
import at.gastroflow.backend.mapper.IngredientMapper;
import at.gastroflow.backend.model.Ingredient;
import at.gastroflow.backend.service.IngredientService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class IngredientController {
    private final IngredientService ingredientService = new IngredientService();

    public List<IngredientDTO> getAllIngredients() throws SQLException {
        List<IngredientDTO> ingredientDTOs = new ArrayList<>();

        for (Ingredient ingredient : ingredientService.getAllIngredients()) {
            ingredientDTOs.add(IngredientMapper.toDTO(ingredient));
        }
        return ingredientDTOs;
    }

    public IngredientDTO getIngredient(UUID id) throws SQLException {
        return IngredientMapper.toDTO(ingredientService.getIngredientById(id));
    }

    public IngredientDTO createIngredient(IngredientDTO dto) throws SQLException {
        if (dto == null) {
            throw new IllegalArgumentException("Zutat fehlt!");
        }

        dto.id = null;
        Ingredient ingredient = IngredientMapper.toModel(dto);
        ingredientService.saveIngredient(ingredient);
        return IngredientMapper.toDTO(ingredient);
    }

    public IngredientDTO updateIngredient(UUID id, IngredientDTO dto) throws SQLException {
        if (dto == null) {
            throw new IllegalArgumentException("Zutat fehlt!");
        }

        dto.id = id;
        Ingredient ingredient = IngredientMapper.toModel(dto);
        ingredientService.updateIngredient(ingredient);
        return IngredientMapper.toDTO(ingredient);
    }

    public IngredientDTO archiveIngredient(UUID id) throws SQLException {
        return IngredientMapper.toDTO(ingredientService.archiveIngredient(id));
    }

    public IngredientDTO restoreIngredient(UUID id) throws SQLException {
        return IngredientMapper.toDTO(ingredientService.restoreIngredient(id));
    }
}
