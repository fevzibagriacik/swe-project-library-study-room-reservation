package net.softwareengineering.lms_back.service;

import java.util.List;

import net.softwareengineering.lms_back.dto.PlaceDto;
import net.softwareengineering.lms_back.entity.Floor;
import net.softwareengineering.lms_back.entity.PlaceType;

public interface PlaceService {

    List<PlaceDto> getPlaces(PlaceType type, Floor floor);
}
