package at.gastroflow.backend.api;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

import at.gastroflow.backend.controller.ReservationController;
import at.gastroflow.backend.dao.ReservationDAO;
import at.gastroflow.backend.dto.ReservationDTO;
import at.gastroflow.backend.model.ReservationStatus;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import at.gastroflow.backend.controller.OrderController;
import at.gastroflow.backend.controller.IngredientController;
import at.gastroflow.backend.dao.IngredientDAO;
import at.gastroflow.backend.dto.IngredientDTO;
import at.gastroflow.backend.controller.RecipeController;
import at.gastroflow.backend.dao.RecipeDAO;
import at.gastroflow.backend.dto.RecipeDTO;
import at.gastroflow.backend.controller.ProductController;
import at.gastroflow.backend.dao.OrderDAO;
import at.gastroflow.backend.dao.ProductDAO;
import at.gastroflow.backend.dto.OrderDTO;
import at.gastroflow.backend.dto.ProductDTO;
import at.gastroflow.backend.model.OrderStatus;

public class ApiServer {

    public static final int DEFAULT_PORT = 8090;
    public static final String HOST = "127.0.0.1";

    private final OrderController orderController = new OrderController();
    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductController productController = new ProductController();
    private final ProductDAO productDAO = new ProductDAO();
    private final ReservationController reservationController = new ReservationController();
    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final IngredientController ingredientController = new IngredientController();
    private final IngredientDAO ingredientDAO = new IngredientDAO();
    private final RecipeController recipeController = new RecipeController();
    private final RecipeDAO recipeDAO = new RecipeDAO();

    private HttpServer server;

    public int start(int port) throws IOException {
        try {
            orderDAO.createTables();
            productDAO.createTables();
            reservationDAO.createTables();
            ingredientDAO.createTables();
            recipeDAO.createTables();
        } catch (SQLException e) {
            throw new IOException("Datenbankfehler!", e);
        }

        server = HttpServer.create(
                new InetSocketAddress(HOST, port), 0);

        server.createContext("/api", this::handle);
        server.start();

        return server.getAddress().getPort();
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
    }

    public static void main(String[] args) throws IOException {
        ApiServer apiServer = new ApiServer();
        int port = apiServer.start(DEFAULT_PORT);

        System.out.println("GastroFlow REST-API läuft auf http://"
                + HOST + ":" + port + "/api");
    }

    private void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();

            if (path.equals("/api/health") && method.equals("GET")) {
                send(exchange, 200, Map.of("status", "ok"));

            } else if (path.equals("/api/orders") || path.startsWith("/api/orders/")) {
                handleOrders(exchange, method, path);

            } else if (path.startsWith("/api/tables/")) {
                handleTables(exchange, method, path);

            } else if (path.equals("/api/products") || path.startsWith("/api/products/")) {
                handleProducts(exchange, method, path);

            } else if (path.equals("/api/reservations") || path.startsWith("/api/reservations/")) {
                handleReservations(exchange, method, path);
            } else if (path.equals("/api/ingredients") || path.startsWith("/api/ingredients/")) {
                handleIngredients(exchange, method, path);
            } else if (path.equals("/api/recipes") || path.startsWith("/api/recipes/")) {
                handleRecipes(exchange, method, path);

            } else if (path.equals("/api/revenue")) {
                handleRevenue(exchange, method);

            } else {
                error(exchange, 404, "Adresse nicht gefunden!");
            }

        } catch (IllegalArgumentException e) {
            error(exchange, 400, e.getMessage());
        } catch (NoSuchElementException e) {
            error(exchange, 404, e.getMessage());
        } catch (IllegalStateException e) {
            error(exchange, 409, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            error(exchange, 503, "Datenbankfehler!");
        } catch (RuntimeException e) {
            error(exchange, 500, "Interner Serverfehler!");

        } finally {
            exchange.close();
        }


    }

    private void handleOrders(HttpExchange exchange, String method, String path) throws IOException, SQLException {
        String[] parts = path.split("/");

        if (parts.length == 3) {
            if (method.equals("GET")) {
                String query = exchange.getRequestURI().getQuery();

                if (query == null) {
                    send(exchange, 200, orderController.getAllOrders());

                } else if (query.equals("open=true")) {
                    send(exchange, 200, orderController.getOpenOrders());

                } else if (query.equals("active=true")) {
                    send(exchange, 200, orderController.getActiveOrders());

                } else if (query.equals("overview=true")) {
                    send(exchange, 200, orderController.getOrdersForOverview());

                } else if (query.startsWith("date=")) {
                    String dateText = query.substring(5);

                    try {
                        LocalDate date = LocalDate.parse(dateText);
                        send(exchange, 200, orderController.getOrdersByDate(date));
                    } catch (DateTimeParseException e) {
                        error(exchange, 400, "Ungültiges Datum!");
                    }

                } else {
                    error(exchange, 400, "Ungültiger Bestellfilter!");
                }

            } else if (method.equals("POST")) {
                OrderDTO dto = read(exchange, OrderDTO.class);

                send(exchange, 201, orderController.createOrder(dto));

            } else {
                error(exchange, 405, "Methode nicht erlaubt!");
            }

        } else if (parts.length == 4) {

            UUID id = UUID.fromString(parts[3]);

            if (method.equals("GET")) {
                send(exchange, 200, orderController.getOrder(id));

            } else {
                error(exchange, 405, "Methode nicht erlaubt!");
            }

        } else if (parts.length == 5) {

            UUID id = UUID.fromString(parts[3]);
            String action = parts[4];

            if (!method.equals("POST")) {
                error(exchange, 405, "Methode nicht erlaubt!");
                return;
            }

            if (action.equals("status")) {
                JsonNode body = read(exchange, JsonNode.class);

                if (body == null || !body.hasNonNull("status")) {
                    throw new IllegalArgumentException("Status fehlt!");
                }

                String statusText = body.get("status").asText();
                OrderStatus status = OrderStatus.valueOf(statusText);

                send(exchange, 200,
                        orderController.changeStatus(id, status));

            } else if (action.equals("cancel")) {
                send(exchange, 200, orderController.cancelOrder(id));

            } else if (action.equals("pay")) {
                send(exchange, 200, orderController.payOrder(id));

            } else {
                error(exchange, 404, "Aktion nicht gefunden!");
            }
        } else {
            error(exchange, 404, "Adresse nicht gefunden!");
        }
    }

    private void handleProducts(HttpExchange exchange, String method, String path) throws IOException, SQLException {
        String[] parts = path.split("/");

        if (parts.length == 3) {
            if (method.equals("GET")) {
                send(exchange, 200, productController.getAllProducts());

            } else if (method.equals("POST")) {
                ProductDTO dto = read(exchange, ProductDTO.class);

                send(exchange, 201, productController.createProduct(dto));

            } else {
                error(exchange, 405, "Methode nicht erlaubt!");
            }
        } else if (parts.length == 4) {

            UUID id;
            try {
                id = UUID.fromString(parts[3]);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Ungültige Produkt-ID!");
            }

            if (method.equals("GET")) {
                send(exchange, 200, productController.getProduct(id));

            } else if (method.equals("PUT")) {
                ProductDTO dto = read(exchange, ProductDTO.class);

                send(exchange, 200, productController.updateProduct(id, dto));

            } else if (method.equals("DELETE")) {
                productController.deleteProduct(id);

                send(exchange, 200, Map.of("message", "Produkt gelöscht!"));

            } else {
                error(exchange, 405, "Methode nicht erlaubt!");
            }
        } else {
            error(exchange, 404, "Adresse nicht gefunden!");
        }
    }

    private <T> T read(HttpExchange exchange, Class<T> type) throws IOException {
        byte[] json = exchange.getRequestBody().readAllBytes();

        if (json.length == 0) {
            throw new IllegalArgumentException("Anfrage ist leer!");
        }
        try {
            T result = Json.MAPPER.readValue(json, type);
            return result;
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Ungültiges JSON!");
        }
    }

    private void send(HttpExchange exchange, int status, Object body) throws IOException {
        byte[] json = Json.MAPPER.writeValueAsBytes(body);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=utf-8");

        exchange.sendResponseHeaders(status, json.length);

        try (OutputStream out = exchange.getResponseBody()) {
            out.write(json);
        }
    }

    private void error(HttpExchange exchange, int status, String message) throws IOException {
        if (message == null) {
            message = "Unbekannter Fehler!";
        }

        send(exchange, status, Map.of("error", message));
    }

    private void handleTables(HttpExchange exchange, String method, String path) throws IOException, SQLException {
        String[] parts = path.split("/");
        if (path.equals("/api/tables/occupied")) {
            if (method.equals("GET")) {
                send(exchange, 200, orderController.getOccupiedTables());
            } else {
                error(exchange, 405, "Methode nicht erlaubt!");
            }
            return;
        }
        if (parts.length != 5) {
            error(exchange, 404, "Adresse nicht gefunden!");
            return;
        }

        int tableNumber = Integer.parseInt(parts[3]);
        String action = parts[4];

        if (tableNumber <= 0) {
            throw new IllegalArgumentException("Ungültige Tischnummer!");
        }

        if (action.equals("bill")) {
            if (method.equals("GET")) {
                BigDecimal amount = orderController.getAmount(tableNumber);
                List<OrderDTO> orders = orderController.getUnpaidOrders(tableNumber);

                send(exchange, 200, Map.of(
                        "tableNumber", tableNumber,
                        "amount", amount,
                        "orders", orders));

            } else {
                error(exchange, 405, "Methode nicht erlaubt!");
            }

        } else if (action.equals("pay")) {
            if (method.equals("POST")) {
                int paidOrders = orderController.payTable(tableNumber);

                send(exchange, 200, Map.of(
                        "tableNumber", tableNumber,
                        "paidOrders", paidOrders));

            } else {
                error(exchange, 405, "Methode nicht erlaubt!");
            }
        } else {
            error(exchange, 404, "Aktion nicht gefunden!");
        }
    }

    private void handleReservations(HttpExchange exchange, String method, String path) throws IOException, SQLException {
        String[] parts = path.split("/");

        if (parts.length == 3) {
            if (method.equals("GET")) {
                send(exchange, 200, reservationController.getAllReservations());
            } else if (method.equals("POST")) {
                ReservationDTO dto = read(exchange, ReservationDTO.class);

                send(exchange, 201, reservationController.createReservation(dto));
            } else {
                error(exchange, 405, "Methode nicht erlaubt!");
            }
        } else if (parts.length == 4 && parts[3].equals("availability")) {
            if (method.equals("GET")) {
                String query = exchange.getRequestURI().getQuery();

                if (query == null || !query.startsWith("dateTime=")) {
                    throw new IllegalArgumentException("Datum und Uhrzeit fehlen!");
                }
                String dateTimeText = query.substring(9);

                try {
                    LocalDateTime dateTime = LocalDateTime.parse(dateTimeText);
                    send(exchange, 200, reservationController.getTable(dateTime));
                } catch (DateTimeParseException e) {
                    error(exchange, 400, "Ungültiges Datum oder ungültige Uhrzeit!");
                }
            } else {
                error(exchange, 405, "Nicht erlaubt!");
            }
        } else if (parts.length == 4) {
            UUID id = UUID.fromString(parts[3]);

            if (method.equals("GET")) {
                send(exchange, 200, reservationController.getReservation(id));
            } else if (method.equals("PUT")) {
                ReservationDTO dto = read(exchange, ReservationDTO.class);
                send(exchange, 200, reservationController.updateReservation(id, dto));

            } else if (method.equals("DELETE")) {
                reservationController.cancelReservation(id);
                send(exchange, 200, Map.of("message", "Reservierung storniert!"));
            } else {
                error(exchange, 405, "Methode nicht erlaubt!");
            }
        } else if (parts.length == 5 && parts[4].equals("status")) {
            UUID id = UUID.fromString(parts[3]);
            if (method.equals("PUT")) {
                JsonNode body = read(exchange, JsonNode.class);
                if (body == null || !body.hasNonNull("status")) {
                    throw new IllegalArgumentException("Status fehlt!");
                }

                String statusText = body.get("status").asText();
                ReservationStatus status = ReservationStatus.valueOf(statusText);
                reservationController.changeStatus(id, status);

                send(exchange, 200, Map.of("message", "Status geändert!"));
            } else {
                error(exchange, 405, "Methode nicht erlaubt!");
            }
        } else if (parts.length == 5 && parts[4].equals("delete")) {
            UUID id = UUID.fromString(parts[3]);
            if (method.equals("DELETE")) {
                reservationController.deleteReservation(id);
                send(exchange, 200, Map.of("message", "Reservierung gelöscht!"));
            } else {
                error(exchange, 405, "Methode nicht erlaubt!");
            }
        } else {
            error(exchange, 404, "Adresse nicht gefunden!");
        }
    }

    private void handleIngredients(HttpExchange exchange, String method, String path) throws IOException, SQLException {
        String[] parts = path.split("/");

        if (parts.length == 3) {
            if (method.equals("GET")) {
                send(exchange, 200, ingredientController.getAllIngredients());
            } else if (method.equals("POST")) {
                IngredientDTO dto = read(exchange, IngredientDTO.class);
                send(exchange, 201, ingredientController.createIngredient(dto));
            } else {
                error(exchange, 405, "Methode nicht erlaubt!");
            }
            return;
        }

        if (parts.length > 5 || (parts.length == 5 && !parts[4].equals("restore"))) {
            error(exchange, 404, "Adresse nicht gefunden!");
            return;
        }

        UUID id;
        try {
            id = UUID.fromString(parts[3]);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Ungültige Zutaten-ID!");
        }

        if (parts.length == 5) {
            if (method.equals("PUT")) {
                send(exchange, 200, ingredientController.restoreIngredient(id));
            } else {
                error(exchange, 405, "Methode nicht erlaubt!");
            }
        } else if (method.equals("GET")) {
            send(exchange, 200, ingredientController.getIngredient(id));
        } else if (method.equals("PUT")) {
            IngredientDTO dto = read(exchange, IngredientDTO.class);
            send(exchange, 200, ingredientController.updateIngredient(id, dto));
        } else if (method.equals("DELETE")) {
            //DELETE archiviert nur, die Zutat bleibt in der Datenbank
            send(exchange, 200, ingredientController.archiveIngredient(id));
        } else {
            error(exchange, 405, "Methode nicht erlaubt!");
        }
    }

    private void handleRecipes(HttpExchange exchange, String method, String path) throws IOException, SQLException {
        String[] parts = path.split("/");

        if (parts.length != 4) {
            error(exchange, 404, "Adresse nicht gefunden!");
            return;
        }

        UUID productId;
        try {
            productId = UUID.fromString(parts[3]);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Ungültige Produkt-ID!");
        }

        if (method.equals("GET")) {
            send(exchange, 200, recipeController.getRecipe(productId));
        } else if (method.equals("PUT")) {
            RecipeDTO dto = read(exchange, RecipeDTO.class);
            send(exchange, 200, recipeController.saveRecipe(productId, dto));
        } else if (method.equals("DELETE")) {
            recipeController.deleteRecipe(productId);
            send(exchange, 200, Map.of("message", "Rezept gelöscht!"));
        } else {
            error(exchange, 405, "Methode nicht erlaubt!");
        }
    }

    private void handleRevenue(HttpExchange exchange, String method) throws IOException, SQLException {
        if (!method.equals("GET")) {
            error(exchange, 405, "Methode nicht erlaubt!");
            return;
        }

        String query = exchange.getRequestURI().getQuery();

        if (query == null || !query.startsWith("date=")) {
            error(exchange, 400, "Datum fehlt!");
            return;
        }

        String dateText = query.substring(5);
        LocalDate date;

        try {
            date = LocalDate.parse(dateText);
        } catch (DateTimeParseException e) {
            error(exchange, 400, "Ungültiges Datum!");
            return;
        }

        BigDecimal revenue = orderController.getDailyRevenue(date);

        send(exchange, 200, Map.of(
                "date", date.toString(),
                "revenue", revenue));
    }

}