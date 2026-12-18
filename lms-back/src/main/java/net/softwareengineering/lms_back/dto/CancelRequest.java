package net.softwareengineering.lms_back.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// REQ-S-18: the body of POST /api/bookings/{id}/cancel. Staff choose whether the booking's hours
// count toward the daily limit; a member sends no body (the hours always count, Q-04).
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CancelRequest {

    private Boolean countsTowardLimit;
}
