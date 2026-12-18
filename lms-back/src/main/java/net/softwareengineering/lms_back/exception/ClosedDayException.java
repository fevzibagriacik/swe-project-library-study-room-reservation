package net.softwareengineering.lms_back.exception;

// REQ-S-20: the requested booking lies on a day on which the library is closed.
public class ClosedDayException extends BookingRejectedException {

    public ClosedDayException(String message) {
        super(BookingRejectionReason.CLOSED_DAY, message);
    }
}
