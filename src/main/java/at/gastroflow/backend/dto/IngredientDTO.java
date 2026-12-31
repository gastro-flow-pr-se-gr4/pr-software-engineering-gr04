package at.gastroflow.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class IngredientDTO {
    public UUID id;
    public String name;
    public String category;
    public String unit;
    public BigDecimal stock;
    public BigDecimal minStock;
    public boolean archived;
    public LocalDateTime updatedAt;
}
