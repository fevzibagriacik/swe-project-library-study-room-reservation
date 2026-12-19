package net.softwareengineering.lms_back.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import net.softwareengineering.lms_back.entity.Booking;
import net.softwareengineering.lms_back.entity.BookingState;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // True if the place has a booking in the given state with start < end and end > start,
    // i.e. [start, end) overlaps the requested interval (REQ-S-09).
    boolean existsByPlaceIdAndStateAndStartBeforeAndEndAfter(
            Long placeId, BookingState state, LocalDateTime end, LocalDateTime start);

    // REQ-S-19, FS-02: the bookings of a place in the given state that overlap [start, end).
    List<Booking> findByPlaceIdAndStateAndStartBeforeAndEndAfterOrderByStartAsc(
            Long placeId, BookingState state, LocalDateTime end, LocalDateTime start);

    // REQ-S-11: the member's bookings that start on one day (from <= start < to), in any state.
    // A member takes part as the booker or as a listed group member (REQ-S-14). The booker is
    // checked too, because bookings stored before KAN-40 have no participants.
    @Query("select distinct b from Booking b left join b.participants p"
            + " where (b.booker.id = :memberId or p.id = :memberId) and b.start >= :from and b.start < :to")
    List<Booking> findByMemberStartingBetween(Long memberId, LocalDateTime from, LocalDateTime to);

    // REQ-S-13: true if the member takes part in a booking in the given state that overlaps
    // [start, end), for any place; booker or listed group member, as in findByMemberStartingBetween.
    @Query("select count(b) > 0 from Booking b left join b.participants p"
            + " where (b.booker.id = :memberId or p.id = :memberId)"
            + " and b.state = :state and b.start < :end and b.end > :start")
    boolean existsByMemberOverlapping(Long memberId, BookingState state, LocalDateTime start, LocalDateTime end);

    // REQ-U-06: every booking that starts on one day (from <= start < to), in any state.
    List<Booking> findByStartGreaterThanEqualAndStartBefore(LocalDateTime from, LocalDateTime to);

    // REQ-S-25: the bookings in the given state that start in [from, to).
    List<Booking> findByStateAndStartGreaterThanEqualAndStartBefore(BookingState state, LocalDateTime from,
            LocalDateTime to);

    // REQ-S-24, CR-09: every booking in which the member takes part, as the booker or as a listed
    // group member, in any state.
    @Query("select distinct b from Booking b left join b.participants p"
            + " where b.booker.id = :memberId or p.id = :memberId")
    List<Booking> findByMember(Long memberId);

    // REQ-S-03: ids of the places that have a booking in the given state overlapping [start, end),
    // in one query, so the free place search does not query each of the 324 places.
    @Query("select distinct b.place.id from Booking b where b.state = :state and b.start < :end and b.end > :start")
    List<Long> findPlaceIdsWithOverlappingBooking(BookingState state, LocalDateTime start, LocalDateTime end);
}
