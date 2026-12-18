package net.softwareengineering.lms_back.exception;

// REQ-S-15 ... REQ-S-18: a cancel request is rejected; BookingExceptionHandler returns
// HTTP 400 {"reason": "<CODE>"} as for a rejected booking request (REQ-S-22).
public class CancellationRejectedException extends BookingRejectedException {

    public CancellationRejectedException(BookingRejectionReason reason, String message) {
        super(reason, message);
    }
}
