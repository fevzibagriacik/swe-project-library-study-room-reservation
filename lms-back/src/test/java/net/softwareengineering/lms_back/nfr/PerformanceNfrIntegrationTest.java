package net.softwareengineering.lms_back.nfr;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntFunction;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import net.softwareengineering.lms_back.entity.BookingState;
import net.softwareengineering.lms_back.repository.BookingRepository;
import net.softwareengineering.lms_back.seed.UserSeedLoader;

// KAN-43: automated checks of NFR-01 (booking response time), NFR-02 (free place search
// response time) and the NFR-05 inspection on the data set of SRS Section 7. The application
// runs on a real port with the connection pool of application.properties (5); 20 client
// threads send HTTP requests without pause until at least 1,000 are answered. The measured
// values are written to target/nfr-results/nfr-results.md, to the GitHub Actions job summary
// and to the build log (lines starting with [NFR]).
// KAN-53: before the measurement every member of the load test logs in once with
// POST /api/auth/login; the measured requests carry only the session cookie.
// Team decision in the KAN-43 review (2026-12-15): a missed p95 of NFR-01 or NFR-02 does not
// fail the build until the login is fixed (KAN-53, D-12); it is recorded as NOT MET and shown
// as a GitHub Actions warning. Unanswered requests, HTTP 5xx, unexpected status codes and
// NFR-05 still fail the build.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:sqlite:./target/test-nfr.db?busy_timeout=10000",
        "spring.datasource.hikari.maximum-pool-size=5"
})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PerformanceNfrIntegrationTest {

    private static final ZoneId LIBRARY_ZONE = ZoneId.of("Europe/Istanbul");
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 14, 9, 0);
    private static final LocalDate TODAY = NOW.toLocalDate();

    // Data set of SRS Section 7 (profile 1.10): 324 places, 6,000 members, a 14-day booking
    // window, 95 % of places booked from 09:00 to 21:00 with 2-hour bookings.
    private static final int PLACES = 324;
    private static final int MEMBERS = 6000;
    private static final int WINDOW_DAYS = 14;
    private static final double BOOKED_SHARE = 0.95;
    private static final int[] SLOT_STARTS = {9, 11, 13, 15, 17, 19};
    private static final int BOOKING_HOURS = 2;

    // Workload and thresholds of NFR-01 and NFR-02.
    private static final int CLIENTS = 20;
    private static final int MIN_ANSWERS = 1000;
    private static final long P95_LIMIT_MS = 500;

    private static final long RANDOM_SEED = 43L;
    private static final String MEMBER_EMAIL_PREFIX = "load.member.";
    private static final Path RESULTS = Path.of("target", "nfr-results", "nfr-results.md");

    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(NOW.atZone(LIBRARY_ZONE).toInstant(), LIBRARY_ZONE);
        }
    }

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private Environment environment;

    private final HttpClient client = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private List<Long> bookedPlaces;
    private List<Long> freePlaces;
    private List<String> memberEmails;
    private int membersBookedPerDay;
    // Session cookie ("JSESSIONID=...") of each member of the load test, from the login.
    private final Map<String, String> sessionCookies = new ConcurrentHashMap<>();
    // CSRF token from GET /api/auth/csrf, sent as cookie and X-XSRF-TOKEN header (KAN-53).
    private String csrfToken;

    @BeforeAll
    void seedDataSet() throws Exception {
        Files.createDirectories(RESULTS.getParent());
        Files.deleteIfExists(RESULTS);
        append("# KAN-43 NFR check results\n\n" + environmentLines() + "\n");

        List<Long> places = jdbc.queryForList("select id from places order by id", Long.class);
        assertEquals(PLACES, places.size(), "seeded places (PlaceSeedLoader)");
        List<Long> shuffled = new ArrayList<>(places);
        Collections.shuffle(shuffled, new Random(RANDOM_SEED));
        int booked = (int) Math.round(PLACES * BOOKED_SHARE);
        bookedPlaces = shuffled.subList(0, booked);
        freePlaces = shuffled.subList(booked, PLACES);

        // One BCrypt hash for all synthetic members: hashing 6,000 passwords one by one would
        // take minutes; the stored value is still a real BCrypt hash of the member password.
        String hash = passwordEncoder.encode(UserSeedLoader.MEMBER_PASSWORD);
        append(authenticationCost(hash));
        memberEmails = new ArrayList<>();
        for (int i = 0; i < MEMBERS; i++) {
            memberEmails.add(MEMBER_EMAIL_PREFIX + i + "@library.test");
        }

        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            jdbc.update("delete from booking_participants");
            jdbc.update("delete from bookings");
            jdbc.update("delete from users where email_id like ?", MEMBER_EMAIL_PREFIX + "%");
            jdbc.batchUpdate("insert into users (first_name, last_name, email_id, password_hash, role)"
                    + " values ('Load', 'Member', ?, ?, 'MEMBER')",
                    memberEmails.stream().map(email -> new Object[] {email, hash}).toList());
        });
        List<Long> members = jdbc.queryForList(
                "select id from users where email_id like ? order by id", Long.class, MEMBER_EMAIL_PREFIX + "%");
        assertEquals(MEMBERS, members.size(), "synthetic members");

        // Each day the first members (index below membersBookedPerDay) hold one 2-hour booking;
        // the load test books for the other members, so a daily limit rule does not change it.
        membersBookedPerDay = booked * SLOT_STARTS.length;
        List<Object[]> rows = new ArrayList<>();
        for (int day = 0; day < WINDOW_DAYS; day++) {
            LocalDate date = TODAY.plusDays(day);
            for (int slot = 0; slot < SLOT_STARTS.length; slot++) {
                LocalDateTime start = date.atTime(SLOT_STARTS[slot], 0);
                for (int k = 0; k < booked; k++) {
                    rows.add(new Object[] {bookedPlaces.get(k), members.get(slot * booked + k),
                            Timestamp.valueOf(start), Timestamp.valueOf(start.plusHours(BOOKING_HOURS)),
                            BookingState.CONFIRMED.name()});
                }
            }
        }
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> jdbc.batchUpdate(
                "insert into bookings (place_id, booker_id, start_time, end_time, state) values (?, ?, ?, ?, ?)",
                rows));

        // The rows written here must be read by the application's own query in the same way.
        LocalDateTime probe = TODAY.plusDays(1).atTime(10, 0);
        assertEquals(booked, bookingRepository.findPlaceIdsWithOverlappingBooking(
                BookingState.CONFIRMED, probe, probe.plusHours(1)).size(), "booked places at a probe hour");

        long bookings = jdbc.queryForObject("select count(*) from bookings", Long.class);
        long accounts = jdbc.queryForObject("select count(*) from users", Long.class);
        append("## Data set\n\n- Places: " + places.size() + " (booked from 09:00 to 21:00: " + booked
                + ")\n- Accounts: " + accounts + " (synthetic members: " + MEMBERS + ")\n- Confirmed bookings: "
                + bookings + " over " + WINDOW_DAYS + " days from " + TODAY + "\n\n");

        logInLoadMembers();
    }

    // KAN-53: the members used by NFR-01 and NFR-02 log in once, CLIENTS at a time. BCrypt runs
    // here, once per member; this time is not part of the measured response times.
    private void logInLoadMembers() throws Exception {
        List<String> emails = memberEmails.subList(membersBookedPerDay, membersBookedPerDay + MIN_ANSWERS + 2 * CLIENTS);
        HttpResponse<String> csrf = client.send(HttpRequest.newBuilder(uri("/api/auth/csrf")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(204, csrf.statusCode(), "CSRF token");
        csrfToken = cookieValue(csrf, "XSRF-TOKEN");
        ExecutorService pool = Executors.newFixedThreadPool(CLIENTS);
        long begin = System.nanoTime();
        try {
            List<Future<?>> logins = new ArrayList<>();
            for (String email : emails) {
                logins.add(pool.submit(() -> {
                    String body = "{\"email\": \"" + email + "\", \"password\": \"" + UserSeedLoader.MEMBER_PASSWORD
                            + "\"}";
                    HttpResponse<String> response = client.send(HttpRequest.newBuilder(uri("/api/auth/login"))
                            .header("Content-Type", "application/json")
                            .header("Cookie", "XSRF-TOKEN=" + csrfToken)
                            .header("X-XSRF-TOKEN", csrfToken)
                            .POST(HttpRequest.BodyPublishers.ofString(body))
                            .timeout(Duration.ofSeconds(60))
                            .build(), HttpResponse.BodyHandlers.ofString());
                    assertEquals(200, response.statusCode(), "login of " + email);
                    sessionCookies.put(email, cookieValue(response, "JSESSIONID"));
                    return null;
                }));
            }
            for (Future<?> login : logins) {
                login.get(10, TimeUnit.MINUTES);
            }
        } finally {
            pool.shutdownNow();
        }
        double seconds = (System.nanoTime() - begin) / 1e9;
        append("## Login (not measured)\n\n- Each load test member logs in once with `POST /api/auth/login`"
                + " (one BCrypt check per member); the measured requests carry only the session cookie\n"
                + "- Logins: " + emails.size() + " in " + String.format(Locale.ROOT, "%.1f", seconds) + " s with "
                + CLIENTS + " clients\n\n");
    }

    // NFR-05 inspection on the full data set: no stored password that is not a BCrypt hash.
    @Test
    @Order(1)
    void nfr05NoStoredPasswordIsNotABcryptHash() throws IOException {
        long notBcrypt = jdbc.queryForObject("select count(*) from users where password_hash is null"
                + " or length(password_hash) <> 60"
                + " or substr(password_hash, 1, 4) not in ('$2a$', '$2b$', '$2y$')", Long.class);
        long accounts = jdbc.queryForObject("select count(*) from users", Long.class);
        append("## NFR-05 Stored passwords\n\n- Accounts inspected: " + accounts
                + "\n- Stored passwords that are not a BCrypt hash: " + notBcrypt + " (threshold: 0)\n- Result: "
                + (notBcrypt == 0 ? "met" : "NOT MET") + "\n\n");
        assertEquals(0, notBcrypt, "NFR-05: stored passwords that are not a BCrypt hash");
    }

    // NFR-02: one day of the window, a random start hour, all place types and both floors.
    @Test
    @Order(2)
    void nfr02FreePlaceSearchResponseTime() throws Exception {
        Random random = new Random(RANDOM_SEED + 2);
        List<HttpRequest> requests = new ArrayList<>();
        for (int i = 0; i < MIN_ANSWERS + 2 * CLIENTS; i++) {
            LocalDate date = TODAY.plusDays(1 + random.nextInt(WINDOW_DAYS - 1));
            int startHour = 8 + random.nextInt(22 - 8 - BOOKING_HOURS + 1);
            String query = String.format("date=%s&start=%02d:00&end=%02d:00", date, startHour,
                    startHour + BOOKING_HOURS);
            requests.add(authorized(HttpRequest.newBuilder(uri("/api/places/free?" + query)).GET(),
                    memberEmails.get(membersBookedPerDay + i % (MEMBERS - membersBookedPerDay))));
        }

        Measurement m = runLoad(requests::get);
        record("NFR-02", "NFR-02 Free place search response time", "GET /api/places/free", m,
                "Each request: one day of the window (tomorrow to day 13), random start hour 08-20, 2 hours,"
                        + " no type or floor filter.");

        assertTrue(m.answers() >= MIN_ANSWERS, "answered requests");
        assertEquals(Map.of(200, m.answers()), m.statuses(), "NFR-02: every search is answered with 200");
        assertEquals(0, m.serverErrors(), "NFR-02: HTTP 5xx");
    }

    // NFR-01: about half of the requests target a free slot (accepted, 201) and half a booked
    // slot (rejected with OVERLAP, 400). Every request is sent by a different member.
    @Test
    @Order(3)
    void nfr01BookingResponseTime() throws Exception {
        Random random = new Random(RANDOM_SEED + 1);
        List<LocalDateTime[]> freeSlots = new ArrayList<>();
        List<Long> freeSlotPlaces = new ArrayList<>();
        for (Long place : freePlaces) {
            for (int day = 1; day < WINDOW_DAYS; day++) {
                for (int startHour : SLOT_STARTS) {
                    LocalDateTime start = TODAY.plusDays(day).atTime(startHour, 0);
                    freeSlots.add(new LocalDateTime[] {start, start.plusHours(BOOKING_HOURS)});
                    freeSlotPlaces.add(place);
                }
            }
        }
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < freeSlots.size(); i++) {
            order.add(i);
        }
        Collections.shuffle(order, random);

        int total = MIN_ANSWERS + 2 * CLIENTS;
        assertTrue(total / 2 + 1 <= freeSlots.size(), "enough free slots for the accepted half");
        assertTrue(total <= MEMBERS - membersBookedPerDay, "one member per request");
        List<HttpRequest> requests = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            long place;
            LocalDateTime start;
            if (i % 2 == 0) {
                int slot = order.get(i / 2);
                place = freeSlotPlaces.get(slot);
                start = freeSlots.get(slot)[0];
            } else {
                place = bookedPlaces.get(random.nextInt(bookedPlaces.size()));
                start = TODAY.plusDays(1 + random.nextInt(WINDOW_DAYS - 1))
                        .atTime(SLOT_STARTS[random.nextInt(SLOT_STARTS.length)], 0);
            }
            String body = "{\"placeId\": " + place + ", \"start\": \"" + start + ":00\", \"end\": \""
                    + start.plusHours(BOOKING_HOURS) + ":00\"}";
            requests.add(authorized(HttpRequest.newBuilder(uri("/api/bookings"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body)), memberEmails.get(membersBookedPerDay + i)));
        }

        Measurement m = runLoad(requests::get);
        record("NFR-01", "NFR-01 Booking response time", "POST /api/bookings", m,
                "Even requests: a free slot (expected 201); odd requests: a booked slot (expected 400 OVERLAP)."
                        + " The daily limit rule is not implemented yet, so rejections are overlaps only.");

        assertTrue(m.answers() >= MIN_ANSWERS, "answered requests");
        assertEquals(0, m.serverErrors(), "NFR-01: HTTP 5xx");
        assertEquals(m.answers(), m.statuses().getOrDefault(201, 0) + m.statuses().getOrDefault(400, 0),
                "NFR-01: every request is accepted (201) or rejected (400): " + m.statuses());
    }

    // ── Load client ─────────────────────────────────────────────────────────────

    record Measurement(int answers, long p50Ms, long p95Ms, long maxMs, int serverErrors,
            Map<Integer, Integer> statuses, double seconds) {
    }

    private record Answer(int status, long nanos) {
    }

    // CLIENTS threads send requests one after another, without pause, until at least
    // MIN_ANSWERS are answered. Request n is requestFor.apply(n).
    private Measurement runLoad(IntFunction<HttpRequest> requestFor) throws Exception {
        AtomicInteger next = new AtomicInteger();
        AtomicInteger answered = new AtomicInteger();
        ConcurrentLinkedQueue<Answer> answers = new ConcurrentLinkedQueue<>();
        ExecutorService pool = Executors.newFixedThreadPool(CLIENTS);
        long begin = System.nanoTime();
        try {
            List<Future<?>> clients = new ArrayList<>();
            for (int c = 0; c < CLIENTS; c++) {
                clients.add(pool.submit(() -> {
                    while (answered.get() < MIN_ANSWERS) {
                        HttpRequest request = requestFor.apply(next.getAndIncrement());
                        long t0 = System.nanoTime();
                        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                        answers.add(new Answer(response.statusCode(), System.nanoTime() - t0));
                        answered.incrementAndGet();
                    }
                    return null;
                }));
            }
            for (Future<?> c : clients) {
                c.get(10, TimeUnit.MINUTES);
            }
        } finally {
            pool.shutdownNow();
        }
        double seconds = (System.nanoTime() - begin) / 1e9;

        long[] ms = answers.stream().mapToLong(a -> TimeUnit.NANOSECONDS.toMillis(a.nanos())).sorted().toArray();
        Map<Integer, Integer> statuses = new TreeMap<>();
        int serverErrors = 0;
        for (Answer a : answers) {
            statuses.merge(a.status(), 1, Integer::sum);
            if (a.status() >= 500) {
                serverErrors++;
            }
        }
        return new Measurement(ms.length, percentile(ms, 50), percentile(ms, 95), ms[ms.length - 1],
                serverErrors, statuses, seconds);
    }

    // Nearest-rank percentile.
    private static long percentile(long[] sorted, int p) {
        int rank = (int) Math.ceil(p / 100.0 * sorted.length);
        return sorted[Math.max(0, rank - 1)];
    }

    // KAN-53: the request carries the member's session cookie and the CSRF token, not the password.
    private HttpRequest authorized(HttpRequest.Builder builder, String email) {
        return builder.header("Cookie", "JSESSIONID=" + sessionCookies.get(email) + "; XSRF-TOKEN=" + csrfToken)
                .header("X-XSRF-TOKEN", csrfToken)
                .timeout(Duration.ofSeconds(60))
                .build();
    }

    // Value of a cookie the response sets ("Set-Cookie: NAME=value; Path=/; ...").
    private static String cookieValue(HttpResponse<String> response, String name) {
        return response.headers().allValues("Set-Cookie").stream()
                .filter(c -> c.startsWith(name + "="))
                .map(c -> c.substring(name.length() + 1).split(";", 2)[0])
                .findFirst().orElseThrow(() -> new AssertionError("no " + name + " cookie"));
    }

    private URI uri(String pathAndQuery) {
        return URI.create("http://localhost:" + environment.getProperty("local.server.port") + pathAndQuery);
    }

    // ── Results ─────────────────────────────────────────────────────────────────

    private void record(String id, String nfr, String endpoint, Measurement m, String workload) throws IOException {
        boolean met = m.p95Ms() <= P95_LIMIT_MS && m.serverErrors() == 0;
        append("## " + nfr + "\n\n"
                + "- Endpoint: `" + endpoint + "`\n"
                + "- Workload: " + CLIENTS + " concurrent clients without pause until at least " + MIN_ANSWERS
                + " answers. " + workload + "\n"
                + "- Answered: " + m.answers() + " in " + String.format(Locale.ROOT, "%.1f", m.seconds()) + " s ("
                + String.format(Locale.ROOT, "%.1f", m.answers() / m.seconds()) + " requests/s); statuses: "
                + m.statuses() + "\n"
                + "- Response time: p50 " + m.p50Ms() + " ms, **p95 " + m.p95Ms() + " ms**, max " + m.maxMs() + " ms\n"
                + "- HTTP 5xx: " + m.serverErrors() + "\n"
                + "- Threshold: p95 <= " + P95_LIMIT_MS + " ms and 0 % HTTP 5xx\n"
                + "- Result: " + (met ? "met" : "NOT MET") + "\n"
                + (met ? "" : "- **Warning:** threshold missed; does not fail the build until the login is fixed"
                        + " (KAN-53, D-12)\n")
                + "\n");
        if (!met) {
            // GitHub Actions workflow command: shown as a warning annotation on the run and the pull request.
            System.out.println("::warning title=" + id + " threshold not met (KAN-43, D-12)::" + id + " p95 "
                    + m.p95Ms() + " ms > " + P95_LIMIT_MS + " ms; " + m.serverErrors() + " HTTP 5xx");
        }
    }

    // Root cause check (KAN-43, first CI run missed NFR-01 and NFR-02): with HTTP Basic every
    // request verified a BCrypt hash, so the time of one verification bounded the throughput:
    // at most CPUs x 1000 / (ms per verification) requests/s (D-12). Kept after KAN-53 to compare.
    private String authenticationCost(String hash) {
        int warmUp = 5;
        int runs = 20;
        long[] ms = new long[runs];
        for (int i = 0; i < warmUp + runs; i++) {
            long t0 = System.nanoTime();
            passwordEncoder.matches(UserSeedLoader.MEMBER_PASSWORD, hash);
            if (i >= warmUp) {
                ms[i - warmUp] = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - t0);
            }
        }
        Arrays.sort(ms);
        long median = Math.max(1, ms[runs / 2]);
        int cpus = Runtime.getRuntime().availableProcessors();
        return "## Authentication cost (root cause check)\n\n"
                + "- Before KAN-53 every request was authenticated with HTTP Basic, so every request verified one"
                + " BCrypt hash (D-12); since KAN-53 only the login does\n"
                + "- BCrypt cost factor: " + hash.substring(4, 6) + "\n"
                + "- One verification on this machine: median " + median + " ms (" + runs + " runs after " + warmUp
                + " warm-up runs)\n"
                + "- Upper bound from BCrypt alone with HTTP Basic: about " + cpus * 1000 / median + " requests/s (" + cpus
                + " CPUs x 1000 / " + median + " ms)\n\n";
    }

    private static String environmentLines() {
        String runner = System.getenv("GITHUB_ACTIONS") != null
                ? "GitHub Actions, " + System.getenv("RUNNER_OS") + " " + System.getenv("RUNNER_ARCH") + ", image "
                        + System.getenv("ImageOS") + " " + System.getenv("ImageVersion")
                : "local machine (not CI)";
        Runtime rt = Runtime.getRuntime();
        return "- Date: " + LocalDate.now(LIBRARY_ZONE) + "\n"
                + "- Runner: " + runner + "\n"
                + "- OS: " + System.getProperty("os.name") + " " + System.getProperty("os.version") + " ("
                + System.getProperty("os.arch") + ")\n"
                + "- CPUs available to the JVM: " + rt.availableProcessors() + "; max heap: "
                + rt.maxMemory() / (1024 * 1024) + " MB\n"
                + "- Java: " + System.getProperty("java.version") + "\n"
                + "- Application and load client on the same machine; database: SQLite file, pool size 5\n";
    }

    private void append(String text) throws IOException {
        text.lines().filter(line -> !line.isBlank()).forEach(line -> System.out.println("[NFR] " + line));
        Files.writeString(RESULTS, text, StandardCharsets.UTF_8, StandardOpenOption.CREATE,
                StandardOpenOption.APPEND);
        String summary = System.getenv("GITHUB_STEP_SUMMARY");
        if (summary != null) {
            Files.writeString(Path.of(summary), text, StandardCharsets.UTF_8, StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND);
        }
    }
}
