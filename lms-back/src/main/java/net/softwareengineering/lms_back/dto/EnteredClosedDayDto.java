package net.softwareengineering.lms_back.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Screen 08: the answer to POST /api/closed-days, with the number of bookings that were cancelled
// because of the closed day (REQ-S-20).
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EnteredClosedDayDto {
    private LocalDate date;
    private String enteredBy;
    private LocalDateTime enteredAt;
    private int cancelledBookings;
}
