package at.gastroflow.backend.api;

import at.gastroflow.backend.dao.IngredientDAO;
import at.gastroflow.backend.dao.ProductDAO;
import at.gastroflow.backend.model.Ingredient;
import at.gastroflow.backend.model.IngredientUnit;
import at.gastroflow.backend.model.Product;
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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class RecipeApiTest {

    private final ProductDAO productDAO = new ProductDAO();
    private final IngredientDAO ingredientDAO = new IngredientDAO();
    private ApiServer apiServer;
    private HttpClient client;
    private String baseUrl;
    private Product product;
    private Ingredient flour;

    @BeforeEach
    public void setUp() throws Exception {
        apiServer = new ApiServer();
        int port = apiServer.start(0);
        baseUrl = "http://127.0.0.1:" + port + "/api/recipes";
        client = HttpClient.newHttpClient();

        product = new Product("Testpizza", new BigDecimal("9.90"), "", true, "Speisen");
        flour = new Ingredient("Testmehl " + UUID.randomUUID(), "Trockenware",
                IngredientUnit.KG, BigDecimal.TEN, BigDecimal.ONE);
        productDAO.save(product);
        ingredientDAO.save(flour);
    }

    @AfterEach
    public void cleanUp() throws Exception {
        productDAO.delete(product.getId());
        ingredientDAO.delete(flour.getId());
        apiServer.stop();
    }

    private String json(UUID ingredientId, String amount) {
        return """
            {
                "items": [
                    { "ingredientId": "%s", "amount": %s }
                ]
            }
            """.formatted(ingredientId, amount);
    }

    private HttpResponse<String> send(String method, String path, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(5))
                .method(method, HttpRequest.BodyPublishers.ofString(body))
                .build();

        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    public void testSaveAndGetRecipe() throws Exception {
        String path = "/" + product.getId();
        assertEquals(200, send("PUT", path, json(flour.getId(), "0.25")).statusCode());

        HttpResponse<String> response = send("GET", path, "");
        assertEquals(200, response.statusCode());

        JsonNode recipe = Json.MAPPER.readTree(response.body());
        assertEquals(product.getId().toString(), recipe.get("productId").asText());

        JsonNode item = recipe.get("items").get(0);
        assertEquals(flour.getId().toString(), item.get("ingredientId").asText());
        assertEquals(flour.getName(), item.get("ingredientName").asText());
        assertEquals("KG", item.get("unit").asText());
        assertEquals(0.25, item.get("amount").asDouble(), 0.001);
    }

    @Test
    public void testDeleteRecipe() throws Exception {
        String path = "/" + product.getId();
        send("PUT", path, json(flour.getId(), "0.25"));

        assertEquals(200, send("DELETE", path, "").statusCode());
        assertEquals(404, send("GET", path, "").statusCode());
    }

    @Test
    public void testInvalidRequests() throws Exception {
        String path = "/" + product.getId();

        assertEquals(400, send("PUT", path, "{}").statusCode());
        assertEquals(400, send("PUT", path, "{\"items\": [null]}").statusCode());
        assertEquals(400, send("PUT", path, json(flour.getId(), "0")).statusCode());
        assertEquals(400, send("GET", "/abc", "").statusCode());
        assertEquals(404, send("PUT", path, json(UUID.randomUUID(), "1")).statusCode());
        assertEquals(404, send("PUT", "/" + UUID.randomUUID(), json(flour.getId(), "1")).statusCode());
        assertEquals(404, send("GET", "", "").statusCode());
        assertEquals(405, send("POST", path, "").statusCode());
    }
}
