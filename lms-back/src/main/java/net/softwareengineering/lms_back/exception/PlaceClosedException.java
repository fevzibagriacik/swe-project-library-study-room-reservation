package net.softwareengineering.lms_back.exception;

// REQ-S-19, REQ-S-22 step 11: the place is closed for maintenance in a part of the interval.
public class PlaceClosedException extends BookingRejectedException {

    public PlaceClosedException(String message) {
        super(BookingRejectionReason.PLACE_CLOSED, message);
    }
}
