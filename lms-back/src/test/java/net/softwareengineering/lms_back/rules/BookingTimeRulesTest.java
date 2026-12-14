package net.softwareengineering.lms_back.rules;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import net.softwareengineering.lms_back.exception.BookingRejectionReason;
import net.softwareengineering.lms_back.exception.InvalidBookingTimeException;

@Disabled("Temporary: verify JaCoCo check fails below 80% for KAN-37")
class BookingTimeRulesTest {

    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 14);
    private static final LocalDate DAY = LocalDate.of(2026, 12, 15);
    private final BookingTimeRules rules = new BookingTimeRules(fixedClock(TODAY, LocalTime.of(9, 0)));

    private static Clock fixedClock(LocalDate date, LocalTime time) {
        return Clock.fixed(LocalDateTime.of(date, time).atZone(LIBRARY_ZONE).toInstant(), LIBRARY_ZONE);
    }

    private static LocalDateTime at(String time) {
        return LocalDateTime.of(DAY, LocalTime.parse(time));
    }

    // 1 ro 3 hours validating test
    @ParameterizedTest(name = "{0}-{1} is accepted")
    @CsvSource({ "10:00, 11:00", "10:00, 12:00", "10:00, 13:00" })
    void acceptsOneToThreeHours(String start, String end) {
        assertDoesNotThrow(() -> rules.validate(at(start), at(end)));
    }

    //too long, none hours and invalid hours test
    @ParameterizedTest(name = "{0}-{1} is rejected")
    @CsvSource({
        "10:00, 14:00",   // 4 hours 
        "10:00, 10:00",   // zero length
        "12:00, 10:00"    // end before start
    })
    void rejectsInvalidDuration(String start, String end) {
        InvalidBookingTimeException ex = assertThrows(InvalidBookingTimeException.class,
                () -> rules.validate(at(start), at(end)));
        assertEquals(BookingRejectionReason.INVALID_DURATION, ex.getReason());
    }

    // it must only accept full hours so these must give errors
    @ParameterizedTest(name = "{0}-{1} is rejected")
    @CsvSource({
        "10:30, 12:00",     // S-01 E1
        "10:00, 11:30",
        "10:00:30, 11:00:30"   // seconds also count
    })
    
    void rejectsTimesNotOnFullHours(String start, String end) {
        InvalidBookingTimeException ex = assertThrows(InvalidBookingTimeException.class,
                () -> rules.validate(at(start), at(end)));
        assertEquals(BookingRejectionReason.NOT_FULL_HOUR, ex.getReason());
    }

    // boundary test with opening and closing hours
    @ParameterizedTest(name = "{0}-{1} is accepted")
    @CsvSource({ "08:00, 09:00", "19:00, 22:00" })
    void acceptsBookingsTouchingOpeningOrClosingTime(String start, String end) {
        assertDoesNotThrow(() -> rules.validate(at(start), at(end)));
    }

    // not following opening and closing hours test
    @ParameterizedTest(name = "{0}-{1} is rejected")
    @CsvSource({
        "07:00, 09:00",   // starts before opening
        "21:00, 23:00",   // ends after closing 
        "22:00, 23:00"    // fully after closing
    })
    void rejectsBookingsOutsideOpeningHours(String start, String end) {
        InvalidBookingTimeException ex = assertThrows(InvalidBookingTimeException.class,
                () -> rules.validate(at(start), at(end)));
        assertEquals(BookingRejectionReason.OUTSIDE_OPENING_HOURS, ex.getReason());
    }

    //midnight test(day change test)
    @Test
    void rejectsBookingOverMidnight() {
        LocalDateTime start = at("21:00");
        LocalDateTime end = LocalDateTime.of(DAY.plusDays(1), LocalTime.of(0, 0));
        InvalidBookingTimeException ex = assertThrows(InvalidBookingTimeException.class,
                () -> rules.validate(start, end));
        assertEquals(BookingRejectionReason.OUTSIDE_OPENING_HOURS, ex.getReason());
    }

    //imput error test
    @Test
    void rejectsMissingTimes() {
        InvalidBookingTimeException noStart = assertThrows(InvalidBookingTimeException.class,
                () -> rules.validate(null, at("11:00")));
        assertEquals(BookingRejectionReason.MISSING_TIME, noStart.getReason());

        InvalidBookingTimeException noEnd = assertThrows(InvalidBookingTimeException.class,
                () -> rules.validate(at("10:00"), null));
        assertEquals(BookingRejectionReason.MISSING_TIME, noEnd.getReason());
    }

    // REQ-S-22: when several checks fail, the reason of the first failing check is returned.
    // One test per pair of neighbouring time checks (decision table DT-01, columns R1 ... R4).
    @Test
    void missingTimeComesBeforeNotFullHour() {
        InvalidBookingTimeException ex = assertThrows(InvalidBookingTimeException.class,
                () -> rules.validate(null, at("11:30")));
        assertEquals(BookingRejectionReason.MISSING_TIME, ex.getReason());
    }

    @Test
    void notFullHourComesBeforeInvalidDuration() {
        // Example of REQ-S-22: 10:30-14:30 is not on full hours and lasts 4 hours.
        InvalidBookingTimeException ex = assertThrows(InvalidBookingTimeException.class,
                () -> rules.validate(at("10:30"), at("14:30")));
        assertEquals(BookingRejectionReason.NOT_FULL_HOUR, ex.getReason());
    }

    @Test
    void invalidDurationComesBeforeOutsideOpeningHours() {
        // 07:00-11:00 lasts 4 hours and starts before opening.
        InvalidBookingTimeException ex = assertThrows(InvalidBookingTimeException.class,
                () -> rules.validate(at("07:00"), at("11:00")));
        assertEquals(BookingRejectionReason.INVALID_DURATION, ex.getReason());
    }

    @ParameterizedTest(name = "{0} 10:00-11:00 is accepted within 14-day window")
    @CsvSource({
        "2026-12-14", // today
        "2026-12-27"  // today + 13 days
    })
    void acceptsBookingsWithinFourteenDayWindow(String date) {
        LocalDate bookingDate = LocalDate.parse(date);
        assertDoesNotThrow(() -> rules.validate(
                LocalDateTime.of(bookingDate, LocalTime.of(10, 0)),
                LocalDateTime.of(bookingDate, LocalTime.of(11, 0))));
    }

    @ParameterizedTest(name = "{0} 10:00-11:00 is rejected outside 14-day window")
    @CsvSource({
        "2026-12-13", // yesterday
        "2026-12-28"  // today + 14 days
    })
    void rejectsBookingsOutsideFourteenDayWindow(String date) {
        LocalDate bookingDate = LocalDate.parse(date);
        InvalidBookingTimeException ex = assertThrows(InvalidBookingTimeException.class,
                () -> rules.validate(
                        LocalDateTime.of(bookingDate, LocalTime.of(10, 0)),
                        LocalDateTime.of(bookingDate, LocalTime.of(11, 0))));
        assertEquals(BookingRejectionReason.OUTSIDE_BOOKING_WINDOW, ex.getReason());
    }

    @Test
    void acceptsBookingForHourThatHasAlreadyStarted() {
        BookingTimeRules rulesAt1020 = new BookingTimeRules(fixedClock(TODAY, LocalTime.of(10, 20)));

        assertDoesNotThrow(() -> rulesAt1020.validate(
                LocalDateTime.of(TODAY, LocalTime.of(10, 0)),
                LocalDateTime.of(TODAY, LocalTime.of(11, 0))));
        assertDoesNotThrow(() -> rulesAt1020.validate(
                LocalDateTime.of(TODAY, LocalTime.of(10, 0)),
                LocalDateTime.of(TODAY, LocalTime.of(12, 0))));
    }

    @Test
    void rejectsBookingThatHasAlreadyEnded() {
        BookingTimeRules rulesAt1020 = new BookingTimeRules(fixedClock(TODAY, LocalTime.of(10, 20)));

        InvalidBookingTimeException endedHour = assertThrows(InvalidBookingTimeException.class,
                () -> rulesAt1020.validate(
                        LocalDateTime.of(TODAY, LocalTime.of(9, 0)),
                        LocalDateTime.of(TODAY, LocalTime.of(10, 0))));
        assertEquals(BookingRejectionReason.ENDED, endedHour.getReason());

        InvalidBookingTimeException startsInEndedHour = assertThrows(InvalidBookingTimeException.class,
                () -> rulesAt1020.validate(
                        LocalDateTime.of(TODAY, LocalTime.of(9, 0)),
                        LocalDateTime.of(TODAY, LocalTime.of(11, 0))));
        assertEquals(BookingRejectionReason.ENDED, startsInEndedHour.getReason());

        BookingTimeRules rulesAtExact1000 = new BookingTimeRules(fixedClock(TODAY, LocalTime.of(10, 0)));
        InvalidBookingTimeException endedAtExactBoundary = assertThrows(InvalidBookingTimeException.class,
                () -> rulesAtExact1000.validate(
                        LocalDateTime.of(TODAY, LocalTime.of(9, 0)),
                        LocalDateTime.of(TODAY, LocalTime.of(10, 0))));
        assertEquals(BookingRejectionReason.ENDED, endedAtExactBoundary.getReason());
    }
}