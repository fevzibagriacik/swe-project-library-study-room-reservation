package net.softwareengineering.lms_back.service;

import java.time.LocalDateTime;

import net.softwareengineering.lms_back.dto.ClosureDto;

// REQ-S-19, REQ-U-07, FS-02 (KAN-48): closing a place for maintenance.
public interface ClosureService {

    ClosureDto close(Long placeId, LocalDateTime start, LocalDateTime end, Long staffId);
}
