package net.softwareengineering.lms_back.controller;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.LocalDate;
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
import org.springframework.test.web.servlet.ResultActions;

import net.softwareengineering.lms_back.entity.Booking;
import net.softwareengineering.lms_back.entity.BookingState;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.ClosureRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.seed.UserSeedLoader;

// REQ-S-25, REQ-U-10, IR-08, SRS Section 8.2, screen 10, KAN-50:
// GET /api/reports/usage?from=&to= counts the bookings per day and place type for staff.
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-usage-report-api.db?busy_timeout=10000")
class UsageReportApiIntegrationTest {

    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 7);
    private static final LocalDate TUESDAY = MONDAY.plusDays(1);
    private static final LocalDate WEDNESDAY = MONDAY.plusDays(2);

    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");
    private static final String MEMBER = "ayse.yilmaz@library.test";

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
    private ClosureRepository closureRepository;

    @Autowired
    private MockMvc mockMvc;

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

    // Stored directly: the booking rules would reject past days and more than one booking per hour.
    private Booking store(String placeCode, LocalDate day, int hour, BookingState state) {
        return bookingRepository.save(new Booking(null, placeRepository.findByCode(placeCode).orElseThrow(),
                userRepository.findByEmail(MEMBER).orElseThrow(), day.atTime(hour, 0), day.atTime(hour + 1, 0),
                state));
    }

    private MockHttpSession login(String email, String password) throws Exception {
        return (MockHttpSession) mockMvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);
    }

    private ResultActions report(LocalDate from, LocalDate to) throws Exception {
        MockHttpSession staff = login(UserSeedLoader.MANAGER_EMAIL, UserSeedLoader.STAFF_PASSWORD);
        return mockMvc.perform(get("/api/reports/usage")
                .param("from", from.toString()).param("to", to.toString()).session(staff));
    }

    @Test
    void staffSeeTheBookingsPerDayAndPlaceType() throws Exception {
        store("S-001", MONDAY, 10, BookingState.CONFIRMED);
        store("S-002", MONDAY, 10, BookingState.CONFIRMED);
        store("I-01", MONDAY, 11, BookingState.CONFIRMED);
        store("G-01", WEDNESDAY, 12, BookingState.CONFIRMED);
        store("S-001", WEDNESDAY.plusDays(1), 10, BookingState.CONFIRMED);

        report(MONDAY, WEDNESDAY)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.days.length()").value(3))
                .andExpect(jsonPath("$.days[0].date").value("2026-12-07"))
                .andExpect(jsonPath("$.days[0].seats").value(2))
                .andExpect(jsonPath("$.days[0].individualRooms").value(1))
                .andExpect(jsonPath("$.days[0].groupRooms").value(0))
                .andExpect(jsonPath("$.days[0].total").value(3))
                .andExpect(jsonPath("$.days[2].date").value("2026-12-09"))
                .andExpect(jsonPath("$.days[2].groupRooms").value(1))
                .andExpect(jsonPath("$.days[2].total").value(1))
                .andExpect(jsonPath("$.totals.seats").value(2))
                .andExpect(jsonPath("$.totals.individualRooms").value(1))
                .andExpect(jsonPath("$.totals.groupRooms").value(1))
                .andExpect(jsonPath("$.totals.total").value(4));
    }

    @Test
    void aRangeWithoutBookingsShowsZeroCounts() throws Exception {
        report(TUESDAY, TUESDAY)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.days.length()").value(1))
                .andExpect(jsonPath("$.days[0].seats").value(0))
                .andExpect(jsonPath("$.days[0].individualRooms").value(0))
                .andExpect(jsonPath("$.days[0].groupRooms").value(0))
                .andExpect(jsonPath("$.days[0].total").value(0))
                .andExpect(jsonPath("$.totals.total").value(0));
    }

    // IR-08: 10 seat bookings on one day, 4 of them cancelled: the report shows 6.
    @Test
    void cancelledBookingsAreNotCounted() throws Exception {
        for (int i = 0; i < 10; i++) {
            store(String.format("S-%03d", i + 1), MONDAY, 10,
                    i < 4 ? BookingState.CANCELLED : BookingState.CONFIRMED);
        }

        report(MONDAY, MONDAY)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.days[0].seats").value(6))
                .andExpect(jsonPath("$.days[0].total").value(6))
                .andExpect(jsonPath("$.totals.total").value(6));
    }

    @Test
    void aGroupBookingCountsOnce() throws Exception {
        Booking group = store("G-03", MONDAY, 10, BookingState.CONFIRMED);
        for (String email : List.of("ali.demir@library.test", "zeynep.kaya@library.test",
                "emre.celik@library.test")) {
            group.getParticipants().add(userRepository.findByEmail(email).orElseThrow());
        }
        bookingRepository.save(group);

        report(MONDAY, MONDAY)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.days[0].groupRooms").value(1))
                .andExpect(jsonPath("$.days[0].total").value(1));
    }

    @Test
    void aRelocatedBookingCountsOnce() throws Exception {
        // "Now" is Monday 2026-12-14 09:00; the closure moves the booking of Tuesday to another room.
        LocalDate day = LocalDate.of(2026, 12, 15);
        Booking booking = store("I-05", day, 10, BookingState.CONFIRMED);
        Long closedPlaceId = placeRepository.findByCode("I-05").orElseThrow().getId();
        mockMvc.perform(post("/api/places/{id}/closures", closedPlaceId)
                        .session(login(UserSeedLoader.MANAGER_EMAIL, UserSeedLoader.STAFF_PASSWORD)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"start\":\"2026-12-15T10:00:00\",\"end\":\"2026-12-15T14:00:00\"}"))
                .andExpect(status().isCreated());
        assertNotEquals(closedPlaceId,
                bookingRepository.findById(booking.getId()).orElseThrow().getPlace().getId());

        report(day, day)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.days[0].individualRooms").value(1))
                .andExpect(jsonPath("$.days[0].total").value(1));
    }

    @Test
    void anEndDateBeforeTheStartDateIsRejected() throws Exception {
        report(TUESDAY, MONDAY).andExpect(status().isBadRequest());
    }

    @Test
    void membersGet403() throws Exception {
        MockHttpSession member = login(MEMBER, UserSeedLoader.MEMBER_PASSWORD);

        mockMvc.perform(get("/api/reports/usage").param("from", "2026-12-07").param("to", "2026-12-09")
                        .session(member))
                .andExpect(status().isForbidden());
    }

    @Test
    void withoutLoginGets401() throws Exception {
        mockMvc.perform(get("/api/reports/usage").param("from", "2026-12-07").param("to", "2026-12-09"))
                .andExpect(status().isUnauthorized());
    }
}
