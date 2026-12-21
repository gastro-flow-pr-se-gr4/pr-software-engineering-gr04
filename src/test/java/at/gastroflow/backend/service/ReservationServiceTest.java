package at.gastroflow.backend.service;

import at.gastroflow.backend.model.Reservation;
import at.gastroflow.backend.model.ReservationStatus;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class ReservationServiceTest {

    private final ReservationService reservationService = new ReservationService();

    @Test
    void testEmptyGuestName() {
        Reservation reservation = new Reservation(1, "", "06641234567", "", 2,
                LocalDateTime.of(2027, 1, 15, 18, 0),
                LocalDateTime.of(2027, 1, 15, 20, 0), ""
        );
        assertThrows(IllegalArgumentException.class, () -> {
            reservationService.saveReservation(reservation);
        });
    }

    @Test
    void testInvalidGuests() {
        Reservation reservation = new Reservation(
                1, "Max Mustermann", "06641234567", "", 0,
                LocalDateTime.of(2027, 1, 15, 18, 0),
                LocalDateTime.of(2027, 1, 15, 20, 0), ""
        );
        assertThrows(IllegalArgumentException.class, () -> {
            reservationService.saveReservation(reservation);
        });
    }

    @Test
    void testInvalidTableNumber() {
        Reservation reservation = new Reservation(
                13, "Max Mustermann", "06641234567", "", 2,
                LocalDateTime.of(2027, 1, 15, 18, 0),
                LocalDateTime.of(2027, 1, 15, 20, 0),
                ""
        );
        assertThrows(IllegalArgumentException.class, () -> {
            reservationService.saveReservation(reservation);
        });
    }

    @Test
    void testTableCapacityExceeded() {
        Reservation reservation = new Reservation(
                1, "Max Mustermann", "06641234567", "", 5,
                LocalDateTime.of(2027, 1, 15, 18, 0),
                LocalDateTime.of(2027, 1, 15, 20, 0),
                ""
        );
        assertThrows(IllegalArgumentException.class, () -> {
            reservationService.saveReservation(reservation);
        });
    }

    @Test
    void testMissingStartTime() {
        Reservation reservation = new Reservation(
                1, "Max Mustermann", "06641234567", "", 2,
                null,
                LocalDateTime.of(2027, 1, 15, 20, 0),
                ""
        );
        assertThrows(IllegalArgumentException.class, () -> {
            reservationService.saveReservation(reservation);
        });
    }

    @Test
    void testMissingEndTime() {
        Reservation reservation = new Reservation(
                1, "Max Mustermann", "06641234567", "", 2,
                LocalDateTime.of(2027, 1, 15, 18, 0),
                null,
                ""
        );
        assertThrows(IllegalArgumentException.class, () -> {
            reservationService.saveReservation(reservation);
        });
    }

    @Test
    void testEndTimeBeforeStartTime() {
        Reservation reservation = new Reservation(
                1, "Max Mustermann", "06641234567", "", 2,
                LocalDateTime.of(2027, 1, 15, 18, 0),
                LocalDateTime.of(2027, 1, 15, 16, 0),
                ""
        );
        assertThrows(IllegalArgumentException.class, () -> {
            reservationService.saveReservation(reservation);
        });
    }

    @Test
    void testInvalidEmail() {
        Reservation reservation = new Reservation(
                1, "Max Mustermann", "06641234567", "maxmail", 2,
                LocalDateTime.of(2027, 1, 15, 18, 0),
                LocalDateTime.of(2027, 1, 15, 20, 0),
                ""
        );
        assertThrows(IllegalArgumentException.class, () -> {
            reservationService.saveReservation(reservation);
        });
    }

    @Test
    void testNullReservation() {
        assertThrows(IllegalArgumentException.class, () -> {
            reservationService.saveReservation(null);
        });
    }

    @Test
    void testDoubleReservation() throws SQLException {
        LocalDateTime start = LocalDateTime.of(2027, 2, 15, 18, 0);
        LocalDateTime end = LocalDateTime.of(2027, 2, 15, 20, 0);

        Reservation reservation1 = new Reservation(1, "Max Mustermann", "", "", 2, start, end, "");
        Reservation reservation2 = new Reservation(1, "Anna Musterfrau", "", "", 3, start, end, "");
        reservationService.saveReservation(reservation1);

        try {
            assertThrows(IllegalArgumentException.class, () -> {
                reservationService.saveReservation(reservation2);
            });
        } finally {
            reservationService.cancelReservation(reservation1.getId());
            reservationService.deleteReservation(reservation1.getId());
        }
    }

    @Test
    void testOverlappingReservation() throws SQLException {
        Reservation reservation1 = new Reservation(
                2, "Max Mustermann", "", "", 2,
                LocalDateTime.of(2027, 2, 15, 18, 0),
                LocalDateTime.of(2027, 2, 15, 20, 0),
                ""
        );

        Reservation reservation2 = new Reservation(
                2, "Anna Musterfrau", "", "", 2,
                LocalDateTime.of(2027, 2, 15, 19, 0),
                LocalDateTime.of(2027, 2, 15, 21, 0),
                ""
        );
        reservationService.saveReservation(reservation1);

        try {
            assertThrows(IllegalArgumentException.class, () -> {
                reservationService.saveReservation(reservation2);
            });
        } finally {
            reservationService.cancelReservation(reservation1.getId());
            reservationService.deleteReservation(reservation1.getId());
        }
    }

    //TestMethode
    private void removeTestReservation(Reservation reservation) throws SQLException {
        Reservation savedReservation = reservationService.getReservationById(reservation.getId());
        if (savedReservation != null) {
            if (savedReservation.getStatus() == ReservationStatus.BESTAETIGT) {
                reservationService.cancelReservation(reservation.getId());
            }
            reservationService.deleteReservation(reservation.getId());
        }
    }

    //Wenn eine Reservierung um 20 Uhr endet, darf die nächste um 20 Uhr beginnen
    @Test
    void testConsecutiveReservations() throws SQLException {
        Reservation reservation1 = new Reservation(
                3, "Max Mustermann", "", "", 2,
                LocalDateTime.of(2027, 2, 15, 18, 0),
                LocalDateTime.of(2027, 2, 15, 20, 0),
                ""
        );

        Reservation reservation2 = new Reservation(
                3, "Anna Musterfrau", "", "", 2,
                LocalDateTime.of(2027, 2, 15, 20, 0),
                LocalDateTime.of(2027, 2, 15, 22, 0),
                ""
        );

        reservationService.saveReservation(reservation1);

        try {
            assertDoesNotThrow(() -> {
                reservationService.saveReservation(reservation2);
            });
        } finally {
            removeTestReservation(reservation1);
            removeTestReservation(reservation2);
        }
    }

    @Test
    void testDifferentTables() throws SQLException {
        LocalDateTime start = LocalDateTime.of(2027, 2, 15, 18, 0);
        LocalDateTime end = LocalDateTime.of(2027, 2, 15, 20, 0);

        Reservation reservation1 = new Reservation(
                4, "Max Mustermann", "", "", 2,
                start, end, ""
        );

        Reservation reservation2 = new Reservation(
                5, "Anna Musterfrau", "", "", 2,
                start, end, ""
        );
        reservationService.saveReservation(reservation1);

        try {
            assertDoesNotThrow(() -> {
                reservationService.saveReservation(reservation2);
            });
        } finally {
            removeTestReservation(reservation1);
            removeTestReservation(reservation2);
        }
    }

    @Test
    void testReservationAfterCancellation() throws SQLException {
        LocalDateTime start = LocalDateTime.of(2027, 2, 15, 18, 0);
        LocalDateTime end = LocalDateTime.of(2027, 2, 15, 20, 0);

        Reservation reservation1 = new Reservation(
                6, "Max Mustermann", "", "", 2,
                start, end, ""
        );
        Reservation reservation2 = new Reservation(
                6, "Anna Musterfrau", "", "", 2,
                start, end, ""
        );
        reservationService.saveReservation(reservation1);

        try {
            reservationService.cancelReservation(reservation1.getId());
            assertDoesNotThrow(() -> {
                reservationService.saveReservation(reservation2);
            });
        } finally {
            removeTestReservation(reservation1);
            removeTestReservation(reservation2);
        }
    }

    //Beim Bearbeiten darf die Reservierung nicht mit sich selbst kollidieren
    @Test
    void testUpdateWithoutDoubleReservation() throws SQLException {
        Reservation reservation = new Reservation(
                7, "Max Mustermann", "", "", 2,
                LocalDateTime.of(2027, 2, 15, 18, 0),
                LocalDateTime.of(2027, 2, 15, 20, 0),
                ""
        );
        reservationService.saveReservation(reservation);

        try {
            Reservation updatedReservation = new Reservation(
                    reservation.getId(),
                    7, "Max Mustermann", "", "", 3,
                    LocalDateTime.of(2027, 2, 15, 18, 0),
                    LocalDateTime.of(2027, 2, 15, 20, 0),
                    ReservationStatus.BESTAETIGT,
                    ""
            );
            assertDoesNotThrow(() -> {
                reservationService.updateReservation(updatedReservation);
            });
            Reservation savedReservation = reservationService.getReservationById(reservation.getId());
            assertEquals(3, savedReservation.getGuests());
        } finally {
            removeTestReservation(reservation);
        }
    }
}
