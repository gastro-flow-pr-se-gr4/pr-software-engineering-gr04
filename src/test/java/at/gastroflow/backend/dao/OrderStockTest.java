package at.gastroflow.backend.dao;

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

public class OrderStockTest {

    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final IngredientDAO ingredientDAO = new IngredientDAO();
    private final RecipeDAO recipeDAO = new RecipeDAO();
    private Product pizza;
    private Product water;
    private Ingredient flour;
    private Ingredient cheese;
    private Order order;

    @BeforeEach
    public void setUp() throws SQLException {
        orderDAO.createTables();
        productDAO.createTables();
        ingredientDAO.createTables();
        recipeDAO.createTables();

        pizza = new Product("Testpizza", new BigDecimal("9.90"), "", true, "Speisen");
        water = new Product("Testwasser", new BigDecimal("2.90"), "", true, "Getränke");
        flour = new Ingredient("Testmehl " + UUID.randomUUID(), "Trockenware",
                IngredientUnit.KG, new BigDecimal("10"), BigDecimal.ONE);
        cheese = new Ingredient("Testkäse " + UUID.randomUUID(), "Milchprodukte",
                IngredientUnit.KG, new BigDecimal("1"), BigDecimal.ZERO);

        productDAO.save(pizza);
        productDAO.save(water);
        ingredientDAO.save(flour);
        ingredientDAO.save(cheese);
        recipeDAO.save(new Recipe(pizza.getId(), List.of(
                new RecipeItem(flour.getId(), new BigDecimal("0.25")),
                new RecipeItem(cheese.getId(), new BigDecimal("0.125")))));
    }

    @AfterEach
    public void cleanUp() throws SQLException {
        if (order != null) {
            orderDAO.delete(order.getId());
        }
        productDAO.delete(pizza.getId());
        productDAO.delete(water.getId());
        ingredientDAO.delete(flour.getId());
        ingredientDAO.delete(cheese.getId());
    }

    private OrderItem item(Product product, int quantity) {
        return new OrderItem(product.getId(), product.getName(), product.getCategory(),
                product.getPrice(), quantity, "");
    }

    private void createOrder(OrderItem... items) {
        order = new Order(UUID.randomUUID(), 4, "Service", 2, List.of(items));
    }

    private void assertStock(String expected, Ingredient ingredient) throws SQLException {
        BigDecimal stock = ingredientDAO.findById(ingredient.getId()).getStock();
        assertEquals(0, new BigDecimal(expected).compareTo(stock), "Bestand ist " + stock);
    }

    @Test
    public void testOrderReducesStock() throws SQLException {
        createOrder(item(pizza, 2));

        List<Ingredient> ingredients = orderDAO.save(order);

        assertEquals(2, ingredients.size());
        assertStock("9.5", flour);
        assertStock("0.75", cheese);
    }

    @Test
    public void testSameProductTwice() throws SQLException {
        createOrder(item(pizza, 1), item(pizza, 3));

        orderDAO.save(order);

        assertStock("9", flour);
        assertStock("0.5", cheese);
    }

    @Test
    public void testProductWithoutRecipe() throws SQLException {
        createOrder(item(water, 3));

        assertTrue(orderDAO.save(order).isEmpty());
        assertNotNull(orderDAO.findById(order.getId()));
        assertStock("10", flour);
    }

    @Test
    public void testStockCanReachZero() throws SQLException {
        createOrder(item(pizza, 8));

        orderDAO.save(order);

        assertStock("0", cheese);
    }

    @Test
    public void testNotEnoughStockSavesNothing() throws SQLException {
        createOrder(item(pizza, 9));

        IllegalStateException error = assertThrows(IllegalStateException.class, () -> orderDAO.save(order));

        assertTrue(error.getMessage().contains(cheese.getName()));
        assertNull(orderDAO.findById(order.getId()));
        assertStock("10", flour);
        assertStock("1", cheese);
    }
}
