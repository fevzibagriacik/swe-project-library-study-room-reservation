package net.softwareengineering.lms_back.logging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;

import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.ClosedDayRepository;
import net.softwareengineering.lms_back.repository.ClosureRepository;
import net.softwareengineering.lms_back.repository.MessageRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.seed.UserSeedLoader;

// KAN-60, course guide Section 8: rejections, cancellations, closures and closed days are logged
// with the user number, without passwords, session data or email addresses.
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-operational-log.db?busy_timeout=10000")
class OperationalLogIntegrationTest {

    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 15);

    private static final String ALI = "ali.demir@library.test";
    private static final String AYSE = "ayse.yilmaz@library.test";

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
    private UserRepository userRepository;

    @Autowired
    private PlaceRepository placeRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private ClosedDayRepository closedDayRepository;

    @Autowired
    private ClosureRepository closureRepository;

    @BeforeEach
    void setUp() {
        messageRepository.deleteAll();
        closedDayRepository.deleteAll();
        closureRepository.deleteAll();
        bookingRepository.deleteAll();
    }

    private Long userId(String email) {
        return userRepository.findByEmail(email).orElseThrow().getId();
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

    private MockHttpSession member(String email) throws Exception {
        return login(email, UserSeedLoader.MEMBER_PASSWORD);
    }

    private MockHttpSession staff() throws Exception {
        return login(UserSeedLoader.MANAGER_EMAIL, UserSeedLoader.STAFF_PASSWORD);
    }

    private ResultActions book(MockHttpSession session, String day, String start, String end) throws Exception {
        return mockMvc.perform(post("/api/bookings").session(session).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"placeId\": " + placeId("S-001") + ", \"start\": \"" + day + "T" + start
                        + ":00\", \"end\": \"" + day + "T" + end + ":00\", \"groupMembers\": []}"));
    }

    private Long bookAndGetId(MockHttpSession session, String day, String start, String end) throws Exception {
        String body = book(session, day, start, end).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    // The lines of the application loggers that contain the text.
    private static List<String> lines(CapturedOutput output, String text) {
        return output.getOut().lines().filter(line -> line.contains(text)).toList();
    }

    // No log line holds an email address, a password or a session id.
    private static void assertNoPersonalData(CapturedOutput output) {
        assertThat(output.getOut())
                .doesNotContain(ALI, AYSE, UserSeedLoader.MANAGER_EMAIL)
                .doesNotContain(UserSeedLoader.MEMBER_PASSWORD, UserSeedLoader.STAFF_PASSWORD)
                .doesNotContain("JSESSIONID");
    }

    @Test
    void aRejectedBookingRequestIsLoggedWithReasonAndUserNumber(CapturedOutput output) throws Exception {
        book(member(ALI), "2026-12-16", "10:00", "11:00").andExpect(status().isCreated());

        book(member(AYSE), "2026-12-16", "10:00", "11:00").andExpect(status().isBadRequest());

        assertThat(lines(output, "Request rejected"))
                .singleElement().asString()
                .contains("reason=OVERLAP", "user=" + userId(AYSE), "POST /api/bookings");
        assertNoPersonalData(output);
    }

    @Test
    void aCancellationIsLoggedWithBookingAndUserNumber(CapturedOutput output) throws Exception {
        MockHttpSession ali = member(ALI);
        Long bookingId = bookAndGetId(ali, "2026-12-16", "10:00", "11:00");

        mockMvc.perform(post("/api/bookings/" + bookingId + "/cancel").session(ali).with(csrf()))
                .andExpect(status().isOk());

        assertThat(lines(output, "Booking cancelled"))
                .singleElement().asString()
                .contains("booking=" + bookingId, "user=" + userId(ALI), "by=MEMBER");
        assertNoPersonalData(output);
    }

    @Test
    void aClosureIsLoggedWithPlaceStaffNumberAndAffectedBookings(CapturedOutput output) throws Exception {
        bookAndGetId(member(ALI), "2026-12-16", "10:00", "11:00");

        mockMvc.perform(post("/api/places/" + placeId("S-001") + "/closures").session(staff()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"start\":\"2026-12-16T09:00\",\"end\":\"2026-12-16T12:00\"}"))
                .andExpect(status().isCreated());

        assertThat(lines(output, "Place closed"))
                .singleElement().asString()
                .contains("place=S-001", "from=2026-12-16T09:00", "to=2026-12-16T12:00",
                        "user=" + userId(UserSeedLoader.MANAGER_EMAIL), "affectedBookings=1");
        assertNoPersonalData(output);
    }

    @Test
    void aClosedDayIsLoggedWithStaffNumberAndCancelledBookings(CapturedOutput output) throws Exception {
        bookAndGetId(member(ALI), "2026-12-17", "10:00", "11:00");

        mockMvc.perform(post("/api/closed-days").session(staff()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"date\":\"2026-12-17\"}"))
                .andExpect(status().isCreated());

        assertThat(lines(output, "Closed day entered"))
                .singleElement().asString()
                .contains("day=2026-12-17", "user=" + userId(UserSeedLoader.MANAGER_EMAIL), "cancelledBookings=1");
        assertNoPersonalData(output);
    }
}
