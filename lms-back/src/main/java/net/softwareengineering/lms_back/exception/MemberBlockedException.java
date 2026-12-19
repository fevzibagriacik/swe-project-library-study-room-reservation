package net.softwareengineering.lms_back.exception;

// REQ-S-21: the booker or a listed group member is blocked by staff.
public class MemberBlockedException extends BookingRejectedException {

    public MemberBlockedException(String message) {
        super(BookingRejectionReason.MEMBER_BLOCKED, message);
    }
}
