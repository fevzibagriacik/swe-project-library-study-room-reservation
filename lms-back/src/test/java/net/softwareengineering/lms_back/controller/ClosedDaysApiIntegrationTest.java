package net.softwareengineering.lms_back.controller;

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

import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.ClosedDayRepository;
import net.softwareengineering.lms_back.seed.UserSeedLoader;

// REQ-S-20, REQ-U-08 (CR-06, IR-07), SRS Section 8.2, screen 08, KAN-57:
// staff enter closed days with POST /api/closed-days; GET /api/closed-days lists them.
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-closed-days-api.db?busy_timeout=10000")
class ClosedDaysApiIntegrationTest {

    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");
    // "Now" is 2026-12-15 10:30 (the time of the IR-07 example).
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
    private ClosedDayRepository closedDayRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @BeforeEach
    void setUp() {
        closedDayRepository.deleteAll();
        bookingRepository.deleteAll();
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

    private ResultActions enter(MockHttpSession session, String date) throws Exception {
        return mockMvc.perform(post("/api/closed-days").session(session).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"date\":\"" + date + "\"}"));
    }

    // REQ-U-08: staff enter a closed day; the answer shows the day, who entered it and when
    // (screen 08) and the number of cancelled bookings (none here).
    @Test
    void staffEnterAClosedDay() throws Exception {
        enter(staff(), "2026-12-31")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.date").value("2026-12-31"))
                .andExpect(jsonPath("$.enteredBy").value("Library Manager"))
                .andExpect(jsonPath("$.enteredAt").value("2026-12-15T10:30:00"))
                .andExpect(jsonPath("$.cancelledBookings").value(0));
    }

    // Screen 08 and the search page (KAN-57 decision): every logged-in user can list the closed
    // days, sorted by date.
    @Test
    void closedDaysAreListedByDateForMembersToo() throws Exception {
        MockHttpSession staff = staff();
        enter(staff, "2026-12-31").andExpect(status().isCreated());
        enter(staff, "2026-12-25").andExpect(status().isCreated());

        mockMvc.perform(get("/api/closed-days").session(member()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].date", contains("2026-12-25", "2026-12-31")))
                .andExpect(jsonPath("$[0].enteredBy").value("Library Manager"));
    }

    // IR-07, UQ-08: a past day cannot be entered as closed; ended bookings stay as records.
    @Test
    void aPastDayIsRejectedWithPastDay() throws Exception {
        enter(staff(), "2026-12-14")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("PAST_DAY"));
    }

    // IR-07: today can be entered as closed.
    @Test
    void todayCanBeEntered() throws Exception {
        enter(staff(), "2026-12-15").andExpect(status().isCreated());
    }

    // UQ-08: a day that is already closed cannot be entered again; the first entry stays.
    @Test
    void aDayThatIsAlreadyClosedIsRejectedWithAlreadyClosed() throws Exception {
        MockHttpSession staff = staff();
        enter(staff, "2026-12-31").andExpect(status().isCreated());

        enter(staff, "2026-12-31")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("ALREADY_CLOSED"));
        mockMvc.perform(get("/api/closed-days").session(staff))
                .andExpect(jsonPath("$[*].date", contains("2026-12-31")));
    }

    @Test
    void memberCannotEnterAClosedDay() throws Exception {
        enter(member(), "2026-12-31").andExpect(status().isForbidden());
    }

    @Test
    void withoutLoginTheListGets401() throws Exception {
        mockMvc.perform(get("/api/closed-days")).andExpect(status().isUnauthorized());
    }
}
