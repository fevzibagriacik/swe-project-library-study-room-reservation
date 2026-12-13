package net.softwareengineering.lms_back.service;

import java.time.LocalDateTime;

import net.softwareengineering.lms_back.entity.Booking;

public interface BookingService {

    Booking create(Long placeId, Long bookerId, LocalDateTime start, LocalDateTime end);
}
