package at.gastroflow.backend.dto;

import java.math.BigDecimal;
import java.util.UUID;

public class ProductDTO {
    private UUID id;
    private String name;
    private BigDecimal price;
    private String description;
    private boolean available;
    private String category;

    public ProductDTO() {}

    public ProductDTO(UUID id, String name, BigDecimal price, String description, boolean available, String category) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.description = description;
        this.available = available;
        this.category = category;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getDescription() {
        return description;
    }

    public boolean isAvailable() {
        return available;
    }

    public String getCategory() {
        return category;
    }
}
