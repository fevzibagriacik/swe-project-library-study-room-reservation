package net.softwareengineering.lms_back.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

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
import net.softwareengineering.lms_back.entity.ClosedDay;
import net.softwareengineering.lms_back.entity.Closure;
import net.softwareengineering.lms_back.entity.User;
import net.softwareengineering.lms_back.exception.BookingRejectedException;
import net.softwareengineering.lms_back.exception.BookingRejectionReason;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.ClosedDayRepository;
import net.softwareengineering.lms_back.repository.ClosureRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.seed.UserSeedLoader;

// KAN-48: REQ-S-19 (IR-02, SQ-11 ... SQ-14, CR-07, CR-08), FS-02, scenario S-05. Closing a place
// for maintenance and what happens to the bookings of the place; a booking request for a closed
// place is rejected with PLACE_CLOSED at step 11 of REQ-S-22 (DT-01 R14).
@SpringBootTest
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-maintenance-closure.db?busy_timeout=10000")
class MaintenanceClosureIntegrationTest {

    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");
    // Fixed "now": Tuesday 2026-12-15 10:30 (the time of the SQ-13 example). The examples of
    // REQ-S-19 take place tomorrow, so that no booking is in use.
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 15);
    private static final LocalDate TOMORROW = TODAY.plusDays(1);

    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(TODAY.atTime(10, 30).atZone(LIBRARY_ZONE).toInstant(), LIBRARY_ZONE);
        }
    }

    @Autowired
    private BookingService bookingService;

    @Autowired
    private ClosureService closureService;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ClosureRepository closureRepository;

    @Autowired
    private ClosedDayRepository closedDayRepository;

    @Autowired
    private PlaceRepository placeRepository;

    @Autowired
    private UserRepository userRepository;

    private User ayse;
    private User zeynep;
    private User staff;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        closureRepository.deleteAll();
        closedDayRepository.deleteAll();
        ayse = userRepository.findByEmail("ayse.yilmaz@library.test").orElseThrow();
        zeynep = userRepository.findByEmail("zeynep.kaya@library.test").orElseThrow();
        staff = userRepository.findByEmail(UserSeedLoader.MANAGER_EMAIL).orElseThrow();
    }

    private static LocalDateTime at(LocalDate day, String time) {
        return LocalDateTime.of(day, LocalTime.parse(time));
    }

    private Long placeId(String code) {
        return placeRepository.findByCode(code).orElseThrow().getId();
    }

    // Stored directly, so that the bookings of the place stay as they are.
    private void storeClosure(String placeCode, LocalDate day, String start, String end) {
        closureRepository.save(new Closure(null, placeRepository.findByCode(placeCode).orElseThrow(),
                at(day, start), at(day, end), staff, TODAY.atTime(8, 0)));
    }

    // Stored directly: the booking rules are not under test when the data is made.
    private Booking store(String placeCode, User booker, LocalDate day, String start, String end) {
        return bookingRepository.save(new Booking(null, placeRepository.findByCode(placeCode).orElseThrow(),
                booker, at(day, start), at(day, end), BookingState.CONFIRMED));
    }

    private void assertRejectedWith(BookingRejectionReason reason, String placeCode, LocalDate day,
            String start, String end) {
        BookingRejectedException ex = assertThrows(BookingRejectedException.class,
                () -> bookingService.create(placeId(placeCode), ayse.getId(), at(day, start), at(day, end),
                        List.of()));
        assertEquals(reason, ex.getReason());
    }

    // REQ-S-19: a booking request for a closed period is rejected with PLACE_CLOSED, also if it
    // only overlaps the closure.
    @Test
    void bookingInAClosureIsRejectedWithPlaceClosed() {
        storeClosure("S-001", TOMORROW, "10:00", "14:00");

        assertRejectedWith(BookingRejectionReason.PLACE_CLOSED, "S-001", TOMORROW, "12:00", "13:00");
        assertRejectedWith(BookingRejectionReason.PLACE_CLOSED, "S-001", TOMORROW, "13:00", "15:00");
        assertEquals(0, bookingRepository.count());
    }

    // The closure ends at 14:00: 14:00-15:00 and another place are not affected.
    @Test
    void bookingAfterTheClosureOrAtAnotherPlaceIsAccepted() {
        storeClosure("S-001", TOMORROW, "10:00", "14:00");

        assertDoesNotThrow(() -> bookingService.create(placeId("S-001"), ayse.getId(),
                at(TOMORROW, "14:00"), at(TOMORROW, "15:00"), List.of()));
        assertDoesNotThrow(() -> bookingService.create(placeId("S-002"), zeynep.getId(),
                at(TOMORROW, "10:00"), at(TOMORROW, "11:00"), List.of()));
    }

    // REQ-S-22: step 11 (place closed) comes before step 12 (overlap at the place).
    @Test
    void placeClosedComesBeforeOverlap() {
        store("S-001", zeynep, TOMORROW, "10:00", "11:00");
        storeClosure("S-001", TOMORROW, "10:00", "14:00");

        assertRejectedWith(BookingRejectionReason.PLACE_CLOSED, "S-001", TOMORROW, "10:00", "11:00");
    }

    private User member(String email) {
        return userRepository.findByEmail(email).orElseThrow();
    }

    private Booking reload(Booking booking) {
        return bookingRepository.findById(booking.getId()).orElseThrow();
    }

    private void close(String placeCode, LocalDate day, String start, String end) {
        closureService.close(placeId(placeCode), at(day, start), at(day, end), staff.getId());
    }

    // REQ-S-19, CR-08: a booking cancelled through maintenance; none of its hours count.
    private void assertCancelledThroughMaintenance(Booking booking) {
        Booking stored = reload(booking);
        assertEquals(BookingState.CANCELLED, stored.getState());
        assertEquals(CancelReason.MAINTENANCE, stored.getCancelReason());
        assertEquals(0, stored.countedHours());
    }

    // Scenario S-05 (REQ-S-19 example 1, SQ-12, CR-07, CR-08): G-05 is closed 10:00-14:00. X (4
    // people, 10:00-12:00) moves as a whole to G-06, the lowest-numbered free 4-person room (G-03
    // and G-04 are booked), not to G-02 (6 people) or G-01 (8 people). Y (12:00-13:00) is
    // cancelled because no 4-person room is free; its hour does not count.
    @Test
    void scenarioS05MovesXToG06AndCancelsY() {
        Booking x = store("G-05", ayse, TOMORROW, "10:00", "12:00");
        x.getParticipants().addAll(List.of(zeynep, member("ali.demir@library.test"),
                member("emre.celik@library.test")));
        x = bookingRepository.save(x);
        Booking y = store("G-05", member("elif.sahin@library.test"), TOMORROW, "12:00", "13:00");
        User other = member("burak.yildiz@library.test");
        store("G-03", other, TOMORROW, "10:00", "12:00");
        store("G-04", member("merve.aydin@library.test"), TOMORROW, "10:00", "12:00");
        for (int room = 3; room <= 14; room++) {
            if (room != 5) {
                store(String.format("G-%02d", room), other, TOMORROW, "12:00", "13:00");
            }
        }

        close("G-05", TOMORROW, "10:00", "14:00");

        Booking movedX = reload(x);
        assertEquals("G-06", movedX.getPlace().getCode());
        assertEquals(BookingState.CONFIRMED, movedX.getState());
        assertEquals(at(TOMORROW, "10:00"), movedX.getStart());
        assertEquals(at(TOMORROW, "12:00"), movedX.getEnd());
        // The 4 people stay in X (CR-07): each of them takes part in the booking at G-06.
        for (User person : List.of(ayse, zeynep, member("ali.demir@library.test"), member("emre.celik@library.test"))) {
            assertEquals(List.of("G-06"), bookingRepository.findByMember(person.getId()).stream()
                    .map(b -> b.getPlace().getCode()).toList());
        }
        assertEquals(2, movedX.countedHours());
        assertCancelledThroughMaintenance(y);
    }

    // REQ-S-19 (A-02, A-03): a seat booking moves to the lowest-numbered free seat, also on
    // another floor (S-200 is on the first floor, S-002 on the ground floor; S-001 is booked).
    @Test
    void aSeatBookingMovesToTheLowestFreeSeatAlsoOnAnotherFloor() {
        Booking booking = store("S-200", ayse, TOMORROW, "09:00", "11:00");
        store("S-001", zeynep, TOMORROW, "10:00", "11:00");

        close("S-200", TOMORROW, "10:00", "12:00");

        Booking moved = reload(booking);
        assertEquals("S-002", moved.getPlace().getCode());
        assertEquals(at(TOMORROW, "09:00"), moved.getStart());
        assertEquals(at(TOMORROW, "11:00"), moved.getEnd());
        assertEquals(BookingState.CONFIRMED, moved.getState());
    }

    // REQ-S-09, S-05 E4: a relocation never creates an overlap. G-03 has a Confirmed booking in
    // a part of the hours and G-04 is closed in a part of them, so both are skipped; a Cancelled
    // booking does not block G-06 (S-02 E6), so the booking moves there.
    @Test
    void aRelocationSkipsPlacesThatAreBookedOrClosed() {
        Booking booking = store("G-05", ayse, TOMORROW, "10:00", "12:00");
        store("G-03", zeynep, TOMORROW, "11:00", "12:00");
        storeClosure("G-04", TOMORROW, "09:00", "11:00");
        Booking cancelled = store("G-06", member("ali.demir@library.test"), TOMORROW, "10:00", "12:00");
        cancelled.cancel(CancelReason.MEMBER, true);
        bookingRepository.save(cancelled);

        close("G-05", TOMORROW, "10:00", "12:00");

        assertEquals("G-06", reload(booking).getPlace().getCode());
        assertEquals(1, bookingRepository.findAll().stream()
                .filter(b -> b.getPlace().getCode().equals("G-06") && b.getState() == BookingState.CONFIRMED)
                .count());
    }

    // The examples below close G-01 (8 people); G-16, the only other 8-person room, is booked by
    // another member in the hours of the booking, so no room is free for a relocation.
    private Booking bookingOfG01WithoutFreeRoom(String start, String end) {
        store("G-16", member("burak.yildiz@library.test"), TOMORROW, start, end);
        return store("G-01", ayse, TOMORROW, start, end);
    }

    private void assertKeeps(Booking booking, String start, String end, long countedHours) {
        Booking stored = reload(booking);
        assertEquals("G-01", stored.getPlace().getCode());
        assertEquals(BookingState.CONFIRMED, stored.getState());
        assertEquals(at(TOMORROW, start), stored.getStart());
        assertEquals(at(TOMORROW, end), stored.getEnd());
        assertEquals(countedHours, stored.countedHours());
    }

    // REQ-S-19 example 2 (SQ-11): 09:00-11:00 with a closure from 10:00 and no free place keeps
    // 09:00-10:00, which counts 1 hour.
    @Test
    void aBookingThatStartsBeforeTheClosureKeepsTheHoursBefore() {
        Booking booking = bookingOfG01WithoutFreeRoom("09:00", "11:00");

        close("G-01", TOMORROW, "10:00", "14:00");

        assertKeeps(booking, "09:00", "10:00", 1);
    }

    // REQ-S-19 example 4 (client review 2026-12-06): 13:00-15:00 with a closure 10:00-14:00 and no
    // free place keeps 14:00-15:00, which counts 1 hour.
    @Test
    void aBookingThatStartsInsideTheClosureKeepsTheHoursAfter() {
        Booking booking = bookingOfG01WithoutFreeRoom("13:00", "15:00");

        close("G-01", TOMORROW, "10:00", "14:00");

        assertKeeps(booking, "14:00", "15:00", 1);
    }

    // REQ-S-19 example 5 (IR-02): 09:00-12:00 with a closure 10:00-11:00 and no free place keeps
    // only 09:00-10:00; it is not split into two parts, 10:00-12:00 does not count.
    @Test
    void aBookingAroundTheClosureKeepsOnlyTheHoursBefore() {
        Booking booking = bookingOfG01WithoutFreeRoom("09:00", "12:00");

        close("G-01", TOMORROW, "10:00", "11:00");

        assertKeeps(booking, "09:00", "10:00", 1);
        assertEquals(1, bookingRepository.findAll().stream()
                .filter(b -> b.getPlace().getCode().equals("G-01")).count());
    }

    // REQ-S-19 example 3 (SQ-13), FS-02 step 2a: at 10:30 staff close S-010 from 10:00 while a
    // booking 10:00-12:00 is in use. It ends at once and is not moved, although S-001 is free;
    // none of its hours count. The same holds for a booking 09:00-11:00 of S-011.
    @Test
    void aBookingInUseEndsAtOnceIsNotMovedAndNoneOfItsHoursCount() {
        Booking inUse = store("S-010", ayse, TODAY, "10:00", "12:00");
        Booking startedEarlier = store("S-011", zeynep, TODAY, "09:00", "11:00");

        close("S-010", TODAY, "10:00", "12:00");
        close("S-011", TODAY, "10:00", "12:00");

        assertCancelledThroughMaintenance(inUse);
        assertEquals("S-010", reload(inUse).getPlace().getCode());
        assertCancelledThroughMaintenance(startedEarlier);
        assertEquals("S-011", reload(startedEarlier).getPlace().getCode());
    }

    // REQ-S-22: step 10 (closed day) comes before step 11 (place closed).
    @Test
    void closedDayComesBeforePlaceClosed() {
        LocalDate sunday = LocalDate.of(2026, 12, 20);
        closedDayRepository.save(new ClosedDay(null, sunday, staff, TODAY.atTime(8, 0)));
        storeClosure("S-001", sunday, "10:00", "14:00");

        assertRejectedWith(BookingRejectionReason.CLOSED_DAY, "S-001", sunday, "10:00", "11:00");
    }

    // ---- CR-11 (KAN-46): which bookings count as a booking of the day after a closure ----

    // CD-03 (CR-08): G-01 is closed and no 8-person room is free, so the booking is cancelled
    // through maintenance and adds no booking; with one other booking a second one is accepted.
    @Test
    void aBookingCancelledThroughMaintenanceIsNoBookingOfTheDay() {
        Booking booking = bookingOfG01WithoutFreeRoom("10:00", "11:00");
        store("S-001", ayse, TOMORROW, "14:00", "15:00");

        close("G-01", TOMORROW, "10:00", "14:00");

        assertCancelledThroughMaintenance(booking);
        assertDoesNotThrow(() -> bookingService.create(placeId("S-001"), ayse.getId(),
                at(TOMORROW, "16:00"), at(TOMORROW, "17:00"), List.of()));
    }

    // CD-03 (SQ-11): a trimmed booking stays Confirmed and counts once, as its kept hour does.
    @Test
    void aTrimmedBookingCountsAsOneBooking() {
        Booking booking = bookingOfG01WithoutFreeRoom("09:00", "11:00");

        close("G-01", TOMORROW, "10:00", "14:00");

        assertKeeps(booking, "09:00", "10:00", 1);
        assertDoesNotThrow(() -> bookingService.create(placeId("S-001"), ayse.getId(),
                at(TOMORROW, "14:00"), at(TOMORROW, "15:00"), List.of()));
        assertRejectedWith(BookingRejectionReason.DAILY_BOOKING_COUNT, "S-001", TOMORROW, "16:00", "17:00");
    }

    // CD-06 (REQ-S-19): a relocated booking stays the same booking and counts once.
    @Test
    void aRelocatedBookingCountsAsOneBooking() {
        Booking booking = store("I-05", ayse, TOMORROW, "10:00", "11:00");

        close("I-05", TOMORROW, "10:00", "14:00");

        assertEquals("I-01", reload(booking).getPlace().getCode());
        assertDoesNotThrow(() -> bookingService.create(placeId("S-001"), ayse.getId(),
                at(TOMORROW, "14:00"), at(TOMORROW, "15:00"), List.of()));
        assertRejectedWith(BookingRejectionReason.DAILY_BOOKING_COUNT, "S-001", TOMORROW, "16:00", "17:00");
    }
}
