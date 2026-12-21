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
import net.softwareengineering.lms_back.entity.CancelReason;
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

    private Long memberId(String email) {
        return userRepository.findByEmail(email).orElseThrow().getId();
    }

    private Long placeId(String code) {
        return placeRepository.findByCode(code).orElseThrow().getId();
    }

    private void assertRejected(BookingRejectionReason reason, Long place, Long member, String start,
            String end, List<GroupMemberRequest> group) {
        long before = bookingRepository.count();
        BookingRejectedException ex = assertThrows(BookingRejectedException.class,
                () -> bookingService.create(place, member, at(start), at(end), group));

        assertEquals(reason, ex.getReason());
        assertEquals(before, bookingRepository.count());
    }

    // REQ-S-11 (SQ-15): a 2-hour group booking adds 2 hours to each of the 4 people.
    @ParameterizedTest(name = "{0}: 2 group hours and 2 more hours are rejected with DAILY_LIMIT")
    @ValueSource(strings = {BOOKER_EMAIL, "ali.demir@library.test", "zeynep.kaya@library.test",
        "emre.celik@library.test"})
    void groupHoursCountForEveryGroupMember(String email) {
        bookingService.create(g03, booker, at("10:00"), at("12:00"), group(4));

        assertRejected(BookingRejectionReason.DAILY_LIMIT, placeId("S-012"), memberId(email),
                "14:00", "16:00", List.of());
    }

    // REQ-S-11: 2 group hours and 1 hour are exactly 3 hours.
    @Test
    void groupMemberMayBookOneMoreHourAfterTwoGroupHours() {
        bookingService.create(g03, booker, at("10:00"), at("12:00"), group(4));

        bookingService.create(placeId("S-012"), memberId("ali.demir@library.test"),
                at("14:00"), at("15:00"), List.of());
        assertEquals(2, bookingRepository.count());
    }

    // KAN-40 acceptance criterion (client review 2026-12-06): the group booking is rejected if
    // it brings any group member, not only the booker, over 3 hours.
    @Test
    void groupBookingIsRejectedIfOneMemberExceedsTheDailyLimit() {
        bookingService.create(placeId("S-012"), memberId("ali.demir@library.test"),
                at("14:00"), at("16:00"), List.of());

        assertRejected(BookingRejectionReason.DAILY_LIMIT, g03, booker, "10:00", "12:00", group(4));
    }

    // SQ-15 (client answer 2026-12-08): after a member cancelled the group booking, its hours
    // still count for every participant.
    @Test
    void hoursOfCancelledGroupBookingCountForEveryGroupMember() {
        Booking cancelled = bookingService.create(g03, booker, at("10:00"), at("12:00"), group(4));
        cancelled.setState(BookingState.CANCELLED);
        cancelled.setCancelReason(CancelReason.MEMBER);
        cancelled.setCountsTowardLimit(true);
        bookingRepository.save(cancelled);

        assertRejected(BookingRejectionReason.DAILY_LIMIT, placeId("S-012"),
                memberId("ali.demir@library.test"), "14:00", "16:00", List.of());
    }

    // KAN-40 acceptance criterion, REQ-S-13 (client review 2026-12-06): a listed group member
    // holds the group booking, so their own booking at the same time is rejected.
    @Test
    void listedGroupMemberCannotBookAnotherPlaceAtTheSameTime() {
        bookingService.create(g03, booker, at("10:00"), at("12:00"), group(4));

        assertRejected(BookingRejectionReason.MEMBER_OVERLAP, placeId("S-012"),
                memberId("ali.demir@library.test"), "10:00", "11:00", List.of());
    }

    // REQ-S-13: Elif books G-04 and lists Ali, Zeynep and Emre, who are in G-03 until 12:00.
    @Test
    void secondGroupBookingWithTheSamePeopleAtTheSameTimeIsRejected() {
        bookingService.create(g03, booker, at("10:00"), at("12:00"), group(4));

        assertRejected(BookingRejectionReason.MEMBER_OVERLAP, placeId("G-04"),
                memberId("elif.sahin@library.test"), "11:00", "12:00", PEOPLE.subList(1, 5));
    }

    // REQ-S-13: one listed person already has a seat at that time.
    @Test
    void groupBookingIsRejectedIfOneMemberHasAnotherPlaceAtTheSameTime() {
        bookingService.create(placeId("S-012"), memberId("ali.demir@library.test"),
                at("11:00"), at("12:00"), List.of());

        assertRejected(BookingRejectionReason.MEMBER_OVERLAP, g03, booker, "10:00", "12:00", group(4));
    }

    // REQ-S-13: the next hour does not overlap.
    @Test
    void listedGroupMemberMayBookTheNextHour() {
        bookingService.create(g03, booker, at("10:00"), at("12:00"), group(4));

        bookingService.create(placeId("S-012"), memberId("ali.demir@library.test"),
                at("12:00"), at("13:00"), List.of());
        assertEquals(2, bookingRepository.count());
    }

    // REQ-S-22, DT-01 (R6 before R7): the booking has ended and the list is too short.
    @Test
    void timeRulesComeBeforeGroupRules() {
        BookingRejectedException ex = assertThrows(BookingRejectedException.class,
                () -> bookingService.create(g03, booker, LocalDateTime.of(2026, 12, 14, 8, 0),
                        LocalDateTime.of(2026, 12, 14, 9, 0), group(3)));

        assertEquals(BookingRejectionReason.ENDED, ex.getReason());
    }

    // DT-01 (R10 before R11): the booker has no hours left and one email is unknown.
    @Test
    void notAMemberComesBeforeDailyLimit() {
        bookingService.create(placeId("S-012"), booker, at("14:00"), at("17:00"), List.of());

        assertRejected(BookingRejectionReason.NOT_A_MEMBER, g03, booker, "10:00", "12:00",
                groupWith(new GroupMemberRequest("Somebody Else", "unknown.person@library.test")));
    }

    // DT-01 (R11 before R15): the same people ask for the same 2 hours of G-03 again.
    @Test
    void dailyLimitOfGroupComesBeforeOverlap() {
        bookingService.create(g03, booker, at("10:00"), at("12:00"), group(4));

        assertRejected(BookingRejectionReason.DAILY_LIMIT, g03, booker, "10:00", "12:00", group(4));
    }

    // DT-01 (R15 before R16): 1 more hour is inside the daily limit, but G-03 is taken and the
    // people are in it at that time.
    @Test
    void overlapComesBeforeMemberOverlap() {
        bookingService.create(g03, booker, at("10:00"), at("12:00"), group(4));

        assertRejected(BookingRejectionReason.OVERLAP, g03, booker, "11:00", "12:00", group(4));
    }

    // ---- CR-11 (KAN-46): at most 2 counted bookings per day for every group member ----

    // CD-04 (SQ-15): a group booking is one booking for each of the 4 people, so each of them may
    // make one more booking on that day, but not two.
    @ParameterizedTest(name = "{0}: after a group booking only one more booking is accepted")
    @ValueSource(strings = {BOOKER_EMAIL, "ali.demir@library.test", "zeynep.kaya@library.test",
        "emre.celik@library.test"})
    void groupBookingCountsAsOneBookingForEveryGroupMember(String email) {
        bookingService.create(g03, booker, at("10:00"), at("11:00"), group(4));
        bookingService.create(placeId("S-012"), memberId(email), at("12:00"), at("13:00"), List.of());

        assertRejected(BookingRejectionReason.DAILY_BOOKING_COUNT, placeId("S-012"), memberId(email),
                "14:00", "15:00", List.of());
    }

    // CD-04: one listed person already has 2 bookings (2 hours), the others have none.
    @Test
    void groupBookingIsRejectedIfOneMemberAlreadyHasTwoBookings() {
        bookingService.create(placeId("S-012"), memberId("ali.demir@library.test"),
                at("14:00"), at("15:00"), List.of());
        bookingService.create(placeId("S-012"), memberId("ali.demir@library.test"),
                at("16:00"), at("17:00"), List.of());

        assertRejected(BookingRejectionReason.DAILY_BOOKING_COUNT, g03, booker, "10:00", "11:00", group(4));
    }

    // REQ-S-11, DT-01 (R11 before R11a): the hours of the whole group come before the number of
    // bookings. One person has 2 bookings (2 hours), another one 3 hours; the 1-hour group booking
    // breaks the booking limit of the first and the hour limit of the second. Both directions,
    // so the result does not depend on the order in which the people are checked.
    @ParameterizedTest(name = "{0} has 2 bookings, {1} has 3 hours: DAILY_LIMIT")
    @CsvSource({BOOKER_EMAIL + ", ali.demir@library.test", "ali.demir@library.test, " + BOOKER_EMAIL})
    void dailyLimitOfOneMemberComesBeforeBookingCountOfAnother(String twoBookings, String threeHours) {
        bookingService.create(placeId("S-012"), memberId(twoBookings), at("08:00"), at("09:00"), List.of());
        bookingService.create(placeId("S-012"), memberId(twoBookings), at("12:00"), at("13:00"), List.of());
        bookingService.create(placeId("S-012"), memberId(threeHours), at("14:00"), at("17:00"), List.of());

        assertRejected(BookingRejectionReason.DAILY_LIMIT, g03, booker, "10:00", "11:00", group(4));
    }
}
