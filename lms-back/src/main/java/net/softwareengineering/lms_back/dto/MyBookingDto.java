package net.softwareengineering.lms_back.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.softwareengineering.lms_back.entity.PlaceType;

// REQ-S-24, screen 04 (docs/10-ui-design.md): one booking in the member's own list. state is
// CONFIRMED, CANCELLED or COMPLETED (an ended Confirmed booking). Who cancelled is not shown,
// so there is no cancel reason (SQ-07). countedHours: the hours that count toward the daily
// limit (REQ-S-11), for the booked hours of a day in the browser (UQ-01).
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MyBookingDto {

    private Long id;
    private String placeCode;
    private PlaceType placeType;
    private LocalDateTime start;
    private LocalDateTime end;
    private DisplayState state;
    private String bookerName;
    private boolean bookedByMe;
    private List<ParticipantDto> participants;
    private long countedHours;
}
