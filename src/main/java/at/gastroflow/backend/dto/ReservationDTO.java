package at.gastroflow.backend.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class ReservationDTO {
    public UUID id;
    public int tableNumber;
    public String guestName;
    public String phone;
    public String email;
    public int guests;
    public LocalDateTime startTime;
    public LocalDateTime  endTime;
    public String status;
    public String notes;
}
