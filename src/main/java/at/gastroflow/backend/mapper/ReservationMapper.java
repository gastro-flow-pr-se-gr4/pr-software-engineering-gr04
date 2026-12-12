package at.gastroflow.backend.mapper;

import at.gastroflow.backend.dto.ReservationDTO;
import at.gastroflow.backend.model.Reservation;
import at.gastroflow.backend.model.ReservationStatus;

import java.time.LocalDateTime;

public class ReservationMapper {

    public static ReservationDTO toDTO(Reservation reservation) {
        ReservationDTO dto = new ReservationDTO();

        dto.id = reservation.getId();
        dto.tableNumber = reservation.getTableNumber();
        dto.guestName = reservation.getGuestName();
        dto.phone = reservation.getPhone();
        dto.email = reservation.getEmail();
        dto.guests = reservation.getGuests();
        dto.startTime = reservation.getStartTime();
        dto.endTime = reservation.getEndTime();
        dto.status = reservation.getStatus().name();
        dto.notes = reservation.getNotes();
        return dto;
    }

    public static Reservation toModel(ReservationDTO dto) {
        if (dto.id == null) {
            return new Reservation(
                    dto.tableNumber,
                    dto.guestName,
                    dto.phone,
                    dto.email,
                    dto.guests,
                    dto.startTime,
                    dto.endTime,
                    dto.notes
            );
        } else {
            return new Reservation(
                    dto.id,
                    dto.tableNumber,
                    dto.guestName,
                    dto.phone,
                    dto.email,
                    dto.guests,
                    dto.startTime,
                    dto.endTime,
                    ReservationStatus.BESTAETIGT,
                    dto.notes
            );
        }
    }
}