package net.softwareengineering.lms_back.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// FS-02 output, screen 07: the stored closure with who closed the place and when. The affected
// bookings are not listed; staff see them in the list of all bookings (UQ-02).
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClosureDto {
    private Long id;
    private Long placeId;
    private String placeCode;
    private LocalDateTime start;
    private LocalDateTime end;
    private String closedBy;
    private LocalDateTime closedAt;
}
