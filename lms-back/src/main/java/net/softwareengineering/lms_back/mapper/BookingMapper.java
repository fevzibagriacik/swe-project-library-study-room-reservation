package net.softwareengineering.lms_back.mapper;

import net.softwareengineering.lms_back.dto.BookingDto;
import net.softwareengineering.lms_back.dto.ParticipantDto;
import net.softwareengineering.lms_back.entity.Booking;

public class BookingMapper {

    public static BookingDto mapToBookingDto(Booking booking) {
        return new BookingDto(
                booking.getId(),
                booking.getPlace().getId(),
                booking.getBooker().getId(),
                booking.getStart(),
                booking.getEnd(),
                booking.getState(),
                booking.getParticipants().stream()
                        .map(user -> new ParticipantDto(
                                user.getFirstName() + " " + user.getLastName(), user.getEmail()))
                        .toList());
    }
}
