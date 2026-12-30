package at.gastroflow.frontend.management;

import at.gastroflow.backend.dto.TableDTO;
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
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.time.format.DateTimeFormatter;

public class ReservationView {

    private final VBox content = new VBox(24);
    private final VBox reservationRows = new VBox(12);
    private final ReservationClient reservationClient = new ReservationClient();
    private final TextField searchField = new TextField();
    private final DatePicker dateFilter = new DatePicker();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final ComboBox<String> tableFilter = new ComboBox<>();
    private final ComboBox<String> timeFilter = new ComboBox<>();
    private final ComboBox<String> sortFilter = new ComboBox<>();
    private List<ReservationDTO> allReservations = new ArrayList<>();
    private final GridPane tableOverview = new GridPane();
    private final DatePicker overviewDate = new DatePicker();
    private final ComboBox<LocalTime> overviewTime = new ComboBox<>();


    private final Label totalReservationsLabel = new Label("0");
    private final Label expectedGuestsLabel = new Label("0");
    private final Label arrivedLabel = new Label("0");
    private final Label cancelledLabel = new Label("0");
    private final boolean management;

    public Node build() {
        return Ui.page(buildContent());
    }

    public ReservationView(boolean management) {
        this.management = management;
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
        searchField.setPromptText("Gastname suchen...");
        searchField.setPrefWidth(250);
        searchField.textProperty().addListener((observable, oldValue, newValue) -> filterReservations());

        dateFilter.setPromptText("Datum auswählen");
        dateFilter.setPrefWidth(180);
        dateFilter.setOnAction(e -> filterReservations());
        statusFilter.getItems().setAll(
                "Aktuelle Reservierungen",
                "Alle Status",
                "Bestätigt",
                "Erschienen",
                "Abgeschlossen",
                "Storniert",
                "Nicht erschienen"
        );

        statusFilter.setValue("Aktuelle Reservierungen");
        statusFilter.setPrefWidth(180);
        statusFilter.setOnAction(e -> filterReservations());

        tableFilter.getItems().clear();
        tableFilter.getItems().add("Alle Tische");
        for (int i = 1; i <= 12; i++) {
            tableFilter.getItems().add("Tisch " + i);
        }
        tableFilter.setValue("Alle Tische");
        tableFilter.setPrefWidth(140);
        tableFilter.setOnAction(e -> filterReservations());

        timeFilter.getItems().setAll(
                "Alle Zeiträume",
                "Vergangene",
                "Laufende",
                "Zukünftige"
        );
        timeFilter.setValue("Alle Zeiträume");
        timeFilter.setPrefWidth(160);
        timeFilter.setOnAction(e -> filterReservations());

        sortFilter.getItems().setAll(
                "Älteste zuerst",
                "Neueste zuerst"
        );
        sortFilter.setValue("Älteste zuerst");
        sortFilter.setPrefWidth(160);
        sortFilter.setOnAction(e -> filterReservations());

        Button resetButton = new Button("Filter zurücksetzen");
        resetButton.getStyleClass().add("secondary-button");
        resetButton.setOnAction(e -> {
            searchField.clear();
            dateFilter.setValue(null);
            statusFilter.setValue("Aktuelle Reservierungen");
            tableFilter.setValue("Alle Tische");
            timeFilter.setValue("Alle Zeiträume");
            sortFilter.setValue("Älteste zuerst");
            filterReservations();
        });

        HBox firstRow = new HBox(15);
        firstRow.setAlignment(Pos.CENTER_LEFT);

        firstRow.getChildren().addAll(
                searchField,
                dateFilter,
                statusFilter
        );

        HBox secondRow = new HBox(15);
        secondRow.setAlignment(Pos.CENTER_LEFT);
        secondRow.getChildren().addAll(
                tableFilter,
                timeFilter,
                sortFilter,
                resetButton
        );

        VBox filters = new VBox(12);
        filters.getChildren().addAll(firstRow, secondRow);

        content.getChildren().setAll(
                Ui.header(
                        "Reservierungen",
                        "Reservierungen und Tischbelegung verwalten",
                        refreshButton,
                        addButton
                ),
                Ui.panel("Tagesübersicht", createStatistics()),
                Ui.panel("Tischbelegung", createTableOverviewContent()),
                Ui.panel("Suche und Filter", filters),
                Ui.panel("Alle Reservierungen", reservationRows)
        );
        loadReservations();
    }

    private void loadReservations() {
        renderTableOverview();
        try {
            allReservations = reservationClient.getAllReservations();
            updateStatistics(allReservations);
            filterReservations();

        } catch (Exception e) {
            allReservations.clear();
            reservationRows.getChildren().clear();

            totalReservationsLabel.setText("-");
            expectedGuestsLabel.setText("-");
            arrivedLabel.setText("-");
            cancelledLabel.setText("-");

            reservationRows.getChildren().add(new Label("Reservierungen konnten nicht geladen werden."));
        }
    }

    private void filterReservations() {
        reservationRows.getChildren().clear();
        List<ReservationDTO> filteredReservations = new ArrayList<>();
        String searchText = searchField.getText().trim().toLowerCase();

        for (ReservationDTO reservation : allReservations) {
            boolean nameMatches = reservation.guestName.toLowerCase().contains(searchText);
            boolean dateMatches = true;

            if (dateFilter.getValue() != null) {
                dateMatches = reservation.startTime.toLocalDate().equals(dateFilter.getValue());
            }

            boolean statusMatches = matchesStatus(reservation);
            boolean tableMatches = matchesTable(reservation);
            boolean timeMatches = matchesTime(reservation);

            if (nameMatches && dateMatches && statusMatches && tableMatches && timeMatches) {
                filteredReservations.add(reservation);
            }

        }

        if ("Neueste zuerst".equals(sortFilter.getValue())) {
            Collections.reverse(filteredReservations);
        }
        if (filteredReservations.isEmpty()) {
            reservationRows.getChildren().add(new Label("Keine Reservierungen gefunden."));
        } else {
            reservationRows.getChildren().add(createTableHeader());
            for (ReservationDTO reservation : filteredReservations) {
                reservationRows.getChildren().add(createReservationRow(reservation));
            }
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
                + reservation.endTime.format(timeFormat), 120);
        Label status = createStatusLabel(reservation.status);
        MenuButton actions = createActions(reservation);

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

    private MenuButton createActions(ReservationDTO reservation) {
        MenuButton actions = new MenuButton("Verwalten");
        actions.getStyleClass().add("secondary-button");

        if (reservation.status.equals("BESTAETIGT")) {
            MenuItem edit = new MenuItem("Bearbeiten");
            edit.setOnAction(e -> editReservation(reservation));

            MenuItem cancel = new MenuItem("Stornieren");
            cancel.setOnAction(e -> cancelReservation(reservation));

            MenuItem arrived = new MenuItem("Erschienen");
            arrived.setOnAction(e -> markAsArrived(reservation));

            MenuItem noShow = new MenuItem("Nicht erschienen");
            noShow.setOnAction(e -> markAsNoShow(reservation));

            actions.getItems().addAll(
                    edit,
                    cancel,
                    arrived,
                    noShow
            );
        } else if (reservation.status.equals("ERSCHIENEN")) {
            MenuItem complete = new MenuItem("Abschließen");
            complete.setOnAction(e -> completeReservation(reservation));
            actions.getItems().add(complete);
        } else if (management && (reservation.status.equals("ABGESCHLOSSEN") || reservation.status.equals("STORNIERT") || reservation.status.equals("NICHT_ERSCHIENEN"))) {
            MenuItem delete = new MenuItem("Endgültig löschen");
            delete.setOnAction(e -> deleteReservation(reservation));
            actions.getItems().add(delete);
        } else {
            actions.setDisable(true);
        }
        return actions;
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
                createCell("Verwalten", 180)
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
        boolean isNew = existingReservation == null || existingReservation.id == null;
        Dialog<ButtonType> dialog = new Dialog<>();
        if (isNew) {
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
            if (tableNumber.getValue() == null) {
                capacityLabel.setText("Bitte Tisch auswählen");
                return;
            }

            try {
                List<TableDTO> tables = reservationClient.getTable(LocalDateTime.now());
                for (TableDTO table : tables) {
                    if (table.tableNumber == tableNumber.getValue()) {
                        capacityLabel.setText(table.capacity + " Plätze");
                        break;
                    }
                }
            } catch (Exception ex) {
                capacityLabel.setText("Kapazität nicht verfügbar");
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

            if (existingReservation.guests > 0) {
                guests.setText(String.valueOf(existingReservation.guests));
            }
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
        grid.add(capacityLabel, 2, 4);
        grid.add(new Label("Datum:"), 0, 5);
        grid.add(date, 1, 5);
        grid.add(new Label("Beginn:"), 0, 6);
        grid.add(startTime, 1, 6);
        grid.add(new Label("Ende:"), 0, 7);
        grid.add(endTime, 1, 7);
        grid.add(new Label("Anmerkungen:"), 0, 8);
        grid.add(notes, 1, 8);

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

                if (startTime.getValue() == null || endTime.getValue() == null) {
                    throw new IllegalArgumentException("Bitte eine Uhrzeit auswählen!");
                }

                ReservationDTO reservation = new ReservationDTO();
                reservation.guestName = guestName.getText();
                reservation.phone = phone.getText();
                reservation.email = email.getText();
                reservation.guests = Integer.parseInt(guests.getText());
                reservation.tableNumber = tableNumber.getValue();
                reservation.startTime = LocalDateTime.of(date.getValue(), startTime.getValue());
                reservation.endTime = LocalDateTime.of(date.getValue(), endTime.getValue());
                reservation.notes = notes.getText();

                if (isNew) {
                    reservationClient.saveReservation(reservation);
                } else {
                    reservation.id = existingReservation.id;
                    reservationClient.updateReservation(reservation);
                }
                loadReservations();

            } catch (NumberFormatException e) {
                showError("Bitte eine gültige Personenanzahl eingeben!");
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

    private void deleteReservation(ReservationDTO reservation) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Reservierung löschen");
        alert.setHeaderText("Reservierung endgültig löschen?");
        alert.setContentText("Die Reservierung von " + reservation.guestName + " wird gelöscht.");

        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                reservationClient.deleteReservation(reservation.id);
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

    private void completeReservation(ReservationDTO reservation) {
        try {
            reservationClient.changeStatus(reservation.id, "ABGESCHLOSSEN");
            loadReservations();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void markAsNoShow(ReservationDTO reservation) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Nicht erschienen");
        alert.setHeaderText("Sind die Gäste nicht erschienen?");
        alert.setContentText(
                "Reservierung von " + reservation.guestName
        );

        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                reservationClient.changeStatus(
                        reservation.id, "NICHT_ERSCHIENEN"
                );
                loadReservations();
            } catch (Exception e) {
                showError(e.getMessage());
            }
        }
    }

    private boolean matchesStatus(ReservationDTO reservation) {
        String selectedStatus = statusFilter.getValue();

        if (selectedStatus == null || selectedStatus.equals("Alle Status")) {
            return true;
        }
        if (selectedStatus.equals("Aktuelle Reservierungen")) {
            return reservation.status.equals("BESTAETIGT") || reservation.status.equals("ERSCHIENEN");
        }

        if (selectedStatus.equals("Bestätigt")) {
            return reservation.status.equals("BESTAETIGT");
        } else if (selectedStatus.equals("Erschienen")) {
            return reservation.status.equals("ERSCHIENEN");
        } else if (selectedStatus.equals("Abgeschlossen")) {
            return reservation.status.equals("ABGESCHLOSSEN");
        } else if (selectedStatus.equals("Storniert")) {
            return reservation.status.equals("STORNIERT");
        } else if (selectedStatus.equals("Nicht erschienen")) {
            return reservation.status.equals("NICHT_ERSCHIENEN");
        }

        return false;
    }

    private boolean matchesTable(ReservationDTO reservation) {
        String selectedTable = tableFilter.getValue();
        if (selectedTable == null || selectedTable.equals("Alle Tische")) {
            return true;
        }
        return selectedTable.equals("Tisch " + reservation.tableNumber);
    }

    private VBox createStatistic(String title, Label value) {
        Label titleLabel = new Label(title);
        value.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");
        VBox statistic = new VBox(8);
        statistic.setPadding(new Insets(15));
        statistic.setAlignment(Pos.CENTER_LEFT);
        statistic.getChildren().addAll(titleLabel, value);
        return statistic;
    }

    private HBox createStatistics() {
        HBox statistics = new HBox(20);
        statistics.getChildren().addAll(
                createStatistic("Reservierungen heute", totalReservationsLabel),
                createStatistic("Erwartete Gäste", expectedGuestsLabel),
                createStatistic("Erschienen", arrivedLabel),
                createStatistic("Storniert", cancelledLabel)
        );
        return statistics;
    }

    private void updateStatistics(List<ReservationDTO> reservations) {
        int totalReservations = 0;
        int expectedGuests = 0;
        int arrived = 0;
        int cancelled = 0;

        LocalDate today = LocalDate.now();
        for (ReservationDTO reservation : reservations) {
            if (reservation.startTime.toLocalDate().equals(today)) {
                totalReservations++;
                if (reservation.status.equals("BESTAETIGT")) {
                    expectedGuests += reservation.guests;
                } else if (reservation.status.equals("ERSCHIENEN")) {
                    arrived++;
                } else if (reservation.status.equals("STORNIERT")) {
                    cancelled++;
                }
            }
        }
        totalReservationsLabel.setText(String.valueOf(totalReservations));
        expectedGuestsLabel.setText(String.valueOf(expectedGuests));
        arrivedLabel.setText(String.valueOf(arrived));
        cancelledLabel.setText(String.valueOf(cancelled));
    }

    private boolean matchesTime(ReservationDTO reservation) {
        String selectedTime = timeFilter.getValue();
        LocalDateTime now = LocalDateTime.now();

        if (selectedTime == null || selectedTime.equals("Alle Zeiträume")) {
            return true;
        }

        if (selectedTime.equals("Vergangene")) {
            return !reservation.endTime.isAfter(now);
        } else if (selectedTime.equals("Laufende")) {
            return !reservation.startTime.isAfter(now) && reservation.endTime.isAfter(now);
        } else if (selectedTime.equals("Zukünftige")) {
            return reservation.startTime.isAfter(now);
        }
        return false;
    }

    private VBox createTableCard(TableDTO table) {
        Label name = new Label("Tisch " + table.tableNumber);
        name.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label capacity = new Label(table.capacity + " Plätze");
        Label status = new Label();

        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(15));
        card.setPrefSize(150, 110);

        String color = "white";
        if (table.status.equals("FREI")) {
            color = "#dcfce7";
            status.setText("Frei");
        } else if (table.status.equals("RESERVIERT")) {
            color = "#fef3c7";
            status.setText("Reserviert");
        } else if (table.status.equals("BELEGT")) {
            color = "#fee2e2";
            status.setText("Belegt");
        } else {
            status.setText("Unbekannt");
        }

        card.setStyle("-fx-background-color: " + color + ";"
                + "-fx-border-color: #d8dfe8;"
                + "-fx-background-radius: 8;"
                + "-fx-border-radius: 8;");

        card.getChildren().addAll(name, capacity, status);
        card.setStyle(card.getStyle() + "-fx-cursor: hand;");
        card.setOnMouseClicked(e -> {
            if (table.status.equals("FREI")) {
                addReservationForTable(table);
            } else {
                showTableDetails(table);
            }
        });
        return card;
    }

    private void addReservationForTable(TableDTO table) {
        ReservationDTO reservation = new ReservationDTO();
        reservation.tableNumber = table.tableNumber;
        reservation.startTime = LocalDateTime.of(overviewDate.getValue(), overviewTime.getValue());
        reservation.endTime = reservation.startTime.plusHours(2);
        showReservationDialog(reservation);
    }

    private void showTableDetails(TableDTO table) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Tischdetails");
        alert.setHeaderText("Tisch " + table.tableNumber);

        if (table.status.equals("FREI")) {
            alert.setContentText(
                    "Der Tisch ist frei.\n" + "Kapazität: " + table.capacity + " Plätze");
        } else {
            alert.setContentText(
                    "Name: " + table.guestName + "\n"
                            + "Personen: " + table.guests + "\n"
                            + "Beginn: " + table.startTime + "\n"
                            + "Ende: " + table.endTime + "\n"
                            + "Status: " + table.status);
        }
        alert.showAndWait();
    }

    private void renderTableOverview() {
        tableOverview.getChildren().clear();
        tableOverview.setHgap(15);
        tableOverview.setVgap(15);
        tableOverview.setAlignment(Pos.CENTER);

        if (overviewDate.getValue() == null || overviewTime.getValue() == null) {
            return;
        }
        try {
            LocalDateTime dateTime = LocalDateTime.of(overviewDate.getValue(), overviewTime.getValue());

            List<TableDTO> tables = reservationClient.getTable(dateTime);

            int column = 0;
            int row = 0;

            for (TableDTO table : tables) {
                VBox card = createTableCard(table);

                tableOverview.add(card, column, row);

                column++;
                if (column == 4) {
                    column = 0;
                    row++;
                }
            }
        } catch (Exception e) {
            Label error = new Label("Tischbelegung konnte nicht geladen werden!");
            tableOverview.add(error, 0, 0);
        }
    }

    private VBox createTableOverviewContent() {
        overviewDate.setValue(LocalDate.now());
        overviewDate.setPrefWidth(180);
        overviewTime.getItems().clear();

        for (int hour = 0; hour < 24; hour++) {
            for (int minute = 0; minute < 60; minute += 15) {
                overviewTime.getItems().add(
                        LocalTime.of(hour, minute)
                );
            }
        }
        overviewTime.setValue(LocalTime.of(18, 0));
        overviewTime.setPrefWidth(120);
        overviewDate.setOnAction(e -> renderTableOverview());
        overviewTime.setOnAction(e -> renderTableOverview());

        HBox selection = new HBox(15);
        selection.setAlignment(Pos.CENTER_LEFT);
        selection.getChildren().addAll(
                new Label("Datum:"),
                overviewDate,
                new Label("Uhrzeit:"),
                overviewTime
        );

        VBox overview = new VBox(20);
        overview.getChildren().addAll(selection, tableOverview);
        return overview;
    }
}
