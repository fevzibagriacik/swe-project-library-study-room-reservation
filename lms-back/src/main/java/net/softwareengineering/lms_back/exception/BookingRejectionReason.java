package net.softwareengineering.lms_back.exception;

public enum BookingRejectionReason {
    MISSING_TIME,
    NOT_FULL_HOUR,
    INVALID_DURATION,
    OUTSIDE_OPENING_HOURS,
    ENDED,
    OUTSIDE_BOOKING_WINDOW,
    OVERLAP,
    INVALID_GROUP_SIZE,
    INVALID_GROUP_MEMBER,
    DUPLICATE_GROUP_MEMBER,
    NOT_A_MEMBER
}
