package net.softwareengineering.lms_back.logging;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import net.softwareengineering.lms_back.security.LibraryUserPrincipal;

// KAN-60: the user of the current request as it appears in a log line: the user number, or "-"
// without a login. Never the email address or the name.
public final class CurrentUser {

    private CurrentUser() {
    }

    public static Object idForLog() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LibraryUserPrincipal principal) {
            return principal.getId();
        }
        return "-";
    }
}
