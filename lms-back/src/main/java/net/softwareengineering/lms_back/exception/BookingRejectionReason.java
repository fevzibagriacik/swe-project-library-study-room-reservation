package net.softwareengineering.lms_back.exception;

public enum BookingRejectionReason {
    MISSING_TIME,
    NOT_FULL_HOUR,
    INVALID_DURATION,
    OUTSIDE_OPENING_HOURS,
    ENDED,
    OUTSIDE_BOOKING_WINDOW,
    INVALID_GROUP_SIZE,
    INVALID_GROUP_MEMBER,
    DUPLICATE_GROUP_MEMBER,
    NOT_A_MEMBER,
    DAILY_LIMIT,
    // REQ-S-11, REQ-S-22 step 8 (CR-11, KAN-46): more than 2 counted bookings on one day.
    DAILY_BOOKING_COUNT,
    OVERLAP,
    MEMBER_OVERLAP,
    NOT_AUTHORIZED,
    NOT_CANCELLABLE,
    MISSING_LIMIT_CHOICE,
    // REQ-S-20, REQ-S-22 step 10 (KAN-57): a booking on a closed day.
    CLOSED_DAY,
    // REQ-S-20, UQ-08 (KAN-57): entering a closed day.
    PAST_DAY,
    ALREADY_CLOSED,
    // REQ-S-19, IR-03 (KAN-48): closing a place.
    INVALID_CLOSURE,
    // REQ-S-19, REQ-S-22 step 11 (KAN-48): a booking for a place closed for maintenance.
    PLACE_CLOSED,
    // REQ-S-21, REQ-S-22 step 9 (KAN-49): the booker or a group member is blocked.
    MEMBER_BLOCKED,
    // REQ-S-21 (KAN-49): a warning without a reason.
    MISSING_REASON,
    // FS-01, D-17 (KAN-73): a booking request without a place, before the place lookup.
    MISSING_PLACE
}
