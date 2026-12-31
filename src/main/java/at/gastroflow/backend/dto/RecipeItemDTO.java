package at.gastroflow.backend.dto;

import java.math.BigDecimal;
import java.util.UUID;

public class RecipeItemDTO {
    public UUID ingredientId;
    public String ingredientName;
    public String unit;
    public BigDecimal amount;
}
