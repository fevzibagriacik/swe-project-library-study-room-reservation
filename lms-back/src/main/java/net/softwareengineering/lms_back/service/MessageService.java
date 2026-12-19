package net.softwareengineering.lms_back.service;

import java.time.LocalDateTime;
import java.util.List;

import net.softwareengineering.lms_back.dto.MessageDto;
import net.softwareengineering.lms_back.entity.Booking;

// REQ-S-26, REQ-U-12 (KAN-52): the members' message boxes.
public interface MessageService {

    // A booking was cancelled by staff: every listed person of the booking gets a message.
    void bookingCancelledByStaff(Booking booking);

    // A member listed in a booking cancelled it (CR-09): every other listed person gets a message.
    void bookingCancelledByMember(Booking booking, Long cancellerId);

    // The library is closed on the day of the booking (REQ-S-20): every listed person gets a message.
    void bookingCancelledForClosedDay(Booking booking);

    // A closure moved the booking from the given place to its current place (REQ-S-19).
    void bookingMovedByClosure(Booking booking, String fromPlaceCode);

    // A closure trimmed the booking from the given hours to its current hours (REQ-S-19, SQ-11).
    void bookingTrimmedByClosure(Booking booking, LocalDateTime oldStart, LocalDateTime oldEnd);

    // A closure cancelled the booking, or ended it at once because it was in use (REQ-S-19, SQ-13).
    void bookingCancelledByClosure(Booking booking, boolean ended);

    // Screen 05: the member's messages, newest first; all of them are marked as read (CR-10).
    List<MessageDto> openMessageBox(Long memberId);

    // CR-10: the number of new messages of the member.
    long unreadCount(Long memberId);
}
