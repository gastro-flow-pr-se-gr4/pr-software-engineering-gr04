package at.gastroflow.backend.controller;

import at.gastroflow.backend.dto.ReservationDTO;
import at.gastroflow.backend.dto.TableDTO;
import at.gastroflow.backend.mapper.ReservationMapper;
import at.gastroflow.backend.model.Reservation;
import at.gastroflow.backend.model.ReservationStatus;
import at.gastroflow.backend.service.ReservationService;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

public class ReservationController {
    private final ReservationService reservationService = new ReservationService();
    public List<ReservationDTO> getAllReservations() throws SQLException {
        List<Reservation> reservations = reservationService.getAllReservations();
        List<ReservationDTO> reservationDTOs = new ArrayList<>();

        for (Reservation reservation : reservations) {
            ReservationDTO dto = ReservationMapper.toDTO(reservation);
            reservationDTOs.add(dto);
        }
        return reservationDTOs;
    }

    public ReservationDTO getReservation(UUID id) throws SQLException {
        Reservation reservation = reservationService.getReservationById(id);
        if (reservation == null) {
            throw new NoSuchElementException("Reservierung nicht gefunden!");
        }
        return ReservationMapper.toDTO(reservation);
    }

    public ReservationDTO createReservation(ReservationDTO dto) throws SQLException {
        if (dto == null) {
            throw new IllegalArgumentException("Reservierung fehlt!");
        }

        dto.id = null;
        Reservation reservation = ReservationMapper.toModel(dto);
        reservationService.saveReservation(reservation);
        return ReservationMapper.toDTO(reservation);
    }

    public ReservationDTO updateReservation(UUID id, ReservationDTO dto) throws SQLException {
        if (dto == null) {
            throw new IllegalArgumentException("Reservierung fehlt!");
        }

        dto.id = id;
        Reservation reservation = ReservationMapper.toModel(dto);
        reservationService.updateReservation(reservation);
        return ReservationMapper.toDTO(reservation);
    }

    public void cancelReservation(UUID id) throws SQLException {
        reservationService.cancelReservation(id);
    }

    public void changeStatus(UUID id, ReservationStatus status) throws SQLException {
        reservationService.changeStatus(id, status);
    }

    public List<TableDTO> getTable(LocalDateTime dateTime) throws SQLException {
        return reservationService.getTable(dateTime);
    }

    public void deleteReservation(UUID id) throws SQLException {
        reservationService.deleteReservation(id);
    }
}
