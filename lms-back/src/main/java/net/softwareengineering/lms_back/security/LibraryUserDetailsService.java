package net.softwareengineering.lms_back.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import net.softwareengineering.lms_back.repository.UserRepository;

// Login name is the account email (REQ-S-23).
@Service
@AllArgsConstructor
public class LibraryUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .map(LibraryUserPrincipal::new)
                .orElseThrow(() -> new UsernameNotFoundException("Unknown account"));
    }
}