package net.softwareengineering.lms_back.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;

import net.softwareengineering.lms_back.entity.Role;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;

// D-18 (KAN-73, found in KAN-48 and KAN-46, analysed in KAN-63; REQ-S-10, AD-07, risk R-01):
// the reproduction of KAN-63 as a test. Another connection holds the SQLite write lock until a
// booking fails with SQLITE_BUSY, then releases it. The bookings that follow must either succeed
// or be rejected without being stored: no booking may be stored when the member gets an error.
// One pooled connection as in the reproduction, so the connection of the failed booking is the one
// that serves the next requests; a short busy_timeout keeps the test fast.
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:sqlite:./target/test-lock-timeout.db",
        "spring.datasource.hikari.maximum-pool-size=1",
        "spring.datasource.hikari.data-source-properties.busy_timeout=500"
})
class BookingAfterLockTimeoutIntegrationTest {

    private static final String DB_URL = "jdbc:sqlite:./target/test-lock-timeout.db";
    private static final int FOLLOWING_BOOKINGS = 5;
    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");

    // Fixed "now" (2026-12-14 09:00), so the test day 2026-12-15 is always bookable.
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

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
    }

    @Test
    void noBookingIsStoredWhenTheMemberGetsAnErrorAfterALockTimeout() throws Exception {
        // One member and one seat per request, so no booking rule (daily limit, overlap) applies.
        List<Long> members = userRepository.findByRole(Role.MEMBER).stream()
                .limit(FOLLOWING_BOOKINGS + 1).map(user -> user.getId()).toList();
        List<Long> seats = new ArrayList<>();
        for (int i = 1; i <= FOLLOWING_BOOKINGS + 1; i++) {
            seats.add(placeRepository.findByCode(String.format("S-%03d", i)).orElseThrow().getId());
        }
        LocalDateTime start = LocalDateTime.of(2026, 12, 15, 10, 0);
        LocalDateTime end = start.plusHours(2);

        // 1. Another program holds the write lock: the first booking fails with SQLITE_BUSY.
        boolean firstFailed;
        try (Connection other = DriverManager.getConnection(DB_URL);
                Statement lock = other.createStatement()) {
            lock.execute("BEGIN IMMEDIATE");
            firstFailed = tryToBook(members.get(0), seats.get(0), start, end);
            lock.execute("ROLLBACK");
        }
        assertTrue(firstFailed, "the first booking must fail while another connection holds the lock");
        assertEquals(0, bookingRepository.findByMember(members.get(0)).size(),
                "the failed first booking must not be stored");

        // 2. The lock is released. Each following booking either succeeds or is not stored.
        List<String> storedAfterError = new ArrayList<>();
        int succeeded = 0;
        for (int i = 1; i <= FOLLOWING_BOOKINGS; i++) {
            boolean failed = tryToBook(members.get(i), seats.get(i), start, end);
            int stored = bookingRepository.findByMember(members.get(i)).size();
            if (failed && stored > 0) {
                storedAfterError.add("booking " + i);
            }
            if (!failed) {
                succeeded++;
            }
        }
        assertEquals(List.of(), storedAfterError, "bookings stored although the member got an error");
        assertEquals(succeeded, bookingRepository.count(), "only the successful bookings are stored");
    }

    // true when the member gets an error, as an HTTP 500 or any rejection would show it.
    private boolean tryToBook(Long member, Long seat, LocalDateTime start, LocalDateTime end) {
        try {
            bookingService.create(seat, member, start, end, null);
            return false;
        } catch (RuntimeException error) {
            return true;
        }
    }
}
