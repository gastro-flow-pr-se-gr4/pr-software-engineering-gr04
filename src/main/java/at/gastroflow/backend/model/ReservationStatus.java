package at.gastroflow.backend.model;

public enum ReservationStatus {

    BESTAETIGT("Bestätigt"),
    ERSCHIENEN("Erschien"),
    ABGESCHLOSSEN("Abgeschlossen"),
    STORNIERT("Storniert"),
    NICHT_ERSCHIENEN("Nicht erschienen");

    private String value;
    ReservationStatus(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return this.value;
    }
}
