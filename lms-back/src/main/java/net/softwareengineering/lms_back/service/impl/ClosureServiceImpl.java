package net.softwareengineering.lms_back.service.impl;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.ClosureDto;
import net.softwareengineering.lms_back.entity.Booking;
import net.softwareengineering.lms_back.entity.BookingState;
import net.softwareengineering.lms_back.entity.CancelReason;
import net.softwareengineering.lms_back.entity.Closure;
import net.softwareengineering.lms_back.entity.Place;
import net.softwareengineering.lms_back.entity.User;
import net.softwareengineering.lms_back.exception.ClosureRejectedException;
import net.softwareengineering.lms_back.exception.ResourceNotFoundException;
import net.softwareengineering.lms_back.mapper.ClosureMapper;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.ClosureRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.service.ClosureService;
import net.softwareengineering.lms_back.service.MessageService;

// REQ-S-19, REQ-U-07, FS-02 (KAN-48): staff close a place for maintenance.
@Service
@AllArgsConstructor
public class ClosureServiceImpl implements ClosureService {

    // KAN-60: operational log lines hold user numbers only, never email addresses.
    private static final Logger log = LoggerFactory.getLogger(ClosureServiceImpl.class);

    private final ClosureRepository closureRepository;
    private final PlaceRepository placeRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final MessageService messageService;
    private final Clock clock;

    @Override
    @Transactional
    public ClosureDto close(Long placeId, LocalDateTime start, LocalDateTime end, Long staffId) {
        // FS-02, SRS Section 8.2: an unknown place returns 404.
        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new ResourceNotFoundException("Place not found: " + placeId));
        User staff = userRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + staffId));
        LocalDateTime now = LocalDateTime.now(clock);
        ensureValid(start, end, now);
        Closure closure = closureRepository.save(new Closure(null, place, start, end, staff, now));

        // FS-02 step 2: every Confirmed booking of the place that overlaps the closure.
        List<Booking> affected = bookingRepository.findByPlaceIdAndStateAndStartBeforeAndEndAfterOrderByStartAsc(
                placeId, BookingState.CONFIRMED, end, start);
        // They belong to one place and do not overlap each other, so the order does not change
        // the result; a moved booking blocks its new place for the next ones.
        affected.forEach(booking -> handle(booking, closure, now));
        bookingRepository.saveAll(affected);
        log.info("Place closed: place={} from={} to={} user={} affectedBookings={}", place.getCode(), start, end,
                staff.getId(), affected.size());

        return ClosureMapper.mapToClosureDto(closure);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClosureDto> currentAndPlannedClosures() {
        return closureRepository.findByEndAfterOrderByStartAsc(LocalDateTime.now(clock)).stream()
                .map(ClosureMapper::mapToClosureDto)
                .toList();
    }

    // FS-02 step 2: a. a booking in use ends at once; b. move as a whole; c. keep the hours
    // outside the closure; d. cancel. FS-02 side effects, REQ-S-26: every listed person of the
    // booking gets a message about what happened.
    private void handle(Booking booking, Closure closure, LocalDateTime now) {
        if (booking.isInUseAt(now) && closure.covers(now)) {
            // SQ-13: not moved, none of its hours count.
            booking.cancel(CancelReason.MAINTENANCE, false);
            messageService.bookingCancelledByClosure(booking, true);
            return;
        }
        Optional<Place> target = freePlaceFor(booking);
        String fromPlaceCode = booking.getPlace().getCode();
        LocalDateTime oldStart = booking.getStart();
        LocalDateTime oldEnd = booking.getEnd();
        if (target.isPresent()) {
            booking.setPlace(target.get());
            messageService.bookingMovedByClosure(booking, fromPlaceCode);
        } else if (booking.keepHoursOutside(closure.getStart(), closure.getEnd())) {
            messageService.bookingTrimmedByClosure(booking, oldStart, oldEnd);
        } else {
            booking.cancel(CancelReason.MAINTENANCE, false);
            messageService.bookingCancelledByClosure(booking, false);
        }
    }

    // REQ-S-19 (SQ-12, CR-07, A-02, A-03): the lowest-numbered place of the same type and capacity
    // that has no Confirmed booking and no closure in the hours of the booking, on any floor.
    private Optional<Place> freePlaceFor(Booking booking) {
        Place from = booking.getPlace();
        Set<Long> busy = Set.copyOf(bookingRepository.findPlaceIdsWithOverlappingBooking(
                BookingState.CONFIRMED, booking.getStart(), booking.getEnd()));
        Set<Long> closed = Set.copyOf(closureRepository.findPlaceIdsClosedBetween(
                booking.getStart(), booking.getEnd()));
        return placeRepository.findByTypeOrderByCodeAsc(from.getType()).stream()
                .filter(place -> place.getCapacity() == from.getCapacity())
                .filter(place -> !place.getId().equals(from.getId()))
                .filter(place -> !busy.contains(place.getId()) && !closed.contains(place.getId()))
                .findFirst();
    }

    // IR-03: a closure starts and ends on full hours, ends after it starts and starts at the
    // earliest at the current hour (10:00 at 10:30); it may cover several days.
    private void ensureValid(LocalDateTime start, LocalDateTime end, LocalDateTime now) {
        if (start == null || end == null || !isFullHour(start) || !isFullHour(end)
                || !end.isAfter(start) || start.isBefore(now.truncatedTo(ChronoUnit.HOURS))) {
            throw new ClosureRejectedException("The closure is not valid.");
        }
    }

    private static boolean isFullHour(LocalDateTime time) {
        return time.equals(time.truncatedTo(ChronoUnit.HOURS));
    }
}
