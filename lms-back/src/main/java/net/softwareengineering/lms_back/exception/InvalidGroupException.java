package net.softwareengineering.lms_back.exception;

// REQ-S-14, REQ-S-22 step 7: the group member list of a group room booking is not valid.
public class InvalidGroupException extends BookingRejectedException {

    public InvalidGroupException(BookingRejectionReason reason, String message) {
        super(reason, message);
    }
}
