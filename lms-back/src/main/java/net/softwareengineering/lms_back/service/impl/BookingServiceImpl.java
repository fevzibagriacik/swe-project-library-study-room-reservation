package net.softwareengineering.lms_back.service.impl;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.DisplayState;
import net.softwareengineering.lms_back.dto.GroupMemberRequest;
import net.softwareengineering.lms_back.dto.MyBookingDto;
import net.softwareengineering.lms_back.dto.MyBookingsDto;
import net.softwareengineering.lms_back.dto.StaffBookingDto;
import net.softwareengineering.lms_back.entity.Booking;
import net.softwareengineering.lms_back.entity.BookingState;
import net.softwareengineering.lms_back.entity.CancelReason;
import net.softwareengineering.lms_back.entity.Place;
import net.softwareengineering.lms_back.entity.PlaceType;
import net.softwareengineering.lms_back.entity.Role;
import net.softwareengineering.lms_back.entity.User;
import net.softwareengineering.lms_back.exception.BookingOverlapException;
import net.softwareengineering.lms_back.exception.BookingRejectionReason;
import net.softwareengineering.lms_back.exception.CancellationRejectedException;
import net.softwareengineering.lms_back.exception.ClosedDayException;
import net.softwareengineering.lms_back.exception.DailyBookingCountException;
import net.softwareengineering.lms_back.exception.DailyLimitException;
import net.softwareengineering.lms_back.exception.InvalidGroupException;
import net.softwareengineering.lms_back.exception.MemberBlockedException;
import net.softwareengineering.lms_back.exception.MemberOverlapException;
import net.softwareengineering.lms_back.exception.MissingPlaceException;
import net.softwareengineering.lms_back.exception.PlaceClosedException;
import net.softwareengineering.lms_back.exception.ResourceNotFoundException;
import net.softwareengineering.lms_back.mapper.BookingMapper;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.ClosedDayRepository;
import net.softwareengineering.lms_back.repository.ClosureRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.rules.BookingTimeRules;
import net.softwareengineering.lms_back.rules.GroupMemberRules;
import net.softwareengineering.lms_back.service.BookingService;
import net.softwareengineering.lms_back.service.MessageService;

@Service
@AllArgsConstructor
public class BookingServiceImpl implements BookingService {

    // KAN-60: operational log lines hold user numbers only, never email addresses.
    private static final Logger log = LoggerFactory.getLogger(BookingServiceImpl.class);

    // REQ-S-11 (CR-01): at most 3 counted hours per member and day.
    private static final long DAILY_LIMIT_HOURS = 3;
    // REQ-S-11 (CR-11): at most 2 counted bookings per member and day.
    private static final int DAILY_BOOKING_LIMIT = 2;

    private final BookingRepository bookingRepository;
    private final PlaceRepository placeRepository;
    private final UserRepository userRepository;
    private final ClosedDayRepository closedDayRepository;
    private final ClosureRepository closureRepository;
    private final BookingTimeRules bookingTimeRules;
    private final MessageService messageService;
    // "Now" in the library's local time (A-01); TimeConfig provides it, tests fix it.
    private final Clock clock;
    private final GroupMemberRules groupMemberRules = new GroupMemberRules();

    @Override
    @Transactional
    public Booking create(Long placeId, Long bookerId, LocalDateTime start, LocalDateTime end,
            List<GroupMemberRequest> groupMembers) {
        // D-17 (KAN-73): without a place there is nothing to look up; 400 instead of a server error.
        if (placeId == null) {
            throw new MissingPlaceException("A booking request needs a place");
        }
        // FS-01, SRS Section 8.2: an unknown place or member returns 404 before any rule check.
        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new ResourceNotFoundException("Place not found: " + placeId));
        User booker = userRepository.findById(bookerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + bookerId));

        // REQ-S-22: the time rules (steps 1-6) run before the overlap check (step 12).
        bookingTimeRules.validate(start, end);

        // REQ-S-22 step 7: the group list of a group room (REQ-S-14).
        List<User> participants = participantsOf(place, booker, groupMembers);

        // REQ-S-22: daily limit (step 8), blocked (step 9), closed day (step 10), place closed for
        // maintenance (step 11), place overlap (step 12), member overlap (step 13). The daily limit,
        // the block and the member overlap look at every participant; the booker is one of them
        // (IR-04, IR-09).
        ensureWithinDailyLimit(participants, start, end);
        for (User participant : participants) {
            ensureNotBlocked(participant);
        }
        ensureNotClosedDay(start);
        ensureNotClosedForMaintenance(placeId, start, end);
        ensureNoOverlap(placeId, start, end);
        for (User participant : participants) {
            ensureMemberHasNoOverlap(participant.getId(), start, end);
        }

        Booking booking = new Booking(null, place, booker, start, end, BookingState.CONFIRMED);
        booking.getParticipants().addAll(participants);
        return bookingRepository.save(booking);
    }

    // REQ-S-16: a cancelled booking keeps its interval and becomes Cancelled; the overlap check
    // looks only at Confirmed bookings, so its hours are free at once. A member's cancelled hours
    // still count toward the daily limit (REQ-S-11, Q-04); staff choose (REQ-S-18, CR-08).
    @Override
    @Transactional
    public Booking cancel(Long bookingId, Long actorId, Boolean countsTowardLimit) {
        // SRS Section 8.2: an unknown booking or account returns 404 before any rule check.
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + bookingId));
        User actor = userRepository.findById(actorId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + actorId));

        // REQ-S-17 before REQ-S-15 (KAN-41 decision, 2026-12-18): an ended booking cannot be
        // cancelled by anybody, so the authority is checked second.
        ensureCancellable(booking);
        ensureMayCancel(booking, actor, countsTowardLimit);

        boolean byStaff = actor.getRole() == Role.STAFF;
        booking.cancel(byStaff ? CancelReason.STAFF : CancelReason.MEMBER,
                byStaff ? countsTowardLimit : Boolean.TRUE);
        Booking saved = bookingRepository.save(booking);
        log.info("Booking cancelled: booking={} user={} by={} countsTowardLimit={}", saved.getId(), actor.getId(),
                actor.getRole(), saved.getCountsTowardLimit());
        // REQ-S-26: a staff cancellation puts a message in the message box of every listed person;
        // a member's cancellation in the message box of every other listed person (CR-09).
        if (byStaff) {
            messageService.bookingCancelledByStaff(saved);
        } else {
            messageService.bookingCancelledByMember(saved, actor.getId());
        }
        return saved;
    }

    // REQ-S-24: a booking is upcoming until its end time has passed (a booking in use is
    // upcoming); upcoming from the earliest start, past from the latest start.
    @Override
    @Transactional(readOnly = true)
    public MyBookingsDto myBookings(Long memberId) {
        LocalDateTime now = LocalDateTime.now(clock);
        List<Booking> bookings = bookingRepository.findByMember(memberId);
        List<MyBookingDto> upcoming = bookings.stream()
                .filter(booking -> booking.getEnd().isAfter(now))
                .sorted(Comparator.comparing(Booking::getStart))
                .map(booking -> toMyBookingDto(booking, memberId, now))
                .toList();
        List<MyBookingDto> past = bookings.stream()
                .filter(booking -> !booking.getEnd().isAfter(now))
                .sorted(Comparator.comparing(Booking::getStart).reversed())
                .map(booking -> toMyBookingDto(booking, memberId, now))
                .toList();
        return new MyBookingsDto(upcoming, past);
    }

    // KAN-47 decision (CR-09): the booker or a listed group member whose name or email contains
    // the text, case ignored.
    private boolean matchesMember(Booking booking, String member) {
        List<User> people = new ArrayList<>(booking.getParticipants());
        people.add(booking.getBooker());
        return people.stream().anyMatch(person -> person.matches(member));
    }

    private MyBookingDto toMyBookingDto(Booking booking, Long memberId, LocalDateTime now) {
        return BookingMapper.mapToMyBookingDto(booking, memberId, displayState(booking, now));
    }

    // REQ-S-24: an ended Confirmed booking is shown as COMPLETED (proposal Section 5; not stored,
    // docs/03-uml.md Section 4). Used by the member list and the staff list.
    private DisplayState displayState(Booking booking, LocalDateTime now) {
        if (booking.getState() == BookingState.CANCELLED) {
            return DisplayState.CANCELLED;
        }
        return booking.getEnd().isAfter(now) ? DisplayState.CONFIRMED : DisplayState.COMPLETED;
    }

    // REQ-U-06, screen 06: the bookings that start on the day, in every state, sorted by start
    // and place code. Without a date the library's today is used (KAN-47 decision). The filters
    // are applied to the bookings of the day, which are at most a few hundred.
    @Override
    @Transactional(readOnly = true)
    public List<StaffBookingDto> allBookings(LocalDate date, String place, String member, DisplayState state) {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDate day = date != null ? date : now.toLocalDate();
        return bookingRepository
                .findByStartGreaterThanEqualAndStartBefore(day.atStartOfDay(), day.plusDays(1).atStartOfDay())
                .stream()
                .filter(booking -> place == null || place.isBlank()
                        || booking.getPlace().getCode().equalsIgnoreCase(place.trim()))
                .filter(booking -> member == null || member.isBlank() || matchesMember(booking, member))
                .filter(booking -> state == null || displayState(booking, now) == state)
                .sorted(Comparator.comparing(Booking::getStart).thenComparing(booking -> booking.getPlace().getCode()))
                .map(booking -> BookingMapper.mapToStaffBookingDto(booking, displayState(booking, now)))
                .toList();
    }

    // REQ-S-17: only a Confirmed booking that has not ended can be cancelled.
    private void ensureCancellable(Booking booking) {
        if (!booking.isCancellableAt(LocalDateTime.now(clock))) {
            throw new CancellationRejectedException(BookingRejectionReason.NOT_CANCELLABLE,
                    "Only a Confirmed booking that has not ended can be cancelled.");
        }
    }

    // REQ-S-15, CR-09: a member must be the booker or listed in the booking. REQ-S-18: staff may
    // cancel any booking, but must choose whether its hours count toward the daily limit.
    private void ensureMayCancel(Booking booking, User actor, Boolean countsTowardLimit) {
        if (actor.getRole() == Role.STAFF) {
            if (countsTowardLimit == null) {
                throw new CancellationRejectedException(BookingRejectionReason.MISSING_LIMIT_CHOICE,
                        "Staff must choose whether the hours count toward the daily limit.");
            }
        } else if (!booking.involves(actor.getId())) {
            throw new CancellationRejectedException(BookingRejectionReason.NOT_AUTHORIZED,
                    "Only the booker, a listed group member or staff can cancel this booking.");
        }
    }

    // REQ-S-14: the people who use the place. Only a group room booking has a group list, which
    // is checked here; a seat or an individual room is for the booker alone.
    private List<User> participantsOf(Place place, User booker, List<GroupMemberRequest> groupMembers) {
        if (place.getType() != PlaceType.GROUP_ROOM) {
            return List.of(booker);
        }
        List<GroupMemberRequest> people = withBooker(booker, groupMembers);
        groupMemberRules.validate(place.getCapacity(), people);
        return registeredMembers(people);
    }

    // IR-09: the booker is always one of the people. If the request does not list them, their
    // entry is taken from the logged-in account.
    private List<GroupMemberRequest> withBooker(User booker, List<GroupMemberRequest> groupMembers) {
        List<GroupMemberRequest> people = new ArrayList<>(groupMembers == null ? List.of() : groupMembers);
        boolean listed = people.stream()
                .anyMatch(person -> person != null && booker.getEmail().equals(person.getEmail()));
        if (!listed) {
            people.add(0, new GroupMemberRequest(
                    booker.fullName(), booker.getEmail()));
        }
        return people;
    }

    // REQ-S-14 (SQ-16): every email belongs to a registered library member; a staff account is
    // no member. The emails are all different here, so each one must be found once.
    private List<User> registeredMembers(List<GroupMemberRequest> groupMembers) {
        List<String> emails = groupMembers.stream().map(GroupMemberRequest::getEmail).toList();
        List<User> members = userRepository.findByRoleAndEmailIn(Role.MEMBER, emails);
        if (members.size() != emails.size()) {
            throw new InvalidGroupException(BookingRejectionReason.NOT_A_MEMBER,
                    "Every group member must be a registered library member.");
        }
        return members;
    }

    // REQ-S-09: [start, end) must not overlap a Confirmed booking of the same place.
    // A Cancelled booking does not block the place (S-02 E6).
    // REQ-S-21, IR-04: a blocked member cannot book or be listed in a group booking.
    private void ensureNotBlocked(User member) {
        if (member.isBlocked()) {
            throw new MemberBlockedException("A blocked member cannot book.");
        }
    }

    // REQ-S-20: no booking on a closed day (a booking lies on one day, REQ-S-06).
    private void ensureNotClosedDay(LocalDateTime start) {
        if (closedDayRepository.existsByDay(start.toLocalDate())) {
            throw new ClosedDayException("The library is closed on this day.");
        }
    }

    // REQ-S-19, REQ-S-22 step 11: no booking for a place closed in a part of the interval.
    private void ensureNotClosedForMaintenance(Long placeId, LocalDateTime start, LocalDateTime end) {
        if (closureRepository.existsByPlaceIdAndStartBeforeAndEndAfter(placeId, end, start)) {
            throw new PlaceClosedException("The place is closed for maintenance in this interval.");
        }
    }

    private void ensureNoOverlap(Long placeId, LocalDateTime start, LocalDateTime end) {
        if (bookingRepository.existsByPlaceIdAndStateAndStartBeforeAndEndAfter(
                placeId, BookingState.CONFIRMED, end, start)) {
            throw new BookingOverlapException("The place is already booked in this interval.");
        }
    }

    // REQ-S-11 (CR-11): first the hours of every participant, then the number of bookings of every
    // participant, so a request that breaks both limits is rejected with DAILY_LIMIT (DT-01).
    private void ensureWithinDailyLimit(List<User> participants, LocalDateTime start, LocalDateTime end) {
        List<List<Booking>> countedBookings = participants.stream()
                .map(participant -> countedBookingsOfTheDay(participant.getId(), start.toLocalDate()))
                .toList();
        long newHours = Duration.between(start, end).toHours();
        for (List<Booking> bookings : countedBookings) {
            long countedHours = bookings.stream().mapToLong(Booking::countedHours).sum();
            if (countedHours + newHours > DAILY_LIMIT_HOURS) {
                throw new DailyLimitException("A member can book at most 3 hours on one day.");
            }
        }
        for (List<Booking> bookings : countedBookings) {
            if (bookings.size() >= DAILY_BOOKING_LIMIT) {
                throw new DailyBookingCountException("A member can make at most 2 bookings for one day.");
            }
        }
    }

    // REQ-S-11: the day of use counts (the day of start), not the day of the request (SQ-02).
    private List<Booking> countedBookingsOfTheDay(Long memberId, LocalDate day) {
        return bookingRepository
                .findByMemberStartingBetween(memberId, day.atStartOfDay(), day.plusDays(1).atStartOfDay())
                .stream()
                .filter(Booking::isCounted)
                .toList();
    }

    // REQ-S-13: a member holds one place at a time, also across different places. A listed group
    // member holds the group booking.
    private void ensureMemberHasNoOverlap(Long memberId, LocalDateTime start, LocalDateTime end) {
        if (bookingRepository.existsByMemberOverlapping(memberId, BookingState.CONFIRMED, start, end)) {
            throw new MemberOverlapException("A person of this booking already has a booking in this interval.");
        }
    }
}
