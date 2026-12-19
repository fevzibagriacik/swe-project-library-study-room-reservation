package net.softwareengineering.lms_back.exception;

// REQ-S-11 (CR-11): the member would have more than 2 counted bookings on the day of use.
public class DailyBookingCountException extends BookingRejectedException {

    public DailyBookingCountException(String message) {
        super(BookingRejectionReason.DAILY_BOOKING_COUNT, message);
    }
}
