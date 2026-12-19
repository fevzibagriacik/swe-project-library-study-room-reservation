package net.softwareengineering.lms_back.service.impl;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.ClosedDayDto;
import net.softwareengineering.lms_back.dto.EnteredClosedDayDto;
import net.softwareengineering.lms_back.entity.Booking;
import net.softwareengineering.lms_back.entity.CancelReason;
import net.softwareengineering.lms_back.entity.ClosedDay;
import net.softwareengineering.lms_back.entity.User;
import net.softwareengineering.lms_back.exception.BookingRejectionReason;
import net.softwareengineering.lms_back.exception.ClosedDayRejectedException;
import net.softwareengineering.lms_back.exception.ResourceNotFoundException;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.ClosedDayRepository;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.service.ClosedDayService;
import net.softwareengineering.lms_back.service.MessageService;

// REQ-S-20, REQ-U-08 (KAN-57): closed days entered by staff.
@Service
@AllArgsConstructor
public class ClosedDayServiceImpl implements ClosedDayService {

    // KAN-60: operational log lines hold user numbers only, never email addresses.
    private static final Logger log = LoggerFactory.getLogger(ClosedDayServiceImpl.class);

    private final ClosedDayRepository closedDayRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final MessageService messageService;
    private final Clock clock;

    @Override
    @Transactional
    public EnteredClosedDayDto enter(LocalDate day, Long staffId) {
        User staff = userRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + staffId));
        LocalDateTime now = LocalDateTime.now(clock);
        ensureCanBeClosed(day, now);
        ClosedDay closedDay = closedDayRepository.save(new ClosedDay(null, day, staff, now));
        int cancelled = cancelBookingsOn(day, now);
        log.info("Closed day entered: day={} user={} cancelledBookings={}", day, staff.getId(), cancelled);
        return new EnteredClosedDayDto(closedDay.getDay(), staff.fullName(), closedDay.getEnteredAt(), cancelled);
    }

    private void ensureCanBeClosed(LocalDate day, LocalDateTime now) {
        // IR-07: a past day cannot be entered; today can.
        if (day.isBefore(now.toLocalDate())) {
            throw new ClosedDayRejectedException(BookingRejectionReason.PAST_DAY,
                    "A past day cannot be entered as closed.");
        }
        // UQ-08: a day is entered once; it cannot be removed in this version (UQ-07).
        if (closedDayRepository.existsByDay(day)) {
            throw new ClosedDayRejectedException(BookingRejectionReason.ALREADY_CLOSED,
                    "This day is already closed.");
        }
    }

    // REQ-S-20: the Confirmed bookings of the day are cancelled; none of their hours count,
    // also for the group members (the choice is stored once on the booking, UQ-06).
    // IR-07: if the day is today, ended bookings stay; a booking in use is cancelled too.
    private int cancelBookingsOn(LocalDate day, LocalDateTime now) {
        List<Booking> confirmed = bookingRepository
                .findByStartGreaterThanEqualAndStartBefore(day.atStartOfDay(), day.plusDays(1).atStartOfDay())
                .stream()
                .filter(booking -> booking.isCancellableAt(now))
                .toList();
        confirmed.forEach(booking -> booking.cancel(CancelReason.CLOSED_DAY, false));
        bookingRepository.saveAll(confirmed);
        // REQ-S-26: every listed person of a cancelled booking gets a message.
        confirmed.forEach(messageService::bookingCancelledForClosedDay);
        return confirmed.size();
    }

    @Override
    public List<ClosedDayDto> closedDays() {
        return closedDayRepository.findAllByOrderByDayAsc().stream()
                .map(closedDay -> new ClosedDayDto(closedDay.getDay(), closedDay.getEnteredBy().fullName(),
                        closedDay.getEnteredAt()))
                .toList();
    }
}
