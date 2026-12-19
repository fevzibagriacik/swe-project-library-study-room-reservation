package net.softwareengineering.lms_back.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// FS-02 inputs: the closure start and end (date and time). The place comes from the path, the
// staff member from the login session (REQ-S-23).
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClosureRequest {
    private LocalDateTime start;
    private LocalDateTime end;
}
