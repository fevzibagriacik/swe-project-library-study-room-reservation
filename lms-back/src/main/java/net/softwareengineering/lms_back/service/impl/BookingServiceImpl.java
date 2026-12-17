package net.softwareengineering.lms_back.service.impl;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.entity.Booking;
import net.softwareengineering.lms_back.entity.BookingState;
import net.softwareengineering.lms_back.entity.Place;
import net.softwareengineering.lms_back.entity.User;
import net.softwareengineering.lms_back.exception.BookingOverlapException;
import net.softwareengineering.lms_back.exception.DailyLimitException;
import net.softwareengineering.lms_back.exception.MemberOverlapException;
import net.softwareengineering.lms_back.exception.ResourceNotFoundException;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.rules.BookingTimeRules;
import net.softwareengineering.lms_back.service.BookingService;

@Service
@AllArgsConstructor
public class BookingServiceImpl implements BookingService {

    // REQ-S-11 (CR-01): at most 3 counted hours per member and day.
    private static final long DAILY_LIMIT_HOURS = 3;

    private final BookingRepository bookingRepository;
    private final PlaceRepository placeRepository;
    private final UserRepository userRepository;
    private final BookingTimeRules bookingTimeRules;

    @Override
    @Transactional
    public Booking create(Long placeId, Long bookerId, LocalDateTime start, LocalDateTime end) {
        // FS-01, SRS Section 8.2: an unknown place or member returns 404 before any rule check.
        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new ResourceNotFoundException("Place not found: " + placeId));
        User booker = userRepository.findById(bookerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + bookerId));

        // REQ-S-22: the time rules (steps 1-6) run before the overlap check (step 12).
        bookingTimeRules.validate(start, end);

        // REQ-S-22: daily limit (step 8), place overlap (step 12), member overlap (step 13).
        ensureWithinDailyLimit(bookerId, start, end);
        ensureNoOverlap(placeId, start, end);
        ensureMemberHasNoOverlap(bookerId, start, end);

        return bookingRepository.save(new Booking(null, place, booker, start, end, BookingState.CONFIRMED));
    }

    // REQ-S-09: [start, end) must not overlap a Confirmed booking of the same place.
    // A Cancelled booking does not block the place (S-02 E6).
    private void ensureNoOverlap(Long placeId, LocalDateTime start, LocalDateTime end) {
        if (bookingRepository.existsByPlaceIdAndStateAndStartBeforeAndEndAfter(
                placeId, BookingState.CONFIRMED, end, start)) {
            throw new BookingOverlapException("The place is already booked in this interval.");
        }
    }

    // REQ-S-11: the day of use counts (the day of start), not the day of the request (SQ-02).
    private void ensureWithinDailyLimit(Long bookerId, LocalDateTime start, LocalDateTime end) {
        LocalDate day = start.toLocalDate();
        long countedHours = bookingRepository
                .findByBookerIdAndStartGreaterThanEqualAndStartLessThan(
                        bookerId, day.atStartOfDay(), day.plusDays(1).atStartOfDay())
                .stream()
                .mapToLong(Booking::countedHours)
                .sum();
        long newHours = Duration.between(start, end).toHours();
        if (countedHours + newHours > DAILY_LIMIT_HOURS) {
            throw new DailyLimitException("A member can book at most 3 hours on one day.");
        }
    }

    // REQ-S-13: a member holds one place at a time, also across different places.
    private void ensureMemberHasNoOverlap(Long bookerId, LocalDateTime start, LocalDateTime end) {
        if (bookingRepository.existsByBookerIdAndStateAndStartBeforeAndEndAfter(
                bookerId, BookingState.CONFIRMED, end, start)) {
            throw new MemberOverlapException("You already have a booking in this interval.");
        }
    }
}
