package net.softwareengineering.lms_back.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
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

import net.softwareengineering.lms_back.entity.Booking;
import net.softwareengineering.lms_back.exception.BookingRejectedException;
import net.softwareengineering.lms_back.exception.BookingRejectionReason;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;

// REQ-S-12 (S-02 E8): a member with 2 hours booked sends two 1-hour requests at the same time
// for different places and hours: one is accepted, the other is rejected with DAILY_LIMIT.
// Pool of 5 connections as in production, so both requests really run in parallel (KAN-31).
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:sqlite:./target/test-member-concurrency.db?busy_timeout=10000",
        "spring.datasource.hikari.maximum-pool-size=5"
})
class MemberDailyLimitConcurrencyIntegrationTest {

    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");
    private static final LocalDate DAY = LocalDate.of(2026, 12, 15);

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
        member = userRepository.findByEmail("ayse.yilmaz@library.test").orElseThrow().getId();
        bookingService.create(seat12, member, DAY.atTime(10, 0), DAY.atTime(12, 0), List.of());
    }

    @RepeatedTest(10)
    void twoSimultaneousRequestsKeepTheDailyLimit() throws Exception {
        List<Callable<Booking>> requests = List.of(
                () -> bookingService.create(i05, member, DAY.atTime(13, 0), DAY.atTime(14, 0), List.of()),
                () -> bookingService.create(i06, member, DAY.atTime(15, 0), DAY.atTime(16, 0), List.of()));

        ExecutorService pool = Executors.newFixedThreadPool(requests.size());
        CountDownLatch ready = new CountDownLatch(requests.size());
        CountDownLatch go = new CountDownLatch(1);
        List<Future<Booking>> results = new ArrayList<>();
        try {
            for (Callable<Booking> request : requests) {
                results.add(pool.submit(() -> {
                    ready.countDown();
                    go.await();
                    return request.call();
                }));
            }
            ready.await(5, TimeUnit.SECONDS);
            go.countDown();

            int created = 0;
            List<String> rejections = new ArrayList<>();
            for (Future<Booking> result : results) {
                try {
                    result.get(30, TimeUnit.SECONDS);
                    created++;
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    rejections.add(cause instanceof BookingRejectedException rejected
                            ? rejected.getReason().name()
                            : cause.getClass().getSimpleName() + ": " + cause.getMessage());
                }
            }

            assertEquals(1, created, "requests that created a booking");
            assertEquals(List.of(BookingRejectionReason.DAILY_LIMIT.name()), rejections);
            assertEquals(2, bookingRepository.count(), "bookings in the database");
        } finally {
            pool.shutdownNow();
        }
    }

    // REQ-S-12 version 2 (CR-11, KAN-46): a member with one 1-hour booking sends two 1-hour
    // requests at the same time. Both fit into the 3 hours, but together they are 3 bookings.
    @RepeatedTest(10)
    void twoSimultaneousRequestsKeepTheBookingCount() throws Exception {
        bookingRepository.deleteAll();
        bookingService.create(seat12, member, DAY.atTime(10, 0), DAY.atTime(11, 0), List.of());

        List<String> results = sendTogether(List.of(
                () -> bookingService.create(i05, member, DAY.atTime(13, 0), DAY.atTime(14, 0), List.of()),
                () -> bookingService.create(i06, member, DAY.atTime(15, 0), DAY.atTime(16, 0), List.of())));

        assertEquals(List.of("CREATED", BookingRejectionReason.DAILY_BOOKING_COUNT.name()), results);
        assertEquals(2, bookingRepository.count(), "bookings in the database");
    }

    // Starts all requests together; returns "CREATED" or the reason (else the error) of each, sorted.
    private static List<String> sendTogether(List<Callable<Booking>> requests) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(requests.size());
        CountDownLatch ready = new CountDownLatch(requests.size());
        try {
            List<Future<Booking>> answers = new ArrayList<>();
            for (Callable<Booking> request : requests) {
                answers.add(pool.submit(() -> {
                    ready.countDown();
                    ready.await();
                    return request.call();
                }));
            }
            List<String> results = new ArrayList<>();
            for (Future<Booking> answer : answers) {
                try {
                    answer.get(30, TimeUnit.SECONDS);
                    results.add("CREATED");
                } catch (ExecutionException e) {
                    results.add(e.getCause() instanceof BookingRejectedException rejected
                            ? rejected.getReason().name()
                            : String.valueOf(e.getCause()));
                }
            }
            results.sort(null);
            return results;
        } finally {
            pool.shutdownNow();
        }
    }
}
