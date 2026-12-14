package net.softwareengineering.lms_back.exception;

// REQ-S-22: every rejected booking request carries the reason code of the first failed check.
// BookingExceptionHandler turns any subclass into HTTP 400 {"reason": "<CODE>"}.
public abstract class BookingRejectedException extends RuntimeException {

    private final BookingRejectionReason reason;

    protected BookingRejectedException(BookingRejectionReason reason, String message) {
        super(message);
        this.reason = reason;
    }

    public BookingRejectionReason getReason() {
        return reason;
    }
}
