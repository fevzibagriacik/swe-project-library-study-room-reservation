package net.softwareengineering.lms_back.exception;

public class InvalidBookingTimeException extends BookingRejectedException {

    public InvalidBookingTimeException(String message) {
        this(null, message);
    }

    public InvalidBookingTimeException(BookingRejectionReason reason, String message) {
        super(reason, message);
    }
}
