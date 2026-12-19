package net.softwareengineering.lms_back.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;

import net.softwareengineering.lms_back.entity.Booking;
import net.softwareengineering.lms_back.entity.BookingState;
import net.softwareengineering.lms_back.entity.CancelReason;
import net.softwareengineering.lms_back.exception.BookingRejectedException;
import net.softwareengineering.lms_back.exception.BookingRejectionReason;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;

// KAN-36: rules of one member across places.
// REQ-S-11 daily limit (DAILY_LIMIT), REQ-S-13 one place at a time (MEMBER_OVERLAP).
@SpringBootTest
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-member-rules.db?busy_timeout=10000")
class MemberBookingRulesIntegrationTest {

    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");
    // Fixed "now": Monday 2026-12-14 09:00. The test day is Tuesday 2026-12-15.
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 14);
    private static final LocalDate DAY = LocalDate.of(2026, 12, 15);
    private static final LocalDate WEDNESDAY = LocalDate.of(2026, 12, 16);
    private static final String MEMBER_EMAIL = "ayse.yilmaz@library.test";

    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(TODAY.atTime(9, 0).atZone(LIBRARY_ZONE).toInstant(), LIBRARY_ZONE);
        }
    }

    @Autowired
    private BookingService bookingService;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PlaceRepository placeRepository;

    @Autowired
    private UserRepository userRepository;

    private Long seat12;
    private Long i05;
    private Long i06;
    private Long member;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        seat12 = placeRepository.findByCode("S-012").orElseThrow().getId();
        i05 = placeRepository.findByCode("I-05").orElseThrow().getId();
        i06 = placeRepository.findByCode("I-06").orElseThrow().getId();
        member = userRepository.findByEmail(MEMBER_EMAIL).orElseThrow().getId();
    }

    private static LocalDateTime at(LocalDate day, String time) {
        return LocalDateTime.of(day, LocalTime.parse(time));
    }

    private static LocalDateTime at(String time) {
        return at(DAY, time);
    }

    private void assertRejectedWith(BookingRejectionReason reason, Long place, LocalDateTime start,
            LocalDateTime end) {
        BookingRejectedException ex = assertThrows(BookingRejectedException.class,
                () -> bookingService.create(place, member, start, end, List.of()));
        assertEquals(reason, ex.getReason());
    }

    // Stores a 3-hour booking of the member that was cancelled with the given reason.
    private void storeCancelledBooking(CancelReason reason, Boolean countsTowardLimit) {
        Booking b = bookingService.create(seat12, member, at("10:00"), at("13:00"), List.of());
        b.setState(BookingState.CANCELLED);
        b.setCancelReason(reason);
        b.setCountsTowardLimit(countsTowardLimit);
        bookingRepository.save(b);
    }

    // ---- Cycle 1: daily limit boundaries (REQ-S-11) ----

    @Test
    void withTwoHoursBookedOneMoreHourIsAccepted() {
        bookingService.create(seat12, member, at("10:00"), at("12:00"), List.of());

        assertDoesNotThrow(() -> bookingService.create(i05, member, at("12:00"), at("13:00"), List.of()));
    }

    @Test
    void withTwoHoursBookedTwoMoreHoursAreRejectedWithDailyLimit() {
        bookingService.create(seat12, member, at("10:00"), at("12:00"), List.of());

        assertRejectedWith(BookingRejectionReason.DAILY_LIMIT, i05, at("12:00"), at("14:00"));
        assertEquals(1, bookingRepository.count());
    }

    // ---- Cycle 2: which hours count (REQ-S-11, Q-04, IR-10, REQ-S-18, REQ-S-19) ----

    @Test
    void hoursOfBookingCancelledByMemberCountInFull() {
        storeCancelledBooking(CancelReason.MEMBER, true);

        assertRejectedWith(BookingRejectionReason.DAILY_LIMIT, i05, at("14:00"), at("15:00"));
    }

    @Test
    void staffCancellationCountsWhenStaffChoseSo() {
        storeCancelledBooking(CancelReason.STAFF, true);

        assertRejectedWith(BookingRejectionReason.DAILY_LIMIT, i05, at("14:00"), at("15:00"));
    }

    @Test
    void staffCancellationDoesNotCountWhenStaffChoseSo() {
        storeCancelledBooking(CancelReason.STAFF, false);

        assertDoesNotThrow(() -> bookingService.create(i05, member, at("14:00"), at("17:00"), List.of()));
    }

    @Test
    void hoursLostThroughMaintenanceNeverCount() {
        storeCancelledBooking(CancelReason.MAINTENANCE, false);

        assertDoesNotThrow(() -> bookingService.create(i05, member, at("14:00"), at("17:00"), List.of()));
    }

    @Test
    void completedBookingCounts() {
        // A Confirmed booking today whose end has passed (08:00-09:00 at 09:00) is Completed.
        // It is stored directly, because the service would reject it with ENDED.
        bookingRepository.save(new Booking(null, placeRepository.findById(seat12).orElseThrow(),
                userRepository.findById(member).orElseThrow(),
                at(TODAY, "08:00"), at(TODAY, "09:00"), BookingState.CONFIRMED));

        assertDoesNotThrow(() -> bookingService.create(i05, member, at(TODAY, "10:00"), at(TODAY, "12:00"), List.of()));
        assertRejectedWith(BookingRejectionReason.DAILY_LIMIT, i06, at(TODAY, "13:00"), at(TODAY, "14:00"));
    }

    // ---- Day of use, not day of request (SQ-02) ----

    @Test
    void bookingMadeOnMondayForWednesdayCountsOnWednesday() {
        // Today is Monday 2026-12-14.
        bookingService.create(seat12, member, at(WEDNESDAY, "10:00"), at(WEDNESDAY, "13:00"), List.of());

        assertDoesNotThrow(() -> bookingService.create(i05, member, at(TODAY, "10:00"), at(TODAY, "13:00"), List.of()));
        assertRejectedWith(BookingRejectionReason.DAILY_LIMIT, i05,
                at(WEDNESDAY, "14:00"), at(WEDNESDAY, "15:00"));
    }

    // ---- Cycle 3: one place at a time (REQ-S-13) ----

    @Test
    void sameHourAtAnotherPlaceIsRejectedWithMemberOverlap() {
        bookingService.create(seat12, member, at("10:00"), at("11:00"), List.of());

        assertRejectedWith(BookingRejectionReason.MEMBER_OVERLAP, i05, at("10:00"), at("11:00"));
        assertEquals(1, bookingRepository.count());
    }

    @Test
    void nextHourAtAnotherPlaceIsAccepted() {
        bookingService.create(seat12, member, at("10:00"), at("11:00"), List.of());

        assertDoesNotThrow(() -> bookingService.create(i05, member, at("11:00"), at("12:00"), List.of()));
    }

    @Test
    void cancelledBookingDoesNotBlockTheMember() {
        Booking b = bookingService.create(seat12, member, at("10:00"), at("11:00"), List.of());
        b.setState(BookingState.CANCELLED);
        b.setCancelReason(CancelReason.STAFF);
        b.setCountsTowardLimit(false);
        bookingRepository.save(b);

        assertDoesNotThrow(() -> bookingService.create(i05, member, at("10:00"), at("11:00"), List.of()));
    }

    // REQ-S-22: the daily limit (step 8) comes before the member overlap (step 13).
    @Test
    void dailyLimitIsCheckedBeforeMemberOverlap() {
        bookingService.create(seat12, member, at("10:00"), at("13:00"), List.of());

        assertRejectedWith(BookingRejectionReason.DAILY_LIMIT, i05, at("10:00"), at("11:00"));
    }

    // ---- CR-11 (KAN-46): at most 2 counted bookings per day of use (REQ-S-11 version 3) ----

    // Example of REQ-S-11 (CD-01): the 3 bookings last 3 hours, so only the number is too high.
    @Test
    void thirdBookingOfADayIsRejectedWithDailyBookingCount() {
        bookingService.create(seat12, member, at("09:00"), at("10:00"), List.of());
        bookingService.create(seat12, member, at("12:00"), at("13:00"), List.of());

        assertRejectedWith(BookingRejectionReason.DAILY_BOOKING_COUNT, seat12, at("15:00"), at("16:00"));
        assertEquals(2, bookingRepository.count());
    }

    // CD-07: the limit is for all place types together; a seat and an individual room are 2 bookings.
    @Test
    void bookingsOfAllPlaceTypesCountTogether() {
        bookingService.create(seat12, member, at("09:00"), at("10:00"), List.of());
        bookingService.create(i05, member, at("12:00"), at("13:00"), List.of());

        assertRejectedWith(BookingRejectionReason.DAILY_BOOKING_COUNT, i06, at("15:00"), at("16:00"));
    }

    // CD-05 (SQ-02): all bookings are made on Monday; those for Wednesday count only on Wednesday.
    @Test
    void bookingsCountOnTheDayOfUse() {
        bookingService.create(seat12, member, at(WEDNESDAY, "09:00"), at(WEDNESDAY, "10:00"), List.of());
        bookingService.create(seat12, member, at(WEDNESDAY, "12:00"), at(WEDNESDAY, "13:00"), List.of());

        assertDoesNotThrow(() -> bookingService.create(i05, member, at(TODAY, "10:00"), at(TODAY, "11:00"), List.of()));
        assertRejectedWith(BookingRejectionReason.DAILY_BOOKING_COUNT, i05,
                at(WEDNESDAY, "15:00"), at(WEDNESDAY, "16:00"));
    }

    // REQ-S-11: a Completed booking (today 08:00-09:00 at 09:00) is still a booking of the day.
    @Test
    void completedBookingCountsAsABooking() {
        bookingRepository.save(new Booking(null, placeRepository.findById(seat12).orElseThrow(),
                userRepository.findById(member).orElseThrow(),
                at(TODAY, "08:00"), at(TODAY, "09:00"), BookingState.CONFIRMED));
        bookingService.create(i05, member, at(TODAY, "10:00"), at(TODAY, "11:00"), List.of());

        assertRejectedWith(BookingRejectionReason.DAILY_BOOKING_COUNT, i06, at(TODAY, "13:00"), at(TODAY, "14:00"));
    }

    // ---- CR-11: which cancelled bookings count as a booking (CD-02, CD-03) ----

    // The member has two 1-hour bookings on the day; the second one was cancelled with the given
    // reason. One more hour stays inside the 3 hours in every case.
    private void storeOneBookingAndOneCancelledBooking(CancelReason reason, Boolean countsTowardLimit) {
        bookingService.create(seat12, member, at("09:00"), at("10:00"), List.of());
        Booking b = bookingService.create(seat12, member, at("12:00"), at("13:00"), List.of());
        b.cancel(reason, countsTowardLimit);
        bookingRepository.save(b);
    }

    // CD-02 (Q-04): otherwise a member could book and cancel again and again.
    @Test
    void bookingCancelledByMemberCountsAsABooking() {
        storeOneBookingAndOneCancelledBooking(CancelReason.MEMBER, true);

        assertRejectedWith(BookingRejectionReason.DAILY_BOOKING_COUNT, i05, at("15:00"), at("16:00"));
    }

    // CD-03 (SQ-07): the choice of staff for the hours is also the choice for the booking.
    @Test
    void bookingCancelledByStaffCountsAsABookingWhenStaffChoseSo() {
        storeOneBookingAndOneCancelledBooking(CancelReason.STAFF, true);

        assertRejectedWith(BookingRejectionReason.DAILY_BOOKING_COUNT, i05, at("15:00"), at("16:00"));
    }

    @Test
    void bookingCancelledByStaffIsNoBookingWhenStaffChoseSo() {
        storeOneBookingAndOneCancelledBooking(CancelReason.STAFF, false);

        assertDoesNotThrow(() -> bookingService.create(i05, member, at("15:00"), at("16:00"), List.of()));
    }

    // ---- CR-11: order of the two daily limits and the next checks (REQ-S-22, DT-01) ----

    // R11 before R11a: 2 bookings with 3 hours, so one more hour breaks both limits.
    @Test
    void dailyLimitComesBeforeDailyBookingCount() {
        bookingService.create(seat12, member, at("09:00"), at("11:00"), List.of());
        bookingService.create(seat12, member, at("12:00"), at("13:00"), List.of());

        assertRejectedWith(BookingRejectionReason.DAILY_LIMIT, i05, at("15:00"), at("16:00"));
    }

    // R11a before R15 and R16: the third booking is for a place and an hour that are taken.
    @Test
    void dailyBookingCountComesBeforeOverlap() {
        bookingService.create(seat12, member, at("09:00"), at("10:00"), List.of());
        bookingService.create(seat12, member, at("12:00"), at("13:00"), List.of());

        assertRejectedWith(BookingRejectionReason.DAILY_BOOKING_COUNT, seat12, at("12:00"), at("13:00"));
    }
}
