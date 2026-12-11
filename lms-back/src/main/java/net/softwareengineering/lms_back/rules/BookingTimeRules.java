package net.softwareengineering.lms_back.rules;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;

import net.softwareengineering.lms_back.exception.BookingRejectionReason;
import net.softwareengineering.lms_back.exception.InvalidBookingTimeException;

public class BookingTimeRules {

    private final Clock clock;

    public BookingTimeRules() {
        this(Clock.systemDefaultZone());
    }

    public BookingTimeRules(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public void validate(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            throw new InvalidBookingTimeException("Start and end time are required.");
        }
        
        long hours = Duration.between(start, end).toHours();
        if (hours < 1 || hours > 3) {
            throw new InvalidBookingTimeException("A booking lasts 1 to 3 hours.");
        }

        if (!isFullHour(start) || !isFullHour(end)) {
            throw new InvalidBookingTimeException("Bookings start and end on full hours.");
        }
        if (start.toLocalTime().isBefore(OPENING) || end.toLocalTime().isAfter(CLOSING)) {
            throw new InvalidBookingTimeException("Bookings must be within 08:00-22:00.");
        }
        
        if (!start.toLocalDate().equals(end.toLocalDate())) {
            throw new InvalidBookingTimeException("A booking must start and end on the same day.");
        }

        LocalDate today = LocalDate.now(clock);
        LocalDate bookingDate = start.toLocalDate();
        if (bookingDate.isBefore(today) || bookingDate.isAfter(today.plusDays(13))) {
            throw new InvalidBookingTimeException(
                    BookingRejectionReason.OUTSIDE_BOOKING_WINDOW,
                    "Bookings must be within today and the next 13 days.");
        }
    }










    //just methods that i seperated here so it wont look so messy
    private static boolean isFullHour(LocalDateTime t) {
        return t.getMinute() == 0 && t.getSecond() == 0 && t.getNano() == 0;
    }
    private static final LocalTime OPENING = LocalTime.of(8, 0);
    private static final LocalTime CLOSING = LocalTime.of(22, 0);
}
