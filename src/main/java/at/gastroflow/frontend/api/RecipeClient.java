package at.gastroflow.frontend.api;

import at.gastroflow.backend.api.Json;
import at.gastroflow.backend.dto.RecipeDTO;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;

public class RecipeClient {

    private final String url = "http://127.0.0.1:8090/api/recipes";
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public RecipeDTO getRecipe(UUID productId) throws IOException, InterruptedException {
        HttpResponse<String> response = send("GET", "/" + productId, null);

        if (response.statusCode() == 404) {
            return null;
        }
        checkResponse(response);
        return Json.MAPPER.readValue(response.body(), RecipeDTO.class);
    }

    public void saveRecipe(RecipeDTO recipe) throws IOException, InterruptedException {
        checkResponse(send("PUT", "/" + recipe.productId, recipe));
    }

    public void deleteRecipe(UUID productId) throws IOException, InterruptedException {
        checkResponse(send("DELETE", "/" + productId, null));
    }

    private HttpResponse<String> send(String method, String path, Object body)
            throws IOException, InterruptedException {

        HttpRequest.BodyPublisher publisher = HttpRequest.BodyPublishers.noBody();

        if (body != null) {
            publisher = HttpRequest.BodyPublishers.ofString(Json.MAPPER.writeValueAsString(body));
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url + path))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .method(method, publisher)
                .build();

        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private void checkResponse(HttpResponse<String> response) throws IOException {
        if (response.statusCode() < 400) {
            return;
        }

        JsonNode errorJson = Json.MAPPER.readTree(response.body());

        if (errorJson != null && errorJson.hasNonNull("error")) {
            throw new RuntimeException(errorJson.get("error").asText());
        }
        throw new RuntimeException("Fehler bei der Anfrage: " + response.statusCode());
    }
}
