package net.softwareengineering.lms_back.exception;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// REQ-S-22, SRS Section 8.2 (error format): a rejected booking request returns HTTP 400
// with the reason code of the first failed check, for example {"reason": "OVERLAP"}.
@RestControllerAdvice
public class BookingExceptionHandler {

    @ExceptionHandler(InvalidBookingTimeException.class)
    public ResponseEntity<Map<String, BookingRejectionReason>> handleInvalidTime(InvalidBookingTimeException ex) {
        return ResponseEntity.badRequest().body(Map.of("reason", ex.getReason()));
    }

    @ExceptionHandler(BookingOverlapException.class)
    public ResponseEntity<Map<String, BookingRejectionReason>> handleOverlap(BookingOverlapException ex) {
        return ResponseEntity.badRequest().body(Map.of("reason", ex.getReason()));
    }
}
