package net.softwareengineering.lms_back.exception;

// D-17 (KAN-73), FS-01: a booking request without a place is rejected before the place lookup;
// BookingExceptionHandler returns HTTP 400 {"reason": "MISSING_PLACE"} (REQ-S-22).
public class MissingPlaceException extends BookingRejectedException {

    public MissingPlaceException(String message) {
        super(BookingRejectionReason.MISSING_PLACE, message);
    }
}
