package at.gastroflow.frontend.model;

import at.gastroflow.backend.dto.OrderDTO;
import at.gastroflow.backend.dto.OrderItemDTO;
import at.gastroflow.backend.dto.ProductDTO;
import at.gastroflow.backend.model.OrderStatus;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class OrderDraft {

    public static final int MAX_QUANTITY = 99;

    public static class Line {

        private final ProductDTO product;
        private int quantity = 1;
        private String note = "";

        private Line(ProductDTO product) {
            this.product = product;
        }

        public ProductDTO getProduct() {
            return product;
        }

        public int getQuantity() {
            return quantity;
        }

        public String getNote() {
            return note;
        }

        public void setNote(String note) {
            if (note == null) {
                this.note = "";
            } else {
                this.note = note.trim().replaceAll("\\s*\\R\\s*", ", ");
            }
        }

        public BigDecimal getTotal() {
            return product.getPrice().multiply(
                    BigDecimal.valueOf(quantity)
            );
        }
    }

    private final int table;
    private final UUID id = UUID.randomUUID();
    private final List<Line> lines = new ArrayList<>();
    private boolean sent = false;

    public OrderDraft(int table) {
        this.table = table;
    }

    public int getTable() {
        return table;
    }

    public List<Line> getLines() {
        return Collections.unmodifiableList(lines);
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    public boolean isSent() {
        return sent;
    }

    public void markSent() {
        sent = true;
    }

    public Line add(ProductDTO product) {
        for (Line line : lines) {
            if (line.getProduct().getId().equals(product.getId())
                    && line.getNote().isEmpty()) {

                increase(line);
                return line;
            }
        }

        Line line = new Line(product);
        lines.add(line);

        return line;
    }

    public void increase(Line line) {
        if (line.quantity < MAX_QUANTITY) {
            line.quantity++;
        }
    }

    public void decrease(Line line) {
        if (line.quantity > 1) {
            line.quantity--;
        }
    }

    public void remove(Line line) {
        lines.remove(line);
    }

    public void clear() {
        lines.clear();
    }

    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;

        for (Line line : lines) {
            total = total.add(line.getTotal());
        }

        return total;
    }

    public int getItemCount() {
        int count = 0;

        for (Line line : lines) {
            count += line.getQuantity();
        }

        return count;
    }

    public String getNoteText() {
        String notes = "";

        for (Line line : lines) {
            if (!line.getNote().isEmpty()) {
                if (!notes.isEmpty()) {
                    notes += "\n";
                }

                notes += line.getQuantity() + "× "
                        + line.getProduct().getName()
                        + ": " + line.getNote();
            }
        }

        return notes;
    }

    public UUID getId() {
        return id;
    }

    public OrderDTO toRequest(String waiter, int guests) {
        List<OrderItemDTO> items = new ArrayList<>();

        for (Line line : lines) {
            ProductDTO product = line.getProduct();

            OrderItemDTO item = new OrderItemDTO(
                    null,
                    product.getId(),
                    product.getName(),
                    product.getCategory(),
                    product.getPrice(),
                    line.getQuantity(),
                    line.getNote()
            );

            items.add(item);
        }

        return new OrderDTO(
                id,
                0,
                table,
                waiter,
                null,
                guests,
                OrderStatus.NEU,
                null,
                items,
                getTotal()
        );
    }
}