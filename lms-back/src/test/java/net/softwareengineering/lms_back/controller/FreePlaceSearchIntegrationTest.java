package net.softwareengineering.lms_back.controller;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import net.softwareengineering.lms_back.entity.Booking;
import net.softwareengineering.lms_back.entity.BookingState;
import net.softwareengineering.lms_back.entity.ClosedDay;
import net.softwareengineering.lms_back.entity.Closure;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.ClosedDayRepository;
import net.softwareengineering.lms_back.repository.ClosureRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.seed.UserSeedLoader;

// REQ-S-03, REQ-U-01 (KAN-38): GET /api/places/free lists the places that have no Confirmed
// booking overlapping the whole requested interval, filtered by type and floor.
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-free-search.db?busy_timeout=10000")
@WithMockUser(roles = "MEMBER")
class FreePlaceSearchIntegrationTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 15);
    private static final String MEMBER = "ayse.yilmaz@library.test";
    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");

    // Same fixed "now" as the booking tests: 2026-12-14 09:00, so 2026-12-15 is in the booking window.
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
    private MockMvc mockMvc;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PlaceRepository placeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ClosedDayRepository closedDayRepository;

    @Autowired
    private ClosureRepository closureRepository;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        closedDayRepository.deleteAll();
        closureRepository.deleteAll();
    }

    // Stored directly, so the test data does not depend on the booking rules.
    private void book(String placeCode, String start, String end, BookingState state) {
        bookingRepository.save(new Booking(null,
                placeRepository.findByCode(placeCode).orElseThrow(),
                userRepository.findByEmail(MEMBER).orElseThrow(),
                LocalDateTime.of(DAY, LocalTime.parse(start)),
                LocalDateTime.of(DAY, LocalTime.parse(end)),
                state));
    }

    private ResultActions search(String start, String end, String... filters) throws Exception {
        var request = get("/api/places/free").param("date", DAY.toString()).param("start", start).param("end", end);
        for (int i = 0; i < filters.length; i += 2) {
            request.param(filters[i], filters[i + 1]);
        }
        return mockMvc.perform(request);
    }

    // KAN-38 acceptance criterion: G-03 booked 10:00-12:00, a search for 11:00-12:00 does not list it.
    @Test
    void placeWithOverlappingConfirmedBookingIsNotListed() throws Exception {
        book("G-03", "10:00", "12:00", BookingState.CONFIRMED);

        search("11:00", "12:00", "type", "GROUP_ROOM")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(15))
                .andExpect(jsonPath("$[*].code", not(hasItem("G-03"))));
    }

    // KAN-38 acceptance criterion: a search for 12:00-13:00 lists G-03 ([start, end) intervals touch).
    @Test
    void placeBookedUntilTheSearchStartIsListed() throws Exception {
        book("G-03", "10:00", "12:00", BookingState.CONFIRMED);

        search("12:00", "13:00", "type", "GROUP_ROOM")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(16))
                .andExpect(jsonPath("$[*].code", hasItem("G-03")));
    }

    // REQ-S-03: only a Confirmed booking makes a place busy; a Cancelled one does not (S-02 E6).
    @Test
    void cancelledBookingDoesNotHideThePlace() throws Exception {
        book("G-03", "10:00", "12:00", BookingState.CANCELLED);

        search("11:00", "12:00", "type", "GROUP_ROOM")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(16));
    }

    // REQ-S-03: the floor and type filters work as in GET /api/places; without a filter all places are searched.
    @Test
    void filtersByFloorAndType() throws Exception {
        book("G-03", "10:00", "12:00", BookingState.CONFIRMED);

        search("10:00", "12:00")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(323));
        search("10:00", "12:00", "floor", "GROUND")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(174));
        search("10:00", "12:00", "floor", "FIRST", "type", "GROUP_ROOM")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(15));
    }

    // REQ-S-03 boundaries: the search interval follows REQ-S-04, REQ-S-06 and REQ-S-07, and an invalid
    // interval is rejected with the same reason codes as a booking (400 {"reason"}, REQ-S-22 error format).
    @ParameterizedTest(name = "{0} {1}-{2} is rejected with {3}")
    @CsvSource({
        "2026-12-15, 11:30, 12:00, NOT_FULL_HOUR",          // REQ-S-04
        "2026-12-15, 07:00, 09:00, OUTSIDE_OPENING_HOURS",  // REQ-S-06, before 08:00
        "2026-12-15, 21:00, 23:00, OUTSIDE_OPENING_HOURS",  // REQ-S-06, after 22:00
        "2026-12-13, 10:00, 11:00, OUTSIDE_BOOKING_WINDOW", // REQ-S-07, yesterday
        "2026-12-28, 10:00, 11:00, OUTSIDE_BOOKING_WINDOW"  // REQ-S-07, today + 14 days
    })
    void invalidIntervalIsRejectedWithItsReason(String date, String start, String end, String reason) throws Exception {
        mockMvc.perform(get("/api/places/free").param("date", date).param("start", start).param("end", end))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value(reason));
    }

    // REQ-S-04 (IR-06): a search without a start time is rejected with MISSING_TIME.
    @Test
    void missingStartIsRejectedWithMissingTime() throws Exception {
        mockMvc.perform(get("/api/places/free").param("date", DAY.toString()).param("end", "12:00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("MISSING_TIME"));
    }

    // A search whose end is not after its start has no interval to check. Booking rejects it with
    // INVALID_DURATION (REQ-S-05); the search uses the same code (KAN-38, confirmed in review, SRS REQ-S-03).
    @Test
    void endNotAfterStartIsRejectedWithInvalidDuration() throws Exception {
        search("12:00", "10:00")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("INVALID_DURATION"));
    }

    // REQ-S-03 names only REQ-S-04, REQ-S-06 and REQ-S-07: the 1-3 hour limit (REQ-S-05) and the
    // ended-hour rule (REQ-S-08) do not apply to a search, so these searches are answered.
    @Test
    void searchIsNotLimitedByBookingDurationOrEndedHours() throws Exception {
        search("08:00", "22:00", "type", "GROUP_ROOM")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(16));
        mockMvc.perform(get("/api/places/free").param("date", "2026-12-14").param("start", "08:00")
                        .param("end", "09:00").param("type", "GROUP_ROOM"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(16));
    }

    // REQ-S-03: if no place is free, the list is empty (the web UI shows the message).
    @Test
    void listIsEmptyWhenNoPlaceIsFree() throws Exception {
        for (int i = 1; i <= 16; i++) {
            book(String.format("G-%02d", i), "10:00", "12:00", BookingState.CONFIRMED);
        }

        search("10:00", "12:00", "floor", "FIRST", "type", "GROUP_ROOM")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // REQ-S-03, REQ-S-20 (KAN-57): on a closed day no place is listed; the day before is not
    // affected.
    @Test
    void noPlaceIsListedOnAClosedDay() throws Exception {
        closedDayRepository.save(new ClosedDay(null, DAY,
                userRepository.findByEmail(UserSeedLoader.MANAGER_EMAIL).orElseThrow(), LocalDateTime.of(2026, 12, 14, 8, 0)));

        search("10:00", "12:00")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(get("/api/places/free").param("date", DAY.minusDays(1).toString())
                        .param("start", "10:00").param("end", "12:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(324));
    }

    // REQ-S-03, REQ-S-19 (KAN-48): a place closed for maintenance in a part of the interval is not
    // listed; after the closure it is listed again.
    @Test
    void aPlaceClosedInTheIntervalIsNotListed() throws Exception {
        closureRepository.save(new Closure(null, placeRepository.findByCode("G-05").orElseThrow(),
                LocalDateTime.of(DAY, LocalTime.of(10, 0)), LocalDateTime.of(DAY, LocalTime.of(14, 0)),
                userRepository.findByEmail(UserSeedLoader.MANAGER_EMAIL).orElseThrow(),
                LocalDateTime.of(2026, 12, 14, 8, 0)));

        search("13:00", "15:00", "type", "GROUP_ROOM")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(15))
                .andExpect(jsonPath("$[*].code", not(hasItem("G-05"))));
        search("14:00", "16:00", "type", "GROUP_ROOM")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", hasItem("G-05")));
    }
}
