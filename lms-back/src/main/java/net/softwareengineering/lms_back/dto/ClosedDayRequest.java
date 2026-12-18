package net.softwareengineering.lms_back.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// REQ-U-08: the body of POST /api/closed-days.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClosedDayRequest {
    private LocalDate date;
}
