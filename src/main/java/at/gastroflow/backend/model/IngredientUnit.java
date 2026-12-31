package at.gastroflow.backend.model;

public enum IngredientUnit {

    G("g"),
    KG("kg"),
    ML("ml"),
    L("l"),
    STUECK("Stück");

    private final String value;

    IngredientUnit(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return this.value;
    }
}
