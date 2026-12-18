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

import net.softwareengineering.lms_back.entity.Booking;
import net.softwareengineering.lms_back.entity.BookingState;
import net.softwareengineering.lms_back.entity.CancelReason;
import net.softwareengineering.lms_back.entity.User;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.ClosedDayRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;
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

    @Autowired
    private PlaceRepository placeRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        closedDayRepository.deleteAll();
        bookingRepository.deleteAll();
    }

    private User user(String email) {
        return userRepository.findByEmail(email).orElseThrow();
    }

    private static LocalDateTime at(LocalDate day, String time) {
        return LocalDateTime.of(day, LocalTime.parse(time));
    }

    // Stored directly, as in the other API tests: the booking rules are not under test here.
    private Booking store(String placeCode, User booker, LocalDate day, String start, String end) {
        return bookingRepository.save(new Booking(null, placeRepository.findByCode(placeCode).orElseThrow(),
                booker, at(day, start), at(day, end), BookingState.CONFIRMED));
    }

    private Booking reload(Booking booking) {
        return bookingRepository.findById(booking.getId()).orElseThrow();
    }

    private void assertCancelledForTheClosedDay(Booking booking) {
        Booking stored = reload(booking);
        assertThat(stored.getState()).isEqualTo(BookingState.CANCELLED);
        assertThat(stored.getCancelReason()).isEqualTo(CancelReason.CLOSED_DAY);
        assertThat(stored.getCountsTowardLimit()).isFalse();
        assertThat(stored.countedHours()).isZero();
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

    // REQ-S-20 (client review 2026-12-06): staff enter 2026-12-31 as closed while three bookings
    // exist on it: all three are cancelled and none of their hours count, also for the group
    // members. A booking the member had cancelled stays as it was; another day is not touched.
    @Test
    void enteringADayAsClosedCancelsItsBookingsWithoutCountingTheirHours() throws Exception {
        LocalDate newYearsEve = LocalDate.of(2026, 12, 31);
        User ayse = user(MEMBER);
        User zeynep = user("zeynep.kaya@library.test");
        User ali = user("ali.demir@library.test");

        Booking seatOfAyse = store("S-001", ayse, newYearsEve, "09:00", "11:00");
        Booking roomOfZeynep = store("I-05", zeynep, newYearsEve, "13:00", "16:00");
        Booking group = new Booking(null, placeRepository.findByCode("G-03").orElseThrow(), ali,
                at(newYearsEve, "10:00"), at(newYearsEve, "12:00"), BookingState.CONFIRMED);
        group.getParticipants().add(zeynep);
        group.getParticipants().add(user("emre.celik@library.test"));
        group.getParticipants().add(user("elif.sahin@library.test"));
        Booking groupOfAli = bookingRepository.save(group);

        Booking cancelledByAyse = store("S-002", ayse, newYearsEve, "17:00", "18:00");
        cancelledByAyse.setState(BookingState.CANCELLED);
        cancelledByAyse.setCancelReason(CancelReason.MEMBER);
        cancelledByAyse.setCountsTowardLimit(true);
        bookingRepository.save(cancelledByAyse);
        Booking dayBefore = store("S-001", ayse, newYearsEve.minusDays(1), "09:00", "11:00");

        enter(staff(), "2026-12-31")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cancelledBookings").value(3));

        assertCancelledForTheClosedDay(seatOfAyse);
        assertCancelledForTheClosedDay(roomOfZeynep);
        assertCancelledForTheClosedDay(groupOfAli);
        assertThat(reload(cancelledByAyse).getCancelReason()).isEqualTo(CancelReason.MEMBER);
        assertThat(reload(cancelledByAyse).getCountsTowardLimit()).isTrue();
        assertThat(reload(dayBefore).getState()).isEqualTo(BookingState.CONFIRMED);
    }

    // IR-07: at 10:30 staff enter today as closed: a booking 08:00-10:00 has ended and stays,
    // a booking 10:00-12:00 is in use, ends at once and does not count (KAN-57 decision: it is
    // cancelled like the later bookings), and a booking 14:00-15:00 is cancelled.
    @Test
    void enteringTodayKeepsEndedBookingsAndCancelsTheOthers() throws Exception {
        User ayse = user(MEMBER);
        Booking ended = store("S-001", ayse, TODAY, "08:00", "10:00");
        Booking inUse = store("I-05", user("zeynep.kaya@library.test"), TODAY, "10:00", "12:00");
        Booking later = store("S-001", ayse, TODAY, "14:00", "15:00");

        enter(staff(), "2026-12-15")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cancelledBookings").value(2));

        assertThat(reload(ended).getState()).isEqualTo(BookingState.CONFIRMED);
        assertThat(reload(ended).countedHours()).isEqualTo(2);
        assertCancelledForTheClosedDay(inUse);
        assertCancelledForTheClosedDay(later);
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
