package at.gastroflow.frontend.api;

import at.gastroflow.backend.api.Json;
import at.gastroflow.backend.dto.IngredientDTO;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

public class IngredientClient {

    private final String url = "http://127.0.0.1:8090/api/ingredients";
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public List<IngredientDTO> getAllIngredients() throws IOException, InterruptedException {
        HttpResponse<String> response = send("GET", "", null);
        checkResponse(response);
        return List.of(Json.MAPPER.readValue(response.body(), IngredientDTO[].class));
    }

    public IngredientDTO getIngredient(UUID id) throws IOException, InterruptedException {
        HttpResponse<String> response = send("GET", "/" + id, null);
        checkResponse(response);
        return Json.MAPPER.readValue(response.body(), IngredientDTO.class);
    }

    public void saveIngredient(IngredientDTO ingredient) throws IOException, InterruptedException {
        checkResponse(send("POST", "", ingredient));
    }

    public void updateIngredient(IngredientDTO ingredient) throws IOException, InterruptedException {
        checkResponse(send("PUT", "/" + ingredient.id, ingredient));
    }

    public void archiveIngredient(UUID id) throws IOException, InterruptedException {
        checkResponse(send("DELETE", "/" + id, null));
    }

    public void restoreIngredient(UUID id) throws IOException, InterruptedException {
        checkResponse(send("PUT", "/" + id + "/restore", null));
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
