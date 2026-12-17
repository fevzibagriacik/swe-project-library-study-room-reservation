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

// REQ-S-23, REQ-U-11, NFR-05. Login method: HTTP Basic, stateless (decision AD-06 in docs/03-uml.md).
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // Plain 401 without a "WWW-Authenticate: Basic" header, so the browser shows no
        // login pop-up and the React login page (KAN-39) handles the error itself.
        AuthenticationEntryPoint unauthorized = new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED);

        http
                // No session cookie is used, so there is no cookie a CSRF attack could misuse.
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Spring's error page, so a 404 or 400 is not turned into a 401.
                        .requestMatchers("/error").permitAll()
                        // KAN-45: Docker Compose and the deployment check read the health status
                        // without an account. Only the health endpoint is open.
                        .requestMatchers("/actuator/health").permitAll()
                        // KAN-53: the login call itself checks the email and password.
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        // Every other request needs a login. Staff functions are marked
                        // with @PreAuthorize("hasRole('STAFF')") on the controller (403 for members).
                        .anyRequest().authenticated())
                .httpBasic(basic -> basic.authenticationEntryPoint(unauthorized))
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