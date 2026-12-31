package at.gastroflow.backend.api;

import at.gastroflow.backend.dao.IngredientDAO;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class IngredientApiTest {

    private ApiServer apiServer;
    private HttpClient client;
    private String baseUrl;
    private String name;
    private String id;

    @BeforeEach
    public void setUp() throws Exception {
        apiServer = new ApiServer();
        int port = apiServer.start(0);
        baseUrl = "http://127.0.0.1:" + port + "/api/ingredients";
        client = HttpClient.newHttpClient();
        name = "Testzutat " + UUID.randomUUID();

        HttpResponse<String> response = send("POST", "", json(name, "KG", "5.5"));
        assertEquals(201, response.statusCode());
        id = Json.MAPPER.readTree(response.body()).get("id").asText();
    }

    @AfterEach
    public void cleanUp() throws Exception {
        if (id != null) {
            new IngredientDAO().delete(UUID.fromString(id));
        }
        apiServer.stop();
    }

    private String json(String name, String unit, String stock) {
        return """
            {
                "name": "%s",
                "category": "Gemüse",
                "unit": "%s",
                "stock": %s,
                "minStock": 2
            }
            """.formatted(name, unit, stock);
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
    public void testGetIngredient() throws Exception {
        HttpResponse<String> response = send("GET", "/" + id, "");
        assertEquals(200, response.statusCode());

        JsonNode ingredient = Json.MAPPER.readTree(response.body());
        assertEquals(name, ingredient.get("name").asText());
        assertEquals("KG", ingredient.get("unit").asText());
        assertEquals(5.5, ingredient.get("stock").asDouble(), 0.001);
        assertFalse(ingredient.get("archived").asBoolean());
    }

    @Test
    public void testGetAllIngredients() throws Exception {
        HttpResponse<String> response = send("GET", "", "");
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains(id));
    }

    @Test
    public void testUpdateIngredient() throws Exception {
        HttpResponse<String> response = send("PUT", "/" + id, json(name, "KG", "8"));
        assertEquals(200, response.statusCode());
        assertEquals(8, Json.MAPPER.readTree(response.body()).get("stock").asInt());
    }

    @Test
    public void testArchiveAndRestore() throws Exception {
        HttpResponse<String> archived = send("DELETE", "/" + id, "");
        assertEquals(200, archived.statusCode());
        assertTrue(Json.MAPPER.readTree(archived.body()).get("archived").asBoolean());

        HttpResponse<String> restored = send("PUT", "/" + id + "/restore", "");
        assertEquals(200, restored.statusCode());
        assertFalse(Json.MAPPER.readTree(restored.body()).get("archived").asBoolean());
    }

    @Test
    public void testInvalidRequests() throws Exception {
        assertEquals(400, send("POST", "", json(name, "KG", "1")).statusCode());
        assertEquals(400, send("POST", "", json("Neu " + name, "KG", "-1")).statusCode());
        assertEquals(400, send("GET", "/abc", "").statusCode());
        assertEquals(404, send("GET", "/" + UUID.randomUUID(), "").statusCode());
        assertEquals(404, send("PUT", "/" + id + "/unbekannt", "").statusCode());
        assertEquals(405, send("PATCH", "", "").statusCode());

        HttpResponse<String> response = send("POST", "", json("Neu " + name, "TONNE", "1"));
        assertEquals(400, response.statusCode());
        assertEquals("Ungültige Einheit!", Json.MAPPER.readTree(response.body()).get("error").asText());
    }
}
