package net.softwareengineering.lms_back.exception;

public enum BookingRejectionReason {
    MISSING_TIME,
    NOT_FULL_HOUR,
    INVALID_DURATION,
    OUTSIDE_OPENING_HOURS,
    ENDED,
    OUTSIDE_BOOKING_WINDOW,
    DAILY_LIMIT,
    OVERLAP,
    MEMBER_OVERLAP
}
