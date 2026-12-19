package net.softwareengineering.lms_back.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// REQ-S-25, screen 10: one row per day of the range, also without bookings, and the totals.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UsageReportDto {
    private LocalDate from;
    private LocalDate to;
    private List<UsageCountDto> days;
    private UsageCountDto totals;
}
