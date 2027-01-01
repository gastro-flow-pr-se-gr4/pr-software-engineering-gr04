package at.gastroflow.frontend.management;

import at.gastroflow.backend.dto.IngredientDTO;
import at.gastroflow.backend.dto.ProductDTO;
import at.gastroflow.backend.dto.RecipeDTO;
import at.gastroflow.backend.dto.RecipeItemDTO;
import at.gastroflow.backend.model.IngredientUnit;
import at.gastroflow.frontend.api.IngredientClient;
import at.gastroflow.frontend.api.RecipeClient;
import at.gastroflow.frontend.model.Quantity;
import javafx.event.ActionEvent;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RecipeDialog {

    private final IngredientClient ingredientClient = new IngredientClient();
    private final RecipeClient recipeClient = new RecipeClient();
    private final ProductDTO product;
    private final VBox rowBox = new VBox(8);
    private final List<RecipeRow> recipeRows = new ArrayList<>();
    private List<IngredientDTO> ingredients = new ArrayList<>();

    public RecipeDialog(ProductDTO product) {
        this.product = product;
    }

    public void show() {
        RecipeDTO recipe;

        try {
            ingredients = ingredientClient.getAllIngredients();
            recipe = recipeClient.getRecipe(product.getId());
        } catch (Exception e) {
            Ui.error(Ui.errorText(e));
            return;
        }

        if (recipe == null) {
            addRow(null);
        } else {
            for (RecipeItemDTO item : recipe.items) {
                addRow(item);
            }
        }

        openDialog(recipe != null);
    }

    private void openDialog(boolean recipeExists) {
        ButtonType save = new ButtonType("Speichern", ButtonBar.ButtonData.OK_DONE);
        ButtonType delete = new ButtonType("Rezept löschen", ButtonBar.ButtonData.LEFT);
        ButtonType cancel = new ButtonType("Abbrechen", ButtonBar.ButtonData.CANCEL_CLOSE);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Rezept");
        dialog.setHeaderText("Rezept für " + product.getName());
        dialog.getDialogPane().getButtonTypes().addAll(save, cancel);

        ScrollPane scroll = new ScrollPane(rowBox);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(260);
        scroll.getStyleClass().add("page-scroll");

        VBox content = new VBox(
                12,
                Ui.muted("Mengen für eine Portion, in der Einheit der Zutat."),
                scroll,
                Ui.secondary("+ Zutat", () -> addRow(null))
        );
        content.setPrefWidth(520);
        dialog.getDialogPane().setContent(content);
        Ui.styleDialog(dialog);

        onClick(dialog, save, this::saveRecipe);

        if (recipeExists) {
            dialog.getDialogPane().getButtonTypes().add(delete);
            onClick(dialog, delete, () -> recipeClient.deleteRecipe(product.getId()));
        }

        dialog.showAndWait();
    }

    private void onClick(Dialog<ButtonType> dialog, ButtonType type, Action action) {
        Button button = (Button) dialog.getDialogPane().lookupButton(type);

        button.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                action.run();
            } catch (Exception e) {
                event.consume();
                Ui.error(Ui.errorText(e));
            }
        });
    }

    private void addRow(RecipeItemDTO item) {
        RecipeRow row = new RecipeRow();
        recipeRows.add(row);
        rowBox.getChildren().add(row.box);

        if (item != null) {
            row.ingredientBox.setValue(findIngredient(item.ingredientId));
            row.amountField.setText(Quantity.format(item.amount));
        }
    }

    private void saveRecipe() throws Exception {
        RecipeDTO recipe = new RecipeDTO();
        recipe.productId = product.getId();
        recipe.items = new ArrayList<>();

        for (RecipeRow row : recipeRows) {
            IngredientDTO ingredient = row.ingredientBox.getValue();

            if (ingredient == null) {
                throw new IllegalArgumentException("Bitte in jeder Zeile eine Zutat auswählen.");
            }

            RecipeItemDTO item = new RecipeItemDTO();
            item.ingredientId = ingredient.id;
            item.amount = Quantity.parse(row.amountField.getText(), "Menge von " + ingredient.name);
            recipe.items.add(item);
        }

        recipeClient.saveRecipe(recipe);
    }

    private IngredientDTO findIngredient(UUID id) {
        for (IngredientDTO ingredient : ingredients) {
            if (ingredient.id.equals(id)) {
                return ingredient;
            }
        }
        return null;
    }

    private interface Action {
        void run() throws Exception;
    }

    private class RecipeRow {
        private final ComboBox<IngredientDTO> ingredientBox = new ComboBox<>();
        private final TextField amountField = new TextField();
        private final Label unitLabel = Ui.cell("", 45);
        private final HBox box;

        private RecipeRow() {
            for (IngredientDTO ingredient : ingredients) {
                if (!ingredient.archived) {
                    ingredientBox.getItems().add(ingredient);
                }
            }

            ingredientBox.setPromptText("Zutat wählen");
            ingredientBox.setPrefWidth(240);
            ingredientBox.setConverter(new IngredientConverter());
            ingredientBox.valueProperty().addListener((obs, oldValue, newValue) ->
                    unitLabel.setText(IngredientUnit.valueOf(newValue.unit).toString()));

            amountField.setPromptText("Menge");
            amountField.setPrefWidth(90);

            box = new HBox(10, ingredientBox, amountField, unitLabel, Ui.small("Entfernen", this::remove));
            box.setAlignment(Pos.CENTER_LEFT);
        }

        private void remove() {
            recipeRows.remove(this);
            rowBox.getChildren().remove(box);
        }
    }

    private static class IngredientConverter extends StringConverter<IngredientDTO> {
        @Override
        public String toString(IngredientDTO ingredient) {
            if (ingredient == null) {
                return "";
            }
            if (ingredient.archived) {
                return ingredient.name + " (archiviert)";
            }
            return ingredient.name;
        }

        @Override
        public IngredientDTO fromString(String text) {
            return null;
        }
    }
}
