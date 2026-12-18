package net.softwareengineering.lms_back.service.impl;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.ClosedDayDto;
import net.softwareengineering.lms_back.dto.EnteredClosedDayDto;
import net.softwareengineering.lms_back.entity.ClosedDay;
import net.softwareengineering.lms_back.entity.User;
import net.softwareengineering.lms_back.exception.ResourceNotFoundException;
import net.softwareengineering.lms_back.repository.ClosedDayRepository;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.service.ClosedDayService;

// REQ-S-20, REQ-U-08 (KAN-57): closed days entered by staff.
@Service
@AllArgsConstructor
public class ClosedDayServiceImpl implements ClosedDayService {

    private final ClosedDayRepository closedDayRepository;
    private final UserRepository userRepository;
    private final Clock clock;

    @Override
    @Transactional
    public EnteredClosedDayDto enter(LocalDate day, Long staffId) {
        User staff = userRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + staffId));
        ClosedDay closedDay = closedDayRepository.save(
                new ClosedDay(null, day, staff, LocalDateTime.now(clock)));
        return new EnteredClosedDayDto(closedDay.getDay(), staff.fullName(), closedDay.getEnteredAt(), 0);
    }

    @Override
    public List<ClosedDayDto> closedDays() {
        return closedDayRepository.findAllByOrderByDayAsc().stream()
                .map(closedDay -> new ClosedDayDto(closedDay.getDay(), closedDay.getEnteredBy().fullName(),
                        closedDay.getEnteredAt()))
                .toList();
    }
}
