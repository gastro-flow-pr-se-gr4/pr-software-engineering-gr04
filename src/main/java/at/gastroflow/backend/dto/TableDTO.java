package at.gastroflow.backend.dto;

import java.time.LocalDateTime;

public class TableDTO {
    public int tableNumber;
    public int capacity;
    public String status;
    public String guestName;
    public int guests;
    public LocalDateTime startTime;
    public LocalDateTime endTime;
}
