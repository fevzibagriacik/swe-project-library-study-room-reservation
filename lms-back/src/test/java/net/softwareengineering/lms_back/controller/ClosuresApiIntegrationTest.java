package net.softwareengineering.lms_back.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import net.softwareengineering.lms_back.entity.Closure;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.ClosureRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.seed.UserSeedLoader;

// REQ-S-19, REQ-U-07 (IR-03), FS-02, SRS Section 8.2, screen 07, KAN-48:
// staff close a place for maintenance with POST /api/places/{id}/closures.
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-closures-api.db?busy_timeout=10000")
class ClosuresApiIntegrationTest {

    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");
    // "Now" is Tuesday 2026-12-15 10:30 (the time of the SQ-13 example).
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 15);

    private static final String MEMBER = "ayse.yilmaz@library.test";
    private static final String STAFF = UserSeedLoader.MANAGER_EMAIL;

    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(LocalDateTime.of(TODAY, LocalTime.of(10, 30)).atZone(LIBRARY_ZONE).toInstant(),
                    LIBRARY_ZONE);
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClosureRepository closureRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PlaceRepository placeRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        closureRepository.deleteAll();
    }

    private Long placeId(String code) {
        return placeRepository.findByCode(code).orElseThrow().getId();
    }

    private MockHttpSession login(String email, String password) throws Exception {
        return (MockHttpSession) mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);
    }

    private MockHttpSession staff() throws Exception {
        return login(STAFF, UserSeedLoader.STAFF_PASSWORD);
    }

    private MockHttpSession member() throws Exception {
        return login(MEMBER, UserSeedLoader.MEMBER_PASSWORD);
    }

    private ResultActions close(MockHttpSession session, Long placeId, String start, String end) throws Exception {
        return mockMvc.perform(post("/api/places/" + placeId + "/closures").session(session).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"start\":\"" + start + "\",\"end\":\"" + end + "\"}"));
    }

    // IR-03: a closure may cover several days, Monday 10:00 to Wednesday 22:00. FS-02: the answer
    // is the stored closure with the staff member who closed the place and when (screen 07).
    @Test
    void staffCloseAPlaceForSeveralDays() throws Exception {
        close(staff(), placeId("G-05"), "2026-12-21T10:00", "2026-12-23T22:00")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.placeCode").value("G-05"))
                .andExpect(jsonPath("$.start").value("2026-12-21T10:00:00"))
                .andExpect(jsonPath("$.end").value("2026-12-23T22:00:00"))
                .andExpect(jsonPath("$.closedBy").value("Library Manager"))
                .andExpect(jsonPath("$.closedAt").value("2026-12-15T10:30:00"));

        assertThat(closureRepository.count()).isEqualTo(1);
    }

    // REQ-S-23: closing a place is a staff function.
    @Test
    void memberCannotCloseAPlace() throws Exception {
        close(member(), placeId("G-05"), "2026-12-21T10:00", "2026-12-21T12:00")
                .andExpect(status().isForbidden());

        assertThat(closureRepository.count()).isZero();
    }

    // FS-02, SRS Section 8.2: a place that does not exist returns 404.
    @Test
    void unknownPlaceGets404() throws Exception {
        close(staff(), 99999L, "2026-12-21T10:00", "2026-12-21T12:00")
                .andExpect(status().isNotFound());
    }

    // IR-03: a closure ends after it starts: 14:00-10:00 and 10:00-10:00 are rejected.
    @Test
    void closureThatDoesNotEndAfterItStartsIsRejected() throws Exception {
        close(staff(), placeId("G-05"), "2026-12-21T14:00", "2026-12-21T10:00")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("INVALID_CLOSURE"));
        close(staff(), placeId("G-05"), "2026-12-21T10:00", "2026-12-21T10:00")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("INVALID_CLOSURE"));

        assertThat(closureRepository.count()).isZero();
    }

    // IR-03: at 10:30 a closure 08:00-09:00 of today has ended, and 09:00-12:00 starts before the
    // current hour; both are rejected.
    @Test
    void closureThatStartsBeforeTheCurrentHourIsRejected() throws Exception {
        close(staff(), placeId("G-05"), "2026-12-15T08:00", "2026-12-15T09:00")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("INVALID_CLOSURE"));
        close(staff(), placeId("G-05"), "2026-12-15T09:00", "2026-12-15T12:00")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("INVALID_CLOSURE"));

        assertThat(closureRepository.count()).isZero();
    }

    // IR-03: a closure starts and ends on full hours: 10:30-12:00 is rejected.
    @Test
    void closureNotOnFullHoursIsRejected() throws Exception {
        close(staff(), placeId("G-05"), "2026-12-21T10:30", "2026-12-21T12:00")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("INVALID_CLOSURE"));
        close(staff(), placeId("G-05"), "2026-12-21T10:00", "2026-12-21T11:15")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("INVALID_CLOSURE"));

        assertThat(closureRepository.count()).isZero();
    }

    // KAN-48 decision: a closure without start or end cannot be checked and is rejected with
    // INVALID_CLOSURE, not with a server error.
    @Test
    void closureWithoutEndIsRejected() throws Exception {
        mockMvc.perform(post("/api/places/" + placeId("G-05") + "/closures").session(staff()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"start\":\"2026-12-21T10:00\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("INVALID_CLOSURE"));
    }

    // IR-03, SQ-13: at 10:30 a closure may start at the current hour, 10:00 ("close now").
    @Test
    void closureFromTheCurrentHourIsAccepted() throws Exception {
        close(staff(), placeId("G-05"), "2026-12-15T10:00", "2026-12-15T12:00")
                .andExpect(status().isCreated());
    }

    // Stored directly: a closure that has ended cannot be entered through the API (IR-03).
    private void storeClosure(String placeCode, String start, String end) {
        closureRepository.save(new Closure(null, placeRepository.findByCode(placeCode).orElseThrow(),
                LocalDateTime.parse(start), LocalDateTime.parse(end),
                userRepository.findByEmail(STAFF).orElseThrow(), LocalDateTime.of(TODAY, LocalTime.of(8, 0))));
    }

    // Screen 07, UQ-08: staff list the current and planned closures, sorted by start; closures
    // that have ended (08:00-09:00 and 09:00-10:00 of today at 10:30) are not listed.
    @Test
    void currentAndPlannedClosuresAreListedByStart() throws Exception {
        storeClosure("S-001", "2026-12-21T10:00", "2026-12-23T22:00");
        storeClosure("S-002", "2026-12-15T08:00", "2026-12-15T09:00");
        storeClosure("G-05", "2026-12-15T10:00", "2026-12-15T14:00");
        storeClosure("I-03", "2026-12-15T09:00", "2026-12-15T10:00");
        storeClosure("I-04", "2026-12-16T09:00", "2026-12-16T12:00");

        mockMvc.perform(get("/api/closures").session(staff()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].placeCode", contains("G-05", "I-04", "S-001")))
                .andExpect(jsonPath("$[0].start").value("2026-12-15T10:00:00"))
                .andExpect(jsonPath("$[0].end").value("2026-12-15T14:00:00"))
                .andExpect(jsonPath("$[0].closedBy").value("Library Manager"));
    }

    // UQ-08 (KAN-48 decision): the list of closures is a staff function, like screen 07.
    @Test
    void memberCannotListClosures() throws Exception {
        mockMvc.perform(get("/api/closures").session(member()))
                .andExpect(status().isForbidden());
    }

    @Test
    void withoutLoginGets401() throws Exception {
        mockMvc.perform(post("/api/places/" + placeId("G-05") + "/closures").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"start\":\"2026-12-21T10:00\",\"end\":\"2026-12-21T12:00\"}"))
                .andExpect(status().isUnauthorized());
    }
}
