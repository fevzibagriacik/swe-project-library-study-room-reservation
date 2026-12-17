package net.softwareengineering.lms_back.exception;

// REQ-S-11: the member's counted hours on the day of use would exceed 3 hours.
public class DailyLimitException extends BookingRejectedException {

    public DailyLimitException(String message) {
        super(BookingRejectionReason.DAILY_LIMIT, message);
    }
}
