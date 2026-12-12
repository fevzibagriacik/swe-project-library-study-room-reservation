package net.softwareengineering.lms_back.repository;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;

import net.softwareengineering.lms_back.entity.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // True if the place has a booking with start < end and end > start,
    // i.e. [start, end) overlaps the requested interval (REQ-S-09).
    boolean existsByPlaceIdAndStartBeforeAndEndAfter(Long placeId, LocalDateTime end, LocalDateTime start);
}
