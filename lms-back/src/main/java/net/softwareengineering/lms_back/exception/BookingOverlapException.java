package net.softwareengineering.lms_back.exception;

public class BookingOverlapException extends RuntimeException {

    public BookingOverlapException(String message) {
        super(message);
    }

    // REQ-S-09: an overlap with a Confirmed booking of the place is always rejected with OVERLAP.
    public BookingRejectionReason getReason() {
        return BookingRejectionReason.OVERLAP;
    }
}
