package net.softwareengineering.lms_back.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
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
import org.springframework.test.web.servlet.ResultActions;

import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.seed.UserSeedLoader;

// FS-01, REQ-S-22, REQ-S-23 (SRS Section 8.2): POST /api/bookings books a place for the
// logged-in member. 201 with the booking, 400 {"reason": "<CODE>"} for a rejected request,
// 404 for an unknown place, 401 without login, 403 for staff.
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-booking-api.db?busy_timeout=10000")
class BookingControllerIntegrationTest {

    private static final String MEMBER = "ayse.yilmaz@library.test";
    // KAN-36: a second member, so the daily limit of MEMBER does not hide the OVERLAP check.
    private static final String OTHER_MEMBER = "ali.demir@library.test";
    private static final String STAFF = UserSeedLoader.MANAGER_EMAIL;
    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");

    // Same fixed "now" as BookingServiceIntegrationTest: 2026-12-14 09:00, so 2026-12-15 is bookable.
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

    private Long g03;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        g03 = placeRepository.findByCode("G-03").orElseThrow().getId();
    }

    // G-03 is a group room of capacity 4 (KAN-27): the request lists the logged-in booker and
    // 3 other seeded members (REQ-S-14, KAN-40).
    private static final String GROUP = "[{\"name\": \"Ayşe Yılmaz\", \"email\": \"" + MEMBER + "\"}, "
            + "{\"name\": \"Zeynep Kaya\", \"email\": \"zeynep.kaya@library.test\"}, "
            + "{\"name\": \"Emre Çelik\", \"email\": \"emre.celik@library.test\"}, "
            + "{\"name\": \"Elif Şahin\", \"email\": \"elif.sahin@library.test\"}]";
    // The group of OTHER_MEMBER; nobody is in both groups.
    private static final String OTHER_GROUP = "[{\"name\": \"Ali Demir\", \"email\": \"" + OTHER_MEMBER + "\"}, "
            + "{\"name\": \"Burak Yıldız\", \"email\": \"burak.yildiz@library.test\"}, "
            + "{\"name\": \"Merve Aydın\", \"email\": \"merve.aydin@library.test\"}, "
            + "{\"name\": \"Can Öztürk\", \"email\": \"can.ozturk@library.test\"}]";

    private static String body(Long placeId, String start, String end) {
        return body(placeId, start, end, GROUP);
    }

    private static String body(Long placeId, String start, String end, String group) {
        return "{\"placeId\": " + placeId + ", \"start\": \"2026-12-15T" + start + ":00\", \"end\": \"2026-12-15T"
                + end + ":00\", \"groupMembers\": " + group + "}";
    }

    // KAN-53: log in once through POST /api/auth/login, then book with the session only.
    private ResultActions book(String email, String password, String json) throws Exception {
        MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);
        return mockMvc.perform(post("/api/bookings").with(csrf()).session(session)
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    // FS-01 outputs: 201 with the Confirmed booking; the booker is the logged-in member (REQ-S-23).
    @Test
    void memberBooksPlaceAndGets201WithTheBooking() throws Exception {
        book(MEMBER, UserSeedLoader.MEMBER_PASSWORD, body(g03, "10:00", "12:00"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.placeId").value(g03))
                .andExpect(jsonPath("$.start").value("2026-12-15T10:00:00"))
                .andExpect(jsonPath("$.end").value("2026-12-15T12:00:00"))
                .andExpect(jsonPath("$.state").value("CONFIRMED"));

        Long member = userRepository.findByEmail(MEMBER).orElseThrow().getId();
        assertEquals(1, bookingRepository.count());
        assertEquals(member, bookingRepository.findAll().get(0).getBooker().getId());
    }

    // REQ-S-22: a time rule (steps 1-6) rejects the request with its reason code.
    @Test
    void timeNotOnFullHoursIsRejectedWith400AndReason() throws Exception {
        book(MEMBER, UserSeedLoader.MEMBER_PASSWORD, body(g03, "10:30", "14:30"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("NOT_FULL_HOUR"));
        assertEquals(0, bookingRepository.count());
    }

    // REQ-S-09, REQ-S-22 step 12: an overlap is also a 400, with the reason OVERLAP (no 409).
    @Test
    void overlappingRequestIsRejectedWith400AndOverlap() throws Exception {
        book(MEMBER, UserSeedLoader.MEMBER_PASSWORD, body(g03, "10:00", "12:00"))
                .andExpect(status().isCreated());

        book(OTHER_MEMBER, UserSeedLoader.MEMBER_PASSWORD, body(g03, "11:00", "13:00", OTHER_GROUP))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("OVERLAP"));
        assertEquals(1, bookingRepository.count());
    }

    // REQ-S-14, KAN-40: a group room request without a group member list has the wrong
    // number of people for G-03 (capacity 4).
    @Test
    void groupRoomWithoutGroupMembersIsRejectedWith400AndInvalidGroupSize() throws Exception {
        String json = "{\"placeId\": " + g03 + ", \"start\": \"2026-12-15T10:00:00\", \"end\": \"2026-12-15T12:00:00\"}";
        book(MEMBER, UserSeedLoader.MEMBER_PASSWORD, json)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("INVALID_GROUP_SIZE"));
        assertEquals(0, bookingRepository.count());
    }

    // REQ-S-14, KAN-40: a seat needs no group member list.
    @Test
    void seatWithoutGroupMembersIsBookedWith201() throws Exception {
        Long seat = placeRepository.findByCode("S-001").orElseThrow().getId();
        String json = "{\"placeId\": " + seat + ", \"start\": \"2026-12-15T10:00:00\", \"end\": \"2026-12-15T12:00:00\"}";
        book(MEMBER, UserSeedLoader.MEMBER_PASSWORD, json)
                .andExpect(status().isCreated());
        assertEquals(1, bookingRepository.count());
    }

    // FS-01, SRS Section 8.2: an unknown place is 404, before the rules.
    @Test
    void unknownPlaceIsRejectedWith404() throws Exception {
        book(MEMBER, UserSeedLoader.MEMBER_PASSWORD, body(Long.MAX_VALUE, "10:30", "14:30"))
                .andExpect(status().isNotFound());
    }

    // D-17 (KAN-73): a request without placeId is a rejected request (400 with a reason), not a
    // server error, and nothing is stored. Before the fix it answered 500 ("The given id must not
    // be null").
    @Test
    void requestWithoutPlaceIsRejectedWith400AndMissingPlace() throws Exception {
        book(MEMBER, UserSeedLoader.MEMBER_PASSWORD, "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("MISSING_PLACE"));
        assertEquals(0, bookingRepository.count());
    }

    // REQ-S-23: login is required.
    @Test
    void requestWithoutLoginIsRejectedWith401() throws Exception {
        // With a valid CSRF token (KAN-53), so the 401 comes from the missing login.
        mockMvc.perform(post("/api/bookings").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(g03, "10:00", "12:00")))
                .andExpect(status().isUnauthorized());
        assertEquals(0, bookingRepository.count());
    }

    // SRS Section 8.2: booking is a member function; FS-01 pre-condition: member role.
    @Test
    void staffCannotBookAndGets403() throws Exception {
        book(STAFF, UserSeedLoader.STAFF_PASSWORD, body(g03, "10:00", "12:00"))
                .andExpect(status().isForbidden());
        assertEquals(0, bookingRepository.count());
    }

    // FS-01 outputs, S-04: the booking is stored with all people of the group.
    @Test
    void groupBookingIsAnsweredWithAllParticipants() throws Exception {
        book(MEMBER, UserSeedLoader.MEMBER_PASSWORD, body(g03, "10:00", "12:00"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.participants[*].email", containsInAnyOrder(MEMBER,
                        "zeynep.kaya@library.test", "emre.celik@library.test", "elif.sahin@library.test")));
    }

    // FS-01: the only participant of a seat booking is the booker.
    @Test
    void seatBookingIsAnsweredWithTheBookerAsOnlyParticipant() throws Exception {
        Long seat = placeRepository.findByCode("S-001").orElseThrow().getId();
        book(MEMBER, UserSeedLoader.MEMBER_PASSWORD, body(seat, "10:00", "12:00", "null"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.participants[*].name", contains("Ayşe Yılmaz")))
                .andExpect(jsonPath("$.participants[*].email", contains(MEMBER)));
    }

    // REQ-S-11, REQ-S-22 step 8 (CR-11, KAN-46): the third booking of the day, answered with the reason only.
    @Test
    void thirdBookingOfTheDayIsRejectedWith400AndDailyBookingCount() throws Exception {
        Long seat = placeRepository.findByCode("S-001").orElseThrow().getId();
        book(MEMBER, UserSeedLoader.MEMBER_PASSWORD, body(seat, "09:00", "10:00", "null"))
                .andExpect(status().isCreated());
        book(MEMBER, UserSeedLoader.MEMBER_PASSWORD, body(seat, "12:00", "13:00", "null"))
                .andExpect(status().isCreated());

        book(MEMBER, UserSeedLoader.MEMBER_PASSWORD, body(seat, "15:00", "16:00", "null"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("DAILY_BOOKING_COUNT"));
        assertEquals(2, bookingRepository.count());
    }
}
