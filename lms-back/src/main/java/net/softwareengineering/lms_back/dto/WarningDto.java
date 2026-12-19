package net.softwareengineering.lms_back.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Screen 09: one warning with date, reason and the name of the staff member (REQ-S-21, IR-11).
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WarningDto {
    private Long id;
    private LocalDateTime createdAt;
    private String reason;
    private String staff;
}
