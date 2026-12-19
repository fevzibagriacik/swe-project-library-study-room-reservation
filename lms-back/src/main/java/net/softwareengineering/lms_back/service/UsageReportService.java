package net.softwareengineering.lms_back.service;

import java.time.LocalDate;

import net.softwareengineering.lms_back.dto.UsageReportDto;

public interface UsageReportService {

    // REQ-S-25: the number of bookings per day and place type from one day to another, both included.
    UsageReportDto usage(LocalDate from, LocalDate to);
}
