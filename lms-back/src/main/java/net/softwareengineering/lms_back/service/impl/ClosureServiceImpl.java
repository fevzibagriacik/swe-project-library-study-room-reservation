package net.softwareengineering.lms_back.service.impl;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.ClosureDto;
import net.softwareengineering.lms_back.entity.Closure;
import net.softwareengineering.lms_back.entity.Place;
import net.softwareengineering.lms_back.entity.User;
import net.softwareengineering.lms_back.exception.ResourceNotFoundException;
import net.softwareengineering.lms_back.repository.ClosureRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.service.ClosureService;

// REQ-S-19, REQ-U-07, FS-02 (KAN-48): staff close a place for maintenance.
@Service
@AllArgsConstructor
public class ClosureServiceImpl implements ClosureService {

    private final ClosureRepository closureRepository;
    private final PlaceRepository placeRepository;
    private final UserRepository userRepository;
    private final Clock clock;

    @Override
    @Transactional
    public ClosureDto close(Long placeId, LocalDateTime start, LocalDateTime end, Long staffId) {
        // FS-02, SRS Section 8.2: an unknown place returns 404.
        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new ResourceNotFoundException("Place not found: " + placeId));
        User staff = userRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + staffId));
        Closure closure = closureRepository.save(
                new Closure(null, place, start, end, staff, LocalDateTime.now(clock)));
        return new ClosureDto(closure.getId(), place.getId(), place.getCode(), closure.getStart(),
                closure.getEnd(), staff.fullName(), closure.getClosedAt());
    }
}
