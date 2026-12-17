package net.softwareengineering.lms_back.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;

import net.softwareengineering.lms_back.exception.BookingOverlapException;
import net.softwareengineering.lms_back.exception.BookingRejectionReason;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;

// REQ-S-10 (REQ-C17, risk R-01): when several requests for the same place and interval
// arrive at the same time, exactly one booking is created and the others get OVERLAP.
// The pool has 5 connections as in application.properties, so the requests really run in parallel.
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:sqlite:./target/test-concurrency.db?busy_timeout=10000",
        "spring.datasource.hikari.maximum-pool-size=5"
})
class BookingConcurrencyIntegrationTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 15);
    // Five different seeded members (KAN-34, UserSeedLoader), one request each, so member rules
    // such as the daily limit or one place at a time (KAN-36) do not change the result.
    private static final List<String> MEMBER_EMAILS = List.of(
            "ayse.yilmaz@library.test",
            "ali.demir@library.test",
            "zeynep.kaya@library.test",
            "emre.celik@library.test",
            "elif.sahin@library.test");
    private static final int REQUESTS = MEMBER_EMAILS.size();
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

    // A seat: the test is about one place and simultaneous requests, so it needs no group
    // member list (a group room would need one, REQ-S-14, KAN-40).
    private Long place;
    private List<Long> members;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        place = placeRepository.findByCode("S-001").orElseThrow().getId();
        members = MEMBER_EMAILS.stream()
                .map(email -> userRepository.findByEmail(email).orElseThrow().getId())
                .toList();
    }

    // Repeated 10 times, as the acceptance criteria of KAN-31 ask.
    @RepeatedTest(10)
    void simultaneousRequestsCreateExactlyOneBooking() throws Exception {
        LocalDateTime start = DAY.atTime(LocalTime.of(10, 0));
        LocalDateTime end = DAY.atTime(LocalTime.of(12, 0));

        ExecutorService pool = Executors.newFixedThreadPool(REQUESTS);
        CountDownLatch ready = new CountDownLatch(REQUESTS);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<Object>> results = new ArrayList<>();
        try {
            for (Long member : members) {
                Callable<Object> request = () -> {
                    ready.countDown();
                    go.await();
                    return bookingService.create(place, member, start, end, List.of());
                };
                results.add(pool.submit(request));
            }
            ready.await(5, TimeUnit.SECONDS);
            go.countDown();

            int created = 0;
            List<Object> rejections = new ArrayList<>();
            for (Future<Object> result : results) {
                try {
                    result.get(30, TimeUnit.SECONDS);
                    created++;
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    rejections.add(cause instanceof BookingOverlapException overlap
                            ? overlap.getReason()
                            : cause.getClass().getSimpleName() + ": " + cause.getMessage());
                }
            }

            assertEquals(1, bookingRepository.count(), "bookings in the database");
            assertEquals(1, created, "requests that created a booking");
            List<Object> expected = new ArrayList<>();
            for (int i = 1; i < REQUESTS; i++) {
                expected.add(BookingRejectionReason.OVERLAP);
            }
            assertEquals(expected, rejections, "rejection reasons of the other requests");
        } finally {
            pool.shutdownNow();
        }
    }
}
