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

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;

import net.softwareengineering.lms_back.dto.GroupMemberRequest;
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

// KAN-49: REQ-S-21 a blocked member's booking request is rejected with MEMBER_BLOCKED, at step 9
// of the check order of REQ-S-22 (DT-01 R12); after unblocking the member can book again.
@SpringBootTest
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-member-block.db?busy_timeout=10000")
class MemberBlockIntegrationTest {

    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");
    // Fixed "now": 2026-12-15 09:00. The booking day is 2026-12-16.
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 15);
    private static final LocalDate DAY = LocalDate.of(2026, 12, 16);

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
    private User ali;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        closedDayRepository.deleteAll();
        seat1 = placeRepository.findByCode("S-001").orElseThrow().getId();
        seat2 = placeRepository.findByCode("S-002").orElseThrow().getId();
        ali = userRepository.findByEmail("ali.demir@library.test").orElseThrow();
    }

    // The seeded accounts are shared by the tests of this class: no block stays behind.
    @AfterEach
    void unblockEverybody() {
        userRepository.findAll().forEach(user -> {
            user.setBlocked(false);
            userRepository.save(user);
        });
    }

    private void setBlocked(User user, boolean blocked) {
        User stored = userRepository.findById(user.getId()).orElseThrow();
        stored.setBlocked(blocked);
        userRepository.save(stored);
    }

    private static LocalDateTime at(String time) {
        return LocalDateTime.of(DAY, LocalTime.parse(time));
    }

    private void assertRejectedWith(BookingRejectionReason reason, Long placeId, String start, String end) {
        BookingRejectedException ex = assertThrows(BookingRejectedException.class,
                () -> bookingService.create(placeId, ali.getId(), at(start), at(end), List.of()));
        assertEquals(reason, ex.getReason());
    }

    // REQ-S-21: rejected while blocked; after unblocking the same request is accepted.
    @Test
    void blockedMemberIsRejectedUntilUnblocked() {
        setBlocked(ali, true);

        assertRejectedWith(BookingRejectionReason.MEMBER_BLOCKED, seat1, "10:00", "11:00");
        assertEquals(0, bookingRepository.count());

        setBlocked(ali, false);
        assertDoesNotThrow(() -> bookingService.create(seat1, ali.getId(), at("10:00"), at("11:00"), List.of()));
    }

    // REQ-S-22: step 8 (daily limit) comes before step 9 (blocked).
    @Test
    void dailyLimitComesBeforeMemberBlocked() {
        bookingRepository.save(new Booking(null, placeRepository.findById(seat2).orElseThrow(), ali,
                at("08:00"), at("10:00"), BookingState.CONFIRMED));
        setBlocked(ali, true);

        assertRejectedWith(BookingRejectionReason.DAILY_LIMIT, seat1, "10:00", "12:00");
    }

    // REQ-S-22: step 9 (blocked) comes before step 10 (closed day).
    @Test
    void memberBlockedComesBeforeClosedDay() {
        User staff = userRepository.findByEmail(UserSeedLoader.MANAGER_EMAIL).orElseThrow();
        closedDayRepository.save(new ClosedDay(null, DAY, staff, TODAY.atTime(8, 0)));
        setBlocked(ali, true);

        assertRejectedWith(BookingRejectionReason.MEMBER_BLOCKED, seat1, "10:00", "11:00");
    }

    // IR-04: Deniz books G-03 for Deniz, Ali, Can and Ece while Ali is blocked: rejected with
    // MEMBER_BLOCKED, so a block cannot be bypassed through another member's group booking.
    @Test
    void groupRequestListingABlockedMemberIsRejected() {
        setBlocked(ali, true);
        Long g03 = placeRepository.findByCode("G-03").orElseThrow().getId();
        Long deniz = userRepository.findByEmail("deniz.dogan@library.test").orElseThrow().getId();
        List<GroupMemberRequest> group = List.of(
                new GroupMemberRequest("Deniz Doğan", "deniz.dogan@library.test"),
                new GroupMemberRequest("Ali Demir", "ali.demir@library.test"),
                new GroupMemberRequest("Can Öztürk", "can.ozturk@library.test"),
                new GroupMemberRequest("Ece Kılıç", "ece.kilic@library.test"));

        BookingRejectedException ex = assertThrows(BookingRejectedException.class,
                () -> bookingService.create(g03, deniz, at("10:00"), at("12:00"), group));
        assertEquals(BookingRejectionReason.MEMBER_BLOCKED, ex.getReason());
        assertEquals(0, bookingRepository.count());
    }
}
