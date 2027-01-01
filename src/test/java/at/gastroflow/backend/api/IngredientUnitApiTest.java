package at.gastroflow.backend.api;

import at.gastroflow.backend.dao.IngredientDAO;
import at.gastroflow.backend.dao.ProductDAO;
import at.gastroflow.backend.dao.RecipeDAO;
import at.gastroflow.backend.model.Ingredient;
import at.gastroflow.backend.model.IngredientUnit;
import at.gastroflow.backend.model.Product;
import at.gastroflow.backend.model.Recipe;
import at.gastroflow.backend.model.RecipeItem;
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

public class IngredientUnitApiTest {

    private final ProductDAO productDAO = new ProductDAO();
    private final IngredientDAO ingredientDAO = new IngredientDAO();
    private final RecipeDAO recipeDAO = new RecipeDAO();
    private ApiServer apiServer;
    private String url;
    private Product product;
    private Ingredient flour;

    @BeforeEach
    public void setUp() throws Exception {
        apiServer = new ApiServer();
        int port = apiServer.start(0);

        product = new Product("Testpizza", new BigDecimal("9.90"), "", true, "Speisen");
        flour = new Ingredient("Testmehl " + UUID.randomUUID(), "Trockenware",
                IngredientUnit.KG, BigDecimal.TEN, BigDecimal.ONE);
        productDAO.save(product);
        ingredientDAO.save(flour);
        recipeDAO.save(new Recipe(product.getId(), List.of(
                new RecipeItem(flour.getId(), new BigDecimal("0.25")))));

        url = "http://127.0.0.1:" + port + "/api/ingredients/" + flour.getId();
    }

    @AfterEach
    public void cleanUp() throws Exception {
        productDAO.delete(product.getId());
        ingredientDAO.delete(flour.getId());
        apiServer.stop();
    }

    private HttpResponse<String> changeUnit(String unit) throws Exception {
        String json = """
            {
                "name": "%s",
                "category": "Trockenware",
                "unit": "%s",
                "stock": 10,
                "minStock": 1
            }
            """.formatted(flour.getName(), unit);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(5))
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();

        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    public void testUnitChangeIsRejected() throws Exception {
        HttpResponse<String> response = changeUnit("G");

        assertEquals(409, response.statusCode());
        assertTrue(response.body().contains("Einheit"));
        assertEquals(IngredientUnit.KG, ingredientDAO.findById(flour.getId()).getUnit());
    }

    @Test
    public void testSameUnitIsAccepted() throws Exception {
        assertEquals(200, changeUnit("KG").statusCode());
    }

    @Test
    public void testUnitChangeWithoutRecipe() throws Exception {
        recipeDAO.delete(product.getId());

        assertEquals(200, changeUnit("G").statusCode());
    }
}
