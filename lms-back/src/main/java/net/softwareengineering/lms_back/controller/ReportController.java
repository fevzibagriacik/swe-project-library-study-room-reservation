package net.softwareengineering.lms_back.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.UsageReportDto;
import net.softwareengineering.lms_back.service.UsageReportService;

// REQ-S-25, REQ-U-10, SRS Section 8.2, screen 10 (KAN-50).
@AllArgsConstructor
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final UsageReportService usageReportService;

    // Staff see the number of bookings per day and place type (dates as yyyy-MM-dd).
    @GetMapping("/usage")
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<UsageReportDto> usage(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(usageReportService.usage(from, to));
    }
}
