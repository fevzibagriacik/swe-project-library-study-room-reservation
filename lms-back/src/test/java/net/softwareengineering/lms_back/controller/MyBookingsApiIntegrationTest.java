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

import net.softwareengineering.lms_back.entity.Booking;
import net.softwareengineering.lms_back.entity.BookingState;
import net.softwareengineering.lms_back.entity.CancelReason;
import net.softwareengineering.lms_back.entity.User;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.seed.UserSeedLoader;

// REQ-S-24, REQ-U-04, CR-09, SRS Section 8.2, KAN-41: GET /api/bookings/mine lists the
// logged-in member's bookings and the group bookings in which the member is listed, split into
// upcoming (not ended) and past. An ended Confirmed booking is shown as Completed; who
// cancelled is not shown (SQ-07).
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-my-bookings-api.db?busy_timeout=10000")
class MyBookingsApiIntegrationTest {

    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");
    // "Now" is 2026-12-15 11:20, so one booking has ended and one is in use.
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 15);
    private static final LocalDate TOMORROW = TODAY.plusDays(1);

    private static final String MEMBER = "ayse.yilmaz@library.test";
    private static final String OTHER_MEMBER = "ali.demir@library.test";
    private static final String STAFF = UserSeedLoader.MANAGER_EMAIL;

    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(LocalDateTime.of(TODAY, LocalTime.of(11, 20)).atZone(LIBRARY_ZONE).toInstant(),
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

    private Booking ended;
    private Booking inUse;
    private Booking cancelled;
    private Booking groupOfOtherMember;

    // The bookings are stored directly: the booking rules would reject the past intervals.
    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        User member = user(MEMBER);
        User other = user(OTHER_MEMBER);

        ended = store("I-05", member, TODAY, "08:00", "10:00");
        inUse = store("I-06", member, TODAY, "10:00", "13:00");

        Booking toCancel = new Booking(null, placeRepository.findByCode("I-05").orElseThrow(), member,
                at(TOMORROW, "10:00"), at(TOMORROW, "11:00"), BookingState.CANCELLED);
        toCancel.setCancelReason(CancelReason.STAFF);
        toCancel.setCountsTowardLimit(true);
        cancelled = bookingRepository.save(toCancel);

        // CR-09: a group booking of OTHER_MEMBER in which MEMBER is listed.
        Booking group = new Booking(null, placeRepository.findByCode("G-03").orElseThrow(), other,
                at(TOMORROW, "13:00"), at(TOMORROW, "15:00"), BookingState.CONFIRMED);
        group.getParticipants().add(member);
        group.getParticipants().add(user("zeynep.kaya@library.test"));
        group.getParticipants().add(user("emre.celik@library.test"));
        groupOfOtherMember = bookingRepository.save(group);

        // A booking of OTHER_MEMBER alone: not in MEMBER's list.
        store("I-07", other, TOMORROW, "10:00", "12:00");
    }

    private User user(String email) {
        return userRepository.findByEmail(email).orElseThrow();
    }

    private static LocalDateTime at(LocalDate day, String time) {
        return LocalDateTime.of(day, LocalTime.parse(time));
    }

    private Booking store(String placeCode, User booker, LocalDate day, String start, String end) {
        return bookingRepository.save(new Booking(null, placeRepository.findByCode(placeCode).orElseThrow(),
                booker, at(day, start), at(day, end), BookingState.CONFIRMED));
    }

    private MockHttpSession login(String email, String password) throws Exception {
        return (MockHttpSession) mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);
    }

    private static int id(Booking booking) {
        return booking.getId().intValue();
    }

    // REQ-S-24, CR-09: own bookings and the group booking in which the member is listed, split
    // by the end time; upcoming from the earliest start, past from the latest start. The booking
    // in use (10:00-13:00 at 11:20) is upcoming; the ended one is Completed.
    @Test
    void listsOwnAndListedGroupBookingsSplitIntoUpcomingAndPast() throws Exception {
        mockMvc.perform(get("/api/bookings/mine").session(login(MEMBER, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.upcoming[*].id", contains(id(inUse), id(cancelled), id(groupOfOtherMember))))
                .andExpect(jsonPath("$.upcoming[*].state", contains("CONFIRMED", "CANCELLED", "CONFIRMED")))
                .andExpect(jsonPath("$.past[*].id", contains(id(ended))))
                .andExpect(jsonPath("$.past[0].state").value("COMPLETED"));
    }

    // Screen 04 (docs/10-ui-design.md): place, hours, the booker and whether the member booked it;
    // countedHours lets the browser show the booked hours of a day (UQ-01).
    @Test
    void eachBookingShowsPlaceBookerAndCountedHours() throws Exception {
        mockMvc.perform(get("/api/bookings/mine").session(login(MEMBER, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(jsonPath("$.upcoming[0].placeCode").value("I-06"))
                .andExpect(jsonPath("$.upcoming[0].start").value("2026-12-15T10:00:00"))
                .andExpect(jsonPath("$.upcoming[0].end").value("2026-12-15T13:00:00"))
                .andExpect(jsonPath("$.upcoming[0].bookedByMe").value(true))
                .andExpect(jsonPath("$.upcoming[0].countedHours").value(3))
                .andExpect(jsonPath("$.upcoming[1].countedHours").value(1))
                .andExpect(jsonPath("$.upcoming[2].placeCode").value("G-03"))
                .andExpect(jsonPath("$.upcoming[2].bookedByMe").value(false))
                .andExpect(jsonPath("$.upcoming[2].bookerName").value("Ali Demir"))
                .andExpect(jsonPath("$.upcoming[2].participants.length()").value(4));
    }

    // REQ-S-24, SQ-07: the list does not show who cancelled, not even the cancel reason.
    @Test
    void cancelReasonIsNotShown() throws Exception {
        mockMvc.perform(get("/api/bookings/mine").session(login(MEMBER, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(jsonPath("$.upcoming[1].state").value("CANCELLED"))
                .andExpect(jsonPath("$.upcoming[1].cancelReason").doesNotExist());
    }

    // SRS Section 8.2: the own booking list is a member function; staff see all bookings in
    // KAN-47.
    @Test
    void staffGets403() throws Exception {
        mockMvc.perform(get("/api/bookings/mine").session(login(STAFF, UserSeedLoader.STAFF_PASSWORD)))
                .andExpect(status().isForbidden());
    }

    // REQ-S-23: login is required.
    @Test
    void listWithoutLoginGets401() throws Exception {
        mockMvc.perform(get("/api/bookings/mine"))
                .andExpect(status().isUnauthorized());
    }
}
