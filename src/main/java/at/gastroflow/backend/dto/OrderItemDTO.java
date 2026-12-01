package at.gastroflow.backend.dto;

import java.math.BigDecimal;
import java.util.UUID;

public class OrderItemDTO {

    private UUID id;
    private UUID productId;
    private String productName;
    private String category;
    private BigDecimal price;
    private int quantity;
    private String note;

    public OrderItemDTO() {
    }

    public OrderItemDTO(UUID id, UUID productId, String productName,
                        String category, BigDecimal price, int quantity,
                        String note) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.note = note;
    }

    public UUID getId() {
        return id;
    }

    public UUID getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getNote() {
        return note;
    }
}