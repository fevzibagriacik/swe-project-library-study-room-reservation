package net.softwareengineering.lms_back.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// REQ-S-24: the member's bookings split into upcoming (not ended, also in use now) and past.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MyBookingsDto {

    private List<MyBookingDto> upcoming;
    private List<MyBookingDto> past;
}
