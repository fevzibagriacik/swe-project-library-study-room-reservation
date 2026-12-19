package net.softwareengineering.lms_back.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.UsageCountDto;
import net.softwareengineering.lms_back.dto.UsageReportDto;
import net.softwareengineering.lms_back.entity.Booking;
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
        List<Booking> bookings = bookingRepository.findByStartGreaterThanEqualAndStartBefore(
                from.atStartOfDay(), to.plusDays(1).atStartOfDay());

        List<UsageCountDto> days = new ArrayList<>();
        for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {
            LocalDate date = day;
            days.add(count(date, bookings.stream()
                    .filter(booking -> booking.getStart().toLocalDate().equals(date))
                    .toList()));
        }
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
