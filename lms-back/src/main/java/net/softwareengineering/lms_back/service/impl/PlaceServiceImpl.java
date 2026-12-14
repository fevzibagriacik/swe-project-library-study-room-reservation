package net.softwareengineering.lms_back.service.impl;

import java.time.LocalDate;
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
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.service.PlaceService;

@Service
@AllArgsConstructor
public class PlaceServiceImpl implements PlaceService {

    private final PlaceRepository placeRepository;
    private final BookingRepository bookingRepository;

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
        Set<Long> busy = Set.copyOf(bookingRepository.findPlaceIdsWithOverlappingBooking(
                BookingState.CONFIRMED, date.atTime(start), date.atTime(end)));
        return getPlaces(type, floor).stream()
                .filter(place -> !busy.contains(place.getId()))
                .toList();
    }
}
