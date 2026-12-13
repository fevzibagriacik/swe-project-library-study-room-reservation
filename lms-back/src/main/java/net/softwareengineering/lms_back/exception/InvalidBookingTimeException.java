package net.softwareengineering.lms_back.exception;

public class InvalidBookingTimeException extends RuntimeException {

    private final BookingRejectionReason reason;

    public InvalidBookingTimeException(String message) {
        this(null, message);
    }

    public InvalidBookingTimeException(BookingRejectionReason reason, String message) {
        super(message);
        this.reason = reason;
    }

    public BookingRejectionReason getReason() {
        return reason;
    }
}

