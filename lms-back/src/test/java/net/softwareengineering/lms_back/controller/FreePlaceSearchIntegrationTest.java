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
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;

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

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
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
}
