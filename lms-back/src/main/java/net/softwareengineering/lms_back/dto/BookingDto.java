package net.softwareengineering.lms_back.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.softwareengineering.lms_back.entity.BookingState;

// FS-01 outputs: the stored booking. Participants (group rooms, REQ-S-14) are not built yet.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookingDto {

    private Long id;
    private Long placeId;
    private Long bookerId;
    private LocalDateTime start;
    private LocalDateTime end;
    private BookingState state;
}
