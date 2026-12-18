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
}
