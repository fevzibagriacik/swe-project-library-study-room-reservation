package net.softwareengineering.lms_back.exception;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;
import net.softwareengineering.lms_back.security.LibraryUserPrincipal;

// REQ-S-22, SRS Section 8.2 (error format): a rejected booking request returns HTTP 400
// with the reason code of the first failed check, for example {"reason": "OVERLAP"}.
@RestControllerAdvice
public class BookingExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(BookingExceptionHandler.class);

    @ExceptionHandler(BookingRejectedException.class)
    public ResponseEntity<Map<String, BookingRejectionReason>> handleRejection(BookingRejectedException ex,
            HttpServletRequest request) {
        // KAN-60: only the reason code and the user number; the message may name a person.
        log.info("Request rejected: {} {} reason={} user={}", request.getMethod(), request.getRequestURI(),
                ex.getReason(), currentUserId());
        return ResponseEntity.badRequest().body(Map.of("reason", ex.getReason()));
    }

    private static Object currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LibraryUserPrincipal principal) {
            return principal.getId();
        }
        return "-";
    }
}
