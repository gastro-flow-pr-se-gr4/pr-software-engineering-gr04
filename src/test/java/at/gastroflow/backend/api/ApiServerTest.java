package at.gastroflow.backend.api;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class ApiServerTest {

    private ApiServer apiServer;
    private HttpClient client;
    private String baseUrl;

    @BeforeEach
    public void setUp() throws Exception {
        apiServer = new ApiServer();

        int port = apiServer.start(0);

        baseUrl = "http://127.0.0.1:" + port + "/api";

        client = HttpClient.newHttpClient();
    }

    @AfterEach
    public void cleanUp() {
        apiServer.stop();
    }

    @Test
    public void testHealth() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/health"))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(200, response.statusCode());
        assertEquals("ok",
                Json.MAPPER.readTree(response.body())
                        .get("status").asText());
    }

    @Test
    public void testGetAllProducts() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/products"))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(200, response.statusCode());
        assertTrue(Json.MAPPER.readTree(response.body()).isArray());
    }

    @Test
    public void testGetUnknownProduct() throws Exception {
        UUID id = UUID.randomUUID();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/products/" + id))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(404, response.statusCode());
    }

    @Test
    public void testInvalidProductId() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/products/abc"))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(400, response.statusCode());
        JsonNode body = Json.MAPPER.readTree(response.body());
        assertEquals("Ungültige Produkt-ID!", body.get("error").asText());
    }

    @Test
    public void testUnknownAddress() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/unknown"))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(404, response.statusCode());
    }

    @Test
    public void testCreateProduct() throws Exception {
        String json = """
            {
                "name": "Pizza",
                "price": 10.00,
                "description": "Mit Tomaten",
                "available": true,
                "category": "Speisen"
            }
            """;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/products"))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(5))
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(201, response.statusCode());
        JsonNode product = Json.MAPPER.readTree(response.body());
        String id = product.get("id").asText();

        try {
            assertEquals("Testpizza", product.get("name").asText());
            assertEquals("Speisen", product.get("category").asText());
            assertTrue(product.get("available").asBoolean());
        } finally {
            deleteTestProduct(id);
        }
    }

    private void deleteTestProduct(String id) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/products/" + id))
                .timeout(Duration.ofSeconds(5))
                .DELETE()
                .build();

        client.send(request, HttpResponse.BodyHandlers.ofString()
        );
    }

    private String createTestProduct() throws Exception {
        String json = """
            {
                "name": "Pizza",
                "price": 10.00,
                "description": "Mit Tomaten",
                "available": true,
                "category": "Speisen"
            }
            """;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/products"))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(5))
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(201, response.statusCode());
        JsonNode product = Json.MAPPER.readTree(response.body());
        return product.get("id").asText();
    }

    @Test
    public void testUpdateProduct() throws Exception {
        String id = createTestProduct();
        try {
            String json = """
                {
                    "name": "Pizza Spezial",
                    "price": 12.00,
                    "description": "Mit Käse",
                    "available": false,
                    "category": "Speisen"
                }
                """;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/products/" + id))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(5))
                    .PUT(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            assertEquals(200, response.statusCode());
            JsonNode product = Json.MAPPER.readTree(response.body());
            assertEquals("Pizza Spezial", product.get("name").asText());
            assertEquals(12.00, product.get("price").asDouble(), 0.001);
            assertFalse(product.get("available").asBoolean());

        } finally {
            deleteTestProduct(id);
        }
    }

    @Test
    public void testDeleteProduct() throws Exception {
        String id = createTestProduct();
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/products/" + id))
                    .timeout(Duration.ofSeconds(5))
                    .DELETE()
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            assertEquals(200, response.statusCode());
            HttpRequest getRequest = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/products/" + id))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> getResponse = client.send(getRequest, HttpResponse.BodyHandlers.ofString());
            assertEquals(404, getResponse.statusCode());

        } finally {
            deleteTestProduct(id);
        }
    }

        @Test
        public void testNegativePrice() throws Exception {
            String json = """
            {
                "name": "Pizza",
                "price": -5.00,
                "description": "Mit Tomaten",
                "available": true,
                "category": "Speisen"
            }
            """;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/products"))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(5))
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
            assertEquals(400, response.statusCode());
        }

    @Test
    public void testInvalidJson() throws Exception {
        String json = "{invalid}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/products"))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(5))
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(400, response.statusCode());
    }

    @Test
    public void testInvalidMethod() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/products"))
                .timeout(Duration.ofSeconds(5))
                .method("PATCH", HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(405, response.statusCode());
    }
}