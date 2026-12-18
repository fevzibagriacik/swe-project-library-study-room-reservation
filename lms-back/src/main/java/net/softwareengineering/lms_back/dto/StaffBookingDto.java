package net.softwareengineering.lms_back.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.softwareengineering.lms_back.entity.PlaceType;

// REQ-U-06, screen 06 (docs/10-ui-design.md): one booking in the staff list of all bookings.
// state is CONFIRMED, CANCELLED or COMPLETED (an ended Confirmed booking, REQ-S-24).
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StaffBookingDto {

    private Long id;
    private String placeCode;
    private PlaceType placeType;
    private LocalDateTime start;
    private LocalDateTime end;
    private DisplayState state;
    private String bookerName;
    private String bookerEmail;
    private List<ParticipantDto> participants;
    private long countedHours;
}
