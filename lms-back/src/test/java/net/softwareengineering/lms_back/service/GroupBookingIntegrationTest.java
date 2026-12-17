package net.softwareengineering.lms_back.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;

import net.softwareengineering.lms_back.dto.GroupMemberRequest;
import net.softwareengineering.lms_back.entity.Booking;
import net.softwareengineering.lms_back.entity.BookingState;
import net.softwareengineering.lms_back.exception.BookingRejectedException;
import net.softwareengineering.lms_back.exception.BookingRejectionReason;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;

// REQ-S-14 (REQ-C12, BR-09, scenario S-04), KAN-40: a group room booking lists every person
// of the group, the booker included. The number of people equals the room capacity.
@SpringBootTest
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-group-booking.db?busy_timeout=10000")
class GroupBookingIntegrationTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 15);
    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");

    // Seeded synthetic members (KAN-34, UserSeedLoader); the first one is the booker.
    private static final String BOOKER_EMAIL = "ayse.yilmaz@library.test";
    private static final List<GroupMemberRequest> PEOPLE = List.of(
            new GroupMemberRequest("Ayşe Yılmaz", BOOKER_EMAIL),
            new GroupMemberRequest("Ali Demir", "ali.demir@library.test"),
            new GroupMemberRequest("Zeynep Kaya", "zeynep.kaya@library.test"),
            new GroupMemberRequest("Emre Çelik", "emre.celik@library.test"),
            new GroupMemberRequest("Elif Şahin", "elif.sahin@library.test"));

    // Fixed "now" (2026-12-14 09:00), so the test day 2026-12-15 is always bookable.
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
    private BookingService bookingService;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PlaceRepository placeRepository;

    @Autowired
    private UserRepository userRepository;

    // G-03 is a group room of capacity 4 (KAN-27).
    private Long g03;
    private Long booker;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        g03 = placeRepository.findByCode("G-03").orElseThrow().getId();
        booker = userRepository.findByEmail(BOOKER_EMAIL).orElseThrow().getId();
    }

    private static LocalDateTime at(String time) {
        return LocalDateTime.of(DAY, LocalTime.parse(time));
    }

    // The booker and the next people of PEOPLE, count people in total.
    private static List<GroupMemberRequest> group(int count) {
        return PEOPLE.subList(0, count);
    }

    // KAN-40 acceptance criterion: for G-03 the booker and 3 others are accepted.
    @Test
    void acceptsBookerAndThreeOthersForCapacityFour() {
        Booking booking = bookingService.create(g03, booker, at("10:00"), at("12:00"), group(4));

        assertEquals(BookingState.CONFIRMED, booking.getState());
        assertEquals(1, bookingRepository.count());
    }

    // KAN-40 acceptance criterion: 3 or 5 people are rejected with INVALID_GROUP_SIZE;
    // 0 people is a group room request without a list.
    @ParameterizedTest(name = "{0} people for capacity 4 are rejected with INVALID_GROUP_SIZE")
    @ValueSource(ints = {0, 3, 5})
    void rejectsGroupOfWrongSize(int people) {
        BookingRejectedException ex = assertThrows(BookingRejectedException.class,
                () -> bookingService.create(g03, booker, at("10:00"), at("12:00"), group(people)));

        assertEquals(BookingRejectionReason.INVALID_GROUP_SIZE, ex.getReason());
        assertEquals(0, bookingRepository.count());
    }

    // The booker, the given person and 2 others: the size is right for G-03.
    private static List<GroupMemberRequest> groupWith(GroupMemberRequest person) {
        List<GroupMemberRequest> group = new ArrayList<>(group(4));
        group.set(1, person);
        return group;
    }

    private void assertRejected(BookingRejectionReason reason, List<GroupMemberRequest> group) {
        BookingRejectedException ex = assertThrows(BookingRejectedException.class,
                () -> bookingService.create(g03, booker, at("10:00"), at("12:00"), group));

        assertEquals(reason, ex.getReason());
        assertEquals(0, bookingRepository.count());
    }

    // KAN-40 acceptance criterion: a missing name or an invalid email is rejected.
    @ParameterizedTest(name = "name \"{0}\", email \"{1}\" is rejected with INVALID_GROUP_MEMBER")
    @CsvSource(nullValues = "NULL", value = {
        "NULL, ali.demir@library.test",
        "'', ali.demir@library.test",
        "'  ', ali.demir@library.test",
        "Ali Demir, NULL",
        "Ali Demir, ''",
        "Ali Demir, ali.demir",
        "Ali Demir, ali.demir@",
        "Ali Demir, ali.demir@library",
        "Ali Demir, ali demir@library.test"
    })
    void rejectsMissingNameOrInvalidEmail(String name, String email) {
        assertRejected(BookingRejectionReason.INVALID_GROUP_MEMBER,
                groupWith(new GroupMemberRequest(name, email)));
    }

    // An empty entry in the JSON list ("groupMembers": [null, ...]).
    @Test
    void rejectsEmptyListEntry() {
        assertRejected(BookingRejectionReason.INVALID_GROUP_MEMBER, groupWith(null));
    }

    // DT-01 (R7 before R8): 3 people, one of them without a name.
    @Test
    void groupSizeComesBeforeInvalidMember() {
        assertRejected(BookingRejectionReason.INVALID_GROUP_SIZE,
                groupWith(new GroupMemberRequest("", "ali.demir@library.test")).subList(0, 3));
    }

    // KAN-40 acceptance criterion: an email without an account is rejected with NOT_A_MEMBER.
    // A staff account is registered, but it is no library member (SQ-16).
    @ParameterizedTest(name = "{0} is rejected with NOT_A_MEMBER")
    @ValueSource(strings = {"unknown.person@library.test", "staff@library.test"})
    void rejectsEmailOfNoRegisteredMember(String email) {
        assertRejected(BookingRejectionReason.NOT_A_MEMBER,
                groupWith(new GroupMemberRequest("Somebody Else", email)));
    }

    // DT-01 (R9 before R10): an unknown email that is listed twice.
    @Test
    void duplicateComesBeforeNotAMember() {
        GroupMemberRequest unknown = new GroupMemberRequest("Somebody Else", "unknown.person@library.test");
        List<GroupMemberRequest> group = groupWith(unknown);
        group.set(2, unknown);
        assertRejected(BookingRejectionReason.DUPLICATE_GROUP_MEMBER, group);
    }

    // IR-09, DT-01 note: the booker's entry is taken from the logged-in account, so a list of
    // the 3 other people is complete for G-03.
    @Test
    void acceptsThreeOthersBecauseTheBookerComesFromTheAccount() {
        Booking booking = bookingService.create(g03, booker, at("10:00"), at("12:00"), group(4).subList(1, 4));

        assertEquals(BookingState.CONFIRMED, booking.getState());
        assertEquals(1, bookingRepository.count());
    }

    // IR-09: the booker is always one of the people; 4 others and the booker are 5 people.
    @Test
    void rejectsFourOthersBecauseTheBookerIsCounted() {
        assertRejected(BookingRejectionReason.INVALID_GROUP_SIZE, PEOPLE.subList(1, 5));
    }
}
