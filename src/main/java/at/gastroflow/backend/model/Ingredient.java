package at.gastroflow.backend.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Ingredient extends BaseEntity {
    private String name;
    private String category;
    private IngredientUnit unit;
    private BigDecimal stock;
    private BigDecimal minStock;
    private boolean archived;
    private LocalDateTime updatedAt;

    //Neue Zutat erstellen
    public Ingredient(String name, String category, IngredientUnit unit, BigDecimal stock, BigDecimal minStock) {
        super();
        this.name = name;
        this.category = category;
        this.unit = unit;
        this.stock = stock;
        this.minStock = minStock;
        this.archived = false;
        this.updatedAt = LocalDateTime.now();
    }

    //Zutat aus Datenbank laden
    public Ingredient(UUID id, String name, String category, IngredientUnit unit, BigDecimal stock, BigDecimal minStock, boolean archived, LocalDateTime updatedAt) {
        super(id);
        this.name = name;
        this.category = category;
        this.unit = unit;
        this.stock = stock;
        this.minStock = minStock;
        this.archived = archived;
        this.updatedAt = updatedAt;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public IngredientUnit getUnit() {
        return unit;
    }

    public BigDecimal getStock() {
        return stock;
    }

    public BigDecimal getMinStock() {
        return minStock;
    }

    public boolean isArchived() {
        return archived;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
        this.updatedAt = LocalDateTime.now();
    }
}
