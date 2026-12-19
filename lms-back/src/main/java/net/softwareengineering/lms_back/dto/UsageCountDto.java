package net.softwareengineering.lms_back.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Screen 10: the number of bookings per place type on one day; date is null in the totals row.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UsageCountDto {
    private LocalDate date;
    private long seats;
    private long individualRooms;
    private long groupRooms;
    private long total;
}
