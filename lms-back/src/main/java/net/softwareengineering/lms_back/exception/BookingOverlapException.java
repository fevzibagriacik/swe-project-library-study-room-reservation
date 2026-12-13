package net.softwareengineering.lms_back.exception;

public class BookingOverlapException extends RuntimeException {

    public BookingOverlapException(String message) {
        super(message);
    }

    // Red step: the reason is not set yet.
    public BookingRejectionReason getReason() {
        return null;
    }
}
