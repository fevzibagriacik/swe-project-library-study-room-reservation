package net.softwareengineering.lms_back.service;

import java.time.LocalDateTime;
import java.util.List;

import net.softwareengineering.lms_back.dto.GroupMemberRequest;
import net.softwareengineering.lms_back.entity.Booking;

public interface BookingService {

    // FS-01: groupMembers lists every person of a group room booking, the booker included
    // (REQ-S-14). For a seat or an individual room it is empty.
    Booking create(Long placeId, Long bookerId, LocalDateTime start, LocalDateTime end,
            List<GroupMemberRequest> groupMembers);
}
