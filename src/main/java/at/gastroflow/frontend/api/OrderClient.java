package at.gastroflow.frontend.api;

import at.gastroflow.backend.api.Json;
import at.gastroflow.backend.dto.OrderDTO;
import at.gastroflow.backend.model.OrderStatus;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class OrderClient {

    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static String baseUrl = "http://127.0.0.1:8090/api";

    public static void useBaseUrl(String url) {
        baseUrl = url;
    }
    public static List<OrderDTO> getAllOrders() {
        String response = get("/orders");

        try {
            return Json.MAPPER.readValue(
                    response,
                    new TypeReference<List<OrderDTO>>() {}
            );
        } catch (IOException e) {
            throw new IllegalStateException("Bestellungen konnten nicht gelesen werden!", e);
        }
    }

    public static OrderDTO getOrder(UUID id) {
        String response = get("/orders/" + id);

        return readOrder(response);
    }

    public static OrderDTO create(OrderDTO dto) {
        String response = post("/orders", dto);

        return readOrder(response);
    }

    public static OrderDTO changeStatus(UUID id, OrderStatus status) {
        String response = post(
                "/orders/" + id + "/status",
                Map.of("status", status.name())
        );

        return readOrder(response);
    }

    public static OrderDTO cancel(UUID id) {
        String response = post("/orders/" + id + "/cancel", null);

        return readOrder(response);
    }

    public static OrderDTO pay(UUID id) {
        String response = post("/orders/" + id + "/pay", null);

        return readOrder(response);
    }

    public static void payTable(int tableNumber) {
        String path = "/tables/" + tableNumber + "/pay";

        post(path, null);
    }

    private static String get(String path) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        return send(request);
    }

    private static String post(String path, Object body) {
        try {
            String json = "";

            if (body != null) {
                json = Json.MAPPER.writeValueAsString(body);
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + path))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            return send(request);

        } catch (IOException e) {
            throw new IllegalStateException("Anfrage konnte nicht erstellt werden!", e);
        }
    }

    private static String send(HttpRequest request) {
        try {
            HttpResponse<String> response = HTTP.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() >= 400) {
                String message = getErrorMessage(response.body());
                throw new IllegalStateException(message);
            }

            return response.body();

        } catch (IOException e) {
            throw new IllegalStateException("Backend nicht erreichbar!", e);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Anfrage wurde abgebrochen!", e);
        }
    }

    private static String getErrorMessage(String response) {
        try {
            JsonNode json = Json.MAPPER.readTree(response);

            if (json != null && json.hasNonNull("error")) {
                return json.get("error").asText();
            }
        } catch (IOException e) {
            return "Fehler bei der Serveranfrage!";
        }
        return "Fehler bei der Serveranfrage!";
    }

    private static OrderDTO readOrder(String response) {
        try {
            return Json.MAPPER.readValue(response, OrderDTO.class);

        } catch (IOException e) {
            throw new IllegalStateException("Bestellung konnte nicht gelesen werden!", e);
        }
    }

    public static BigDecimal getAmount(int tableNumber) {
        String path = "/tables/" + tableNumber + "/bill";
        String response = get(path);

        try {
            JsonNode json = Json.MAPPER.readTree(response);
            if (json == null || !json.hasNonNull("amount")) {
                throw new IllegalStateException("Rechnungsbetrag fehlt!");
            }

            JsonNode amountNode = json.get("amount");

            if (!amountNode.isNumber()) {
                throw new IllegalStateException("Ungültiger Rechnungsbetrag!");
            }
            BigDecimal amount = amountNode.decimalValue();
            return amount;
        } catch (IOException e) {
            throw new IllegalStateException("Rechnung konnte nicht gelesen werden!", e);
        }
    }

    public static List<OrderDTO> getOpenOrders() {
        String response = get("/orders?open=true");

        try {
            return Json.MAPPER.readValue(response, new TypeReference<List<OrderDTO>>() {});
        } catch (IOException e) {
            throw new IllegalStateException("Bestellungen konnten nicht gelesen werden!", e);
        }
    }

    public static List<OrderDTO> getActiveOrders() {
        String response = get("/orders?active=true");

        try {
            return Json.MAPPER.readValue(response, new TypeReference<List<OrderDTO>>() {});
        } catch (IOException e) {
            throw new IllegalStateException("Bestellungen konnten nicht gelesen werden!", e);
        }
    }

    public static List<Integer> getOccupiedTables() {
        String response = get("/tables/occupied");

        try {
            return Json.MAPPER.readValue(response, new TypeReference<List<Integer>>() {});
        } catch (IOException e) {
            throw new IllegalStateException("Tischbelegung konnte nicht gelesen werden!", e);
        }
    }

    public static List<OrderDTO> getOrdersByDate(LocalDate date) {
        String response = get("/orders?date=" + date);

        try {
            return Json.MAPPER.readValue(response, new TypeReference<List<OrderDTO>>() {});
        } catch (IOException e) {
            throw new IllegalStateException("Bestellungen konnten nicht gelesen werden!", e);
        }
    }

    public static List<OrderDTO> getOrdersForOverview() {
        String response = get("/orders?overview=true");

        try {
            return Json.MAPPER.readValue(response, new TypeReference<List<OrderDTO>>() {});
        } catch (IOException e) {
            throw new IllegalStateException("Bestellungen konnten nicht gelesen werden!", e);
        }
    }

    public static BigDecimal getDailyRevenue(LocalDate date) {
        String response = get("/revenue?date=" + date);

        try {
            JsonNode json = Json.MAPPER.readTree(response);
            BigDecimal revenue = json.get("revenue").decimalValue();
            return revenue;
        } catch (IOException e) {
            throw new IllegalStateException("Umsatz konnte nicht gelesen werden!", e);
        }
    }
}
