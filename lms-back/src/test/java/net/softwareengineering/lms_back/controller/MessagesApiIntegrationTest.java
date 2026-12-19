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
import java.util.List;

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

import net.softwareengineering.lms_back.dto.GroupMemberRequest;
import net.softwareengineering.lms_back.entity.Booking;
import net.softwareengineering.lms_back.entity.BookingState;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.ClosedDayRepository;
import net.softwareengineering.lms_back.repository.ClosureRepository;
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
    private static final String THIRD_MEMBER = "zeynep.kaya@library.test";
    private static final String FOURTH_MEMBER = "emre.celik@library.test";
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
    private ClosedDayRepository closedDayRepository;

    @Autowired
    private ClosureRepository closureRepository;

    @Autowired
    private PlaceRepository placeRepository;

    @Autowired
    private UserRepository userRepository;

    // A booking of MEMBER at I-05 on 2026-12-15 10:00-12:00.
    private Booking booking;

    @BeforeEach
    void setUp() {
        messageRepository.deleteAll();
        closedDayRepository.deleteAll();
        closureRepository.deleteAll();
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

    // A group booking of MEMBER for G-03 (4 people) with OTHER_MEMBER, THIRD_MEMBER and
    // FOURTH_MEMBER on 2026-12-16 10:00-12:00.
    private Booking groupBooking() {
        Long g03 = placeRepository.findByCode("G-03").orElseThrow().getId();
        Long member = userRepository.findByEmail(MEMBER).orElseThrow().getId();
        return bookingService.create(g03, member, LocalDateTime.of(2026, 12, 16, 10, 0),
                LocalDateTime.of(2026, 12, 16, 12, 0), List.of(
                        new GroupMemberRequest("Ayşe Yılmaz", MEMBER),
                        new GroupMemberRequest("Ali Demir", OTHER_MEMBER),
                        new GroupMemberRequest("Zeynep Kaya", THIRD_MEMBER),
                        new GroupMemberRequest("Emre Çelik", FOURTH_MEMBER)));
    }

    private void expectUnreadCount(String email, int count) throws Exception {
        mockMvc.perform(get("/api/messages/mine/unread-count").session(login(email, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(count));
    }

    // REQ-S-15, CR-09, REQ-S-26: when a group member cancels, the booker and the other group
    // members get a message; the member who cancelled gets none.
    @Test
    void aGroupMembersCancellationCreatesAMessageForTheOthersButNotForTheCanceller() throws Exception {
        Booking group = groupBooking();
        mockMvc.perform(post("/api/bookings/" + group.getId() + "/cancel").with(csrf())
                        .session(login(OTHER_MEMBER, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(status().isOk());
        expectUnreadCount(MEMBER, 1);
        expectUnreadCount(THIRD_MEMBER, 1);
        expectUnreadCount(FOURTH_MEMBER, 1);
        expectUnreadCount(OTHER_MEMBER, 0);
    }

    // CR-09, REQ-S-11 (Q-04): the message names the group booking, says that another member of
    // the group cancelled it (without naming the person, UQ-03) and that its hours count.
    @Test
    void theMessageOfAGroupMembersCancellationSaysThatTheHoursCount() throws Exception {
        Booking group = groupBooking();
        mockMvc.perform(post("/api/bookings/" + group.getId() + "/cancel").with(csrf())
                        .session(login(OTHER_MEMBER, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/messages/mine").session(member()))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].bookingId").value(group.getId()))
                .andExpect(jsonPath("$[0].text").value(containsString("G-03 on 2026-12-16, 10:00–12:00")))
                .andExpect(jsonPath("$[0].text").value(containsString("another member of the group")))
                .andExpect(jsonPath("$[0].text").value(not(containsString("Ali"))))
                .andExpect(jsonPath("$[0].text").value(containsString("count toward")))
                .andExpect(jsonPath("$[0].text").value(not(containsString("do not count"))));
    }

    // REQ-S-18, REQ-S-26: when staff cancel a group booking, every group member gets the message.
    @Test
    void aStaffCancellationOfAGroupBookingReachesEveryGroupMember() throws Exception {
        Booking group = groupBooking();
        mockMvc.perform(post("/api/bookings/" + group.getId() + "/cancel").with(csrf())
                        .session(login(STAFF, UserSeedLoader.STAFF_PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"countsTowardLimit\": false}"))
                .andExpect(status().isOk());
        expectUnreadCount(MEMBER, 1);
        expectUnreadCount(OTHER_MEMBER, 1);
        expectUnreadCount(THIRD_MEMBER, 1);
        expectUnreadCount(FOURTH_MEMBER, 1);
    }

    private void staffClosesTheDay(String date) throws Exception {
        mockMvc.perform(post("/api/closed-days").with(csrf())
                        .session(login(STAFF, UserSeedLoader.STAFF_PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"date\":\"" + date + "\"}"))
                .andExpect(status().isCreated());
    }

    // REQ-S-20, REQ-S-26: a closed day cancels the bookings of that day; every listed person gets
    // a message that names the booking, says that the library is closed and that the hours do not
    // count.
    @Test
    void aClosedDayCancellationCreatesAMessageForEveryListedPerson() throws Exception {
        Booking group = groupBooking();
        staffClosesTheDay("2026-12-16");
        expectUnreadCount(MEMBER, 1);
        expectUnreadCount(OTHER_MEMBER, 1);
        expectUnreadCount(THIRD_MEMBER, 1);
        expectUnreadCount(FOURTH_MEMBER, 1);
        mockMvc.perform(get("/api/messages/mine").session(login(OTHER_MEMBER, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(jsonPath("$[0].bookingId").value(group.getId()))
                .andExpect(jsonPath("$[0].text").value(containsString("G-03 on 2026-12-16, 10:00–12:00")))
                .andExpect(jsonPath("$[0].text").value(containsString("library is closed")))
                .andExpect(jsonPath("$[0].text").value(containsString("do not count")));
    }

    // REQ-S-20: bookings on other days are not cancelled, so they create no message.
    @Test
    void aClosedDayCreatesNoMessageForBookingsOnOtherDays() throws Exception {
        staffClosesTheDay("2026-12-17");
        expectUnreadCount(MEMBER, 0);
    }

    // Stored directly: the booking rules are not under test when the data is made.
    private Booking store(String placeCode, String bookerEmail, String day, String start, String end) {
        return bookingRepository.save(new Booking(null, placeRepository.findByCode(placeCode).orElseThrow(),
                userRepository.findByEmail(bookerEmail).orElseThrow(),
                LocalDateTime.parse(day + "T" + start), LocalDateTime.parse(day + "T" + end),
                BookingState.CONFIRMED));
    }

    private void staffClosesThePlace(String placeCode, String start, String end) throws Exception {
        Long placeId = placeRepository.findByCode(placeCode).orElseThrow().getId();
        mockMvc.perform(post("/api/places/" + placeId + "/closures").with(csrf())
                        .session(login(STAFF, UserSeedLoader.STAFF_PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"start\":\"" + start + "\",\"end\":\"" + end + "\"}"))
                .andExpect(status().isCreated());
    }

    private void expectOneMessage(String email, String... parts) throws Exception {
        var result = mockMvc.perform(get("/api/messages/mine").session(login(email, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        for (String part : parts) {
            result.andExpect(jsonPath("$[0].text").value(containsString(part)));
        }
    }

    // REQ-S-19, REQ-S-26: a booking moved to another place because of a closure; the message
    // names the old place and the new one, and the hours still count.
    @Test
    void aMovedBookingCreatesAMessageWithTheNewPlace() throws Exception {
        staffClosesThePlace("I-05", "2026-12-15T10:00", "2026-12-15T12:00");
        expectOneMessage(MEMBER, "I-05 on 2026-12-15, 10:00–12:00", "moved to I-01", "maintenance",
                "Its hours count toward");
    }

    // REQ-S-19 (SQ-11), REQ-S-26: a trimmed booking; the message names the kept hours, and only
    // they count. G-16, the only other 8-person room, is booked, so G-01 cannot be moved.
    @Test
    void aTrimmedBookingCreatesAMessageWithTheKeptHours() throws Exception {
        store("G-16", OTHER_MEMBER, "2026-12-16", "09:00", "11:00");
        store("G-01", MEMBER, "2026-12-16", "09:00", "11:00");
        staffClosesThePlace("G-01", "2026-12-16T10:00", "2026-12-16T14:00");
        expectOneMessage(MEMBER, "G-01 on 2026-12-16, 09:00–11:00", "shortened to 09:00–10:00",
                "maintenance", "Only the kept hours count");
    }

    // REQ-S-19, CR-08, REQ-S-26: a booking cancelled because of a closure; its hours do not count.
    @Test
    void aBookingCancelledByAClosureCreatesAMessage() throws Exception {
        store("G-16", OTHER_MEMBER, "2026-12-16", "10:00", "12:00");
        store("G-01", MEMBER, "2026-12-16", "10:00", "12:00");
        staffClosesThePlace("G-01", "2026-12-16T10:00", "2026-12-16T14:00");
        expectOneMessage(MEMBER, "G-01 on 2026-12-16, 10:00–12:00", "was cancelled", "maintenance",
                "do not count");
    }

    // REQ-S-19 (SQ-13), REQ-S-26: a booking in use when the closure starts ends at once; none of
    // its hours count.
    @Test
    void aBookingEndedByAClosureCreatesAMessage() throws Exception {
        store("S-010", MEMBER, "2026-12-14", "09:00", "11:00");
        staffClosesThePlace("S-010", "2026-12-14T09:00", "2026-12-14T11:00");
        expectOneMessage(MEMBER, "S-010 on 2026-12-14, 09:00–11:00", "was ended", "maintenance",
                "do not count");
    }
}
