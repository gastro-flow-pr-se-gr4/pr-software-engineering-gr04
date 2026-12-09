package at.gastroflow.backend.mapper;

import at.gastroflow.backend.dto.OrderDTO;
import at.gastroflow.backend.dto.OrderItemDTO;
import at.gastroflow.backend.model.Order;
import at.gastroflow.backend.model.OrderStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderMapperTest {

    private final OrderMapper orderMapper = new OrderMapper();

    private OrderItemDTO createItem(String note) {
        return new OrderItemDTO(
                null,
                UUID.randomUUID(),
                "Wiener Schnitzel",
                "Speisen",
                new BigDecimal("14.50"),
                2,
                note
        );
    }

    private OrderDTO createOrder(List<OrderItemDTO> items) {
        return new OrderDTO(UUID.randomUUID(),
                0,
                4,
                "Service",
                null,
                2,
                OrderStatus.NEU,
                null,
                items,
                new BigDecimal("29.00")
        );
    }

    @Test
    void missingOrder() {
        assertThrows(IllegalArgumentException.class, () -> orderMapper.toModel(null));
    }

    @Test
    void missingOrderId() {
        OrderDTO dto = new OrderDTO();

        assertThrows(IllegalArgumentException.class, () -> orderMapper.toModel(dto));
    }

    @Test
    void missingItems() {
        OrderDTO dto = createOrder(null);

        assertThrows(IllegalArgumentException.class, () -> orderMapper.toModel(dto));
    }

    @Test
    void emptyItems() {
        OrderDTO dto = createOrder(new ArrayList<>());

        assertThrows(IllegalArgumentException.class, () -> orderMapper.toModel(dto));
    }

    @Test
    void missingItem() {
        List<OrderItemDTO> items = new ArrayList<>();
        items.add(null);

        OrderDTO dto = createOrder(items);
        assertThrows(IllegalArgumentException.class, () -> orderMapper.toModel(dto));
    }

    @Test
    void missingNote() {
        OrderDTO dto = createOrder(
                List.of(createItem(null))
        );

        Order order = orderMapper.toModel(dto);
        assertEquals("", order.getItems().get(0).getNote());
    }

    @Test
    void toModel() {
        OrderDTO dto = createOrder(
                List.of(createItem("Ohne Zitrone"))
        );

        Order order = orderMapper.toModel(dto);

        assertEquals(dto.getId(), order.getId());
        assertEquals(4, order.getTableNumber());
        assertEquals("Service", order.getWaiter());
        assertEquals(2, order.getGuests());
        assertEquals(OrderStatus.NEU, order.getStatus());
        assertEquals(1, order.getItems().size());
        assertEquals("Ohne Zitrone", order.getItems().get(0).getNote());
    }

    @Test
    void toDTO() {
        OrderDTO dto = createOrder(
                List.of(createItem(""))
        );

        Order order = orderMapper.toModel(dto);
        OrderDTO result = orderMapper.toDTO(order);

        assertEquals(order.getId(), result.getId());
        assertEquals(4, result.getTableNumber());
        assertEquals(1, result.getItems().size());
        assertEquals(new BigDecimal("29.00"), result.getTotal());
    }
}
