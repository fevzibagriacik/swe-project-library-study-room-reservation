package net.softwareengineering.lms_back.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.PlaceDto;
import net.softwareengineering.lms_back.entity.BookingState;
import net.softwareengineering.lms_back.entity.Floor;
import net.softwareengineering.lms_back.entity.Place;
import net.softwareengineering.lms_back.entity.PlaceType;
import net.softwareengineering.lms_back.mapper.PlaceMapper;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.ClosedDayRepository;
import net.softwareengineering.lms_back.repository.ClosureRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.rules.BookingTimeRules;
import net.softwareengineering.lms_back.service.PlaceService;

@Service
@AllArgsConstructor
public class PlaceServiceImpl implements PlaceService {

    private final PlaceRepository placeRepository;
    private final BookingRepository bookingRepository;
    private final ClosedDayRepository closedDayRepository;
    private final ClosureRepository closureRepository;
    private final BookingTimeRules bookingTimeRules;

    @Override
    public List<PlaceDto> getPlaces(PlaceType type, Floor floor) {
        List<Place> places;
        if (type != null && floor != null) {
            places = placeRepository.findByTypeAndFloorOrderByCodeAsc(type, floor);
        } else if (type != null) {
            places = placeRepository.findByTypeOrderByCodeAsc(type);
        } else if (floor != null) {
            places = placeRepository.findByFloorOrderByCodeAsc(floor);
        } else {
            places = placeRepository.findAllByOrderByCodeAsc();
        }
        return places.stream()
                .map(PlaceMapper::mapToPlaceDto)
                .toList();
    }

    // REQ-S-03: a place is free when no Confirmed booking overlaps the whole interval [start, end)
    // (REQ-S-09); a Cancelled booking does not block it. Same type and floor filter as getPlaces.
    @Override
    public List<PlaceDto> getFreePlaces(LocalDate date, LocalTime start, LocalTime end, PlaceType type, Floor floor) {
        LocalDateTime from = (date == null || start == null) ? null : date.atTime(start);
        LocalDateTime to = (date == null || end == null) ? null : date.atTime(end);
        // REQ-S-03: an invalid interval is rejected with the reason code (400, BookingExceptionHandler).
        bookingTimeRules.validateSearch(from, to);
        // REQ-S-03, REQ-S-20: on a closed day no place is listed.
        if (closedDayRepository.existsByDay(date)) {
            return List.of();
        }

        Set<Long> busy = Set.copyOf(bookingRepository.findPlaceIdsWithOverlappingBooking(
                BookingState.CONFIRMED, from, to));
        // REQ-S-03, REQ-S-19: a place closed for maintenance in a part of the interval is not free.
        Set<Long> closed = Set.copyOf(closureRepository.findPlaceIdsClosedBetween(from, to));
        return getPlaces(type, floor).stream()
                .filter(place -> !busy.contains(place.getId()) && !closed.contains(place.getId()))
                .toList();
    }
}
