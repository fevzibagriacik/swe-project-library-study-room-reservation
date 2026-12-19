package net.softwareengineering.lms_back.acceptance;

import static org.hamcrest.Matchers.hasItem;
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
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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

import com.jayway.jsonpath.JsonPath;

import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.ClosedDayRepository;
import net.softwareengineering.lms_back.repository.ClosureRepository;
import net.softwareengineering.lms_back.repository.MessageRepository;
import net.softwareengineering.lms_back.seed.UserSeedLoader;

// KAN-59: the scenarios of docs/04-client-reviews.md Section 3 as acceptance tests at API level
// (course guide Section 7, proposal Section 10). They describe behaviour that already exists;
// they are not TDD cycles. Every step of a scenario is an HTTP request; the repositories are
// used only to empty the tables before each test, so that the tests do not depend on each other.
// "Today" is Monday 2026-12-14, 09:00, as in Section 3.
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-acceptance.db?busy_timeout=10000")
class AcceptanceScenariosIntegrationTest {

    private static final String AYSE = "ayse.yilmaz@library.test";
    private static final String ALI = "ali.demir@library.test";
    private static final String CAN = "can.ozturk@library.test";
    private static final String DENIZ = "deniz.dogan@library.test";
    private static final String STAFF = UserSeedLoader.MANAGER_EMAIL;
    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");

    private static final String TUESDAY = "2026-12-15";
    private static final String WEDNESDAY = "2026-12-16";
    private static final String THURSDAY = "2026-12-17";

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
    private BookingRepository bookingRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private ClosedDayRepository closedDayRepository;

    @Autowired
    private ClosureRepository closureRepository;

    @BeforeEach
    void emptyTables() {
        messageRepository.deleteAll();
        closedDayRepository.deleteAll();
        closureRepository.deleteAll();
        bookingRepository.deleteAll();
    }

    // ---- HTTP helpers --------------------------------------------------------------------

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
        return login(STAFF, UserSeedLoader.STAFF_PASSWORD);
    }

    // GET /api/places: the id of a place, found by its code.
    private long placeId(MockHttpSession session, String code) throws Exception {
        String body = mockMvc.perform(get("/api/places").session(session))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        List<Number> ids = JsonPath.read(body, "$[?(@.code == '" + code + "')].id");
        return ids.get(0).longValue();
    }

    // GET /api/places/free for one day and interval.
    private ResultActions searchFree(MockHttpSession session, String day, String start, String end,
            String type) throws Exception {
        return mockMvc.perform(get("/api/places/free").session(session)
                        .param("date", day).param("start", start).param("end", end).param("type", type))
                .andExpect(status().isOk());
    }

    // POST /api/bookings; group is the list of emails of a group booking (the booker first), or null.
    private ResultActions book(MockHttpSession session, long placeId, String day, String start, String end,
            List<String> group) throws Exception {
        String members = group == null ? "null" : group.stream()
                .map(email -> "{\"name\":\"" + email.substring(0, email.indexOf('@')) + "\",\"email\":\"" + email + "\"}")
                .collect(Collectors.joining(",", "[", "]"));
        return mockMvc.perform(post("/api/bookings").with(csrf()).session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"placeId\":" + placeId + ",\"start\":\"" + day + "T" + start + "\",\"end\":\""
                        + day + "T" + end + "\",\"groupMembers\":" + members + "}"));
    }

    private long bookAndGetId(MockHttpSession session, long placeId, String day, String start, String end,
            List<String> group) throws Exception {
        String body = book(session, placeId, day, start, end, group)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    // POST /api/bookings/{id}/cancel by a member (no body).
    private ResultActions cancel(MockHttpSession session, long bookingId) throws Exception {
        return mockMvc.perform(post("/api/bookings/" + bookingId + "/cancel").with(csrf()).session(session));
    }

    // POST /api/places/{id}/closures by staff.
    private void close(MockHttpSession staff, long placeId, String day, String start, String end)
            throws Exception {
        mockMvc.perform(post("/api/places/" + placeId + "/closures").with(csrf()).session(staff)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"start\":\"" + day + "T" + start + "\",\"end\":\"" + day + "T" + end + "\"}"))
                .andExpect(status().isCreated());
    }

    // GET /api/bookings/mine: the member's view of one booking (upcoming or past).
    private ResultActions myBookings(MockHttpSession session) throws Exception {
        return mockMvc.perform(get("/api/bookings/mine").session(session)).andExpect(status().isOk());
    }

    private static String field(long bookingId, String name) {
        return "$..[?(@.id == " + bookingId + ")]." + name;
    }

    // ---- Q-17 ----------------------------------------------------------------------------

    // Q-17 (Section 2, F-07): the first version is accepted when this main workflow works.
    @Test
    @DisplayName("Q-17 main workflow: search, book, overlapping request rejected, cancel, place free again")
    void Q17_searchBookOverlapRejectedCancelPlaceFreeAgain() throws Exception {
        MockHttpSession ayse = member(AYSE);
        MockHttpSession ali = member(ALI);
        long i05 = placeId(ayse, "I-05");

        searchFree(ayse, TUESDAY, "10:00", "12:00", "INDIVIDUAL_ROOM")
                .andExpect(jsonPath("$[*].code", hasItem("I-05")));

        long booking = bookAndGetId(ayse, i05, TUESDAY, "10:00", "12:00", null);
        searchFree(ali, TUESDAY, "10:00", "12:00", "INDIVIDUAL_ROOM")
                .andExpect(jsonPath("$[*].code", not(hasItem("I-05"))));

        book(ali, i05, TUESDAY, "11:00", "13:00", null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("OVERLAP"));

        cancel(ayse, booking)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("CANCELLED"));

        searchFree(ali, TUESDAY, "10:00", "12:00", "INDIVIDUAL_ROOM")
                .andExpect(jsonPath("$[*].code", hasItem("I-05")));
        book(ali, i05, TUESDAY, "11:00", "13:00", null).andExpect(status().isCreated());
    }

    // ---- S-01 Normal booking -------------------------------------------------------------

    // S-01 main flow (Section 3.1): Ayşe searches the individual rooms on the ground floor for
    // Tuesday 10:00-12:00, books I-05 and gets a Confirmed booking. I-05 is no longer free then,
    // and her list shows the booking with 2 counted hours.
    @Test
    @DisplayName("S-01 main flow: a free individual room is found and booked")
    void S01_freeIndividualRoomIsFoundAndBooked() throws Exception {
        MockHttpSession ayse = member(AYSE);
        mockMvc.perform(get("/api/places/free").session(ayse).param("date", TUESDAY)
                        .param("start", "10:00").param("end", "12:00")
                        .param("type", "INDIVIDUAL_ROOM").param("floor", "GROUND"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", hasItem("I-05")));

        long booking = bookAndGetId(ayse, placeId(ayse, "I-05"), TUESDAY, "10:00", "12:00", null);

        searchFree(member(CAN), TUESDAY, "10:00", "12:00", "INDIVIDUAL_ROOM")
                .andExpect(jsonPath("$[*].code", not(hasItem("I-05"))));
        myBookings(ayse)
                .andExpect(jsonPath(field(booking, "placeCode"), hasItem("I-05")))
                .andExpect(jsonPath(field(booking, "state"), hasItem("CONFIRMED")))
                .andExpect(jsonPath(field(booking, "countedHours"), hasItem(2)));
    }

    // S-01 with CR-11 (REQ-S-11, docs/08-change-and-risk-log.md Section 1.5): with 09:00-10:00
    // and 12:00-13:00 booked on Tuesday, a third booking on that day is rejected, although the
    // hours (3) would stay within the hour limit. No third booking is created.
    @Test
    @DisplayName("S-01 CR-11: a third booking of the same day is rejected")
    void S01_CR11_thirdBookingOfTheDayIsRejected() throws Exception {
        MockHttpSession ayse = member(AYSE);
        bookAndGetId(ayse, placeId(ayse, "I-05"), TUESDAY, "09:00", "10:00", null);
        bookAndGetId(ayse, placeId(ayse, "S-010"), TUESDAY, "12:00", "13:00", null);

        book(ayse, placeId(ayse, "S-011"), TUESDAY, "15:00", "16:00", null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("DAILY_BOOKING_COUNT"));

        myBookings(ayse).andExpect(jsonPath("$.upcoming.length()").value(2));
    }

    // ---- S-02 Conflicting requests -------------------------------------------------------

    private static final List<String> GROUP_A = List.of(ALI, "zeynep.kaya@library.test",
            "emre.celik@library.test", "elif.sahin@library.test");
    private static final List<String> GROUP_B = List.of(AYSE, "burak.yildiz@library.test",
            "merve.aydin@library.test", CAN);

    // S-02 main flow: B's request overlaps A's booking of G-05 and is rejected with the reason;
    // A's booking is unchanged.
    @Test
    @DisplayName("S-02 main flow: an overlapping request for a booked group room is rejected")
    void S02_overlappingRequestIsRejectedWithTheReason() throws Exception {
        MockHttpSession a = member(ALI);
        MockHttpSession b = member(AYSE);
        long g05 = placeId(a, "G-05");
        long bookingOfA = bookAndGetId(a, g05, TUESDAY, "10:00", "12:00", GROUP_A);

        book(b, g05, TUESDAY, "11:00", "13:00", GROUP_B)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("OVERLAP"));

        myBookings(a)
                .andExpect(jsonPath(field(bookingOfA, "state"), hasItem("CONFIRMED")))
                .andExpect(jsonPath(field(bookingOfA, "start"), hasItem(TUESDAY + "T10:00:00")));
        myBookings(b).andExpect(jsonPath("$.upcoming.length()").value(0));
    }

    // S-02 E1: a back-to-back request (12:00-13:00 after 10:00-12:00) is accepted.
    @Test
    @DisplayName("S-02 E1: a back-to-back request is accepted")
    void S02_E1_backToBackRequestIsAccepted() throws Exception {
        MockHttpSession a = member(ALI);
        MockHttpSession b = member(AYSE);
        long g05 = placeId(a, "G-05");
        bookAndGetId(a, g05, TUESDAY, "10:00", "12:00", GROUP_A);

        book(b, g05, TUESDAY, "12:00", "13:00", GROUP_B)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.state").value("CONFIRMED"));
    }

    // ---- S-03 Cancellation ---------------------------------------------------------------

    // S-03 main flow: Ayşe cancels her 3-hour booking; I-05 is free again, and the cancelled
    // hours still count toward her daily limit (REQ-S-11, Q-04), so a further hour is rejected.
    @Test
    @DisplayName("S-03 main flow: a cancelled booking frees the place; its hours still count")
    void S03_cancellationFreesThePlaceAndTheHoursStillCount() throws Exception {
        MockHttpSession ayse = member(AYSE);
        long i05 = placeId(ayse, "I-05");
        long booking = bookAndGetId(ayse, i05, TUESDAY, "10:00", "13:00", null);

        cancel(ayse, booking)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("CANCELLED"));

        searchFree(member(CAN), TUESDAY, "10:00", "13:00", "INDIVIDUAL_ROOM")
                .andExpect(jsonPath("$[*].code", hasItem("I-05")));
        book(ayse, placeId(ayse, "S-010"), TUESDAY, "14:00", "15:00", null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("DAILY_LIMIT"));
    }

    // S-03 E1: Can cannot cancel Ayşe's booking; it stays Confirmed.
    @Test
    @DisplayName("S-03 E1: another member cannot cancel the booking")
    void S03_E1_anotherMemberCannotCancel() throws Exception {
        MockHttpSession ayse = member(AYSE);
        long booking = bookAndGetId(ayse, placeId(ayse, "I-05"), TUESDAY, "10:00", "13:00", null);

        cancel(member(CAN), booking)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("NOT_AUTHORIZED"));

        myBookings(ayse).andExpect(jsonPath(field(booking, "state"), hasItem("CONFIRMED")));
    }

    // ---- S-04 Group room booking ---------------------------------------------------------

    // G-01 has capacity 8: Deniz and 7 other members.
    private static final List<String> GROUP_OF_8 = List.of(DENIZ, AYSE, ALI, CAN,
            "zeynep.kaya@library.test", "emre.celik@library.test", "elif.sahin@library.test",
            "burak.yildiz@library.test");

    // S-04 main flow: Deniz finds G-01 and books it for a group of 8 (people = capacity).
    @Test
    @DisplayName("S-04 main flow: a group room is booked for as many people as its capacity")
    void S04_groupRoomIsBookedForItsCapacity() throws Exception {
        MockHttpSession deniz = member(DENIZ);
        searchFree(deniz, WEDNESDAY, "14:00", "16:00", "GROUP_ROOM")
                .andExpect(jsonPath("$[*].code", hasItem("G-01")));

        book(deniz, placeId(deniz, "G-01"), WEDNESDAY, "14:00", "16:00", GROUP_OF_8)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.state").value("CONFIRMED"))
                .andExpect(jsonPath("$.participants.length()").value(8));

        // Every listed person sees the booking.
        myBookings(member(ALI)).andExpect(jsonPath("$.upcoming[*].placeCode", hasItem("G-01")));
    }

    // S-04 E1: fewer people than the capacity is rejected.
    @Test
    @DisplayName("S-04 E1: fewer people than the capacity is rejected")
    void S04_E1_fewerPeopleThanTheCapacityIsRejected() throws Exception {
        MockHttpSession deniz = member(DENIZ);
        book(deniz, placeId(deniz, "G-01"), WEDNESDAY, "14:00", "16:00", GROUP_OF_8.subList(0, 7))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("INVALID_GROUP_SIZE"));

        myBookings(deniz).andExpect(jsonPath("$.upcoming.length()").value(0));
    }

    // ---- S-05 Place closed for maintenance -----------------------------------------------

    private static final List<String> GROUP_X = GROUP_A;
    private static final List<String> GROUP_Y = GROUP_B;

    // S-05 main flow (Section 3.5): G-05 closes on Thursday 10:00-14:00. X (10:00-12:00) moves
    // to G-06, the only 4-person room free then; Y (12:00-13:00) has no free 4-person room and
    // is cancelled. G-02 (6 people) is not used. The other 4-person rooms are made unavailable
    // with staff closures instead of bookings, so that the scenario needs only seeded members.
    @Test
    @DisplayName("S-05 main flow: a closure moves one booking to a same-capacity room and cancels the other")
    void S05_closureMovesXAndCancelsY() throws Exception {
        MockHttpSession staff = staff();
        for (String code : List.of("G-03", "G-04", "G-07", "G-08", "G-09", "G-10", "G-11", "G-12",
                "G-13", "G-14")) {
            close(staff, placeId(staff, code), THURSDAY, "10:00", "13:00");
        }
        close(staff, placeId(staff, "G-06"), THURSDAY, "12:00", "13:00");

        MockHttpSession x = member(ALI);
        MockHttpSession y = member(AYSE);
        long g05 = placeId(x, "G-05");
        long bookingX = bookAndGetId(x, g05, THURSDAY, "10:00", "12:00", GROUP_X);
        long bookingY = bookAndGetId(y, g05, THURSDAY, "12:00", "13:00", GROUP_Y);

        close(staff, g05, THURSDAY, "10:00", "14:00");

        myBookings(x)
                .andExpect(jsonPath(field(bookingX, "placeCode"), hasItem("G-06")))
                .andExpect(jsonPath(field(bookingX, "state"), hasItem("CONFIRMED")));
        myBookings(y).andExpect(jsonPath(field(bookingY, "state"), hasItem("CANCELLED")));

        searchFree(x, THURSDAY, "10:00", "12:00", "GROUP_ROOM")
                .andExpect(jsonPath("$[*].code", not(hasItem("G-05"))))
                .andExpect(jsonPath("$[*].code", hasItem("G-02")));
        book(member(DENIZ), g05, THURSDAY, "13:00", "14:00", List.of(DENIZ, "irem.koc@library.test",
                "mert.kurt@library.test", "gizem.ozdemir@library.test"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.reason").value("PLACE_CLOSED"));
    }

    // S-05 E2 (SQ-11): a 09:00-11:00 booking of G-01 is partly inside a 10:00-12:00 closure and
    // no other 8-person room is free (G-16 is closed), so the booking keeps 09:00-10:00.
    @Test
    @DisplayName("S-05 E2: a partly affected booking without a free place keeps the hours outside the closure")
    void S05_E2_partlyAffectedBookingKeepsTheHoursOutside() throws Exception {
        MockHttpSession staff = staff();
        close(staff, placeId(staff, "G-16"), THURSDAY, "08:00", "22:00");

        MockHttpSession deniz = member(DENIZ);
        long g01 = placeId(deniz, "G-01");
        long booking = bookAndGetId(deniz, g01, THURSDAY, "09:00", "11:00", GROUP_OF_8);

        close(staff, g01, THURSDAY, "10:00", "12:00");

        myBookings(deniz)
                .andExpect(jsonPath(field(booking, "placeCode"), hasItem("G-01")))
                .andExpect(jsonPath(field(booking, "state"), hasItem("CONFIRMED")))
                .andExpect(jsonPath(field(booking, "start"), hasItem(THURSDAY + "T09:00:00")))
                .andExpect(jsonPath(field(booking, "end"), hasItem(THURSDAY + "T10:00:00")));
    }
}
