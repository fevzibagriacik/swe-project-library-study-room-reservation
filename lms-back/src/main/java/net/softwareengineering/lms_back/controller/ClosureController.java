package net.softwareengineering.lms_back.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.ClosureDto;
import net.softwareengineering.lms_back.dto.ClosureRequest;
import net.softwareengineering.lms_back.security.LibraryUserPrincipal;
import net.softwareengineering.lms_back.service.ClosureService;

// REQ-S-19, REQ-U-07, FS-02, SRS Section 8.2, screen 07 (KAN-48).
@AllArgsConstructor
@RestController
public class ClosureController {

    private final ClosureService closureService;

    // Staff close a place for maintenance; 201 with the stored closure (FS-02).
    @PostMapping("/api/places/{id}/closures")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<ClosureDto> close(@PathVariable Long id, @RequestBody ClosureRequest request,
            @AuthenticationPrincipal LibraryUserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(closureService.close(id, request.getStart(), request.getEnd(), principal.getId()));
    }

    // Screen 07, UQ-08: the current and planned closures, for staff only (KAN-48 decision).
    @GetMapping("/api/closures")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<List<ClosureDto>> closures() {
        return ResponseEntity.ok(closureService.currentAndPlannedClosures());
    }
}
