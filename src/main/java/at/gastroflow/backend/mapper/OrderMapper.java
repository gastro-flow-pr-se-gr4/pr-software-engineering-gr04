package at.gastroflow.backend.mapper;

import at.gastroflow.backend.dto.OrderDTO;
import at.gastroflow.backend.dto.OrderItemDTO;
import at.gastroflow.backend.model.Order;
import at.gastroflow.backend.model.OrderItem;
import at.gastroflow.backend.service.OrderService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class OrderMapper {
    private final OrderService orderService = new OrderService();

    public OrderDTO toDTO(Order order) {
        List<OrderItemDTO> items = new ArrayList<>();

        for (OrderItem item : order.getItems()) {
            OrderItemDTO itemDTO = toItemDTO(item);
            items.add(itemDTO);
        }
        BigDecimal total = orderService.calculateTotal(order);

        return new OrderDTO(
                order.getId(),
                order.getNumber(),
                order.getTableNumber(),
                order.getWaiter(),
                order.getCreatedAt(),
                order.getGuests(),
                order.getStatus(),
                order.getPaidAt(),
                items,
                total


        );
    }

    private OrderItemDTO toItemDTO(OrderItem item) {
        return new OrderItemDTO(
                item.getId(),
                item.getProductId(),
                item.getProductName(),
                item.getCategory(),
                item.getPrice(),
                item.getQuantity(),
                item.getNote()
        );
    }

    public Order toModel(OrderDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Bestellung fehlt!");
        }

        if (dto.getId() == null) {
            throw new IllegalArgumentException("Bestell-ID fehlt!");
        }

        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new IllegalArgumentException("Bestellung ist leer!");
        }

        List<OrderItem> items = new ArrayList<>();

        for (OrderItemDTO itemDTO : dto.getItems()) {
            if (itemDTO == null) {
                throw new IllegalArgumentException("Bestellposition fehlt!");
            }
            OrderItem item = toItemModel(itemDTO);
            items.add(item);
        }

        return new Order(
                dto.getId(),
                dto.getTableNumber(),
                dto.getWaiter(),
                dto.getGuests(),
                items
        );
    }

    private OrderItem toItemModel(OrderItemDTO dto) {
        String note = dto.getNote();
        if (note == null) {
            note = "";
        }

        return new OrderItem(
                dto.getProductId(),
                dto.getProductName(),
                dto.getCategory(),
                dto.getPrice(),
                dto.getQuantity(),
                note
        );
    }
}