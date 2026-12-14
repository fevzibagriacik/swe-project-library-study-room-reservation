package net.softwareengineering.lms_back.rules;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

import net.softwareengineering.lms_back.exception.BookingRejectionReason;
import net.softwareengineering.lms_back.exception.InvalidBookingTimeException;

public class BookingTimeRules {

    private static final LocalTime OPENING = LocalTime.of(8, 0);
    private static final LocalTime CLOSING = LocalTime.of(22, 0);
    private static final int BOOKING_WINDOW_DAYS = 13;

    private final Clock clock;

    public BookingTimeRules(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public void validate(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            throw new InvalidBookingTimeException(
                    BookingRejectionReason.MISSING_TIME,
                    "Start and end time are required.");
        }

        if (!isFullHour(start) || !isFullHour(end)) {
            throw new InvalidBookingTimeException(
                    BookingRejectionReason.NOT_FULL_HOUR,
                    "Bookings start and end on full hours.");
        }

        long hours = Duration.between(start, end).toHours();
        if (hours < 1 || hours > 3) {
            throw new InvalidBookingTimeException(
                    BookingRejectionReason.INVALID_DURATION,
                    "A booking lasts 1 to 3 hours.");
        }

        if (start.toLocalTime().isBefore(OPENING) || end.toLocalTime().isAfter(CLOSING)) {
            throw new InvalidBookingTimeException(
                    BookingRejectionReason.OUTSIDE_OPENING_HOURS,
                    "Bookings must be within 08:00-22:00.");
        }

        if (!start.toLocalDate().equals(end.toLocalDate())) {
            throw new InvalidBookingTimeException(
                    BookingRejectionReason.OUTSIDE_OPENING_HOURS,
                    "A booking must start and end on the same day.");
        }

        validateBookingWindow(start.toLocalDate());
        validateNotEnded(start, end);
    }

    // REQ-S-03: a free place search follows REQ-S-04, REQ-S-06 and REQ-S-07 only; the 1-3 hour
    // limit (REQ-S-05) and the ended-hour rule (REQ-S-08) do not apply. An end that is not after
    // the start is rejected with INVALID_DURATION (KAN-38 team decision).
    public void validateSearch(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            throw new InvalidBookingTimeException(
                    BookingRejectionReason.MISSING_TIME,
                    "Start and end time are required.");
        }

        if (!isFullHour(start) || !isFullHour(end)) {
            throw new InvalidBookingTimeException(
                    BookingRejectionReason.NOT_FULL_HOUR,
                    "Bookings start and end on full hours.");
        }

        if (!end.isAfter(start)) {
            throw new InvalidBookingTimeException(
                    BookingRejectionReason.INVALID_DURATION,
                    "The end must be after the start.");
        }

        if (start.toLocalTime().isBefore(OPENING) || end.toLocalTime().isAfter(CLOSING)) {
            throw new InvalidBookingTimeException(
                    BookingRejectionReason.OUTSIDE_OPENING_HOURS,
                    "Bookings must be within 08:00-22:00.");
        }

        validateBookingWindow(start.toLocalDate());
    }

    private void validateBookingWindow(LocalDate bookingDate) {
        LocalDate today = libraryToday();
        if (bookingDate.isBefore(today) || bookingDate.isAfter(today.plusDays(BOOKING_WINDOW_DAYS))) {
            throw new InvalidBookingTimeException(
                    BookingRejectionReason.OUTSIDE_BOOKING_WINDOW,
                    "Bookings must be within today and the next 13 days.");
        }
    }

    private void validateNotEnded(LocalDateTime start, LocalDateTime end) {
        LocalDateTime now = LocalDateTime.now(clock);
        if (!end.isAfter(now) || start.isBefore(currentHourStart(now))) {
            throw new InvalidBookingTimeException(
                    BookingRejectionReason.ENDED,
                    "Cannot book an interval that has already ended.");
        }
    }

    // Assumption A-01: "today" is the calendar day in the library's local clock.
    private LocalDate libraryToday() {
        return LocalDate.now(clock);
    }

    private static LocalDateTime currentHourStart(LocalDateTime now) {
        return now.truncatedTo(ChronoUnit.HOURS);
    }

    private static boolean isFullHour(LocalDateTime t) {
        return t.getMinute() == 0 && t.getSecond() == 0 && t.getNano() == 0;
    }
}
