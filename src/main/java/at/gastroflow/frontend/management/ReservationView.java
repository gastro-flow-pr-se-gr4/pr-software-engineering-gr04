package at.gastroflow.frontend.management;

import at.gastroflow.frontend.api.ReservationClient;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import at.gastroflow.backend.dto.ReservationDTO;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

import java.util.List;
import java.time.format.DateTimeFormatter;

public class ReservationView {

    private final VBox content = new VBox(24);
    private final VBox reservationRows = new VBox(12);
    private final ReservationClient reservationClient = new ReservationClient();

    public Node build() {
        return Ui.page(buildContent());
    }

    public VBox buildContent() {
        render();
        return content;
    }

    private void render() {
        Button refreshButton = new Button("Aktualisieren");
        refreshButton.setOnAction(e -> loadReservations());
        refreshButton.getStyleClass().add("secondary-button");

        Button addButton = new Button("+ Reservierung");
        addButton.getStyleClass().add("primary-button");
        addButton.setDisable(true);

        content.getChildren().setAll(
                Ui.header(
                        "Reservierungen",
                        "Reservierungen und Tischbelegung verwalten",
                        refreshButton,
                        addButton
                ),
                Ui.panel(
                        "Alle Reservierungen",
                        reservationRows
                )
        );
        loadReservations();
    }

    private void loadReservations() {
        reservationRows.getChildren().clear();

        try {
            List<ReservationDTO> reservations = reservationClient.getAllReservations();
            if (reservations.isEmpty()) {
                reservationRows.getChildren().add(
                        new Label("Keine Reservierungen vorhanden.")
                );
            } else {
                reservationRows.getChildren().add(createTableHeader());
                for (ReservationDTO reservation : reservations) {
                    reservationRows.getChildren().add(createReservationRow(reservation)
                    );
                }
            }
        } catch (Exception e) {
            reservationRows.getChildren().add(new Label("Reservierungen konnten nicht geladen werden.")
            );
        }
    }

    private HBox createReservationRow(ReservationDTO reservation) {
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm");
        Label name = createCell(reservation.guestName, 150);
        Label table = createCell("Tisch " + reservation.tableNumber, 70);
        Label guests = createCell(String.valueOf(reservation.guests), 90);
        Label date = createCell(reservation.startTime.format(dateFormat), 100);
        Label time = createCell(reservation.startTime.format(timeFormat)
                + " - "
                + reservation.endTime.format(timeFormat), 120
        );
        Label status = createStatusLabel(reservation.status);

        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("reservation-row");
        row.getChildren().addAll(
                name,
                table,
                guests,
                date,
                time,
                status
        );
        return row;
    }

    private Label createCell(String text, double width) {
        Label label = new Label(text);
        label.setPrefWidth(width);
        label.setMinWidth(width);
        return label;
    }

    private HBox createTableHeader() {
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getChildren().addAll(
                createCell("Gastname", 150),
                createCell("Tisch", 70),
                createCell("Personen", 90),
                createCell("Datum", 100),
                createCell("Uhrzeit", 120),
                createCell("Status", 150)
        );
        header.setStyle("-fx-font-weight: bold;");
        return header;
    }

    private Label createStatusLabel(String status) {
        Label label = createCell(status, 150);

        if (status.equals("BESTAETIGT")) {
            label.setText("Bestätigt");
            label.getStyleClass().add("reservation-confirmed");
        } else if (status.equals("ERSCHIENEN")) {
            label.setText("Erschienen");
            label.getStyleClass().add("reservation-arrived");
        } else if (status.equals("ABGESCHLOSSEN")) {
            label.setText("Abgeschlossen");
            label.getStyleClass().add("reservation-completed");
        } else if (status.equals("STORNIERT")) {
            label.setText("Storniert");
            label.getStyleClass().add("reservation-cancelled");
        } else if (status.equals("NICHT_ERSCHIENEN")) {
            label.setText("Nicht erschienen");
            label.getStyleClass().add("reservation-no-show");
        }
        return label;
    }
}
