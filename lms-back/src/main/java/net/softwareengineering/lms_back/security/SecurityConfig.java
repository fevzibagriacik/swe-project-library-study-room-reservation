package net.softwareengineering.lms_back.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;

// REQ-S-23, REQ-U-11, NFR-05. Login method: POST /api/auth/login checks the password once and keeps
// the login in the server session (KAN-53, D-12; decision AD-06 in docs/03-uml.md).
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // Plain 401 without a "WWW-Authenticate" header, so the browser shows no login
        // pop-up and the React login page (KAN-39) handles the error itself.
        AuthenticationEntryPoint unauthorized = new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED);

        http
                // KAN-53: the login is kept in a session cookie, which the browser sends by itself, so
                // every POST also needs the CSRF token. spa(): the token is in the XSRF-TOKEN cookie
                // (readable by the React app) and must come back in the X-XSRF-TOKEN header.
                .csrf(csrf -> csrf.spa())
                .authorizeHttpRequests(auth -> auth
                        // Spring's error page, so a 404 or 400 is not turned into a 401.
                        .requestMatchers("/error").permitAll()
                        // KAN-45: Docker Compose and the deployment check read the health status
                        // without an account. Only the health endpoint is open.
                        .requestMatchers("/actuator/health").permitAll()
                        // KAN-53: the login call itself checks the email and password.
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        // KAN-53: the CSRF token is needed before the login, which is a POST too.
                        .requestMatchers(HttpMethod.GET, "/api/auth/csrf").permitAll()
                        // Every other request needs a login. Staff functions are marked
                        // with @PreAuthorize("hasRole('STAFF')") on the controller (403 for members).
                        .anyRequest().authenticated())
                // KAN-53: logout ends the server session, so its cookie no longer works anywhere.
                // 204 without a redirect, because the React app calls it with fetch.
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
                .exceptionHandling(ex -> ex.authenticationEntryPoint(unauthorized));
        return http.build();
    }

    // KAN-53: AuthController checks the password at login with the same manager Spring Security
    // uses (LibraryUserDetailsService + BCrypt).
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}