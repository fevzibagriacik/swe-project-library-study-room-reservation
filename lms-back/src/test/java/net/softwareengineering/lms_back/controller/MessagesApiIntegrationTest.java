package net.softwareengineering.lms_back.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

import net.softwareengineering.lms_back.entity.Booking;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.MessageRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.seed.UserSeedLoader;
import net.softwareengineering.lms_back.service.BookingService;

// REQ-S-26, REQ-U-12, CR-10 (KAN-52): the message box of the logged-in member.
// GET /api/messages/mine/unread-count returns {"count": n}; GET /api/messages/mine returns the
// member's messages and marks them as read. Both are for members only (SRS Section 8.2).
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-messages-api.db?busy_timeout=10000")
class MessagesApiIntegrationTest {

    private static final String MEMBER = "ayse.yilmaz@library.test";
    private static final String OTHER_MEMBER = "ali.demir@library.test";
    private static final String STAFF = UserSeedLoader.MANAGER_EMAIL;
    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");

    // Fixed "now": 2026-12-14 09:00.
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
    private MessageRepository messageRepository;

    @Autowired
    private PlaceRepository placeRepository;

    @Autowired
    private UserRepository userRepository;

    // A booking of MEMBER at I-05 on 2026-12-15 10:00-12:00.
    private Booking booking;

    @BeforeEach
    void setUp() {
        messageRepository.deleteAll();
        bookingRepository.deleteAll();
        Long i05 = placeRepository.findByCode("I-05").orElseThrow().getId();
        Long member = userRepository.findByEmail(MEMBER).orElseThrow().getId();
        booking = bookingService.create(i05, member, LocalDateTime.of(2026, 12, 15, 10, 0),
                LocalDateTime.of(2026, 12, 15, 12, 0), null);
    }

    private MockHttpSession login(String email, String password) throws Exception {
        return (MockHttpSession) mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);
    }

    private MockHttpSession member() throws Exception {
        return login(MEMBER, UserSeedLoader.MEMBER_PASSWORD);
    }

    private void staffCancels(boolean countsTowardLimit) throws Exception {
        mockMvc.perform(post("/api/bookings/" + booking.getId() + "/cancel").with(csrf())
                        .session(login(STAFF, UserSeedLoader.STAFF_PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"countsTowardLimit\": " + countsTowardLimit + "}"))
                .andExpect(status().isOk());
    }

    // CR-10: a member without messages has no new message.
    @Test
    void withoutMessagesTheUnreadCountIsZeroAndTheBoxIsEmpty() throws Exception {
        MockHttpSession session = member();
        mockMvc.perform(get("/api/messages/mine/unread-count").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(0));
        mockMvc.perform(get("/api/messages/mine").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // REQ-S-26: a staff cancellation puts one new message in the booker's message box.
    @Test
    void afterAStaffCancellationTheUnreadCountIsOne() throws Exception {
        staffCancels(false);
        mockMvc.perform(get("/api/messages/mine/unread-count").session(member()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1));
    }

    // REQ-S-26, CR-10: opening the message box returns the message as new, names the booking and
    // whether the hours count, and marks it as read; afterwards the unread count is 0.
    @Test
    void openingTheMessageBoxShowsTheMessageAsNewAndMarksItAsRead() throws Exception {
        staffCancels(false);
        MockHttpSession session = member();
        mockMvc.perform(get("/api/messages/mine").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].bookingId").value(booking.getId()))
                .andExpect(jsonPath("$[0].unread").value(true))
                .andExpect(jsonPath("$[0].text").value(containsString("I-05")))
                .andExpect(jsonPath("$[0].text").value(containsString("2026-12-15, 10:00–12:00")))
                .andExpect(jsonPath("$[0].text").value(containsString("cancelled")))
                .andExpect(jsonPath("$[0].text").value(containsString("do not count")));
        mockMvc.perform(get("/api/messages/mine/unread-count").session(session))
                .andExpect(jsonPath("$.count").value(0));
        mockMvc.perform(get("/api/messages/mine").session(session))
                .andExpect(jsonPath("$[0].unread").value(false));
    }

    // REQ-S-18, REQ-S-26: when staff choose that the hours count, the message says so.
    @Test
    void theMessageSaysThatTheHoursCountWhenStaffChoseSo() throws Exception {
        staffCancels(true);
        mockMvc.perform(get("/api/messages/mine").session(member()))
                .andExpect(jsonPath("$[0].text").value(containsString("count toward")))
                .andExpect(jsonPath("$[0].text").value(not(containsString("do not count"))));
    }

    // REQ-S-26: a member sees only their own messages.
    @Test
    void anotherMemberDoesNotSeeTheMessage() throws Exception {
        staffCancels(false);
        MockHttpSession other = login(OTHER_MEMBER, UserSeedLoader.MEMBER_PASSWORD);
        mockMvc.perform(get("/api/messages/mine/unread-count").session(other))
                .andExpect(jsonPath("$.count").value(0));
        mockMvc.perform(get("/api/messages/mine").session(other))
                .andExpect(jsonPath("$.length()").value(0));
    }

    // REQ-S-16, REQ-S-26: the member's own cancellation creates no message.
    @Test
    void theMembersOwnCancellationCreatesNoMessage() throws Exception {
        MockHttpSession session = member();
        mockMvc.perform(post("/api/bookings/" + booking.getId() + "/cancel").with(csrf()).session(session))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/messages/mine/unread-count").session(session))
                .andExpect(jsonPath("$.count").value(0));
    }

    // REQ-S-23, SRS Section 8.2: the message box is for members; staff get 403.
    @Test
    void staffGet403() throws Exception {
        MockHttpSession staff = login(STAFF, UserSeedLoader.STAFF_PASSWORD);
        mockMvc.perform(get("/api/messages/mine").session(staff)).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/messages/mine/unread-count").session(staff)).andExpect(status().isForbidden());
    }

    // REQ-S-23: without login 401.
    @Test
    void withoutLoginGets401() throws Exception {
        mockMvc.perform(get("/api/messages/mine")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/messages/mine/unread-count")).andExpect(status().isUnauthorized());
    }
}
