package net.softwareengineering.lms_back.seed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;

import net.softwareengineering.lms_back.entity.Role;
import net.softwareengineering.lms_back.entity.User;
import net.softwareengineering.lms_back.repository.UserRepository;

// REQ-S-23 (seeded accounts, Library Manager is staff) and NFR-05 (passwords only as BCrypt hashes).
@SpringBootTest
@TestPropertySource(properties = "spring.datasource.url=jdbc:sqlite:./target/test-security.db?busy_timeout=10000")
class UserSeedIntegrationTest {

    // BCrypt hashes look like $2a$10$ followed by 53 characters (60 in total).
    private static final String BCRYPT_PATTERN = "^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserSeedLoader userSeedLoader;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void seedsTwentyMembersAndTwoStaffAccounts() {
        assertEquals(20L, userRepository.countByRole(Role.MEMBER));
        assertEquals(2L, userRepository.countByRole(Role.STAFF));
    }

    @Test
    void libraryManagerIsAStaffAccount() {
        User manager = userRepository.findByEmail(UserSeedLoader.MANAGER_EMAIL).orElseThrow();
        assertEquals(Role.STAFF, manager.getRole());
        assertEquals("Library", manager.getFirstName());
        assertEquals("Manager", manager.getLastName());
    }

    @Test
    void everyStoredPasswordIsABcryptHashThatMatchesAndDiffersFromThePassword() {
        List<User> users = userRepository.findAll();
        assertEquals(22, users.size());
        for (User user : users) {
            String raw = user.getRole() == Role.STAFF
                    ? UserSeedLoader.STAFF_PASSWORD
                    : UserSeedLoader.MEMBER_PASSWORD;
            assertTrue(user.getPasswordHash().matches(BCRYPT_PATTERN), user.getEmail());
            assertNotEquals(raw, user.getPasswordHash());
            assertTrue(passwordEncoder.matches(raw, user.getPasswordHash()), user.getEmail());
        }
    }

    // NFR-05 inspection: a query over the users table finds no stored password that is not a BCrypt hash.
    @Test
    void databaseQueryFindsNoPasswordThatIsNotABcryptHash() {
        Integer accounts = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users", Integer.class);
        Integer notBcrypt = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE password_hash IS NULL OR length(password_hash) <> 60"
                        + " OR substr(password_hash, 1, 4) NOT IN ('$2a$', '$2b$', '$2y$')",
                Integer.class);
        assertEquals(22, accounts);
        assertEquals(0, notBcrypt);
    }

    @Test
    void runningSeedTwiceDoesNotDuplicateAccounts() throws Exception {
        userSeedLoader.run(new DefaultApplicationArguments());
        assertEquals(22L, userRepository.count());
    }
}