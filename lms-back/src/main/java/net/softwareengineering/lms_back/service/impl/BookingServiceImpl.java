package net.softwareengineering.lms_back.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.GroupMemberRequest;
import net.softwareengineering.lms_back.entity.Booking;
import net.softwareengineering.lms_back.entity.BookingState;
import net.softwareengineering.lms_back.entity.Place;
import net.softwareengineering.lms_back.entity.PlaceType;
import net.softwareengineering.lms_back.entity.User;
import net.softwareengineering.lms_back.exception.BookingOverlapException;
import net.softwareengineering.lms_back.exception.BookingRejectionReason;
import net.softwareengineering.lms_back.exception.InvalidGroupException;
import net.softwareengineering.lms_back.exception.ResourceNotFoundException;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.repository.PlaceRepository;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.rules.BookingTimeRules;
import net.softwareengineering.lms_back.service.BookingService;

@Service
@AllArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final PlaceRepository placeRepository;
    private final UserRepository userRepository;
    private final BookingTimeRules bookingTimeRules;

    @Override
    @Transactional
    public Booking create(Long placeId, Long bookerId, LocalDateTime start, LocalDateTime end,
            List<GroupMemberRequest> groupMembers) {
        // FS-01, SRS Section 8.2: an unknown place or member returns 404 before any rule check.
        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new ResourceNotFoundException("Place not found: " + placeId));
        User booker = userRepository.findById(bookerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + bookerId));

        // REQ-S-22: the time rules (steps 1-6) run before the overlap check (step 12).
        bookingTimeRules.validate(start, end);

        // REQ-S-22 step 7: the group list of a group room (REQ-S-14).
        ensureValidGroup(place, groupMembers);

        ensureNoOverlap(placeId, start, end);

        return bookingRepository.save(new Booking(null, place, booker, start, end, BookingState.CONFIRMED));
    }

    // REQ-S-14: a group room booking lists as many people as the room holds, the booker
    // included. A seat or an individual room needs no list.
    private void ensureValidGroup(Place place, List<GroupMemberRequest> groupMembers) {
        if (place.getType() != PlaceType.GROUP_ROOM) {
            return;
        }
        int people = groupMembers == null ? 0 : groupMembers.size();
        if (people != place.getCapacity()) {
            throw new InvalidGroupException(BookingRejectionReason.INVALID_GROUP_SIZE,
                    "The group must have " + place.getCapacity() + " people.");
        }
        for (GroupMemberRequest member : groupMembers) {
            if (member == null || member.getName() == null || member.getName().isBlank()
                    || member.getEmail() == null
                    || !member.getEmail().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
                throw new InvalidGroupException(BookingRejectionReason.INVALID_GROUP_MEMBER,
                        "Every group member needs a name and a valid email.");
            }
        }
    }

    // REQ-S-09: [start, end) must not overlap a Confirmed booking of the same place.
    // A Cancelled booking does not block the place (S-02 E6).
    private void ensureNoOverlap(Long placeId, LocalDateTime start, LocalDateTime end) {
        if (bookingRepository.existsByPlaceIdAndStateAndStartBeforeAndEndAfter(
                placeId, BookingState.CONFIRMED, end, start)) {
            throw new BookingOverlapException("The place is already booked in this interval.");
        }
    }
}
