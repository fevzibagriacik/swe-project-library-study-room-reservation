package net.softwareengineering.lms_back.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import net.softwareengineering.lms_back.dto.PlaceDto;
import net.softwareengineering.lms_back.entity.Floor;
import net.softwareengineering.lms_back.entity.PlaceType;

public interface PlaceService {

    List<PlaceDto> getPlaces(PlaceType type, Floor floor);

    List<PlaceDto> getFreePlaces(LocalDate date, LocalTime start, LocalTime end, PlaceType type, Floor floor);
}
