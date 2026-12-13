package net.softwareengineering.lms_back.seed;

import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import net.softwareengineering.lms_back.entity.Role;
import net.softwareengineering.lms_back.repository.UserRepository;
import net.softwareengineering.lms_back.service.UserService;

/**
 * Seeds the synthetic accounts of REQ-S-23 on startup: 20 members and 2 staff accounts,
 * one of them the Library Manager's account. All names and emails are invented
 * (profile 1.10: synthetic data only). Passwords are stored only as BCrypt hashes (NFR-05).
 * An account whose email already exists is skipped, so a restart does not duplicate rows.
 */
@Component
public class UserSeedLoader implements ApplicationRunner {

    // Synthetic test passwords, documented in the README. Not for a real deployment.
    public static final String MEMBER_PASSWORD = "member123";
    public static final String STAFF_PASSWORD = "staff123";

    public static final String MANAGER_EMAIL = "manager@library.test";

    record SeedAccount(String firstName, String lastName, String email, Role role) {
    }

    static final List<SeedAccount> ACCOUNTS = List.of(
            new SeedAccount("Library", "Manager", MANAGER_EMAIL, Role.STAFF),
            new SeedAccount("Tolga", "Uçar", "staff@library.test", Role.STAFF),
            new SeedAccount("Ayşe", "Yılmaz", "ayse.yilmaz@library.test", Role.MEMBER),
            new SeedAccount("Ali", "Demir", "ali.demir@library.test", Role.MEMBER),
            new SeedAccount("Zeynep", "Kaya", "zeynep.kaya@library.test", Role.MEMBER),
            new SeedAccount("Emre", "Çelik", "emre.celik@library.test", Role.MEMBER),
            new SeedAccount("Elif", "Şahin", "elif.sahin@library.test", Role.MEMBER),
            new SeedAccount("Burak", "Yıldız", "burak.yildiz@library.test", Role.MEMBER),
            new SeedAccount("Merve", "Aydın", "merve.aydin@library.test", Role.MEMBER),
            new SeedAccount("Can", "Öztürk", "can.ozturk@library.test", Role.MEMBER),
            new SeedAccount("Deniz", "Doğan", "deniz.dogan@library.test", Role.MEMBER),
            new SeedAccount("Ece", "Kılıç", "ece.kilic@library.test", Role.MEMBER),
            new SeedAccount("Kerem", "Aslan", "kerem.aslan@library.test", Role.MEMBER),
            new SeedAccount("Buse", "Çetin", "buse.cetin@library.test", Role.MEMBER),
            new SeedAccount("Oğuz", "Kara", "oguz.kara@library.test", Role.MEMBER),
            new SeedAccount("İrem", "Koç", "irem.koc@library.test", Role.MEMBER),
            new SeedAccount("Mert", "Kurt", "mert.kurt@library.test", Role.MEMBER),
            new SeedAccount("Gizem", "Özdemir", "gizem.ozdemir@library.test", Role.MEMBER),
            new SeedAccount("Barış", "Polat", "baris.polat@library.test", Role.MEMBER),
            new SeedAccount("Ceren", "Erdoğan", "ceren.erdogan@library.test", Role.MEMBER),
            new SeedAccount("Umut", "Şimşek", "umut.simsek@library.test", Role.MEMBER),
            new SeedAccount("Nazlı", "Yavuz", "nazli.yavuz@library.test", Role.MEMBER));

    private final UserRepository userRepository;
    private final UserService userService;

    public UserSeedLoader(UserRepository userRepository, UserService userService) {
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @Override
    public void run(ApplicationArguments args) {
        for (SeedAccount account : ACCOUNTS) {
            if (userRepository.existsByEmail(account.email())) {
                continue;
            }
            String password = account.role() == Role.STAFF ? STAFF_PASSWORD : MEMBER_PASSWORD;
            userService.createAccount(account.firstName(), account.lastName(), account.email(),
                    password, account.role());
        }
    }
}