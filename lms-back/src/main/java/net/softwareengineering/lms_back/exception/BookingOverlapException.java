package net.softwareengineering.lms_back.exception;

// REQ-S-09: an overlap with a Confirmed booking of the place is always rejected with OVERLAP.
public class BookingOverlapException extends BookingRejectedException {

    public BookingOverlapException(String message) {
        super(BookingRejectionReason.OVERLAP, message);
    }
}
