package net.softwareengineering.lms_back.entity;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "place_id", nullable = false)
    private Place place;

    @ManyToOne(optional = false)
    @JoinColumn(name = "booker_id", nullable = false)
    private User booker;

    // "end" is a reserved word in SQL, so the columns are named start_time and end_time.
    @Column(name = "start_time", nullable = false)
    private LocalDateTime start;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime end;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingState state;

    // Set only for a Cancelled booking (docs/03-uml.md, Section 4).
    @Enumerated(EnumType.STRING)
    @Column(name = "cancel_reason")
    private CancelReason cancelReason;

    // REQ-S-11: true for a member cancellation, chosen by staff for a staff cancellation,
    // false (or null) for maintenance and closed days. Nullable so that ddl-auto=update can
    // add the column to an existing SQLite database.
    @Column(name = "counts_toward_limit")
    private Boolean countsTowardLimit;

    // Every booking lists its participants (docs/03-uml.md, Section 3): the booker alone for a
    // seat or an individual room, all people of the group for a group room (REQ-S-14).
    @ManyToMany
    @JoinTable(name = "booking_participants",
            joinColumns = @JoinColumn(name = "booking_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id"))
    private Set<User> participants = new LinkedHashSet<>();

    // Constructor for a new booking; the cancel fields stay empty, the booker takes part.
    public Booking(Long id, Place place, User booker, LocalDateTime start, LocalDateTime end,
            BookingState state) {
        this(id, place, booker, start, end, state, null, null, new LinkedHashSet<>());
        participants.add(booker);
    }

    // REQ-S-15, REQ-S-24, CR-09: true if the member is the booker or a listed participant.
    // The booker is checked too, because bookings stored before KAN-40 have no participants.
    public boolean involves(Long memberId) {
        return booker.getId().equals(memberId)
                || participants.stream().anyMatch(participant -> participant.getId().equals(memberId));
    }

    // REQ-S-17, REQ-S-20 (IR-07): only a Confirmed booking that has not ended can be cancelled;
    // a booking in use can.
    public boolean isCancellableAt(LocalDateTime now) {
        return state == BookingState.CONFIRMED && end.isAfter(now);
    }

    // SQ-13, FS-02 step 2a: the booking has started and has not ended.
    public boolean isInUseAt(LocalDateTime now) {
        return !start.isAfter(now) && end.isAfter(now);
    }

    // REQ-S-16, REQ-S-18, REQ-S-20: the booking becomes Cancelled and keeps its interval; the
    // overlap check looks only at Confirmed bookings, so its hours are free at once.
    public void cancel(CancelReason reason, Boolean countsTowardLimit) {
        this.state = BookingState.CANCELLED;
        this.cancelReason = reason;
        this.countsTowardLimit = countsTowardLimit;
    }

    // REQ-S-19 (SQ-11, IR-02, client review 2026-12-06): without a free place the booking keeps
    // its hours before the closure, else its hours after it; it is never split into two parts.
    // Returns false if no hour is left outside the closure. The lost hours do not count, because
    // a Confirmed booking counts only its own interval (CR-08, CD-03 of CR-11).
    public boolean keepHoursOutside(LocalDateTime closureStart, LocalDateTime closureEnd) {
        if (start.isBefore(closureStart)) {
            end = closureStart;
            return true;
        }
        if (end.isAfter(closureEnd)) {
            start = closureEnd;
            return true;
        }
        return false;
    }

    // REQ-S-11 (CR-11): true if this booking counts toward the daily limits, as one booking and
    // with all its hours. Confirmed (also Completed, which is not stored) always counts; a
    // Cancelled booking counts only if countsTowardLimit is true.
    public boolean isCounted() {
        return state == BookingState.CONFIRMED || Boolean.TRUE.equals(countsTowardLimit);
    }

    // REQ-S-11: hours of this booking that count toward the daily limit of every participant.
    public long countedHours() {
        return isCounted() ? Duration.between(start, end).toHours() : 0;
    }
}
