package net.softwareengineering.lms_back.entity;

// Why a booking was cancelled (docs/03-uml.md, Sections 3 and 4). Who cancelled is not stored (SQ-07).
public enum CancelReason {
    MEMBER,
    STAFF,
    MAINTENANCE,
    CLOSED_DAY
}
