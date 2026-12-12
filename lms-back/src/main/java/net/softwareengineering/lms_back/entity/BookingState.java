package net.softwareengineering.lms_back.entity;

// Stored states of a booking (docs/03-uml.md, Section 4).
// Completed is not stored: a CONFIRMED booking whose end time has passed is shown as Completed.
public enum BookingState {
    CONFIRMED,
    CANCELLED
}
