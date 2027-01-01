package at.gastroflow.backend.dto;

import at.gastroflow.backend.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OrderDTO {

    private UUID id;
    private int number;
    private int tableNumber;
    private String waiter;
    private LocalDateTime createdAt;
    private int guests;
    private OrderStatus status;
    private LocalDateTime paidAt;
    private List<OrderItemDTO> items;
    private BigDecimal total;
    private List<String> warnings = new ArrayList<>();

    public OrderDTO() {
    }

    public OrderDTO(UUID id, int number, int tableNumber, String waiter,
                    LocalDateTime createdAt, int guests, OrderStatus status,
                    LocalDateTime paidAt, List<OrderItemDTO> items,
                    BigDecimal total) {
        this.id = id;
        this.number = number;
        this.tableNumber = tableNumber;
        this.waiter = waiter;
        this.createdAt = createdAt;
        this.guests = guests;
        this.status = status;
        this.paidAt = paidAt;
        this.items = items;
        this.total = total;
    }

    public UUID getId() {
        return id;
    }

    public int getNumber() {
        return number;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public String getWaiter() {
        return waiter;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public int getGuests() {
        return guests;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public List<OrderItemDTO> getItems() {
        return items;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public void setWarnings(List<String> warnings) {
        this.warnings = warnings;
    }

    public BigDecimal getTotal() {
        return total;
    }
}