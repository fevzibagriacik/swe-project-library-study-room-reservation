package net.softwareengineering.lms_back.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.UsageCountDto;
import net.softwareengineering.lms_back.dto.UsageReportDto;
import net.softwareengineering.lms_back.entity.Booking;
import net.softwareengineering.lms_back.entity.BookingState;
import net.softwareengineering.lms_back.entity.PlaceType;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.service.UsageReportService;

@AllArgsConstructor
@Service
public class UsageReportServiceImpl implements UsageReportService {

    private final BookingRepository bookingRepository;

    @Override
    @Transactional(readOnly = true)
    public UsageReportDto usage(LocalDate from, LocalDate to) {
        // Screen 10: no reason code, as for an unknown state of GET /api/bookings (Section 8.2).
        if (to.isBefore(from)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The end date is before the start date");
        }
        // IR-08: only Confirmed bookings count; a Completed booking is a stored Confirmed one that has
        // ended. A group booking and a relocated booking are one stored booking, so they count once.
        List<Booking> bookings = bookingRepository.findByStateAndStartGreaterThanEqualAndStartBefore(
                BookingState.CONFIRMED, from.atStartOfDay(), to.plusDays(1).atStartOfDay());
        Map<LocalDate, List<Booking>> byDay = bookings.stream()
                .collect(Collectors.groupingBy(booking -> booking.getStart().toLocalDate()));

        List<UsageCountDto> days = from.datesUntil(to.plusDays(1))
                .map(day -> count(day, byDay.getOrDefault(day, List.of())))
                .toList();
        return new UsageReportDto(from, to, days, count(null, bookings));
    }

    private UsageCountDto count(LocalDate date, List<Booking> bookings) {
        return new UsageCountDto(date,
                countOfType(bookings, PlaceType.SEAT),
                countOfType(bookings, PlaceType.INDIVIDUAL_ROOM),
                countOfType(bookings, PlaceType.GROUP_ROOM),
                bookings.size());
    }

    private long countOfType(List<Booking> bookings, PlaceType type) {
        return bookings.stream().filter(booking -> booking.getPlace().getType() == type).count();
    }
}
