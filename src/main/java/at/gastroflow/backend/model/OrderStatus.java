package at.gastroflow.backend.model;

public enum OrderStatus {

    NEU("Neu"),
    IN_ZUBEREITUNG("In Zubereitung"),
    FERTIG("Fertig"),
    SERVIERT("Serviert"),
    ABGESCHLOSSEN("Abgeschlossen"),
    STORNIERT("Storniert");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}