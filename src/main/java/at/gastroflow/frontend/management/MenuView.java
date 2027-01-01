package at.gastroflow.frontend.management;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import at.gastroflow.frontend.api.ProductClient;
import at.gastroflow.backend.dto.ProductDTO;
import java.util.List;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Alert;
import java.math.BigDecimal;
import javafx.scene.control.ComboBox;
import java.util.ArrayList;
import java.net.ConnectException;
import java.net.http.HttpTimeoutException;
import javafx.event.ActionEvent;

public class MenuView {

    private final VBox content = new VBox(24);
    private String search = "";
    private String selectedCategory = "Alle Produkte";
    private final ProductClient productClient = new ProductClient();
    private List<ProductDTO> products = new ArrayList<>();
    private boolean loadingFailed = false;
    private boolean firstLoad = true;
    private boolean loading = false;
    private VBox productRows;
    private Button productButton;

    public Node build() {
        render();
        return Ui.page(content);
    }

    private void render() {

        Button categoryButton = new Button("+ Kategorie");
        categoryButton.getStyleClass().add("secondary-button");
        categoryButton.setDisable(true);

        productButton = new Button("+ Produkt");
        productButton.setDisable(loading);
        productButton.getStyleClass().add("primary-button");
        productButton.setOnAction(event -> addProduct());

        HBox layout = new HBox(
                20,
                categoriesPanel(),
                productsPanel()
        );

        content.getChildren().setAll(
                Ui.header(
                        "Speisekarte",
                        "Produkte, Preise, Allergene, Rezepturen und Verfügbarkeit verwalten",
                        categoryButton,
                        productButton
                ),
                layout
        );
    }

    private VBox categoriesPanel() {

        VBox list = new VBox(4);

        list.getChildren().addAll(
                categoryRow("Alle Produkte"),
                categoryRow("Speisen"),
                categoryRow("Getränke"),
                categoryRow("Desserts")
        );

        VBox panel = Ui.panel("Kategorien", list);

        panel.setMinWidth(240);
        panel.setPrefWidth(240);

        return panel;
    }

    private HBox categoryRow(String text) {

        Label name = Ui.growCell(text);

        HBox row = new HBox(8, name);

        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("category-row");

        if (selectedCategory.equals(text)) {
            row.getStyleClass().add("category-active");
        }

        row.setOnMouseClicked(event -> {
            selectedCategory = text;
            render();
        });

        return row;
    }

    private VBox productsPanel() {

        TextField searchField = new TextField(search);

        searchField.setPromptText("Produkt suchen …");
        searchField.setPrefWidth(240);

        VBox rows = new VBox(12);
        productRows = rows;

        searchField.textProperty().addListener(
                (obs, oldText, newText) -> {
                    search = newText;
                    fillProductRows(rows);
                }
        );

        if (firstLoad) {
            firstLoad = false;
            loadProducts(rows);
        } else {
            fillProductRows(rows);
        }

        Button refreshButton = new Button("Aktualisieren");
        refreshButton.getStyleClass().add("secondary-button");

        refreshButton.setOnAction(event -> {
            loadProducts(rows);
        });

        HBox top = new HBox(12, searchField, refreshButton);
        top.setAlignment(Pos.CENTER_LEFT);

        VBox panel = Ui.panel(
                selectedCategory,

                top,

                Ui.headingRow(
                        Ui.cell("", 48),
                        Ui.growCell("PRODUKT"),
                        Ui.cell("PREIS", 72),
                        Ui.cell("PORTIONEN", 82),
                        Ui.cell("AKTIV", 70),
                        Ui.cell("", 230)
                ),

                rows
        );

        HBox.setHgrow(panel, Priority.ALWAYS);

        panel.setMaxWidth(Double.MAX_VALUE);

        return panel;
    }

    private void fillProductRows(VBox rows) {

        rows.getChildren().clear();

        if (loading) {
            rows.getChildren().add(
                    Ui.muted("Produkte werden geladen...")
            );
            return;
        }

        if (loadingFailed) {
            rows.getChildren().add(
                    Ui.muted("Produkte konnten nicht geladen werden.")
            );
            return;
        }

        for (ProductDTO product : products) {

            if (!selectedCategory.equals("Alle Produkte")
                    && !selectedCategory.equals(product.getCategory())) {
                continue;
            }

            if (!product.getName().toLowerCase().contains(search.toLowerCase())) {
                continue;
            }

            String status;

            if (product.isAvailable()) {
                status = "Ja";
            } else {
                status = "Nein";
            }

            Button editButton = new Button("Bearbeiten");
            editButton.getStyleClass().add("small-button");
            editButton.setOnAction(event -> editProduct(product));

            Button recipeButton = new Button("Rezept");
            recipeButton.getStyleClass().add("small-button");
            recipeButton.setOnAction(event -> new RecipeDialog(product).show());

            Button deleteButton = new Button("Löschen");
            deleteButton.getStyleClass().add("small-button");
            deleteButton.setOnAction(event -> deleteProduct(product));

            HBox row = new HBox(8,
                    Ui.cell("", 48),
                    Ui.growCell(product.getName()),
                    Ui.cell(product.getPrice() + " €", 72),
                    Ui.cell("–", 82),
                    Ui.cell(status, 70),
                    recipeButton,
                    editButton,
                    deleteButton
            );

            row.setAlignment(Pos.CENTER_LEFT);

            rows.getChildren().add(row);
        }

        if (rows.getChildren().isEmpty()) {
            rows.getChildren().add(
                    Ui.muted("Keine Produkte vorhanden.")
            );
        }
    }

    private void addProduct() {

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Neues Produkt");

        TextField nameField = new TextField();
        TextField priceField = new TextField();
        TextField descriptionField = new TextField();

        ComboBox<String> categoryBox = new ComboBox<>();

        categoryBox.getItems().addAll(
                "Speisen",
                "Getränke",
                "Desserts"
        );

        categoryBox.setValue("Speisen");

        CheckBox availableBox = new CheckBox("Verfügbar");
        availableBox.setSelected(true);

        VBox fields = new VBox(10);

        fields.getChildren().addAll(
                new Label("Produktname"),
                nameField,
                new Label("Preis"),
                priceField,
                new Label("Beschreibung"),
                descriptionField,
                new Label("Kategorie"),
                categoryBox,
                availableBox
        );

        dialog.getDialogPane().setContent(fields);

        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK,
                ButtonType.CANCEL
        );

        Button okButton = (Button) dialog.getDialogPane()
                .lookupButton(ButtonType.OK);

        okButton.addEventFilter(ActionEvent.ACTION, event -> {

            if (!checkInput(nameField.getText(), priceField.getText())) {
                event.consume();
                return;
            }

            try {
                String name = nameField.getText();

                BigDecimal price = new BigDecimal(
                        priceField.getText().replace(",", "."));

                String description = descriptionField.getText();
                boolean available = availableBox.isSelected();
                String category = categoryBox.getValue();

                ProductDTO product = new ProductDTO(
                        null,
                        name,
                        price,
                        description,
                        available,
                        category
                );

                productClient.saveProduct(product);

                search = "";
                selectedCategory = category;
                firstLoad = true;
                render();

            } catch (Exception e) {
                event.consume();
                showError(e);
            }
        });

        dialog.showAndWait();

    }

    private void editProduct(ProductDTO product) {

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Produkt bearbeiten");

        TextField nameField = new TextField(product.getName());
        TextField priceField = new TextField(product.getPrice().toString());
        TextField descriptionField = new TextField(product.getDescription());

        ComboBox<String> categoryBox = new ComboBox<>();

        categoryBox.getItems().addAll(
                "Speisen",
                "Getränke",
                "Desserts"
        );

        categoryBox.setValue(product.getCategory());

        CheckBox availableBox = new CheckBox("Verfügbar");
        availableBox.setSelected(product.isAvailable());

        VBox fields = new VBox(10);

        fields.getChildren().addAll(
                new Label("Produktname"),
                nameField,
                new Label("Preis"),
                priceField,
                new Label("Beschreibung"),
                descriptionField,
                new Label("Kategorie"),
                categoryBox,
                availableBox
        );

        dialog.getDialogPane().setContent(fields);

        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK,
                ButtonType.CANCEL
        );

        Button okButton = (Button) dialog.getDialogPane()
                .lookupButton(ButtonType.OK);

        okButton.addEventFilter(ActionEvent.ACTION, event -> {

            if (!checkInput(nameField.getText(), priceField.getText())) {
                event.consume();
                return;
            }

            try {
                String name = nameField.getText();

                BigDecimal price = new BigDecimal(
                        priceField.getText().replace(",", "."));

                String description = descriptionField.getText();
                boolean available = availableBox.isSelected();
                String category = categoryBox.getValue();

                ProductDTO updatedProduct = new ProductDTO(
                        product.getId(),
                        name,
                        price,
                        description,
                        available,
                        category
                );

                productClient.updateProduct(updatedProduct);
                firstLoad = true;
                render();
            } catch (Exception e) {
                event.consume();
                showError(e);
            }
        });
        dialog.showAndWait();
    }

    private void deleteProduct(ProductDTO product) {

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Produkt löschen");
        confirmation.setHeaderText("Produkt wirklich löschen?");
        confirmation.setContentText(product.getName());

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {

            try {
                productClient.deleteProduct(product.getId());

                firstLoad = true;
                render();

            } catch (Exception e) {
                showError(e);
            }
        }
    }

    private void loadProducts(VBox rows) {

        if (loading) {
            fillProductRows(rows);
            return;
        }

        loading = true;
        productButton.setDisable(true);
        fillProductRows(rows);

        Thread thread = new Thread(() -> {
            try {
                List<ProductDTO> loadedProducts = productClient.getAllProducts();

                Platform.runLater(() -> {
                    products = loadedProducts;
                    loadingFailed = false;
                    loading = false;
                    productButton.setDisable(false);
                    fillProductRows(productRows);
                });

            } catch (Exception e) {
                if (e instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                }

                Platform.runLater(() -> {
                    products = new ArrayList<>();
                    loadingFailed = true;
                    loading = false;
                    productButton.setDisable(false);
                    fillProductRows(productRows);
                });
            }
        });

        thread.setDaemon(true);
        thread.start();
    }

    private void showError(Exception e) {

        String message;

        if (e instanceof ConnectException) {
            message = "Das Backend ist nicht erreichbar.";
        } else if (e instanceof HttpTimeoutException) {
            message = "Der Server antwortet nicht rechtzeitig.";
        } else if (e instanceof InterruptedException) {
            Thread.currentThread().interrupt();
            message = "Die Anfrage wurde unterbrochen.";
        } else if (e.getMessage() == null || e.getMessage().isBlank()) {
            message = "Ein unbekannter Fehler ist aufgetreten.";
        } else {
            message = e.getMessage();
        }

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Fehler");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private boolean checkInput(String name, String priceText) {
        if (name.isBlank()) {
            showMessage("Bitte einen Produktnamen eingeben!");
            return false;
        }

        if (name.length() > 50) {
            showMessage("Der Produktname darf maximal 50 Zeichen enthalten!");
            return false;
        }

        try {
            BigDecimal price = new BigDecimal(priceText.replace(",", "."));
            if (price.compareTo(new BigDecimal("99999999.99")) > 0) {
                showMessage("Der Preis ist zu hoch!");
                return false;
            }
            if (price.stripTrailingZeros().scale() > 2) {
                showMessage("Der Preis darf maximal zwei Nachkommastellen haben!");
                return false;
            }
        } catch (NumberFormatException e) {
            showMessage("Bitte einen gültigen Preis eingeben!");
            return false;
        }

        return true;
    }

    private void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Fehler");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
