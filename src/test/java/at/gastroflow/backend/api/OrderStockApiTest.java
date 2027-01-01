package at.gastroflow.backend.api;

import at.gastroflow.backend.dao.IngredientDAO;
import at.gastroflow.backend.dao.OrderDAO;
import at.gastroflow.backend.dao.ProductDAO;
import at.gastroflow.backend.dao.RecipeDAO;
import at.gastroflow.backend.model.Ingredient;
import at.gastroflow.backend.model.IngredientUnit;
import at.gastroflow.backend.model.Product;
import at.gastroflow.backend.model.Recipe;
import at.gastroflow.backend.model.RecipeItem;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class OrderStockApiTest {

    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final IngredientDAO ingredientDAO = new IngredientDAO();
    private final UUID orderId = UUID.randomUUID();
    private ApiServer apiServer;
    private String url;
    private Product pizza;
    private Ingredient flour;

    @BeforeEach
    public void setUp() throws Exception {
        apiServer = new ApiServer();
        int port = apiServer.start(0);
        url = "http://127.0.0.1:" + port + "/api/orders";

        pizza = new Product("Testpizza", new BigDecimal("9.90"), "", true, "Speisen");
        flour = new Ingredient("Testmehl " + UUID.randomUUID(), "Trockenware",
                IngredientUnit.KG, new BigDecimal("3"), new BigDecimal("2"));
        productDAO.save(pizza);
        ingredientDAO.save(flour);
        new RecipeDAO().save(new Recipe(pizza.getId(), List.of(
                new RecipeItem(flour.getId(), new BigDecimal("0.25")))));
    }

    @AfterEach
    public void cleanUp() throws Exception {
        orderDAO.delete(orderId);
        productDAO.delete(pizza.getId());
        ingredientDAO.delete(flour.getId());
        apiServer.stop();
    }

    private HttpResponse<String> orderPizza(int quantity) throws Exception {
        String json = """
            {
                "id": "%s",
                "tableNumber": 4,
                "waiter": "Service",
                "guests": 2,
                "items": [
                    {
                        "productId": "%s",
                        "productName": "Testpizza",
                        "category": "Speisen",
                        "price": 9.90,
                        "quantity": %d
                    }
                ]
            }
            """.formatted(orderId, pizza.getId(), quantity);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(5))
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    public void testOrderWithoutWarning() throws Exception {
        HttpResponse<String> response = orderPizza(1);

        assertEquals(201, response.statusCode());
        assertEquals(0, Json.MAPPER.readTree(response.body()).get("warnings").size());
    }

    @Test
    public void testOrderWithWarning() throws Exception {
        HttpResponse<String> response = orderPizza(5);

        assertEquals(201, response.statusCode());
        JsonNode warnings = Json.MAPPER.readTree(response.body()).get("warnings");
        assertEquals(1, warnings.size());
        assertEquals(flour.getName() + ": nur noch 1,75 kg (Mindestbestand 2 kg)", warnings.get(0).asText());
    }

    @Test
    public void testNotEnoughStock() throws Exception {
        HttpResponse<String> response = orderPizza(13);

        assertEquals(409, response.statusCode());
        assertTrue(response.body().contains("Nicht genug " + flour.getName()));
        assertNull(orderDAO.findById(orderId));
    }
}
