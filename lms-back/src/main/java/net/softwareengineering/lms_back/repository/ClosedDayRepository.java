package net.softwareengineering.lms_back.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import net.softwareengineering.lms_back.entity.ClosedDay;

public interface ClosedDayRepository extends JpaRepository<ClosedDay, Long> {

    List<ClosedDay> findAllByOrderByDayAsc();

    boolean existsByDay(LocalDate day);
}
