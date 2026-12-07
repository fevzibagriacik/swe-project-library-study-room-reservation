package net.softwareengineering.lms_back.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.PlaceDto;
import net.softwareengineering.lms_back.entity.Floor;
import net.softwareengineering.lms_back.entity.Place;
import net.softwareengineering.lms_back.entity.PlaceType;
import net.softwareengineering.lms_back.mapper.PlaceMapper;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.service.PlaceService;

@Service
@AllArgsConstructor
public class PlaceServiceImpl implements PlaceService {

    private final PlaceRepository placeRepository;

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
}
