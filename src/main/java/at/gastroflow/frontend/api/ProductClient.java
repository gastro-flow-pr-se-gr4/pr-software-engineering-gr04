package at.gastroflow.frontend.api;

import at.gastroflow.backend.api.Json;
import at.gastroflow.backend.dto.ProductDTO;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.time.Duration;

public class ProductClient {

    private final String url = "http://127.0.0.1:8090/api/products";
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public List<ProductDTO> getAllProducts() throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException(getErrorMessage(response));
        }

        ProductDTO[] products = Json.MAPPER.readValue(response.body(), ProductDTO[].class);

        List<ProductDTO> productList = new ArrayList<>();

        for (ProductDTO product : products) {
            productList.add(product);
        }

        return productList;
    }

    public void saveProduct(ProductDTO product) throws IOException, InterruptedException {

        String json = Json.MAPPER.writeValueAsString(product);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(
                request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 201) {
            throw new RuntimeException(getErrorMessage(response));
        }
    }

    public void updateProduct(ProductDTO product) throws IOException, InterruptedException {

        String json = Json.MAPPER.writeValueAsString(product);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url + "/" + product.getId()))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(
                request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException(getErrorMessage(response));
        }
    }

    public void deleteProduct(UUID id) throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url + "/" + id))
                .timeout(Duration.ofSeconds(5))
                .DELETE()
                .build();

        HttpResponse<String> response = client.send(
                request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException(getErrorMessage(response));
        }
    }

    private String getErrorMessage(HttpResponse<String> response) {

        try {
            JsonNode errorJson = Json.MAPPER.readTree(response.body());

            if (errorJson != null && errorJson.hasNonNull("error")) {
                return errorJson.get("error").asText();
            }
        } catch (IOException e) {
            return "Der Server hat einen Fehler zurückgegeben.";
        }
        return "Fehler bei der Anfrage: " + response.statusCode();
    }
}
