package at.gastroflow.backend.controller;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import at.gastroflow.backend.dto.OrderDTO;
import at.gastroflow.backend.mapper.OrderMapper;
import at.gastroflow.backend.model.Ingredient;
import at.gastroflow.backend.model.Order;
import at.gastroflow.backend.model.OrderStatus;
import at.gastroflow.backend.service.OrderService;

public class OrderController {

    private final OrderService orderService = new OrderService();
    private final OrderMapper orderMapper = new OrderMapper();

    public List<OrderDTO> getAllOrders() throws SQLException {
        List<Order> orders = orderService.findAll();
        List<OrderDTO> orderDTOs = new ArrayList<>();

        for (Order order : orders) {
            orderDTOs.add(orderMapper.toDTO(order));
        }

        return orderDTOs;
    }

    public OrderDTO getOrder(UUID id) throws SQLException {
        Order order = orderService.findById(id);

        if (order == null) {
            throw new NoSuchElementException("Bestellung nicht gefunden!");
        }

        return orderMapper.toDTO(order);
    }

    public OrderDTO changeStatus(UUID id, OrderStatus status) throws SQLException {
        orderService.changeStatus(id, status);

        return getOrder(id);
    }

    public OrderDTO cancelOrder(UUID id) throws SQLException {
        orderService.cancelOrder(id);

        return getOrder(id);
    }

    public OrderDTO payOrder(UUID id) throws SQLException {
        orderService.payOrder(id);

        return getOrder(id);
    }

    public OrderDTO createOrder(OrderDTO dto) throws SQLException {
        if (dto == null) {
            throw new IllegalArgumentException("Bestellung fehlt!");
        }
        Order order = orderMapper.toModel(dto);
        List<Ingredient> lowStock = orderService.save(order);

        OrderDTO savedOrder = orderMapper.toDTO(order);
        savedOrder.setWarnings(createWarnings(lowStock));
        return savedOrder;
    }

    private List<String> createWarnings(List<Ingredient> lowStock) {
        List<String> warnings = new ArrayList<>();

        for (Ingredient ingredient : lowStock) {
            warnings.add(ingredient.getName()
                    + ": nur noch " + formatAmount(ingredient.getStock()) + " " + ingredient.getUnit()
                    + " (Mindestbestand " + formatAmount(ingredient.getMinStock()) + " " + ingredient.getUnit() + ")");
        }
        return warnings;
    }

    private String formatAmount(BigDecimal amount) {
        return amount.stripTrailingZeros().toPlainString().replace(".", ",");
    }

    public List<OrderDTO> getUnpaidOrders(int tableNumber) throws SQLException {
        List<Order> orders = orderService.getUnpaidOrders(tableNumber);
        List<OrderDTO> orderDTOs = new ArrayList<>();

        for (Order order : orders) {
            orderDTOs.add(orderMapper.toDTO(order));
        }

        return orderDTOs;
    }

    public BigDecimal getAmount(int tableNumber) throws SQLException {
        return orderService.getAmount(tableNumber);
    }

    public BigDecimal getDailyRevenue(LocalDate date) throws SQLException {
        return orderService.getDailyRevenue(date);
    }

    public int payTable(int tableNumber) throws SQLException {
        return orderService.payTable(tableNumber);
    }

    public List<OrderDTO> getOpenOrders() throws SQLException {
        List<Order> orders = orderService.findOpenOrders();
        List<OrderDTO> orderDTOs = new ArrayList<>();

        for (Order order : orders) {
            OrderDTO dto = orderMapper.toDTO(order);
            orderDTOs.add(dto);
        }
        return orderDTOs;
    }

    public List<OrderDTO> getActiveOrders() throws SQLException {
        List<Order> orders = orderService.findActiveOrders();
        List<OrderDTO> orderDTOs = new ArrayList<>();

        for (Order order : orders) {
            OrderDTO dto = orderMapper.toDTO(order);
            orderDTOs.add(dto);
        }
        return orderDTOs;
    }

    public List<Integer> getOccupiedTables() throws SQLException {
        return orderService.getOccupiedTables();
    }

    public List<OrderDTO> getOrdersByDate(LocalDate date) throws SQLException {
        List<Order> orders = orderService.findOrdersByDate(date);
        List<OrderDTO> orderDTOs = new ArrayList<>();

        for (Order order : orders) {
            OrderDTO dto = orderMapper.toDTO(order);
            orderDTOs.add(dto);
        }
        return orderDTOs;
    }

    public List<OrderDTO> getOrdersForOverview() throws SQLException {
        List<Order> orders = orderService.findOrdersForOverview();
        List<OrderDTO> orderDTOs = new ArrayList<>();

        for (Order order : orders) {
            OrderDTO dto = orderMapper.toDTO(order);
            orderDTOs.add(dto);
        }
        return orderDTOs;
    }

}