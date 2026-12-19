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

import org.junit.jupiter.api.AfterEach;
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

import net.softwareengineering.lms_back.entity.Booking;
import net.softwareengineering.lms_back.entity.BookingState;
import net.softwareengineering.lms_back.entity.User;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.repository.WarningRepository;
import net.softwareengineering.lms_back.seed.UserSeedLoader;

// REQ-S-21, REQ-U-09, SRS Section 8.2, screen 09, KAN-49: staff block and unblock members.
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-members-api.db?busy_timeout=10000")
class MembersApiIntegrationTest {

    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 15);

    private static final String ALI = "ali.demir@library.test";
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

    @BeforeEach
    void setUp() {
        warningRepository.deleteAll();
        bookingRepository.deleteAll();
    }

    // The seeded accounts are shared by the tests of this class: no block stays behind.
    @AfterEach
    void unblockEverybody() {
        userRepository.findAll().forEach(user -> {
            user.setBlocked(false);
            userRepository.save(user);
        });
    }

    private User user(String email) {
        return userRepository.findByEmail(email).orElseThrow();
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

    private ResultActions search(MockHttpSession session, String text) throws Exception {
        return mockMvc.perform(text == null ? get("/api/members").session(session)
                : get("/api/members").param("search", text).session(session));
    }

    private ResultActions action(MockHttpSession session, Long memberId, String action) throws Exception {
        return mockMvc.perform(post("/api/members/" + memberId + "/" + action).session(session).with(csrf()));
    }

    // REQ-S-21: staff block a member and remove the block; the answer shows the member's state.
    @Test
    void staffBlockAndUnblockAMember() throws Exception {
        MockHttpSession staff = staff();
        Long ali = user(ALI).getId();

        action(staff, ali, "block")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ali))
                .andExpect(jsonPath("$.name").value("Ali Demir"))
                .andExpect(jsonPath("$.email").value(ALI))
                .andExpect(jsonPath("$.blocked").value(true));
        assertThat(user(ALI).isBlocked()).isTrue();

        action(staff, ali, "unblock")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.blocked").value(false));
        assertThat(user(ALI).isBlocked()).isFalse();
    }

    // KAN-49 decision: repeating a block or an unblock is answered with 200 and changes nothing.
    @Test
    void repeatingABlockOrAnUnblockChangesNothing() throws Exception {
        MockHttpSession staff = staff();
        Long ali = user(ALI).getId();

        action(staff, ali, "block").andExpect(status().isOk());
        action(staff, ali, "block").andExpect(status().isOk()).andExpect(jsonPath("$.blocked").value(true));

        action(staff, ali, "unblock").andExpect(status().isOk());
        action(staff, ali, "unblock").andExpect(status().isOk()).andExpect(jsonPath("$.blocked").value(false));
    }

    // REQ-S-21 (SQ-03, OT-09): the future bookings of a blocked member stay; staff cancel them by
    // hand if needed.
    @Test
    void futureBookingsOfABlockedMemberStay() throws Exception {
        Booking tomorrow = bookingRepository.save(new Booking(null, placeRepository.findByCode("S-001").orElseThrow(),
                user(ALI), TODAY.plusDays(1).atTime(10, 0), TODAY.plusDays(1).atTime(12, 0), BookingState.CONFIRMED));

        action(staff(), user(ALI).getId(), "block").andExpect(status().isOk());

        assertThat(bookingRepository.findById(tomorrow.getId()).orElseThrow().getState())
                .isEqualTo(BookingState.CONFIRMED);
    }

    @Test
    void memberCannotBlock() throws Exception {
        action(login(MEMBER, UserSeedLoader.MEMBER_PASSWORD), user(ALI).getId(), "block")
                .andExpect(status().isForbidden());
    }

    // Only members can be blocked: an unknown id and a staff account give 404 (Section 5).
    @Test
    void unknownIdAndStaffAccountGet404() throws Exception {
        MockHttpSession staff = staff();

        action(staff, 999_999L, "block").andExpect(status().isNotFound());
        action(staff, user(UserSeedLoader.MANAGER_EMAIL).getId(), "block").andExpect(status().isNotFound());
    }

    // Screen 09: staff find members by a part of the name or the email, case ignored; the list is
    // sorted by name.
    @Test
    void staffFindMembersByPartOfNameOrEmail() throws Exception {
        MockHttpSession staff = staff();

        search(staff, "DEMIR")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Ali Demir"))
                .andExpect(jsonPath("$[1].name").value("Gizem Özdemir"));
        search(staff, "ece.kilic")
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].email").value("ece.kilic@library.test"));
    }

    // Only members are listed: staff accounts never appear; without a search text every member is
    // listed.
    @Test
    void staffAccountsAreNotListed() throws Exception {
        MockHttpSession staff = staff();

        search(staff, "manager").andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        search(staff, "Tolga").andExpect(jsonPath("$.length()").value(0));
        search(staff, null).andExpect(jsonPath("$.length()").value(20));
        search(staff, "library.test").andExpect(jsonPath("$.length()").value(20));
    }

    // Screen 09 rows: state (Active / Blocked) and number of warnings.
    @Test
    void aRowShowsTheBlockAndTheNumberOfWarnings() throws Exception {
        MockHttpSession staff = staff();
        Long ali = user(ALI).getId();
        action(staff, ali, "block").andExpect(status().isOk());
        for (String reason : new String[] {"Noise", "Food"}) {
            mockMvc.perform(post("/api/members/" + ali + "/warnings").session(staff).with(csrf())
                            .contentType(MediaType.APPLICATION_JSON).content("{\"reason\":\"" + reason + "\"}"))
                    .andExpect(status().isCreated());
        }

        search(staff, "ali.demir")
                .andExpect(jsonPath("$[0].blocked").value(true))
                .andExpect(jsonPath("$[0].warningCount").value(2));
        search(staff, "zeynep.kaya")
                .andExpect(jsonPath("$[0].blocked").value(false))
                .andExpect(jsonPath("$[0].warningCount").value(0));
    }

    // Screen 09 empty state: no member matches.
    @Test
    void noMatchGivesAnEmptyList() throws Exception {
        search(staff(), "zzz").andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void memberCannotSearchMembers() throws Exception {
        search(login(MEMBER, UserSeedLoader.MEMBER_PASSWORD), "ali").andExpect(status().isForbidden());
    }
}
