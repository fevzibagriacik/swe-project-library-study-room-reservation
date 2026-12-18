package net.softwareengineering.lms_back.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Screen 08 (docs/10-ui-design.md): one closed day with who entered it and when.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClosedDayDto {
    private LocalDate date;
    private String enteredBy;
    private LocalDateTime enteredAt;
}
