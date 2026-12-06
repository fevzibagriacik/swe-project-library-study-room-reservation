package net.softwareengineering.lms_back.rules;
import java.time.Duration;
import java.time.LocalDateTime;

import net.softwareengineering.lms_back.exception.InvalidBookingTimeException;


public class BookingTimeRules {
    public void validate(LocalDateTime start, LocalDateTime end) {
        if (Duration.between(start, end).toHours() > 3) {
            throw new InvalidBookingTimeException("A booking can last at most 3 hours.");
        }
    }
}
