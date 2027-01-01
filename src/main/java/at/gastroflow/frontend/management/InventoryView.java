package at.gastroflow.frontend.management;

import at.gastroflow.backend.dto.IngredientDTO;
import at.gastroflow.backend.model.IngredientUnit;
import at.gastroflow.frontend.api.IngredientClient;
import at.gastroflow.frontend.model.Quantity;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

public class InventoryView {

    private static final String ALL = "Alle";
    private static final String WARNINGS = "Nur Warnungen";
    private static final String ARCHIVED = "Archiviert";
    private static final String ALL_CATEGORIES = "Alle Kategorien";

    private static final String OK = "Ausreichend";
    private static final String LOW = "Niedrig";
    private static final String EMPTY = "Leer";

    private final VBox content = new VBox(24);
    private final VBox rows = new VBox();
    private final IngredientClient ingredientClient = new IngredientClient();

    private List<IngredientDTO> ingredients = new ArrayList<>();
    private String message = "";
    private String filter = ALL;
    private String category = ALL_CATEGORIES;
    private String search = "";

    public Node build() {
        loadIngredients();
        return Ui.page(content);
    }

    private void loadIngredients() {
        message = "Zutaten werden geladen …";
        render();

        Thread thread = new Thread(() -> {
            try {
                List<IngredientDTO> loadedIngredients = ingredientClient.getAllIngredients();
                Platform.runLater(() -> showIngredients(loadedIngredients, ""));
            } catch (Exception e) {
                Platform.runLater(() -> showIngredients(new ArrayList<>(),
                        "Zutaten konnten nicht geladen werden. Läuft das Backend?"));
            }
        });

        thread.setDaemon(true);
        thread.start();
    }

    private void showIngredients(List<IngredientDTO> loadedIngredients, String newMessage) {
        ingredients = loadedIngredients;
        message = newMessage;

        if (!getCategories().contains(category)) {
            category = ALL_CATEGORIES;
        }
        render();
    }

    private void render() {
        content.getChildren().setAll(
                Ui.header(
                        "Bestand & Lager",
                        "Zutaten, Lagerbestände und Warnungen",
                        Ui.secondary("Aktualisieren", this::loadIngredients),
                        Ui.primary("+ Zutat", this::addIngredient)
                ),

                Ui.cards(
                        Ui.statCard("ZUTATEN", String.valueOf(count(OK) + count(LOW) + count(EMPTY)),
                                "Ohne archivierte Zutaten"),
                        Ui.statCard("AUSREICHEND", String.valueOf(count(OK)),
                                "Mindestbestand erreicht"),
                        Ui.statCard("NIEDRIGER BESTAND", String.valueOf(count(LOW)),
                                "Bald nachbestellen"),
                        Ui.statCard("LEER", String.valueOf(count(EMPTY)),
                                "Nichts mehr da")
                ),

                stockPanel()
        );
    }

    private Node stockPanel() {
        ComboBox<String> categoryBox = new ComboBox<>(
                FXCollections.observableArrayList(getCategories()));
        categoryBox.setValue(category);
        categoryBox.setOnAction(event -> {
            category = categoryBox.getValue();
            fillRows();
        });

        TextField searchField = new TextField(search);
        searchField.setPromptText("Zutat suchen …");
        searchField.setPrefWidth(200);
        searchField.textProperty().addListener((obs, oldText, newText) -> {
            search = newText;
            fillRows();
        });

        HBox toolbar = new HBox(
                12,
                Ui.segment(List.of(ALL, WARNINGS, ARCHIVED), filter, option -> {
                    filter = option;
                    render();
                }),
                Ui.spacer(),
                categoryBox,
                searchField
        );
        toolbar.setAlignment(Pos.CENTER_LEFT);

        fillRows();

        return Ui.panel(
                "Lagerübersicht",
                toolbar,
                Ui.headingRow(
                        Ui.growCell("ZUTAT"),
                        Ui.cell("KATEGORIE", 120),
                        Ui.cell("BESTAND", 100),
                        Ui.cell("MINDESTBEST.", 100),
                        Ui.cell("STATUS", 110),
                        Ui.cell("AKTUALISIERT", 90),
                        Ui.cell("AKTIONEN", 190)
                ),
                rows
        );
    }

    private void fillRows() {
        rows.getChildren().clear();

        for (IngredientDTO ingredient : ingredients) {
            if (isVisible(ingredient)) {
                rows.getChildren().add(ingredientRow(ingredient));
            }
        }

        if (!message.isEmpty()) {
            rows.getChildren().add(Ui.muted(message));
        } else if (rows.getChildren().isEmpty()) {
            rows.getChildren().add(Ui.muted("Keine Zutaten gefunden."));
        }
    }

    private boolean isVisible(IngredientDTO ingredient) {
        if (ingredient.archived != filter.equals(ARCHIVED)) {
            return false;
        }
        if (filter.equals(WARNINGS) && getStatus(ingredient).equals(OK)) {
            return false;
        }
        if (!category.equals(ALL_CATEGORIES) && !category.equals(ingredient.category)) {
            return false;
        }
        return ingredient.name.toLowerCase().contains(search.trim().toLowerCase());
    }

    private Node ingredientRow(IngredientDTO ingredient) {
        String unit = " " + IngredientUnit.valueOf(ingredient.unit);

        return Ui.row(
                Ui.growCell(ingredient.name),
                Ui.cell(ingredient.category, 120),
                Ui.cell(Quantity.format(ingredient.stock) + unit, 100),
                Ui.cell(Quantity.format(ingredient.minStock) + unit, 100),
                Ui.cellBox(statusBadge(ingredient), 110),
                Ui.cell(ingredient.updatedAt.format(Ui.DATE), 90),
                Ui.cellBox(actions(ingredient), 190)
        );
    }

    private Node actions(IngredientDTO ingredient) {
        if (ingredient.archived) {
            return Ui.small("Wiederherstellen", () -> restoreIngredient(ingredient));
        }
        return new HBox(
                8,
                Ui.small("Bearbeiten", () -> editIngredient(ingredient)),
                Ui.small("Archivieren", () -> archiveIngredient(ingredient))
        );
    }

    private void addIngredient() {
        openDialog(null);
    }

    private void editIngredient(IngredientDTO ingredient) {
        try {
            openDialog(ingredientClient.getIngredient(ingredient.id));
        } catch (Exception e) {
            Ui.error(Ui.errorText(e));
        }
    }

    private void openDialog(IngredientDTO ingredient) {
        List<String> categories = getCategories();
        categories.remove(ALL_CATEGORIES);

        if (new IngredientDialog(ingredient, categories).show()) {
            loadIngredients();
        }
    }

    private void archiveIngredient(IngredientDTO ingredient) {
        if (!Ui.confirm("Möchtest du „" + ingredient.name + "“ archivieren?", "Archivieren")) {
            return;
        }

        try {
            ingredientClient.archiveIngredient(ingredient.id);
            loadIngredients();
        } catch (Exception e) {
            Ui.error(Ui.errorText(e));
        }
    }

    private void restoreIngredient(IngredientDTO ingredient) {
        try {
            ingredientClient.restoreIngredient(ingredient.id);
            loadIngredients();
        } catch (Exception e) {
            Ui.error(Ui.errorText(e));
        }
    }

    private Label statusBadge(IngredientDTO ingredient) {
        if (ingredient.archived) {
            return Ui.badge("Archiviert", "gray");
        }

        String status = getStatus(ingredient);

        if (status.equals(EMPTY)) {
            return Ui.badge(status, "red");
        }
        if (status.equals(LOW)) {
            return Ui.badge(status, "orange");
        }
        return Ui.badge(status, "green");
    }

    private String getStatus(IngredientDTO ingredient) {
        if (ingredient.stock.compareTo(BigDecimal.ZERO) == 0) {
            return EMPTY;
        }
        if (ingredient.stock.compareTo(ingredient.minStock) < 0) {
            return LOW;
        }
        return OK;
    }

    private int count(String status) {
        int count = 0;

        for (IngredientDTO ingredient : ingredients) {
            if (!ingredient.archived && getStatus(ingredient).equals(status)) {
                count++;
            }
        }
        return count;
    }

    private List<String> getCategories() {
        TreeSet<String> names = new TreeSet<>();

        for (IngredientDTO ingredient : ingredients) {
            names.add(ingredient.category);
        }

        List<String> categories = new ArrayList<>();
        categories.add(ALL_CATEGORIES);
        categories.addAll(names);
        return categories;
    }
}
