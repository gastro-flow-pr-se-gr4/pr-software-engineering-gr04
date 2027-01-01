package at.gastroflow.frontend.management;

import at.gastroflow.backend.dto.IngredientDTO;
import at.gastroflow.backend.model.IngredientUnit;
import at.gastroflow.frontend.api.IngredientClient;
import at.gastroflow.frontend.model.Quantity;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.List;

public class IngredientDialog {

    private final IngredientClient ingredientClient = new IngredientClient();
    private final IngredientDTO ingredient;
    private final TextField nameField = new TextField();
    private final ComboBox<String> categoryBox = new ComboBox<>();
    private final ComboBox<IngredientUnit> unitBox = new ComboBox<>();
    private final TextField stockField = new TextField("0");
    private final TextField minStockField = new TextField("0");

    public IngredientDialog(IngredientDTO ingredient, List<String> categories) {
        this.ingredient = ingredient;

        categoryBox.getItems().addAll(categories);
        categoryBox.setEditable(true);
        categoryBox.setPromptText("z. B. Gemüse");
        unitBox.getItems().addAll(IngredientUnit.values());
        unitBox.setValue(IngredientUnit.KG);

        if (ingredient != null) {
            nameField.setText(ingredient.name);
            categoryBox.setValue(ingredient.category);
            unitBox.setValue(IngredientUnit.valueOf(ingredient.unit));
            stockField.setText(Quantity.format(ingredient.stock));
            minStockField.setText(Quantity.format(ingredient.minStock));
        }
    }

    public boolean show() {
        ButtonType save = new ButtonType("Speichern", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType("Abbrechen", ButtonBar.ButtonData.CANCEL_CLOSE);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(ingredient == null ? "Neue Zutat" : "Zutat bearbeiten");
        dialog.getDialogPane().getButtonTypes().addAll(save, cancel);

        VBox fields = new VBox(
                10,
                new Label("Name"), nameField,
                new Label("Kategorie"), categoryBox,
                new Label("Einheit"), unitBox,
                new Label("Bestand"), stockField,
                new Label("Mindestbestand"), minStockField
        );
        fields.setPrefWidth(360);
        categoryBox.setMaxWidth(Double.MAX_VALUE);
        dialog.getDialogPane().setContent(fields);
        Ui.styleDialog(dialog);

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(save);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                saveIngredient();
            } catch (Exception e) {
                event.consume();
                Ui.error(Ui.errorText(e));
            }
        });

        return dialog.showAndWait().orElse(cancel) == save;
    }

    private void saveIngredient() throws Exception {
        IngredientDTO dto = new IngredientDTO();
        dto.name = nameField.getText().trim();
        dto.category = categoryBox.getEditor().getText().trim();
        dto.unit = unitBox.getValue().name();
        dto.stock = Quantity.parse(stockField.getText(), "Bestand");
        dto.minStock = Quantity.parse(minStockField.getText(), "Mindestbestand");

        if (ingredient == null) {
            ingredientClient.saveIngredient(dto);
        } else {
            dto.id = ingredient.id;
            ingredientClient.updateIngredient(dto);
        }
    }
}
