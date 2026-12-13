package net.softwareengineering.lms_back.mapper;

import net.softwareengineering.lms_back.dto.PlaceDto;
import net.softwareengineering.lms_back.entity.Place;

public class PlaceMapper {

    public static PlaceDto mapToPlaceDto(Place place) {
        return new PlaceDto(
                place.getId(),
                place.getCode(),
                place.getType(),
                place.getFloor(),
                place.getCapacity(),
                place.isAccessible());
    }
}
