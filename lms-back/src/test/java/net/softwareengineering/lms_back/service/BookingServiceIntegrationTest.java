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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;

import net.softwareengineering.lms_back.dto.GroupMemberRequest;
import net.softwareengineering.lms_back.entity.Booking;
import net.softwareengineering.lms_back.entity.BookingState;
import net.softwareengineering.lms_back.exception.BookingOverlapException;
import net.softwareengineering.lms_back.exception.BookingRejectionReason;
import net.softwareengineering.lms_back.exception.InvalidBookingTimeException;
import net.softwareengineering.lms_back.exception.ResourceNotFoundException;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;

// REQ-S-09 (REQ-C1, BR-10, scenario S-02): a booking that overlaps a Confirmed booking
// of the same place is rejected; adjacent intervals and other places are accepted.
@SpringBootTest
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-booking.db?busy_timeout=10000")
class BookingServiceIntegrationTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 15);

    // Seeded synthetic member (KAN-34, UserSeedLoader).
    private static final String MEMBER_EMAIL = "ayse.yilmaz@library.test";
    // KAN-36: the existing booking belongs to another member, so the daily limit (REQ-S-11)
    // and one place at a time (REQ-S-13) of the tested member do not hide the OVERLAP check.
    private static final String OTHER_MEMBER_EMAIL = "ali.demir@library.test";
    // G-03 and G-04 are group rooms of capacity 4 (KAN-27): every booking lists the booker
    // and 3 other seeded members (REQ-S-14, KAN-40). Nobody is in both groups.
    private static final List<GroupMemberRequest> GROUP = List.of(
            new GroupMemberRequest("Ayşe Yılmaz", MEMBER_EMAIL),
            new GroupMemberRequest("Zeynep Kaya", "zeynep.kaya@library.test"),
            new GroupMemberRequest("Emre Çelik", "emre.celik@library.test"),
            new GroupMemberRequest("Elif Şahin", "elif.sahin@library.test"));
    private static final List<GroupMemberRequest> OTHER_GROUP = List.of(
            new GroupMemberRequest("Ali Demir", OTHER_MEMBER_EMAIL),
            new GroupMemberRequest("Burak Yıldız", "burak.yildiz@library.test"),
            new GroupMemberRequest("Merve Aydın", "merve.aydin@library.test"),
            new GroupMemberRequest("Can Öztürk", "can.ozturk@library.test"));
    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");

    // The service checks the time rules (REQ-S-07, REQ-S-08) against "now", so the tests use a
    // fixed clock: today is 2026-12-14 09:00, and the test day 2026-12-15 is always bookable.
    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(LocalDateTime.of(2026, 12, 14, 9, 0).atZone(LIBRARY_ZONE).toInstant(),
                    LIBRARY_ZONE);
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

    private Long g03;
    private Long g04;
    private Long member;
    private Long otherMember;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        g03 = placeRepository.findByCode("G-03").orElseThrow().getId();
        g04 = placeRepository.findByCode("G-04").orElseThrow().getId();
        member = userRepository.findByEmail(MEMBER_EMAIL).orElseThrow().getId();
        otherMember = userRepository.findByEmail(OTHER_MEMBER_EMAIL).orElseThrow().getId();

        // Existing Confirmed booking of S-02: G-03, 10:00-12:00.
        bookingService.create(g03, otherMember, at("10:00"), at("12:00"), OTHER_GROUP);
    }

    private static LocalDateTime at(String time) {
        return LocalDateTime.of(DAY, LocalTime.parse(time));
    }

    @ParameterizedTest(name = "{0}-{1} overlaps 10:00-12:00 and is rejected with OVERLAP")
    @CsvSource({
        "10:00, 12:00", // identical (S-02 E3)
        "10:00, 11:00", // inner (S-02 E4)
        "09:00, 12:00", // enclosing
        "11:00, 13:00"  // partial (S-02 E5)
    })
    void rejectsOverlappingBookingForSamePlace(String start, String end) {
        BookingOverlapException ex = assertThrows(BookingOverlapException.class,
                () -> bookingService.create(g03, member, at(start), at(end), GROUP));
        assertEquals(BookingRejectionReason.OVERLAP, ex.getReason());
    }

    @ParameterizedTest(name = "{0}-{1} touches 10:00-12:00 and is accepted")
    @CsvSource({
        "09:00, 10:00", // ends when the existing booking starts (S-02 E2)
        "12:00, 13:00"  // starts when the existing booking ends (S-02 E1)
    })
    void acceptsAdjacentBooking(String start, String end) {
        assertDoesNotThrow(() -> bookingService.create(g03, member, at(start), at(end), GROUP));
    }

    @Test
    void acceptsSameHoursForAnotherPlace() {
        assertDoesNotThrow(() -> bookingService.create(g04, member, at("10:00"), at("12:00"), GROUP));
    }

    @Test
    void rejectedRequestKeepsExistingBookingAndCreatesNone() {
        assertThrows(BookingOverlapException.class,
                () -> bookingService.create(g03, member, at("11:00"), at("13:00"), GROUP));

        List<Booking> all = bookingRepository.findAll();
        assertEquals(1, all.size());
        assertEquals(at("10:00"), all.get(0).getStart());
        assertEquals(at("12:00"), all.get(0).getEnd());
    }

    // REQ-S-22 steps 1-6: the service runs the time rules before it stores a booking.
    @Test
    void rejectsTimeNotOnFullHoursAndCreatesNone() {
        InvalidBookingTimeException ex = assertThrows(InvalidBookingTimeException.class,
                () -> bookingService.create(g04, member, at("10:30"), at("14:30"), GROUP));
        assertEquals(BookingRejectionReason.NOT_FULL_HOUR, ex.getReason());
        assertEquals(1, bookingRepository.count());
    }

    // REQ-S-22: the time rules (steps 1-6) come before the overlap check (step 12).
    // 10:30-11:30 is not on full hours and also overlaps the existing 10:00-12:00 booking.
    @Test
    void timeRulesComeBeforeOverlapCheck() {
        InvalidBookingTimeException ex = assertThrows(InvalidBookingTimeException.class,
                () -> bookingService.create(g03, member, at("10:30"), at("11:30"), GROUP));
        assertEquals(BookingRejectionReason.NOT_FULL_HOUR, ex.getReason());
    }

    // FS-01, SRS Section 8.2: an unknown place or member returns 404 before any rule check,
    // so a request that also breaks a time rule is reported as "not found".
    @Test
    void unknownPlaceIsReportedBeforeTimeRules() {
        assertThrows(ResourceNotFoundException.class,
                () -> bookingService.create(Long.MAX_VALUE, member, at("10:30"), at("14:30"), GROUP));
    }

    @Test
    void unknownMemberIsReportedBeforeTimeRules() {
        assertThrows(ResourceNotFoundException.class,
                () -> bookingService.create(g04, Long.MAX_VALUE, at("10:30"), at("14:30"), GROUP));
    }

    @Test
    void cancelledBookingDoesNotBlockThePlace() {
        // S-02 E6: the existing 10:00-12:00 booking was cancelled, so the place is free again.
        Booking existing = bookingRepository.findAll().get(0);
        existing.setState(BookingState.CANCELLED);
        bookingRepository.save(existing);

        assertDoesNotThrow(() -> bookingService.create(g03, member, at("10:00"), at("12:00"), GROUP));
    }
}