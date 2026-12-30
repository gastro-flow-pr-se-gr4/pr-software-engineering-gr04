package at.gastroflow.backend.service;

import at.gastroflow.backend.dao.ReservationDAO;
import at.gastroflow.backend.dto.TableDTO;
import at.gastroflow.backend.model.Reservation;
import at.gastroflow.backend.model.ReservationStatus;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ReservationService {
    private final ReservationDAO reservationDAO = new ReservationDAO();

    public List<Reservation> getAllReservations() throws SQLException {
        return reservationDAO.findAll();
    }

    public Reservation getReservationById(UUID id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("Reservierungs-ID fehlt!");
        }
        return reservationDAO.findById(id);
    }

    public synchronized void saveReservation(Reservation reservation) throws SQLException {
        checkReservation(reservation);
        checkDoubleReservation(reservation);
        reservationDAO.save(reservation);
    }

    public void checkReservation(Reservation reservation) {
        if (reservation == null) {
            throw new IllegalArgumentException("Reservierung fehlt!");
        }
        if (reservation.getGuestName() == null ||
                reservation.getGuestName().isBlank()) {
            throw new IllegalArgumentException("Name fehlt!");
        }
        if (reservation.getGuests() <= 0) {
            throw new IllegalArgumentException("Ungültige Gästeanzahl!");
        }
        if (reservation.getTableNumber() < 1 || reservation.getTableNumber() > 12) {
            throw new IllegalArgumentException("Ungültige Tischnummer!");
        }
        if (reservation.getStartTime() == null || reservation.getEndTime() == null) {
            throw new IllegalArgumentException("Datum oder Uhrzeit fehlt!");
        }
        if (!reservation.getEndTime().isAfter(reservation.getStartTime())) {
            throw new IllegalArgumentException("Die Reservierung kann nicht vor Beginn enden!");
        }

        int capacity = getTableCapacity(reservation.getTableNumber());
        if (reservation.getGuests() > capacity) {
            throw new IllegalArgumentException("Der Tisch hat zu wenige Plätze!");
        }
        if (reservation.getEmail() != null && !reservation.getEmail().isEmpty()) {
            if (!reservation.getEmail().contains("@") || !reservation.getEmail().contains(".")) {
                throw new IllegalArgumentException("Ungültige E-Mail-Adresse!");
            }
        }
    }

    public int getTableCapacity(int tableNumber) {
        if (tableNumber >= 1 && tableNumber <= 6) {
            return 4;
        } else if (tableNumber >= 7 && tableNumber <= 10) {
            return 6;
        } else if (tableNumber >= 11 && tableNumber <= 12) {
            return 8;
        } else {
            throw new IllegalArgumentException("Ungültige Tischnummer!");
        }
    }

    public void checkDoubleReservation(Reservation reservation) throws SQLException {
        List<Reservation> reservations = reservationDAO.findAll();
        for (Reservation reservation1 : reservations) {
            if (reservation1.getId().equals(reservation.getId())) {
                continue;
            }
            if (reservation1.getStatus() == ReservationStatus.STORNIERT || reservation1.getStatus() == ReservationStatus.ABGESCHLOSSEN || reservation1.getStatus() == ReservationStatus.NICHT_ERSCHIENEN) {
                continue;
            }
            if (reservation1.getTableNumber() == reservation.getTableNumber()) {
                if (reservation.getStartTime().isBefore(reservation1.getEndTime()) && reservation.getEndTime().isAfter(reservation1.getStartTime())) {
                    throw new IllegalArgumentException("Der Tisch ist zu dieser Zeit bereits reserviert!");
                }
            }
        }
    }

    public synchronized void updateReservation(Reservation reservation) throws SQLException {
        checkReservation(reservation);
        Reservation reservation1 = reservationDAO.findById(reservation.getId());
        if (reservation1 == null) {
            throw new IllegalArgumentException("Reservierung nicht gefunden!");
        }
        if (reservation1.getStatus() != ReservationStatus.BESTAETIGT) {
            throw new IllegalArgumentException("Diese Reservierung kann nicht mehr bearbeitet werden!");
        }
        reservation.setStatus(reservation1.getStatus());
        checkDoubleReservation(reservation);
        reservationDAO.update(reservation);
    }

    public boolean isStatusChangeAllowed(ReservationStatus oldStatus, ReservationStatus newStatus) {
        if (oldStatus == ReservationStatus.BESTAETIGT) {
            if (newStatus == ReservationStatus.ERSCHIENEN || newStatus == ReservationStatus.STORNIERT || newStatus == ReservationStatus.NICHT_ERSCHIENEN) {
                return true;
            }
        } else if (oldStatus == ReservationStatus.ERSCHIENEN) {
            if (newStatus == ReservationStatus.ABGESCHLOSSEN) {
                return true;
            }
        }
        return false;
    }

    public synchronized void changeStatus(UUID id, ReservationStatus newStatus) throws SQLException {
        Reservation reservation = getReservationById(id);

        if (reservation == null) {
            throw new IllegalArgumentException("Reservierung nicht gefunden!");
        }
        if (newStatus == null) {
            throw new IllegalArgumentException("Status fehlt!");
        }
        if (!isStatusChangeAllowed(reservation.getStatus(), newStatus)) {
            throw new IllegalArgumentException("Diese Statusänderung ist nicht erlaubt!");
        }
        reservation.setStatus(newStatus);
        reservationDAO.update(reservation);
    }

    public void cancelReservation(UUID id) throws SQLException {
        changeStatus(id, ReservationStatus.STORNIERT);
    }

    public List<TableDTO> getTable(LocalDateTime dateTime) throws SQLException {
        if (dateTime == null) {
            throw new IllegalArgumentException("Datum oder Uhrzeit fehlt!");
        }

        List<Reservation> reservations = reservationDAO.findAll();
        List<TableDTO> tables = new ArrayList<>();

        for (int i = 1; i <= 12; i++) {
            TableDTO table = new TableDTO();
            table.tableNumber = i;
            table.capacity = getTableCapacity(i);
            table.status = "FREI";

            for (Reservation reservation : reservations) {
                if (reservation.getTableNumber() == i) {
                    if (!dateTime.isBefore(reservation.getStartTime()) && dateTime.isBefore(reservation.getEndTime())) {
                        if (reservation.getStatus() == ReservationStatus.BESTAETIGT) {
                            table.status = "RESERVIERT";
                        } else if (reservation.getStatus() == ReservationStatus.ERSCHIENEN) {
                            table.status = "BELEGT";
                        }
                        if (table.status.equals("RESERVIERT") || table.status.equals("BELEGT")) {
                            table.guestName = reservation.getGuestName();
                            table.guests = reservation.getGuests();
                            table.startTime = reservation.getStartTime();
                            table.endTime = reservation.getEndTime();

                            break;
                        }
                    }
                }
            }
            tables.add(table);
        }
        return tables;
    }

    public synchronized void deleteReservation(UUID id) throws SQLException {
        Reservation reservation = reservationDAO.findById(id);
        if (reservation == null) {
            throw new IllegalArgumentException("Reservierung nicht gefunden!");
        }

        if (reservation.getStatus() == ReservationStatus.BESTAETIGT || reservation.getStatus() == ReservationStatus.ERSCHIENEN) {
            throw new IllegalArgumentException("Aktive Reservierungen dürfen nicht gelöscht werden!");
        }
        reservationDAO.delete(id);
    }

}
