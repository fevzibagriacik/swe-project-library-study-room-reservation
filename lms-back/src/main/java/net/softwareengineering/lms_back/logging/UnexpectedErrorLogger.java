package net.softwareengineering.lms_back.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import net.softwareengineering.lms_back.security.LibraryUserPrincipal;

// KAN-60: an exception that no handler turned into a response (HTTP 500) is logged at ERROR.
// Only the request line, the user number and the error class: the message may hold personal data.
// A refused request (403) is not an unexpected error; Spring Security answers it.
public class UnexpectedErrorLogger implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(UnexpectedErrorLogger.class);

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
            Exception ex) {
        if (ex == null || ex instanceof AccessDeniedException) {
            return;
        }
        log.error("Unexpected error: {} {} user={} error={}", request.getMethod(), request.getRequestURI(),
                currentUserId(), ex.getClass().getName());
    }

    private static Object currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LibraryUserPrincipal principal) {
            return principal.getId();
        }
        return "-";
    }
}
