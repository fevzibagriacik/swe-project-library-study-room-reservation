package net.softwareengineering.lms_back.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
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
import net.softwareengineering.lms_back.seed.UserSeedLoader;

// REQ-S-15 ... REQ-S-17, REQ-U-05, CR-09, KAN-41: a member cancels their own booking or a group
// booking in which they are listed, also during the booked time.
@SpringBootTest
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-booking-cancellation.db?busy_timeout=10000")
class BookingCancellationIntegrationTest {

    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");
    // "Now" is 2026-12-15 11:20 (SQ-06 example); TOMORROW is always bookable.
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 15);
    private static final LocalDate TOMORROW = TODAY.plusDays(1);

    private static final String MEMBER = "ayse.yilmaz@library.test";
    private static final String OTHER_MEMBER = "ali.demir@library.test";
    // Not listed in GROUP and not the booker of any test booking.
    private static final String NOT_LISTED_MEMBER = "elif.sahin@library.test";
    private static final String STAFF = UserSeedLoader.MANAGER_EMAIL;
    // G-03 (capacity 4): MEMBER books for herself, OTHER_MEMBER and two more seeded members.
    private static final List<GroupMemberRequest> GROUP = List.of(
            new GroupMemberRequest("Ayşe Yılmaz", MEMBER),
            new GroupMemberRequest("Ali Demir", OTHER_MEMBER),
            new GroupMemberRequest("Zeynep Kaya", "zeynep.kaya@library.test"),
            new GroupMemberRequest("Emre Çelik", "emre.celik@library.test"));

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
    private BookingService bookingService;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PlaceRepository placeRepository;

    @Autowired
    private UserRepository userRepository;

    private Long i05;
    private Long g03;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        i05 = placeRepository.findByCode("I-05").orElseThrow().getId();
        g03 = placeRepository.findByCode("G-03").orElseThrow().getId();
    }

    private static LocalDateTime tomorrowAt(String time) {
        return LocalDateTime.of(TOMORROW, LocalTime.parse(time));
    }

    private Long memberId(String email) {
        return userRepository.findByEmail(email).orElseThrow().getId();
    }

    private Booking reload(Booking booking) {
        return bookingRepository.findById(booking.getId()).orElseThrow();
    }

    // REQ-S-16: the booker cancels; the booking becomes Cancelled with reason MEMBER, and its
    // hours still count toward the daily limit (REQ-S-11, Q-04).
    @Test
    void bookerCancelsOwnBooking() {
        Booking booking = bookingService.create(i05, memberId(MEMBER), tomorrowAt("10:00"), tomorrowAt("12:00"), null);

        bookingService.cancel(booking.getId(), memberId(MEMBER), null);

        Booking cancelled = reload(booking);
        assertEquals(BookingState.CANCELLED, cancelled.getState());
        assertEquals(CancelReason.MEMBER, cancelled.getCancelReason());
        assertEquals(2, cancelled.countedHours());
    }

    // REQ-S-16: the place is free for the cancelled hours at once; another member books them.
    @Test
    void cancelledHoursAreFreeForAnotherMember() {
        Booking booking = bookingService.create(i05, memberId(MEMBER), tomorrowAt("10:00"), tomorrowAt("12:00"), null);

        bookingService.cancel(booking.getId(), memberId(MEMBER), null);
        Booking again = bookingService.create(i05, memberId(OTHER_MEMBER), tomorrowAt("10:00"), tomorrowAt("12:00"), null);

        assertEquals(BookingState.CONFIRMED, again.getState());
        assertEquals(2, bookingRepository.count());
    }

    private Booking ownBookingOfMember() {
        return bookingService.create(i05, memberId(MEMBER), tomorrowAt("10:00"), tomorrowAt("12:00"), null);
    }

    // REQ-S-15, CR-09: a member listed in a group booking may cancel it, not only the booker.
    @Test
    void listedGroupMemberCancelsGroupBooking() {
        Booking booking = bookingService.create(g03, memberId(MEMBER), tomorrowAt("10:00"), tomorrowAt("12:00"), GROUP);

        bookingService.cancel(booking.getId(), memberId(OTHER_MEMBER), null);

        Booking cancelled = reload(booking);
        assertEquals(BookingState.CANCELLED, cancelled.getState());
        assertEquals(CancelReason.MEMBER, cancelled.getCancelReason());
    }

    // REQ-S-15 (S-03 E1): a member who is neither the booker nor listed is rejected with
    // NOT_AUTHORIZED; the booking stays unchanged. Also for a group booking (CR-09).
    @Test
    void memberWhoIsNotPartOfTheBookingIsRejectedWithNotAuthorized() {
        Booking own = ownBookingOfMember();
        Booking group = bookingService.create(g03, memberId(MEMBER), tomorrowAt("13:00"), tomorrowAt("14:00"), GROUP);

        for (Booking booking : List.of(own, group)) {
            BookingRejectedException ex = assertThrows(BookingRejectedException.class,
                    () -> bookingService.cancel(booking.getId(), memberId(NOT_LISTED_MEMBER), null));

            assertEquals(BookingRejectionReason.NOT_AUTHORIZED, ex.getReason());
            assertEquals(BookingState.CONFIRMED, reload(booking).getState());
        }
    }

    // REQ-S-18 (CR-08): staff may cancel any booking and choose whether its hours count toward
    // the daily limit; the reason is STAFF.
    @ParameterizedTest(name = "staff cancels with countsTowardLimit={0}: {1} counted hours")
    @CsvSource({"true, 2", "false, 0"})
    void staffCancelsAnyBookingAndChoosesWhetherHoursCount(boolean countsTowardLimit, long countedHours) {
        Booking booking = ownBookingOfMember();

        bookingService.cancel(booking.getId(), memberId(STAFF), countsTowardLimit);

        Booking cancelled = reload(booking);
        assertEquals(BookingState.CANCELLED, cancelled.getState());
        assertEquals(CancelReason.STAFF, cancelled.getCancelReason());
        assertEquals(countedHours, cancelled.countedHours());
    }

    // REQ-S-18: the choice is required from staff (KAN-41 decision); without it the request is
    // rejected with MISSING_LIMIT_CHOICE and the booking stays unchanged.
    @Test
    void staffWithoutLimitChoiceIsRejected() {
        Booking booking = ownBookingOfMember();

        BookingRejectedException ex = assertThrows(BookingRejectedException.class,
                () -> bookingService.cancel(booking.getId(), memberId(STAFF), null));

        assertEquals(BookingRejectionReason.MISSING_LIMIT_CHOICE, ex.getReason());
        assertEquals(BookingState.CONFIRMED, reload(booking).getState());
    }

    // A booking of MEMBER at I-05 today, stored directly: the booking rules would reject a past
    // interval, but a booking made earlier can be in use or ended at 11:20.
    private Booking storedBookingToday(String start, String end) {
        return storedBooking(LocalDateTime.of(TODAY, LocalTime.parse(start)), LocalDateTime.of(TODAY, LocalTime.parse(end)));
    }

    private Booking storedBooking(LocalDateTime start, LocalDateTime end) {
        return bookingRepository.save(new Booking(null, placeRepository.findById(i05).orElseThrow(),
                userRepository.findByEmail(MEMBER).orElseThrow(), start, end, BookingState.CONFIRMED));
    }

    private void assertNotCancellable(Booking booking, String actorEmail, Boolean countsTowardLimit) {
        BookingRejectedException ex = assertThrows(BookingRejectedException.class,
                () -> bookingService.cancel(booking.getId(), memberId(actorEmail), countsTowardLimit));
        assertEquals(BookingRejectionReason.NOT_CANCELLABLE, ex.getReason());
    }

    // REQ-S-17 (S-03 E4): a Cancelled booking cannot be cancelled again; it stays as it was.
    @Test
    void cancelledBookingIsNotCancellable() {
        Booking booking = ownBookingOfMember();
        bookingService.cancel(booking.getId(), memberId(MEMBER), null);

        assertNotCancellable(booking, MEMBER, null);
        assertNotCancellable(booking, STAFF, false);

        Booking unchanged = reload(booking);
        assertEquals(CancelReason.MEMBER, unchanged.getCancelReason());
        assertEquals(2, unchanged.countedHours());
    }

    // REQ-S-17 (S-03 E5): a booking whose end time has passed cannot be cancelled, by the member
    // or by staff (REQ-S-18: any Confirmed booking that has not ended). Ended yesterday, ended
    // today at 10:00, and ended exactly at the hour that has started (09:00-11:00 at 11:20).
    @Test
    void endedBookingIsNotCancellable() {
        List<Booking> ended = List.of(
                storedBooking(LocalDateTime.of(TODAY.minusDays(1), LocalTime.of(10, 0)),
                        LocalDateTime.of(TODAY.minusDays(1), LocalTime.of(12, 0))),
                storedBookingToday("08:00", "10:00"),
                storedBookingToday("09:00", "11:00"));

        for (Booking booking : ended) {
            assertNotCancellable(booking, MEMBER, null);
            assertNotCancellable(booking, STAFF, true);
            assertEquals(BookingState.CONFIRMED, reload(booking).getState());
        }
    }

    // REQ-S-16 (SQ-06): cancelling at 11:20 during 10:00-13:00 frees 11:00-13:00 at once; all
    // three hours still count toward the member's daily limit (Q-04).
    @Test
    void cancellingDuringTheBookedTimeFreesTheStartedHourAndLaterHours() {
        Booking inUse = storedBookingToday("10:00", "13:00");

        bookingService.cancel(inUse.getId(), memberId(MEMBER), null);
        Booking again = bookingService.create(i05, memberId(OTHER_MEMBER),
                LocalDateTime.of(TODAY, LocalTime.of(11, 0)), LocalDateTime.of(TODAY, LocalTime.of(13, 0)), null);

        assertEquals(BookingState.CONFIRMED, again.getState());
        assertEquals(3, reload(inUse).countedHours());
    }

    // Order of the checks (KAN-41 decision, 2026-12-18): REQ-S-17 before REQ-S-15. An ended or
    // Cancelled booking of somebody else is rejected with NOT_CANCELLABLE, not NOT_AUTHORIZED.
    @Test
    void notCancellableComesBeforeNotAuthorized() {
        Booking ended = storedBookingToday("08:00", "10:00");
        Booking cancelled = ownBookingOfMember();
        bookingService.cancel(cancelled.getId(), memberId(MEMBER), null);

        assertNotCancellable(ended, NOT_LISTED_MEMBER, null);
        assertNotCancellable(cancelled, NOT_LISTED_MEMBER, null);
    }

    // KAN-47, UQ-06: when staff cancel a group booking, the one choice applies to every group
    // member. G-03 tomorrow 10:00-13:00 (3 hours); afterwards Zeynep (listed) books 1 more hour
    // that day: rejected with DAILY_LIMIT if the hours count, accepted if they do not.
    @ParameterizedTest(name = "staff cancel a group booking with countsTowardLimit={0}")
    @CsvSource({"true", "false"})
    void staffChoiceForAGroupBookingAppliesToEveryGroupMember(boolean countsTowardLimit) {
        Booking group = bookingService.create(g03, memberId(MEMBER), tomorrowAt("10:00"), tomorrowAt("13:00"), GROUP);
        bookingService.cancel(group.getId(), memberId(STAFF), countsTowardLimit);

        Long zeynep = memberId("zeynep.kaya@library.test");
        if (countsTowardLimit) {
            BookingRejectedException ex = assertThrows(BookingRejectedException.class,
                    () -> bookingService.create(i05, zeynep, tomorrowAt("15:00"), tomorrowAt("16:00"), null));
            assertEquals(BookingRejectionReason.DAILY_LIMIT, ex.getReason());
        } else {
            Booking again = bookingService.create(i05, zeynep, tomorrowAt("15:00"), tomorrowAt("16:00"), null);
            assertEquals(BookingState.CONFIRMED, again.getState());
        }
    }

    // KAN-47, REQ-S-18: staff cancel also during the booked time (10:00-13:00 at 11:20).
    @Test
    void staffCancelDuringTheBookedTime() {
        Booking inUse = storedBookingToday("10:00", "13:00");

        bookingService.cancel(inUse.getId(), memberId(STAFF), true);

        Booking cancelled = reload(inUse);
        assertEquals(BookingState.CANCELLED, cancelled.getState());
        assertEquals(CancelReason.STAFF, cancelled.getCancelReason());
        assertEquals(3, cancelled.countedHours());
    }
}
