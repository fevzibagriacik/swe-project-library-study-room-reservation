package net.softwareengineering.lms_back.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.PlaceDto;
import net.softwareengineering.lms_back.entity.Floor;
import net.softwareengineering.lms_back.entity.PlaceType;
import net.softwareengineering.lms_back.service.PlaceService;

@AllArgsConstructor
@RestController
@RequestMapping("/api/places")
public class PlaceController {

    private final PlaceService placeService;

    @GetMapping
    public ResponseEntity<List<PlaceDto>> getPlaces(
            @RequestParam(required = false) PlaceType type,
            @RequestParam(required = false) Floor floor) {
        return ResponseEntity.ok(placeService.getPlaces(type, floor));
    }

    // REQ-S-03, REQ-U-01, SRS Section 8.2: places free for the whole interval on the date,
    // for example ?date=2026-12-15&start=11:00&end=12:00&type=GROUP_ROOM&floor=FIRST.
    @GetMapping("/free")
    public ResponseEntity<List<PlaceDto>> getFreePlaces(
            // Not required here: a missing value is rejected with MISSING_TIME by the time rules (REQ-S-04).
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(pattern = "HH:mm") LocalTime start,
            @RequestParam(required = false) @DateTimeFormat(pattern = "HH:mm") LocalTime end,
            @RequestParam(required = false) PlaceType type,
            @RequestParam(required = false) Floor floor) {
        return ResponseEntity.ok(placeService.getFreePlaces(date, start, end, type, floor));
    }
}
