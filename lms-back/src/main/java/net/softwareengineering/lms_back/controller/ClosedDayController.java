package net.softwareengineering.lms_back.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.ClosedDayDto;
import net.softwareengineering.lms_back.dto.ClosedDayRequest;
import net.softwareengineering.lms_back.dto.EnteredClosedDayDto;
import net.softwareengineering.lms_back.security.LibraryUserPrincipal;
import net.softwareengineering.lms_back.service.ClosedDayService;

// REQ-S-20, REQ-U-08, SRS Section 8.2, screen 08 (KAN-57).
@AllArgsConstructor
@RestController
@RequestMapping("/api/closed-days")
public class ClosedDayController {

    private final ClosedDayService closedDayService;

    // Staff enter a closed day.
    @PostMapping
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<EnteredClosedDayDto> enter(@RequestBody ClosedDayRequest request,
            @AuthenticationPrincipal LibraryUserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(closedDayService.enter(request.getDate(), principal.getId()));
    }

    // Every logged-in user lists the closed days; the search page uses them (KAN-57 decision).
    @GetMapping
    public ResponseEntity<List<ClosedDayDto>> closedDays() {
        return ResponseEntity.ok(closedDayService.closedDays());
    }
}
