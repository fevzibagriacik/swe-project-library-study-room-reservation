package net.softwareengineering.lms_back.exception;

// REQ-S-13: the member already holds a Confirmed booking that overlaps the interval.
public class MemberOverlapException extends BookingRejectedException {

    public MemberOverlapException(String message) {
        super(BookingRejectionReason.MEMBER_OVERLAP, message);
    }
}
