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
import net.softwareengineering.lms_back.entity.ClosedDay;
import net.softwareengineering.lms_back.entity.User;
import net.softwareengineering.lms_back.exception.BookingRejectedException;
import net.softwareengineering.lms_back.exception.BookingRejectionReason;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.ClosedDayRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.seed.UserSeedLoader;

// KAN-57: REQ-S-20 a booking on a closed day is rejected with CLOSED_DAY, at step 10 of the
// check order of REQ-S-22 (DT-01 R13).
@SpringBootTest
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-closed-day-rules.db?busy_timeout=10000")
class ClosedDayBookingRulesIntegrationTest {

    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");
    // Fixed "now": 2026-12-15 09:00. The closed day is Sunday 2026-12-20, inside the booking window.
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 15);
    private static final LocalDate CLOSED = LocalDate.of(2026, 12, 20);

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
    private ClosedDayRepository closedDayRepository;

    @Autowired
    private PlaceRepository placeRepository;

    @Autowired
    private UserRepository userRepository;

    private Long seat1;
    private Long seat2;
    private User ayse;
    private User zeynep;

    // The closed day is stored directly: the bookings below stay Confirmed, so the order of the
    // checks can be tested (entering a closed day would cancel them).
    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        closedDayRepository.deleteAll();
        seat1 = placeRepository.findByCode("S-001").orElseThrow().getId();
        seat2 = placeRepository.findByCode("S-002").orElseThrow().getId();
        ayse = userRepository.findByEmail("ayse.yilmaz@library.test").orElseThrow();
        zeynep = userRepository.findByEmail("zeynep.kaya@library.test").orElseThrow();
        User staff = userRepository.findByEmail(UserSeedLoader.MANAGER_EMAIL).orElseThrow();
        closedDayRepository.save(new ClosedDay(null, CLOSED, staff, TODAY.atTime(8, 0)));
    }

    private static LocalDateTime at(LocalDate day, String time) {
        return LocalDateTime.of(day, LocalTime.parse(time));
    }

    private void storeConfirmed(Long placeId, User booker, String start, String end) {
        bookingRepository.save(new Booking(null, placeRepository.findById(placeId).orElseThrow(), booker,
                at(CLOSED, start), at(CLOSED, end), BookingState.CONFIRMED));
    }

    private void assertRejectedWith(BookingRejectionReason reason, Long placeId, LocalDateTime start,
            LocalDateTime end) {
        BookingRejectedException ex = assertThrows(BookingRejectedException.class,
                () -> bookingService.create(placeId, ayse.getId(), start, end, List.of()));
        assertEquals(reason, ex.getReason());
    }

    @Test
    void aBookingOnAClosedDayIsRejectedWithClosedDay() {
        assertRejectedWith(BookingRejectionReason.CLOSED_DAY, seat1, at(CLOSED, "10:00"), at(CLOSED, "11:00"));
        assertEquals(0, bookingRepository.count());
    }

    @Test
    void theDayAfterAClosedDayCanBeBooked() {
        LocalDate next = CLOSED.plusDays(1);
        assertDoesNotThrow(() -> bookingService.create(seat1, ayse.getId(), at(next, "10:00"), at(next, "11:00"),
                List.of()));
    }

    // REQ-S-22: step 8 (daily limit) comes before step 10 (closed day).
    @Test
    void dailyLimitComesBeforeClosedDay() {
        storeConfirmed(seat2, ayse, "08:00", "10:00");

        assertRejectedWith(BookingRejectionReason.DAILY_LIMIT, seat1, at(CLOSED, "10:00"), at(CLOSED, "12:00"));
    }

    // REQ-S-22: step 10 (closed day) comes before step 12 (overlap at the place).
    @Test
    void closedDayComesBeforeOverlap() {
        storeConfirmed(seat1, zeynep, "10:00", "11:00");

        assertRejectedWith(BookingRejectionReason.CLOSED_DAY, seat1, at(CLOSED, "10:00"), at(CLOSED, "11:00"));
    }
}
