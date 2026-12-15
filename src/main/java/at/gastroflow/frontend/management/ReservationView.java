package at.gastroflow.frontend.management;

import at.gastroflow.frontend.api.ReservationClient;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import at.gastroflow.backend.dto.ReservationDTO;
import javafx.scene.layout.HBox;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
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
        addButton.setOnAction(e -> addReservation());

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
        Button editButton = new Button("Bearbeiten");
        editButton.getStyleClass().add("secondary-button");
        if (!reservation.status.equals("BESTAETIGT")) {
            editButton.setDisable(true);
        }
        editButton.setOnAction(e -> editReservation(reservation));
        Button cancelButton = new Button("Stornieren");
        cancelButton.getStyleClass().add("secondary-button");
        if (!reservation.status.equals("BESTAETIGT")) {
            cancelButton.setDisable(true);
        }

        cancelButton.setOnAction(e -> cancelReservation(reservation));
        Button arrivedButton = new Button("Erschienen");
        arrivedButton.getStyleClass().add("secondary-button");
        if (!reservation.status.equals("BESTAETIGT")) {
            arrivedButton.setDisable(true);
        }
        arrivedButton.setOnAction(e -> markAsArrived(reservation));
        HBox actions = new HBox(10);
        actions.getChildren().addAll(
                editButton,
                cancelButton,
                arrivedButton
        );

        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("reservation-row");
        row.getChildren().addAll(
                name,
                table,
                guests,
                date,
                time,
                status,
                actions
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
                createCell("Status", 150),
                createCell("Aktionen", 180)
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

    private void showReservationDialog(ReservationDTO existingReservation) {
        Dialog<ButtonType> dialog = new Dialog<>();
        if (existingReservation == null) {
            dialog.setTitle("Neue Reservierung");
            dialog.setHeaderText("Reservierungsdaten eingeben");
        } else {
            dialog.setTitle("Reservierung bearbeiten");
            dialog.setHeaderText("Reservierungsdaten ändern");
        }

        TextField guestName = new TextField();
        TextField phone = new TextField();
        TextField email = new TextField();
        TextField guests = new TextField();
        ComboBox<Integer> tableNumber = new ComboBox<>();

        for (int i = 1; i <= 12; i++) {
            tableNumber.getItems().add(i);
        }

        Label capacityLabel = new Label("Bitte Tisch auswählen");
        tableNumber.setOnAction(e -> {
            int table = tableNumber.getValue();
            if (table <= 6) {
                capacityLabel.setText("4 Sitzplätze");
            } else if (table <= 10) {
                capacityLabel.setText("6 Sitzplätze");
            } else {
                capacityLabel.setText("8 Sitzplätze");
            }
        });

        DatePicker date = new DatePicker(LocalDate.now());
        ComboBox<LocalTime> startTime = new ComboBox<>();
        ComboBox<LocalTime> endTime = new ComboBox<>();
        for (int hour = 0; hour < 24; hour++) {
            for (int minute = 0; minute < 60; minute += 15) {
                LocalTime time = LocalTime.of(hour, minute);
                startTime.getItems().add(time);
                endTime.getItems().add(time);
            }
        }
        startTime.setValue(LocalTime.of(18, 0));
        endTime.setValue(LocalTime.of(20, 0));
        TextArea notes = new TextArea();
        notes.setPrefRowCount(3);
        if (existingReservation != null) {
            guestName.setText(existingReservation.guestName);
            phone.setText(existingReservation.phone);
            email.setText(existingReservation.email);
            guests.setText(String.valueOf(existingReservation.guests));
            tableNumber.setValue(existingReservation.tableNumber);
            date.setValue(existingReservation.startTime.toLocalDate());
            startTime.setValue(existingReservation.startTime.toLocalTime());
            endTime.setValue(existingReservation.endTime.toLocalTime());
            notes.setText(existingReservation.notes);
        }

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        grid.add(new Label("Gastname:"), 0, 0);
        grid.add(guestName, 1, 0);
        grid.add(new Label("Telefon:"), 0, 1);
        grid.add(phone, 1, 1);
        grid.add(new Label("E-Mail:"), 0, 2);
        grid.add(email, 1, 2);
        grid.add(new Label("Personen:"), 0, 3);
        grid.add(guests, 1, 3);
        grid.add(new Label("Tisch:"), 0, 4);
        grid.add(tableNumber, 1, 4);
        grid.add(new Label("Datum:"), 0, 5);
        grid.add(date, 1, 5);
        grid.add(new Label("Beginn:"), 0, 6);
        grid.add(startTime, 1, 6);
        grid.add(new Label("Ende:"), 0, 7);
        grid.add(endTime, 1, 7);
        grid.add(new Label("Anmerkungen:"), 0, 8);
        grid.add(notes, 1, 8);
        grid.add(new Label("Tisch:"), 0, 4);
        grid.add(tableNumber, 1, 4);
        grid.add(capacityLabel, 2, 4);
        dialog.getDialogPane().setContent(grid);

        ButtonType saveButton = new ButtonType("Speichern", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton,
                ButtonType.CANCEL
        );

        Button save = (Button) dialog.getDialogPane().lookupButton(saveButton);
        save.addEventFilter(ActionEvent.ACTION, event -> {

            try {
                if (tableNumber.getValue() == null) {
                    throw new IllegalArgumentException("Bitte einen Tisch auswählen!");
                }

                if (date.getValue() == null) {
                    throw new IllegalArgumentException("Bitte ein Datum auswählen!");
                }

                ReservationDTO reservation = new ReservationDTO();

                reservation.guestName = guestName.getText();
                reservation.phone = phone.getText();
                reservation.email = email.getText();
                reservation.guests = Integer.parseInt(guests.getText());
                reservation.tableNumber = tableNumber.getValue();

                reservation.startTime = LocalDateTime.of(
                        date.getValue(),
                        startTime.getValue()
                );
                reservation.endTime = LocalDateTime.of(
                        date.getValue(),
                        endTime.getValue()
                );

                reservation.notes = notes.getText();
                if (existingReservation == null) {
                    reservationClient.saveReservation(reservation);
                } else {
                    reservation.id = existingReservation.id;
                    reservationClient.updateReservation(reservation);
                }
                loadReservations();

            } catch (NumberFormatException e) {
                showError("Bitte eine gültige Personenanzahl eingeben!");
                event.consume();
            } catch (DateTimeParseException e) {
                showError("Bitte die Uhrzeit im Format HH:mm eingeben!");
                event.consume();
            } catch (Exception e) {
                showError(e.getMessage());
                event.consume();
            }
        });
        dialog.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Fehler");
        alert.setHeaderText("Aktion konnte nicht durchgeführt werden");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void addReservation() {
        showReservationDialog(null);
    }

    private void editReservation(ReservationDTO reservation) {
        showReservationDialog(reservation);
    }

    private void cancelReservation(ReservationDTO reservation) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Reservierung stornieren");
        alert.setHeaderText("Reservierung wirklich stornieren?");
        alert.setContentText("Die Reservierung von " + reservation.guestName + " wird storniert.");

        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                reservationClient.cancelReservation(reservation.id);
                loadReservations();
            } catch (Exception e) {
                showError(e.getMessage());
            }
        }
    }

    private void markAsArrived(ReservationDTO reservation) {
        try {
            reservationClient.changeStatus(reservation.id, "ERSCHIENEN");
            loadReservations();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }
}
