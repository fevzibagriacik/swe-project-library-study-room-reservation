package net.softwareengineering.lms_back.exception;

// REQ-S-20, UQ-08 (KAN-57): entering a closed day is rejected; BookingExceptionHandler returns
// HTTP 400 {"reason": "<CODE>"} as for a rejected booking request (REQ-S-22).
public class ClosedDayRejectedException extends BookingRejectedException {

    public ClosedDayRejectedException(BookingRejectionReason reason, String message) {
        super(reason, message);
    }
}
