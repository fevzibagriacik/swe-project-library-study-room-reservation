package net.softwareengineering.lms_back.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.dto.BookingDto;
import net.softwareengineering.lms_back.dto.BookingRequest;
import net.softwareengineering.lms_back.dto.CancelRequest;
import net.softwareengineering.lms_back.dto.DisplayState;
import net.softwareengineering.lms_back.dto.MyBookingsDto;
import net.softwareengineering.lms_back.dto.StaffBookingDto;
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

    // REQ-U-06, SRS Section 8.2, screen 06: all bookings of one day for staff (date as
    // yyyy-MM-dd; without it, today), filtered by place code, member (name or email) and the
    // shown state; an unknown state is rejected with 400 by Spring.
    @GetMapping
    @PreAuthorize("hasRole('STAFF')")
    public ResponseEntity<List<StaffBookingDto>> allBookings(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String place,
            @RequestParam(required = false) String member,
            @RequestParam(required = false) DisplayState state) {
        return ResponseEntity.ok(bookingService.allBookings(date, place, member, state));
    }

    // REQ-S-24, SRS Section 8.2: the logged-in member's bookings, upcoming and past. Staff see all
    // bookings through a staff endpoint (KAN-47), so this one is for members only.
    @GetMapping("/mine")
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<MyBookingsDto> myBookings(@AuthenticationPrincipal LibraryUserPrincipal principal) {
        return ResponseEntity.ok(bookingService.myBookings(principal.getId()));
    }

    // REQ-S-15 ... REQ-S-18, SRS Section 8.2: the booker, a listed group member or staff cancel a
    // booking; the actor is the logged-in account (REQ-S-23). Staff send
    // {"countsTowardLimit": true|false}; a member sends no body. Rejections become 400 {"reason"}.
    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('MEMBER', 'STAFF')")
    public ResponseEntity<BookingDto> cancelBooking(
            @AuthenticationPrincipal LibraryUserPrincipal principal,
            @PathVariable Long id,
            @RequestBody(required = false) CancelRequest request) {
        Boolean countsTowardLimit = request == null ? null : request.getCountsTowardLimit();
        return ResponseEntity.ok(BookingMapper.mapToBookingDto(
                bookingService.cancel(id, principal.getId(), countsTowardLimit)));
    }
}
