package at.gastroflow.backend.service;

import at.gastroflow.backend.model.Reservation;
import org.junit.jupiter.api.Test;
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
}
