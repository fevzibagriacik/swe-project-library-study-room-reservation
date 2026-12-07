package net.softwareengineering.lms_back.controller;

import java.util.List;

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
}
