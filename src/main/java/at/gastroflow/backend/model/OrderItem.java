package at.gastroflow.backend.model;

import java.math.BigDecimal;
import java.util.UUID;

public class OrderItem extends BaseEntity {

    private final UUID productId;
    private final String productName;
    private final String category;
    private final BigDecimal price;
    private final int quantity;
    private final String note;

    public OrderItem(UUID productId, String productName, String category, BigDecimal price, int quantity, String note) {
        super();
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.note = note;
    }

    public OrderItem(UUID id, UUID productId, String productName, String category, BigDecimal price, int quantity, String note) {
        super(id);
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.note = note == null ? "" : note;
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

    public UUID getProductId() {
        return productId;
    }
}
