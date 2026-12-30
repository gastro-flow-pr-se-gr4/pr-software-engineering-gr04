package at.gastroflow.frontend.model;

import at.gastroflow.backend.dto.ReservationDTO;
import at.gastroflow.frontend.api.ReservationClient;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class ReservationClientIT {

    private final ReservationClient client = new ReservationClient();

    @Test
    public void testGetAllReservations() throws Exception {

        List<ReservationDTO> reservations = client.getAllReservations();
        assertNotNull(reservations);
    }

    @Test
    public void testSaveReservation() throws Exception {

        ReservationDTO reservation = new ReservationDTO();
        reservation.guestName = "Elena";
        reservation.tableNumber = 10;
        reservation.guests = 4;
        reservation.phone = "06641234567";
        reservation.email = "elena@test.com";
        reservation.startTime = LocalDateTime.of(2026, 12, 30, 18, 0);
        reservation.endTime = LocalDateTime.of(2026, 12, 30, 20, 0);
        reservation.notes = "Testreservierung";

        client.saveReservation(reservation);
        List<ReservationDTO> reservations = client.getAllReservations();
        ReservationDTO savedReservation = null;

        for (ReservationDTO r : reservations) {
            if (r.guestName.equals("Elena") && r.tableNumber == 10 && r.startTime.equals(reservation.startTime) && r.status.equals("BESTAETIGT")) {
                savedReservation = r;
            }
        }
        assertNotNull(savedReservation);

        try {
            assertNotNull(savedReservation.id);
            assertEquals("Elena", savedReservation.guestName);
            assertEquals(10, savedReservation.tableNumber);
            assertEquals(4, savedReservation.guests);
            assertEquals("BESTAETIGT", savedReservation.status);
        } finally {
            client.cancelReservation(savedReservation.id);
        }
    }

    private ReservationDTO createTestReservation() {
        ReservationDTO reservation = new ReservationDTO();
        reservation.guestName = "Elena";
        reservation.tableNumber = 10;
        reservation.guests = 4;
        reservation.phone = "06641234567";
        reservation.email = "elena@test.com";
        reservation.startTime = LocalDateTime.of(2026, 12, 30, 18, 0);
        reservation.endTime = LocalDateTime.of(2026, 12, 30, 20, 0);
        reservation.notes = "Testreservierung";
        return reservation;
    }

    private ReservationDTO findTestReservation(ReservationDTO reservation) throws Exception {
        List<ReservationDTO> reservations = client.getAllReservations();

        for (ReservationDTO r : reservations) {
            if (r.guestName.equals(reservation.guestName) && r.tableNumber == reservation.tableNumber && r.startTime.equals(reservation.startTime) && r.status.equals("BESTAETIGT")) {
                return r;
            }
        }
        return null;
    }

    @Test
    public void testGetReservation() throws Exception {
        ReservationDTO reservation = createTestReservation();
        client.saveReservation(reservation);
        ReservationDTO savedReservation = findTestReservation(reservation);
        assertNotNull(savedReservation);

        try {
            ReservationDTO loadedReservation = client.getReservation(savedReservation.id);
            assertNotNull(loadedReservation);
            assertEquals(savedReservation.id, loadedReservation.id);
            assertEquals(reservation.guestName, loadedReservation.guestName);
            assertEquals(reservation.guests, loadedReservation.guests);

        } finally {
            client.cancelReservation(savedReservation.id);
        }
    }

    @Test
    public void testUpdateReservation() throws Exception {
        ReservationDTO reservation = createTestReservation();
        client.saveReservation(reservation);
        ReservationDTO savedReservation = findTestReservation(reservation);
        assertNotNull(savedReservation);

        try {
            savedReservation.guestName = "Elena";
            savedReservation.guests = 5;
            savedReservation.notes = "Kinderstuhl";
            client.updateReservation(savedReservation);

            ReservationDTO updatedReservation = client.getReservation(savedReservation.id);
            assertEquals("Elena", updatedReservation.guestName);
            assertEquals(5, updatedReservation.guests);
            assertEquals("Kinderstuhl", updatedReservation.notes);

        } finally {
            client.cancelReservation(savedReservation.id);
        }
    }

    @Test
    public void testDoubleReservation() throws Exception {
        ReservationDTO reservation = createTestReservation();
        client.saveReservation(reservation);
        ReservationDTO savedReservation = findTestReservation(reservation);
        assertNotNull(savedReservation);

        try {
            assertThrows(RuntimeException.class, () -> {
                client.saveReservation(reservation);
            });
        } finally {
            client.cancelReservation(savedReservation.id);
        }
    }

    @Test
    public void testCancelReservation() throws Exception {
        ReservationDTO reservation = createTestReservation();
        client.saveReservation(reservation);
        ReservationDTO savedReservation = findTestReservation(reservation);
        assertNotNull(savedReservation);
        client.cancelReservation(savedReservation.id);

        ReservationDTO cancelledReservation = client.getReservation(savedReservation.id);
        assertEquals("STORNIERT", cancelledReservation.status);
    }

    @Test
    public void testChangeStatus() throws Exception {
        ReservationDTO reservation = createTestReservation();
        client.saveReservation(reservation);
        ReservationDTO savedReservation = findTestReservation(reservation);
        assertNotNull(savedReservation);
        client.changeStatus(savedReservation.id, "ERSCHIENEN");

        ReservationDTO updatedReservation = client.getReservation(savedReservation.id);
        assertEquals("ERSCHIENEN", updatedReservation.status);
        client.changeStatus(savedReservation.id, "ABGESCHLOSSEN");

        updatedReservation = client.getReservation(savedReservation.id);
        assertEquals("ABGESCHLOSSEN", updatedReservation.status);
    }

    @Test
    public void testInvalidReservation() {
        ReservationDTO reservation = createTestReservation();
        reservation.guests = 20;

        assertThrows(RuntimeException.class, () -> {
            client.saveReservation(reservation);
        });
    }

    @Test
    public void testDeleteCancelledReservation() throws Exception {
        ReservationDTO reservation = createTestReservation();
        client.saveReservation(reservation);

        ReservationDTO savedReservation = findTestReservation(reservation);
        assertNotNull(savedReservation);

        UUID id = savedReservation.id;
        client.cancelReservation(id);
        client.deleteReservation(id);

        assertThrows(RuntimeException.class, () -> {
            client.getReservation(id);
        });
    }

    @Test
    public void testDeleteActiveReservation() throws Exception {
        ReservationDTO reservation = createTestReservation();
        client.saveReservation(reservation);

        ReservationDTO savedReservation = findTestReservation(reservation);
        assertNotNull(savedReservation);

        UUID id = savedReservation.id;
        try {
            assertThrows(RuntimeException.class, () -> {
                client.deleteReservation(id);
            });
            assertNotNull(client.getReservation(id));
        } finally {
            client.cancelReservation(id);
            client.deleteReservation(id);
        }
    }
}
