package net.softwareengineering.lms_back.exception;

// REQ-S-21 (KAN-49): a warning needs a reason; BookingExceptionHandler returns HTTP 400
// {"reason": "MISSING_REASON"} as for a rejected booking request (REQ-S-22).
public class MissingReasonException extends BookingRejectedException {

    public MissingReasonException(String message) {
        super(BookingRejectionReason.MISSING_REASON, message);
    }
}
