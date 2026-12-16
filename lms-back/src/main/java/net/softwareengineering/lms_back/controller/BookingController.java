package net.softwareengineering.lms_back.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.BookingDto;
import net.softwareengineering.lms_back.dto.BookingRequest;
import net.softwareengineering.lms_back.mapper.BookingMapper;
import net.softwareengineering.lms_back.security.LibraryUserPrincipal;
import net.softwareengineering.lms_back.service.BookingService;

@AllArgsConstructor
@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    // FS-01, SRS Section 8.2: a member books a place; the booker is the logged-in account
    // (REQ-S-23); a group room booking also lists its group members (REQ-S-14). Rejections become 400 {"reason"} in BookingExceptionHandler.
    @PostMapping
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<BookingDto> createBooking(
            @AuthenticationPrincipal LibraryUserPrincipal principal,
            @RequestBody BookingRequest request) {
        BookingDto booking = BookingMapper.mapToBookingDto(bookingService.create(
                request.getPlaceId(), principal.getId(), request.getStart(), request.getEnd(),
                request.getGroupMembers()));
        return ResponseEntity.status(HttpStatus.CREATED).body(booking);
    }
}
