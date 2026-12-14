package net.softwareengineering.lms_back.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import lombok.Getter;
import net.softwareengineering.lms_back.entity.Role;
import net.softwareengineering.lms_back.entity.User;

// The logged-in account. Controllers get it with @AuthenticationPrincipal LibraryUserPrincipal,
// so later items (KAN-35: booker of a new booking) can use getId() without a database lookup.
@Getter
public class LibraryUserPrincipal implements UserDetails {

    private final Long id;
    private final String email;
    private final String passwordHash;
    private final Role role;

    public LibraryUserPrincipal(User user) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.passwordHash = user.getPasswordHash();
        this.role = user.getRole();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    public boolean isStaff() {
        return role == Role.STAFF;
    }
}