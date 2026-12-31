package at.gastroflow.backend.mapper;

import at.gastroflow.backend.dto.IngredientDTO;
import at.gastroflow.backend.model.Ingredient;
import at.gastroflow.backend.model.IngredientUnit;

import java.time.LocalDateTime;

public class IngredientMapper {

    public static IngredientDTO toDTO(Ingredient ingredient) {
        IngredientDTO dto = new IngredientDTO();

        dto.id = ingredient.getId();
        dto.name = ingredient.getName();
        dto.category = ingredient.getCategory();
        dto.unit = ingredient.getUnit().name();
        dto.stock = ingredient.getStock();
        dto.minStock = ingredient.getMinStock();
        dto.archived = ingredient.isArchived();
        dto.updatedAt = ingredient.getUpdatedAt();
        return dto;
    }

    public static Ingredient toModel(IngredientDTO dto) {
        IngredientUnit unit = toUnit(dto.unit);

        if (dto.id == null) {
            return new Ingredient(
                    dto.name,
                    dto.category,
                    unit,
                    dto.stock,
                    dto.minStock
            );
        } else {
            return new Ingredient(
                    dto.id,
                    dto.name,
                    dto.category,
                    unit,
                    dto.stock,
                    dto.minStock,
                    false,
                    LocalDateTime.now()
            );
        }
    }

    private static IngredientUnit toUnit(String unit) {
        if (unit == null) {
            return null;
        }
        try {
            return IngredientUnit.valueOf(unit);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Ungültige Einheit!");
        }
    }
}
