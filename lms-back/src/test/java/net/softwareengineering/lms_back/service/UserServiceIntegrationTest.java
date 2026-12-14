package net.softwareengineering.lms_back.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;

import net.softwareengineering.lms_back.dto.UserDto;
import net.softwareengineering.lms_back.entity.Role;

// NFR-05: a test creates an account and checks that the stored value is a BCrypt
// hash that matches the password and differs from it.
@SpringBootTest
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-users.db?busy_timeout=10000")
class UserServiceIntegrationTest {

    private static final String BCRYPT_PATTERN = "^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$";

    @Autowired
    private UserService userService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void createdAccountStoresABcryptHashThatMatchesAndDiffersFromThePassword() {
        String password = "new-member-pass-1";

        UserDto created = userService.createAccount("Selin", "Arslan", "selin.arslan@library.test",
                password, Role.MEMBER);

        // Read the stored value straight from the database file, not through the entity.
        Map<String, Object> row = jdbcTemplate.queryForMap(
                "SELECT password_hash, role FROM users WHERE id = ?", created.getId());
        String stored = (String) row.get("password_hash");

        assertTrue(stored.matches(BCRYPT_PATTERN), stored);
        assertNotEquals(password, stored);
        assertTrue(passwordEncoder.matches(password, stored));
        assertEquals("MEMBER", row.get("role"));
    }
}