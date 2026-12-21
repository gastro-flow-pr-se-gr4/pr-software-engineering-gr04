package at.gastroflow.frontend.api;

import at.gastroflow.backend.api.Json;
import at.gastroflow.backend.dto.ReservationDTO;
import at.gastroflow.backend.dto.TableDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ReservationClient {
    private final String url = "http://127.0.0.1:8090/api/reservations";
    private final HttpClient client = HttpClient.newHttpClient();

    public List<ReservationDTO> getAllReservations() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Fehler beim Laden der Reservierungen!");
        }

        ReservationDTO[] reservations = Json.MAPPER.readValue(response.body(), ReservationDTO[].class);
        List<ReservationDTO> reservationList = new ArrayList<>();

        for (ReservationDTO reservation : reservations) {
            reservationList.add(reservation);
        }
        return reservationList;
    }

    public void saveReservation(ReservationDTO reservation) throws IOException, InterruptedException {
        String json = Json.MAPPER.writeValueAsString(reservation);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 201) {
            JsonNode errorJson = Json.MAPPER.readTree(response.body());
            String error = errorJson.get("error").asText();
            throw new RuntimeException(error);
        }
    }

    public ReservationDTO getReservation(UUID id) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url + "/" + id))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new RuntimeException("Reservierung konnte nicht geladen werden!");
        }
        ReservationDTO reservation = Json.MAPPER.readValue(response.body(), ReservationDTO.class);
        return reservation;
    }

    public void updateReservation(ReservationDTO reservation) throws IOException, InterruptedException {
        String json = Json.MAPPER.writeValueAsString(reservation);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url + "/" + reservation.id))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            JsonNode errorJson = Json.MAPPER.readTree(response.body());
            String error = errorJson.get("error").asText();
            throw new RuntimeException(error);
        }
    }

    public void cancelReservation(UUID id) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url + "/" + id))
                .DELETE()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            JsonNode errorJson = Json.MAPPER.readTree(response.body());
            String error = errorJson.get("error").asText();
            throw new RuntimeException(error);
        }
    }

    public void changeStatus(UUID id, String status) throws IOException, InterruptedException {
        String json = Json.MAPPER.writeValueAsString(Map.of("status", status));
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url + "/" + id + "/status"))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            JsonNode errorJson = Json.MAPPER.readTree(response.body());
            String error = errorJson.get("error").asText();
            throw new RuntimeException(error);
        }
    }

    public List<TableDTO> getTable(LocalDateTime dateTime)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url + "/availability?dateTime=" + dateTime))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Tischverfügbarkeit konnte nicht geladen werden!");
        }

        TableDTO[] tables = Json.MAPPER.readValue(response.body(), TableDTO[].class);
        List<TableDTO> tableList = new ArrayList<>();

        for (TableDTO table : tables) {
            tableList.add(table);
        }
        return tableList;
    }

    public void deleteReservation(UUID id) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url + "/" + id + "/delete"))
                .DELETE()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            JsonNode error = Json.MAPPER.readTree(response.body());
            throw new RuntimeException(error.get("error").asText());
        }
    }
}
