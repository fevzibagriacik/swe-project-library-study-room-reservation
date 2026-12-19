package net.softwareengineering.lms_back.service;

import java.time.LocalDateTime;
import java.util.List;

import net.softwareengineering.lms_back.dto.ClosureDto;

// REQ-S-19, REQ-U-07, FS-02 (KAN-48): closing a place for maintenance.
public interface ClosureService {

    ClosureDto close(Long placeId, LocalDateTime start, LocalDateTime end, Long staffId);

    // Screen 07, UQ-08: the current and planned closures.
    List<ClosureDto> currentAndPlannedClosures();
}
