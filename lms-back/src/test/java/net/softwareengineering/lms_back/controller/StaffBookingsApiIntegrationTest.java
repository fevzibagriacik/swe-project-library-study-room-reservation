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

// REQ-U-06, REQ-S-24 (staff see all bookings), SRS Section 8.2, screen 06, KAN-47:
// GET /api/bookings?date=&place=&member=&state= lists the bookings of one day for staff.
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-staff-bookings-api.db?busy_timeout=10000")
class StaffBookingsApiIntegrationTest {

    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");
    // "Now" is 2026-12-15 11:20: one booking of today has ended, one is in use.
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 15);
    private static final LocalDate TOMORROW = TODAY.plusDays(1);

    private static final String MEMBER = "ayse.yilmaz@library.test";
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

    private Booking endedOfAyse;
    private Booking groupOfAli;
    private Booking cancelledOfAyse;
    private Booking seatOfZeynep;
    private Booking tomorrowOfAyse;

    // Today, in the expected order (start, then place code): I-06 08:00 (ended), G-03 10:00
    // (group of Ali with Zeynep, Emre and Elif), I-05 10:00 (cancelled by staff), S-001 14:00.
    // Tomorrow: I-05 10:00. Stored directly: the booking rules would reject the past intervals.
    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        User ayse = user(MEMBER);
        User ali = user("ali.demir@library.test");
        User zeynep = user("zeynep.kaya@library.test");

        endedOfAyse = store("I-06", ayse, TODAY, "08:00", "10:00", BookingState.CONFIRMED);

        Booking group = new Booking(null, placeRepository.findByCode("G-03").orElseThrow(), ali,
                at(TODAY, "10:00"), at(TODAY, "12:00"), BookingState.CONFIRMED);
        group.getParticipants().add(zeynep);
        group.getParticipants().add(user("emre.celik@library.test"));
        group.getParticipants().add(user("elif.sahin@library.test"));
        groupOfAli = bookingRepository.save(group);

        Booking cancelled = new Booking(null, placeRepository.findByCode("I-05").orElseThrow(), ayse,
                at(TODAY, "10:00"), at(TODAY, "13:00"), BookingState.CANCELLED);
        cancelled.setCancelReason(CancelReason.STAFF);
        cancelled.setCountsTowardLimit(false);
        cancelledOfAyse = bookingRepository.save(cancelled);

        seatOfZeynep = store("S-001", zeynep, TODAY, "14:00", "15:00", BookingState.CONFIRMED);
        tomorrowOfAyse = store("I-05", ayse, TOMORROW, "10:00", "11:00", BookingState.CONFIRMED);
    }

    private User user(String email) {
        return userRepository.findByEmail(email).orElseThrow();
    }

    private static LocalDateTime at(LocalDate day, String time) {
        return LocalDateTime.of(day, LocalTime.parse(time));
    }

    private Booking store(String placeCode, User booker, LocalDate day, String start, String end, BookingState state) {
        return bookingRepository.save(new Booking(null, placeRepository.findByCode(placeCode).orElseThrow(),
                booker, at(day, start), at(day, end), state));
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

    private static int id(Booking booking) {
        return booking.getId().intValue();
    }

    // REQ-U-06: all bookings of the chosen day, every state, sorted by start and place code;
    // an ended Confirmed booking is shown as COMPLETED (REQ-S-24).
    @Test
    void staffSeeAllBookingsOfTheChosenDay() throws Exception {
        mockMvc.perform(get("/api/bookings").param("date", "2026-12-15").session(staff()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(id(endedOfAyse), id(groupOfAli), id(cancelledOfAyse), id(seatOfZeynep))))
                .andExpect(jsonPath("$[*].state", contains("COMPLETED", "CONFIRMED", "CANCELLED", "CONFIRMED")));
    }

    // Screen 06: place, hours, booker (name and email), the group's people and the counted hours.
    @Test
    void eachBookingShowsPlaceBookerAndGroup() throws Exception {
        mockMvc.perform(get("/api/bookings").param("date", "2026-12-15").session(staff()))
                .andExpect(jsonPath("$[1].placeCode").value("G-03"))
                .andExpect(jsonPath("$[1].start").value("2026-12-15T10:00:00"))
                .andExpect(jsonPath("$[1].end").value("2026-12-15T12:00:00"))
                .andExpect(jsonPath("$[1].bookerName").value("Ali Demir"))
                .andExpect(jsonPath("$[1].bookerEmail").value("ali.demir@library.test"))
                .andExpect(jsonPath("$[1].participants.length()").value(4))
                .andExpect(jsonPath("$[2].countedHours").value(0));
    }

    // Screen 06: the date filter defaults to today (KAN-47 decision, 2026-12-18).
    @Test
    void withoutDateTheBookingsOfTodayAreListed() throws Exception {
        mockMvc.perform(get("/api/bookings").session(staff()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));
    }

    // Tomorrow has only the booking of Ayşe.
    @Test
    void anotherDayListsOnlyItsBookings() throws Exception {
        mockMvc.perform(get("/api/bookings").param("date", "2026-12-16").session(staff()))
                .andExpect(jsonPath("$[*].id", contains(id(tomorrowOfAyse))));
    }

    // REQ-S-23, KAN-47 acceptance criterion: members get 403 on staff endpoints.
    @Test
    void memberGets403() throws Exception {
        mockMvc.perform(get("/api/bookings").session(login(MEMBER, UserSeedLoader.MEMBER_PASSWORD)))
                .andExpect(status().isForbidden());
    }

    // REQ-S-23: login is required.
    @Test
    void withoutLoginGets401() throws Exception {
        mockMvc.perform(get("/api/bookings"))
                .andExpect(status().isUnauthorized());
    }

    // KAN-47 acceptance criterion: filter by place; the full place code, case ignored.
    @Test
    void placeFilterMatchesTheCodeIgnoringCase() throws Exception {
        mockMvc.perform(get("/api/bookings").param("date", "2026-12-15").param("place", "i-05").session(staff()))
                .andExpect(jsonPath("$[*].id", contains(id(cancelledOfAyse))));
    }

    // KAN-47 acceptance criterion: filter by member, a part of the name or email, case ignored;
    // the booker or a listed group member (KAN-47 decision, CR-09). Zeynep booked S-001 and is
    // listed in Ali's group booking.
    @Test
    void memberFilterMatchesTheBookerOrAListedGroupMember() throws Exception {
        mockMvc.perform(get("/api/bookings").param("date", "2026-12-15").param("member", "ZEYNEP").session(staff()))
                .andExpect(jsonPath("$[*].id", contains(id(groupOfAli), id(seatOfZeynep))));
    }

    @Test
    void memberFilterMatchesAPartOfTheEmail() throws Exception {
        mockMvc.perform(get("/api/bookings").param("date", "2026-12-15").param("member", "ayse.yilmaz@").session(staff()))
                .andExpect(jsonPath("$[*].id", contains(id(endedOfAyse), id(cancelledOfAyse))));
    }

    // The filters are combined: G-03 and Elif (listed in the group).
    @Test
    void filtersAreCombined() throws Exception {
        mockMvc.perform(get("/api/bookings").param("date", "2026-12-15").param("place", "G-03")
                        .param("member", "elif").session(staff()))
                .andExpect(jsonPath("$[*].id", contains(id(groupOfAli))));
        mockMvc.perform(get("/api/bookings").param("date", "2026-12-15").param("place", "S-001")
                        .param("member", "elif").session(staff()))
                .andExpect(jsonPath("$.length()").value(0));
    }

    // KAN-47 acceptance criterion: filter by the state as shown (REQ-S-24): CONFIRMED (not
    // ended, also in use), CANCELLED, COMPLETED (an ended Confirmed booking).
    @Test
    void stateFilterUsesTheShownState() throws Exception {
        mockMvc.perform(get("/api/bookings").param("date", "2026-12-15").param("state", "CONFIRMED").session(staff()))
                .andExpect(jsonPath("$[*].id", contains(id(groupOfAli), id(seatOfZeynep))));
        mockMvc.perform(get("/api/bookings").param("date", "2026-12-15").param("state", "CANCELLED").session(staff()))
                .andExpect(jsonPath("$[*].id", contains(id(cancelledOfAyse))));
        mockMvc.perform(get("/api/bookings").param("date", "2026-12-15").param("state", "COMPLETED").session(staff()))
                .andExpect(jsonPath("$[*].id", contains(id(endedOfAyse))));
    }

    // An unknown state is a bad request, not an empty list (KAN-47 decision).
    @Test
    void unknownStateGets400() throws Exception {
        mockMvc.perform(get("/api/bookings").param("state", "DONE").session(staff()))
                .andExpect(status().isBadRequest());
    }
}
