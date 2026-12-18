package net.softwareengineering.lms_back.dto;

// REQ-S-24: the state of a booking as the lists show it. COMPLETED is not stored: it is a
// CONFIRMED booking whose end time has passed (docs/03-uml.md, Section 4).
public enum DisplayState {
    CONFIRMED,
    CANCELLED,
    COMPLETED
}
