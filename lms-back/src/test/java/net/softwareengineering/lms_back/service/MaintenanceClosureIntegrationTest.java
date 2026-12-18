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

    // REQ-S-22: step 10 (closed day) comes before step 11 (place closed).
    @Test
    void closedDayComesBeforePlaceClosed() {
        LocalDate sunday = LocalDate.of(2026, 12, 20);
        closedDayRepository.save(new ClosedDay(null, sunday, staff, TODAY.atTime(8, 0)));
        storeClosure("S-001", sunday, "10:00", "14:00");

        assertRejectedWith(BookingRejectionReason.CLOSED_DAY, "S-001", sunday, "10:00", "11:00");
    }
}
