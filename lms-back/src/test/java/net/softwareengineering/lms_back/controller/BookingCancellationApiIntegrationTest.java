package net.softwareengineering.lms_back.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import net.softwareengineering.lms_back.entity.Booking;
import net.softwareengineering.lms_back.entity.BookingState;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.seed.UserSeedLoader;
import net.softwareengineering.lms_back.service.BookingService;

// REQ-S-15 ... REQ-S-18, SRS Section 8.2, KAN-41: POST /api/bookings/{id}/cancel cancels a
// booking for the logged-in account. 200 with the booking, 400 {"reason": "<CODE>"} for a
// rejected request, 404 for an unknown booking, 401 without login.
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-booking-cancel-api.db?busy_timeout=10000")
class BookingCancellationApiIntegrationTest {

    private static final String MEMBER = "ayse.yilmaz@library.test";
    private static final String OTHER_MEMBER = "ali.demir@library.test";
    private static final String STAFF = UserSeedLoader.MANAGER_EMAIL;
    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");

    // Same fixed "now" as BookingControllerIntegrationTest: 2026-12-14 09:00.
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
    private BookingService bookingService;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PlaceRepository placeRepository;

    @Autowired
    private UserRepository userRepository;

    // A booking of MEMBER at I-05 on 2026-12-15 10:00-12:00.
    private Booking booking;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        Long i05 = placeRepository.findByCode("I-05").orElseThrow().getId();
        Long member = userRepository.findByEmail(MEMBER).orElseThrow().getId();
        booking = bookingService.create(i05, member, LocalDateTime.of(2026, 12, 15, 10, 0),
                LocalDateTime.of(2026, 12, 15, 12, 0), null);
    }

    // KAN-53: log in once through POST /api/auth/login, then use the session only.
    private MockHttpSession login(String email, String password) throws Exception {
        return (MockHttpSession) mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);
    }

    private MockHttpServletRequestBuilder cancel(Long bookingId) {
        return post("/api/bookings/" + bookingId + "/cancel").with(csrf());
    }

    private BookingState storedState() {
        return bookingRepository.findById(booking.getId()).orElseThrow().getState();
    }

    // REQ-S-16: the booker cancels without a body; 200 with the Cancelled booking.
    @Test
    void bookerCancelsAndGets200WithTheCancelledBooking() throws Exception {
        mockMvc.perform(cancel(booking.getId()).session(login(MEMBER, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(booking.getId()))
                .andExpect(jsonPath("$.state").value("CANCELLED"));
        assertEquals(BookingState.CANCELLED, storedState());
    }

    // REQ-S-15 (S-03 E1): another member gets 400 NOT_AUTHORIZED; the booking stays Confirmed.
    @Test
    void otherMemberGets400NotAuthorized() throws Exception {
        mockMvc.perform(cancel(booking.getId()).session(login(OTHER_MEMBER, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("NOT_AUTHORIZED"));
        assertEquals(BookingState.CONFIRMED, storedState());
    }

    // REQ-S-18: staff send their choice in the body {"countsTowardLimit": false}.
    @Test
    void staffCancelsWithTheirChoiceAndGets200() throws Exception {
        mockMvc.perform(cancel(booking.getId()).session(login(STAFF, UserSeedLoader.STAFF_PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"countsTowardLimit\": false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("CANCELLED"));
        assertEquals(0, bookingRepository.findById(booking.getId()).orElseThrow().countedHours());
    }

    // REQ-S-18: staff without a choice get 400 MISSING_LIMIT_CHOICE.
    @Test
    void staffWithoutChoiceGets400MissingLimitChoice() throws Exception {
        mockMvc.perform(cancel(booking.getId()).session(login(STAFF, UserSeedLoader.STAFF_PASSWORD)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("MISSING_LIMIT_CHOICE"));
        assertEquals(BookingState.CONFIRMED, storedState());
    }

    // SRS Section 8.2: an unknown booking is 404.
    @Test
    void unknownBookingGets404() throws Exception {
        mockMvc.perform(cancel(Long.MAX_VALUE).session(login(MEMBER, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(status().isNotFound());
    }

    // REQ-S-23: login is required (with a valid CSRF token, so the 401 comes from the login).
    @Test
    void cancelWithoutLoginGets401() throws Exception {
        mockMvc.perform(cancel(booking.getId()))
                .andExpect(status().isUnauthorized());
        assertEquals(BookingState.CONFIRMED, storedState());
    }
}
