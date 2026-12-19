package net.softwareengineering.lms_back.controller;

import static org.assertj.core.api.Assertions.assertThat;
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
import net.softwareengineering.lms_back.repository.MessageRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.repository.WarningRepository;
import net.softwareengineering.lms_back.seed.UserSeedLoader;

// REQ-S-21, IR-11, REQ-U-09, SRS Section 8.2, screen 09, KAN-49: staff record warnings and see
// them; a warning has no effect on bookings.
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-member-warnings.db?busy_timeout=10000")
class MemberWarningsApiIntegrationTest {

    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 15);

    private static final String ALI = "ali.demir@library.test";
    private static final String ALI_PASSWORD = UserSeedLoader.MEMBER_PASSWORD;
    private static final String MEMBER = "ayse.yilmaz@library.test";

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
    private BookingRepository bookingRepository;

    @Autowired
    private PlaceRepository placeRepository;

    @Autowired
    private WarningRepository warningRepository;

    @Autowired
    private MessageRepository messageRepository;

    @BeforeEach
    void setUp() {
        warningRepository.deleteAll();
        messageRepository.deleteAll();
        bookingRepository.deleteAll();
    }

    private Long id(String email) {
        return userRepository.findByEmail(email).orElseThrow().getId();
    }

    private MockHttpSession login(String email, String password) throws Exception {
        return (MockHttpSession) mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);
    }

    private MockHttpSession staff() throws Exception {
        return login(UserSeedLoader.MANAGER_EMAIL, UserSeedLoader.STAFF_PASSWORD);
    }

    private ResultActions warn(MockHttpSession session, Long memberId, String json) throws Exception {
        return mockMvc.perform(post("/api/members/" + memberId + "/warnings").session(session).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions warnings(MockHttpSession session, Long memberId) throws Exception {
        return mockMvc.perform(get("/api/members/" + memberId + "/warnings").session(session));
    }

    // REQ-S-21: a warning is stored with date, reason and staff member; the list shows the newest
    // first. IR-11: it creates no message for the member.
    @Test
    void staffRecordAWarningAndSeeItInTheList() throws Exception {
        MockHttpSession staff = staff();
        Long ali = id(ALI);

        warn(staff, ali, "{\"reason\":\"Left food on the table\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.createdAt").value("2026-12-15T10:30:00"))
                .andExpect(jsonPath("$.reason").value("Left food on the table"))
                .andExpect(jsonPath("$.staff").value("Library Manager"));
        warn(staff, ali, "{\"reason\":\"Noise in the silent area\"}").andExpect(status().isCreated());

        warnings(staff, ali)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].reason").value("Noise in the silent area"))
                .andExpect(jsonPath("$[1].reason").value("Left food on the table"))
                .andExpect(jsonPath("$[1].staff").value("Library Manager"));
        assertThat(messageRepository.count()).isZero();
    }

    // KAN-49 decision: an empty reason is rejected with 400 MISSING_REASON and nothing is stored.
    @Test
    void emptyReasonIsRejectedWithMissingReason() throws Exception {
        MockHttpSession staff = staff();
        Long ali = id(ALI);

        warn(staff, ali, "{\"reason\":\"   \"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("MISSING_REASON"));
        warn(staff, ali, "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("MISSING_REASON"));
        assertThat(warningRepository.count()).isZero();
    }

    // IR-11, UQ-08, SRS Section 8.2: warnings are visible only to staff.
    @Test
    void memberCannotAddOrSeeWarnings() throws Exception {
        MockHttpSession member = login(MEMBER, UserSeedLoader.MEMBER_PASSWORD);
        Long ali = id(ALI);

        warn(member, ali, "{\"reason\":\"Noise\"}").andExpect(status().isForbidden());
        warnings(member, ali).andExpect(status().isForbidden());
    }

    // REQ-S-21, IR-11: a warning has no automatic effect on bookings.
    @Test
    void aWarnedMemberCanStillBook() throws Exception {
        warn(staff(), id(ALI), "{\"reason\":\"Noise\"}").andExpect(status().isCreated());

        Long s001 = placeRepository.findByCode("S-001").orElseThrow().getId();
        mockMvc.perform(post("/api/bookings").session(login(ALI, ALI_PASSWORD)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"placeId\": " + s001 + ", \"start\": \"2026-12-15T11:00:00\", "
                                + "\"end\": \"2026-12-15T12:00:00\", \"groupMembers\": []}"))
                .andExpect(status().isCreated());
    }

    // Only members are warned: an unknown id and a staff account give 404 (Section 5).
    @Test
    void unknownIdAndStaffAccountGet404() throws Exception {
        MockHttpSession staff = staff();

        warn(staff, 999_999L, "{\"reason\":\"Noise\"}").andExpect(status().isNotFound());
        warnings(staff, id(UserSeedLoader.MANAGER_EMAIL)).andExpect(status().isNotFound());
    }
}
