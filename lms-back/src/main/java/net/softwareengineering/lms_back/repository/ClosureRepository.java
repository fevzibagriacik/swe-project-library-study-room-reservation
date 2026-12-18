package net.softwareengineering.lms_back.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import net.softwareengineering.lms_back.entity.Closure;

public interface ClosureRepository extends JpaRepository<Closure, Long> {

    // REQ-S-19: true if the place has a closure with start < end and end > start, i.e. the
    // closure overlaps [start, end).
    boolean existsByPlaceIdAndStartBeforeAndEndAfter(Long placeId, LocalDateTime end, LocalDateTime start);

    // Screen 07, UQ-08: the closures that have not ended (end > now), sorted by start.
    List<Closure> findByEndAfterOrderByStartAsc(LocalDateTime now);

    // REQ-S-03, REQ-S-19: ids of the places closed in a part of [start, end), in one query.
    @Query("select distinct c.place.id from Closure c where c.start < :end and c.end > :start")
    List<Long> findPlaceIdsClosedBetween(LocalDateTime start, LocalDateTime end);
}
