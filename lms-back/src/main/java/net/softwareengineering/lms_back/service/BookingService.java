package net.softwareengineering.lms_back.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import net.softwareengineering.lms_back.dto.DisplayState;
import net.softwareengineering.lms_back.dto.GroupMemberRequest;
import net.softwareengineering.lms_back.dto.MyBookingsDto;
import net.softwareengineering.lms_back.dto.StaffBookingDto;
import net.softwareengineering.lms_back.entity.Booking;

public interface BookingService {

    // FS-01: groupMembers lists every person of a group room booking, the booker included
    // (REQ-S-14). For a seat or an individual room it is empty.
    Booking create(Long placeId, Long bookerId, LocalDateTime start, LocalDateTime end,
            List<GroupMemberRequest> groupMembers);

    // REQ-S-15 ... REQ-S-18: actorId is the logged-in account. countsTowardLimit is the staff
    // member's choice (REQ-S-18); it is ignored for a member.
    Booking cancel(Long bookingId, Long actorId, Boolean countsTowardLimit);

    // REQ-S-24, CR-09: the member's own bookings and the group bookings in which they are listed.
    MyBookingsDto myBookings(Long memberId);

    // REQ-U-06: all bookings of one day for staff; without a date, today (screen 06). place: the
    // place code; member: a part of the name or email of the booker or a listed group member;
    // state: the state as shown (COMPLETED for an ended Confirmed booking).
    List<StaffBookingDto> allBookings(LocalDate date, String place, String member, DisplayState state);
}
