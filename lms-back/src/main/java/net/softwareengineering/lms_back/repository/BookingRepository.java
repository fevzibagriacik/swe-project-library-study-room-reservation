package net.softwareengineering.lms_back.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import net.softwareengineering.lms_back.entity.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {
}
