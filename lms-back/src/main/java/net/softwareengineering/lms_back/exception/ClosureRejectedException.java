package net.softwareengineering.lms_back.exception;

// REQ-S-19, IR-03 (KAN-48): a closure that is not valid is rejected with INVALID_CLOSURE;
// BookingExceptionHandler returns HTTP 400 {"reason": "<CODE>"} as for a rejected booking.
public class ClosureRejectedException extends BookingRejectedException {

    public ClosureRejectedException(String message) {
        super(BookingRejectionReason.INVALID_CLOSURE, message);
    }
}
