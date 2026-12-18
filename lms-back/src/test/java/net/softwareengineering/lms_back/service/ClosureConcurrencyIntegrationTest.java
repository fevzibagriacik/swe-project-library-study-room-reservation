package net.softwareengineering.lms_back.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;

import net.softwareengineering.lms_back.entity.Booking;
import net.softwareengineering.lms_back.entity.BookingState;
import net.softwareengineering.lms_back.exception.BookingOverlapException;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.ClosureRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.seed.UserSeedLoader;

// REQ-S-19, REQ-S-09, S-05 E4 (KAN-48): a relocation never creates an overlap, also when members
// book the target place at the same time. The closure, the stored closure and the relocation run
// in one transaction, which takes the SQLite write lock when it starts (AD-07, KAN-31), so the
// closure and the booking requests run one after another.
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:sqlite:./target/test-closure-concurrency.db?busy_timeout=10000",
        "spring.datasource.hikari.maximum-pool-size=5"
})
class ClosureConcurrencyIntegrationTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 15);
    private static final LocalDateTime START = DAY.atTime(LocalTime.of(10, 0));
    private static final LocalDateTime END = DAY.atTime(LocalTime.of(12, 0));
    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");
    private static final List<String> MEMBER_EMAILS = List.of(
            "zeynep.kaya@library.test",
            "ali.demir@library.test",
            "emre.celik@library.test");

    // Fixed "now" (2026-12-14 09:00), so no booking of the test day is in use.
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
    private ClosureService closureService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ClosureRepository closureRepository;

    @Autowired
    private PlaceRepository placeRepository;

    @Autowired
    private UserRepository userRepository;

    private Booking x;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        closureRepository.deleteAll();
        x = bookingRepository.save(new Booking(null, placeRepository.findByCode("S-010").orElseThrow(),
                userRepository.findByEmail("ayse.yilmaz@library.test").orElseThrow(), START, END,
                BookingState.CONFIRMED));
    }

    // S-010 is closed 10:00-12:00 while three members book S-001, the lowest-numbered seat and so
    // the target of the relocation, for the same hours. Repeated 10 times, as in KAN-31.
    @RepeatedTest(10)
    void closureAndBookingsAtTheSameTimeCreateNoOverlap() throws Exception {
        Long s001 = placeRepository.findByCode("S-001").orElseThrow().getId();
        Long s010 = placeRepository.findByCode("S-010").orElseThrow().getId();
        Long staffId = userRepository.findByEmail(UserSeedLoader.MANAGER_EMAIL).orElseThrow().getId();
        List<Callable<Object>> requests = new ArrayList<>();
        requests.add(() -> closureService.close(s010, START, END, staffId));
        for (String email : MEMBER_EMAILS) {
            Long member = userRepository.findByEmail(email).orElseThrow().getId();
            requests.add(() -> bookingService.create(s001, member, START, END, List.of()));
        }

        ExecutorService pool = Executors.newFixedThreadPool(requests.size());
        CountDownLatch ready = new CountDownLatch(requests.size());
        CountDownLatch go = new CountDownLatch(1);
        List<Future<Object>> results = new ArrayList<>();
        try {
            for (Callable<Object> request : requests) {
                results.add(pool.submit(() -> {
                    ready.countDown();
                    go.await();
                    return request.call();
                }));
            }
            ready.await(5, TimeUnit.SECONDS);
            go.countDown();

            List<String> failures = new ArrayList<>();
            for (Future<Object> result : results) {
                try {
                    result.get(30, TimeUnit.SECONDS);
                } catch (ExecutionException e) {
                    if (!(e.getCause() instanceof BookingOverlapException)) {
                        failures.add(e.getCause().getClass().getSimpleName() + ": " + e.getCause().getMessage());
                    }
                }
            }
            assertEquals(List.of(), failures, "only OVERLAP rejections are expected");

            assertEquals(1, closureRepository.count(), "stored closures");
            Booking movedX = bookingRepository.findById(x.getId()).orElseThrow();
            assertEquals(BookingState.CONFIRMED, movedX.getState());
            assertNotEquals("S-010", movedX.getPlace().getCode());
            // No place holds two Confirmed bookings 10:00-12:00 (all bookings here have these hours).
            Map<String, Long> confirmedPerPlace = bookingRepository.findAll().stream()
                    .filter(booking -> booking.getState() == BookingState.CONFIRMED)
                    .collect(Collectors.groupingBy(booking -> booking.getPlace().getCode(), Collectors.counting()));
            assertTrue(confirmedPerPlace.values().stream().allMatch(count -> count == 1),
                    "Confirmed bookings per place: " + confirmedPerPlace);
            assertEquals(1L, confirmedPerPlace.get("S-001"));
        } finally {
            pool.shutdownNow();
        }
    }
}
