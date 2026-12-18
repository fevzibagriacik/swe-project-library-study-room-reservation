package net.softwareengineering.lms_back.mapper;

import java.util.List;

import net.softwareengineering.lms_back.dto.BookingDto;
import net.softwareengineering.lms_back.dto.MyBookingDto;
import net.softwareengineering.lms_back.dto.ParticipantDto;
import net.softwareengineering.lms_back.dto.StaffBookingDto;
import net.softwareengineering.lms_back.entity.Booking;
import net.softwareengineering.lms_back.entity.User;

public class BookingMapper {

    public static BookingDto mapToBookingDto(Booking booking) {
        return new BookingDto(
                booking.getId(),
                booking.getPlace().getId(),
                booking.getBooker().getId(),
                booking.getStart(),
                booking.getEnd(),
                booking.getState(),
                participantsOf(booking));
    }

    // REQ-S-24, screen 04: one booking in the member's own list. The state is decided by the
    // service (COMPLETED for an ended Confirmed booking); the cancel reason is left out (SQ-07).
    public static MyBookingDto mapToMyBookingDto(Booking booking, Long memberId, String state) {
        return new MyBookingDto(
                booking.getId(),
                booking.getPlace().getCode(),
                booking.getPlace().getType(),
                booking.getStart(),
                booking.getEnd(),
                state,
                fullName(booking.getBooker()),
                booking.getBooker().getId().equals(memberId),
                participantsOf(booking),
                booking.countedHours());
    }

    // REQ-U-06, screen 06: one booking in the staff list; the state is decided by the service.
    public static StaffBookingDto mapToStaffBookingDto(Booking booking, String state) {
        return new StaffBookingDto(
                booking.getId(),
                booking.getPlace().getCode(),
                booking.getPlace().getType(),
                booking.getStart(),
                booking.getEnd(),
                state,
                fullName(booking.getBooker()),
                booking.getBooker().getEmail(),
                participantsOf(booking),
                booking.countedHours());
    }

    private static List<ParticipantDto> participantsOf(Booking booking) {
        return booking.getParticipants().stream()
                .map(user -> new ParticipantDto(fullName(user), user.getEmail()))
                .toList();
    }

    private static String fullName(User user) {
        return user.getFirstName() + " " + user.getLastName();
    }
}
