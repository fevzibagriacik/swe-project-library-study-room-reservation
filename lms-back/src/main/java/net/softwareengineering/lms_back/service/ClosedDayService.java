package net.softwareengineering.lms_back.service;

import java.time.LocalDate;
import java.util.List;

import net.softwareengineering.lms_back.dto.ClosedDayDto;
import net.softwareengineering.lms_back.dto.EnteredClosedDayDto;

public interface ClosedDayService {

    EnteredClosedDayDto enter(LocalDate day, Long staffId);

    List<ClosedDayDto> closedDays();
}
