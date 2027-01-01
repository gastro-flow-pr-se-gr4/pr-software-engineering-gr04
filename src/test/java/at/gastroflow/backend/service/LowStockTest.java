package at.gastroflow.backend.service;

import at.gastroflow.backend.dao.IngredientDAO;
import at.gastroflow.backend.dao.OrderDAO;
import at.gastroflow.backend.dao.ProductDAO;
import at.gastroflow.backend.dao.RecipeDAO;
import at.gastroflow.backend.model.Ingredient;
import at.gastroflow.backend.model.IngredientUnit;
import at.gastroflow.backend.model.Order;
import at.gastroflow.backend.model.OrderItem;
import at.gastroflow.backend.model.Product;
import at.gastroflow.backend.model.Recipe;
import at.gastroflow.backend.model.RecipeItem;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class LowStockTest {

    private final OrderService orderService = new OrderService();
    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final IngredientDAO ingredientDAO = new IngredientDAO();
    private final RecipeDAO recipeDAO = new RecipeDAO();
    private Product pizza;
    private Ingredient flour;
    private Order order;

    @BeforeEach
    public void setUp() throws SQLException {
        orderDAO.createTables();
        productDAO.createTables();
        ingredientDAO.createTables();
        recipeDAO.createTables();

        pizza = new Product("Testpizza", new BigDecimal("9.90"), "", true, "Speisen");
        flour = new Ingredient("Testmehl " + UUID.randomUUID(), "Trockenware",
                IngredientUnit.KG, new BigDecimal("3"), new BigDecimal("2"));
        productDAO.save(pizza);
        ingredientDAO.save(flour);
        recipeDAO.save(new Recipe(pizza.getId(), List.of(
                new RecipeItem(flour.getId(), new BigDecimal("0.25")))));
    }

    @AfterEach
    public void cleanUp() throws SQLException {
        orderDAO.delete(order.getId());
        productDAO.delete(pizza.getId());
        ingredientDAO.delete(flour.getId());
    }

    private List<Ingredient> orderPizza(int quantity) throws SQLException {
        OrderItem item = new OrderItem(pizza.getId(), pizza.getName(), pizza.getCategory(),
                pizza.getPrice(), quantity, "");
        order = new Order(UUID.randomUUID(), 4, "Service", 2, List.of(item));
        return orderService.save(order);
    }

    @Test
    public void testExactlyMinStockIsNoWarning() throws SQLException {
        assertTrue(orderPizza(4).isEmpty());
    }

    @Test
    public void testBelowMinStockIsReturned() throws SQLException {
        List<Ingredient> lowStock = orderPizza(5);

        assertEquals(1, lowStock.size());
        assertEquals(flour.getId(), lowStock.get(0).getId());
        assertEquals(new BigDecimal("1.75"), lowStock.get(0).getStock());
    }

    @Test
    public void testNotEnoughStock() {
        assertThrows(IllegalStateException.class, () -> orderPizza(13));
    }
}
