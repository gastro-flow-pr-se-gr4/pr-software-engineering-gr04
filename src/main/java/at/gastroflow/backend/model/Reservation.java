package at.gastroflow.backend.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Reservation extends BaseEntity {
    private int tableNumber;
    private String guestName;
    private String phone;
    private String email;
    private int guests;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private ReservationStatus status;
    private String notes;

    public Reservation(int tableNumber, String guestName, String phone, String email, int guests, LocalDateTime startTime, LocalDateTime endTime, String notes) {
        super();
        this.tableNumber = tableNumber;
        this.guestName = guestName;
        this.phone = phone;
        this.email = email;
        this.guests = guests;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = ReservationStatus.BESTAETIGT;
        this.notes = notes;
    }

    public Reservation(UUID id, int tableNumber, String guestName, String phone, String email, int guests, LocalDateTime startTime, LocalDateTime endTime, ReservationStatus status, String notes) {
        super(id);
        this.tableNumber = tableNumber;
        this.guestName = guestName;
        this.phone = phone;
        this.email = email;
        this.guests = guests;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.notes = notes;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public int getGuests() {
        return guests;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public String getNotes() {
        return notes;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }
}
