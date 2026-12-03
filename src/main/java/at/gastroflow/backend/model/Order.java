package at.gastroflow.backend.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Order extends BaseEntity {

    private int number;
    private final int tableNumber;
    private final String waiter;
    private final LocalDateTime createdAt;
    private final int guests;
    private final List<OrderItem> items;
    private OrderStatus status;
    private LocalDateTime paidAt;

    public Order(UUID id, int tableNumber, String waiter, int guests, List<OrderItem> items) {
        super(id);
        this.tableNumber = tableNumber;
        this.waiter = waiter;
        this.createdAt = LocalDateTime.now();
        this.guests = guests;
        this.items = new ArrayList<>(items);
        this.status = OrderStatus.NEU;
    }

    public Order(UUID id, int number, int tableNumber, String waiter, LocalDateTime createdAt, int guests,
                 List<OrderItem> items, OrderStatus status, LocalDateTime paidAt) {
        super(id);
        this.number = number;
        this.tableNumber = tableNumber;
        this.waiter = waiter;
        this.createdAt = createdAt;
        this.guests = guests;
        this.items = new ArrayList<>(items);
        this.status = status;
        this.paidAt = paidAt;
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

    public List<OrderItem> getItems() {
        return items;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setNumber(int number){ this.number = number; }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public boolean isPaid() {
        return paidAt != null;
    }

    public boolean isOpen() {
        return status != OrderStatus.ABGESCHLOSSEN && status != OrderStatus.STORNIERT;
    }

    public boolean isPaymentDue() {
        return !isPaid() && status != OrderStatus.STORNIERT;
    }

    public boolean isActive() {
        return isOpen() || isPaymentDue();
    }

    public boolean isPaidAndServed() {
        if (isPaid() && status == OrderStatus.SERVIERT) {
            return true;
        } else {
            return false;
        }
    }
}
