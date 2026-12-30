# Library Study Room Reservation System

Software Engineering Semester Project (2026 Fall), Topic 1: Study Room and Laboratory
Reservation. A web application where library members book study places and library staff
manage places, closures and member blocks. The client is a simulated Library Manager
(role-played by a team member); see `docs/04-client-reviews.md`.

## Current state

State on 2026-12-30: final release [`v1.0.0`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/releases/tag/v1.0.0); its tag, commit, release run and
archive are on the release page and in `docs/07-evidence-index.md`. The feature freeze was
`v0.9.0` (tag on commit `7d0bfd3`; the release workflow published its images and started them on
a clean runner).

- **Implemented:** every function of the SRS (`docs/02-srs.md`, Section 12): free place search,
  bookings with all 13 checks, group bookings, cancellation, the daily limits (3 hours and 2
  bookings per day, CR-11), maintenance closures with relocation, closed days, warnings and
  blocks, the usage report, the message box, login with roles. Acceptance scenarios S-01 … S-05
  and Q-17 run as automated tests (KAN-59).
- **Floor plan view** of the search page (REQ-U-01, KAN-72): counters and both floors (02),
  the plan of each floor (02b, 02c) with booking from the plan; built after `v0.9.0`; in
  `v1.0.0`.
- **Non-functional requirements** (final checks on `v0.9.0`, KAN-61, SRS Section 7): NFR-01,
  NFR-02, NFR-03, NFR-05 and NFR-06 are met. NFR-04 (group booking on a phone) is not met: in
  the repeat on the participants' own phones 2 of 3 completed the task; the problems seen are
  in `docs/10-ui-design.md` Section 9.1 and wait for a team decision.
- **Known limitations:** sessions are kept in memory, so every user logs in again after the API
  restarts (decision AD-06). The defects deferred on 2026-12-20 (D-17, D-18, D-20) are fixed in
  KAN-73 (`docs/06-tdd-defect-log.md`); no defect is open.

## Team

| Member | GitHub |
|--------|--------|
| Fevzi  | @fevzibagriacik |
| Hasan  | @Cehang17       |
| Serhat | @SlainST        |
| Ömer   | @Omergezici     |
| Taşkın | @taskinkus27    |

## Method

Kanban with XP engineering practices: WIP limits (Ready 5, In Progress 4, Review 2),
test-driven development for business rules, review of every pull request and continuous
integration. The rules are in `docs/00-working-agreement.md`.

- Jira board: https://fevzibagriacik1905.atlassian.net/jira/software/projects/KAN/boards/2
- CI (GitHub Actions): https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/actions

## Repository structure

| Folder | Content |
|--------|---------|
| `lms-back/` | Backend: Java 21, Spring Boot 4, Maven, SQLite; tests in `src/test/java` |
| `lms-front/` | Frontend: React 19 + Vite, served by nginx in the Docker image |
| `docs/` | Project documents (see the file map below) |
| `scripts/` | Restart check (NFR-06), backup and restore, release check |
| `docker-compose.yml` | Builds and starts the system from the source (API and web client) |
| `docker-compose.release.yml` | Starts the published images of one version (`APP_VERSION`) |
| `.github/` | Workflows `ci.yml` and `release.yml`, pull request template |

## How to run

Get the code:

```
git clone https://github.com/fevzibagriacik/swe-project-library-study-room-reservation.git
cd swe-project-library-study-room-reservation
```

### Run with Docker Compose (recommended for a test deployment)

Requires Docker Desktop (Windows, macOS) or Docker Engine with the Compose plugin (Linux),
and nothing else: no JDK and no Node.js. Start Docker Desktop (Windows: Start menu → "Docker Desktop";
macOS: Applications → "Docker") and wait until it shows "Engine running". If the terminal then says `command not found: docker`, open a new terminal
window (the installer adds `docker` to the path of new terminals only).

Windows: if Docker Desktop says "Virtual Machine Platform is not enabled", turn on the Windows feature
"Virtual Machine Platform" as administrator and restart the computer. If it says "WSL is unresponsive",
run `wsl --update`, which also repairs a damaged WSL installation.

Then, in the repository root:

```
docker compose up -d --build
```

The first build downloads the base images and dependencies and takes a few minutes (more than
10 minutes on a slow connection); later builds reuse them. Then:

| What | Address |
|------|---------|
| Web client | http://localhost:3000 |
| API | http://localhost:8080 (log in with a test account below) |
| API health (no login) | http://localhost:8080/actuator/health → `"status":"UP"` |

Useful commands:

| Command | Effect |
|---------|--------|
| `docker compose ps` | Shows both containers; `api` is `healthy` when it is ready |
| `docker compose logs -f api` | Follows the API log (Ctrl+C to stop following) |
| `docker compose down` | Stops the system; the database is kept |
| `docker compose up -d` | Starts it again with the same data |
| `docker compose down -v` | Stops the system and **deletes the database** (fresh seed data on the next start) |
| `bash scripts/backup-db.sh` | Backs up the database to `backups/` (the API stops for a few seconds) |
| `bash scripts/restore-db.sh backups/<file>.db` | Restores a backup; everything written after it is lost (the replaced file is kept in `backups/`) |

The SQLite database file is kept in the Docker volume `db-data` (`/data/app.db` in the API
container), so bookings, places and accounts survive `down` and `up` (NFR-06). To check this,
run `bash scripts/nfr06-restart-check.sh` on a fresh volume (needs `curl` and `jq`); CI runs
the same check on every pull request. Ports 8080 and 3000 must be free; deployment notes and
known problems are in `docs/12-deployment.md`. Before an upgrade, back up the database:
replacing the images with an older version does not undo the database changes of the newer one
(`docs/12-deployment.md`, Section 7).

### Run for development

Backend (requires JDK 21), starts on http://localhost:8080:

```
cd lms-back
./mvnw spring-boot:run      # Windows: mvnw.cmd spring-boot:run
./mvnw verify               # run tests, create the JaCoCo report, and enforce >= 80% core coverage
```

`./mvnw verify` enforces at least 80% line coverage (DEV-05) on the core business logic packages (`rules` and `service`) via `jacoco-maven-plugin`; non-core packages (`config`, `controller`, `dto`, `entity`, `exception`, `mapper`, `repository`, `security`, `seed`, and `LmsBackApplication`) are excluded from the threshold check.

The backend uses SQLite (`lms-back/data/app.db`), created on the first start and not committed to Git. On startup, `PlaceSeedLoader` loads the 324 synthetic places (288 seats, 20 individual rooms, 16 group rooms; total capacity 384) when the `places` table is empty; restarting the backend does not duplicate rows. UserSeedLoader adds the 22 synthetic test accounts below when they are missing.

### Resetting the synthetic seed data

1. Stop the running backend application.
2. Delete `lms-back/data/app.db` (`Remove-Item lms-back/data/app.db` on Windows, `rm -f lms-back/data/app.db` on Linux/macOS).
3. Start the backend again (`./mvnw spring-boot:run` or `mvnw.cmd spring-boot:run`). Hibernate recreates the schema, PlaceSeedLoader inserts all 324 places and UserSeedLoader the 22 test accounts.

### Login and test accounts

Every request needs a login, except Spring's error page and `/actuator/health` (REQ-S-23; the health status is open for the Docker Compose health check, KAN-45). The password is sent once, to `POST /api/auth/login`; the login is then kept in the server session (cookie `JSESSIONID`), and every POST also needs the CSRF token from the `XSRF-TOKEN` cookie in the `X-XSRF-TOKEN` header (KAN-53, decision AD-06). With curl: `curl -c jar -b jar http://localhost:8080/api/auth/csrf`, then `curl -c jar -b jar -H "X-XSRF-TOKEN: <token from jar>" -H 'Content-Type: application/json' -d '{"email":"ayse.yilmaz@library.test","password":"member123"}' http://localhost:8080/api/auth/login`, then for example `curl -b jar http://localhost:8080/api/places`. `GET /api/auth/me` returns the account of the current session; `POST /api/auth/logout` ends it. HTTP Basic is not accepted. The session cookie is not marked `Secure`, so phones can use the app over plain `http://` on the local network; behind HTTPS set `SERVER_SERVLET_SESSION_COOKIE_SECURE=true`. Without a login the API answers 401; a member calling a staff function gets 403. Passwords are stored only as BCrypt hashes (NFR-05).

If your `lms-back/data/app.db` was created before KAN-34, delete it once (see "Resetting the synthetic seed data") so the `users` table gets the new `password_hash` and `role` columns.

All accounts are synthetic (no real person and no team member). Staff password: `staff123`. Member password: `member123`.

| Email | Name | Role |
|-------|------|------|
| `manager@library.test` | Library Manager (the client's staff account) | STAFF |
| `staff@library.test` | Tolga Uçar | STAFF |
| `ayse.yilmaz@library.test` | Ayşe Yılmaz | MEMBER |
| `ali.demir@library.test` | Ali Demir | MEMBER |
| `zeynep.kaya@library.test` | Zeynep Kaya | MEMBER |
| `emre.celik@library.test` | Emre Çelik | MEMBER |
| `elif.sahin@library.test` | Elif Şahin | MEMBER |
| `burak.yildiz@library.test` | Burak Yıldız | MEMBER |
| `merve.aydin@library.test` | Merve Aydın | MEMBER |
| `can.ozturk@library.test` | Can Öztürk | MEMBER |
| `deniz.dogan@library.test` | Deniz Doğan | MEMBER |
| `ece.kilic@library.test` | Ece Kılıç | MEMBER |
| `kerem.aslan@library.test` | Kerem Aslan | MEMBER |
| `buse.cetin@library.test` | Buse Çetin | MEMBER |
| `oguz.kara@library.test` | Oğuz Kara | MEMBER |
| `irem.koc@library.test` | İrem Koç | MEMBER |
| `mert.kurt@library.test` | Mert Kurt | MEMBER |
| `gizem.ozdemir@library.test` | Gizem Özdemir | MEMBER |
| `baris.polat@library.test` | Barış Polat | MEMBER |
| `ceren.erdogan@library.test` | Ceren Erdoğan | MEMBER |
| `umut.simsek@library.test` | Umut Şimşek | MEMBER |
| `nazli.yavuz@library.test` | Nazlı Yavuz | MEMBER |

Integration tests use their own SQLite files under `lms-back/target/` (the default `target/test.db` is set in `lms-back/src/test/resources/application.properties`; most test classes set their own file, for example `target/test-booking.db`), so running tests leaves `lms-back/data/app.db` untouched.

Frontend (requires Node.js 20.19+ or 22.12+), starts on http://localhost:5173:

```
cd lms-front
npm install
npm run dev
```

In development, requests to `/api` are forwarded to the backend by the Vite proxy.

## Docs file map

| File | Content | Status |
|------|---------|--------|
| `docs/00-working-agreement.md` | Team working agreement, Definition of Done | available |
| `docs/01-proposal.md` | Project proposal | available |
| `docs/02-srs.md` | Software requirements specification with traceability (Section 12) | available, v1.33 |
| `docs/03-uml.md` | UML models and architecture decisions | available, v1.5 |
| `docs/04-client-reviews.md` | Client profile, interviews, scenario analysis, client feedback | available |
| `docs/05-process-metrics.md` | Weekly flow metrics | available |
| `docs/06-tdd-defect-log.md` | TDD cycles, defect log and defect analysis | available |
| `docs/07-evidence-index.md` | Evidence index | available |
| `docs/08-change-and-risk-log.md` | Change log, risk register, deferred features | available |
| [`docs/09-ai-usage-log.md`](docs/09-ai-usage-log.md) | AI usage log | available |
| `docs/10-ui-design.md` | UI design and wireframes (`docs/ui/`) | available |
| `docs/11-progress-report.md` | Integrated progress report | draft |
| `docs/12-deployment.md` | Docker Compose deployment, releases and deployment records | available |
| `docs/13-final-report.md` | Final report | available, v1.1 |
| `docs/13-final-report.pdf` | Final report as PDF, made from the same text | available, v1.1 |
| `docs/figures/` | Figures of the final report: charts from the Jira and CI data, screenshots of the product (`screens/`) | available |
| `docs/14-quick-start.md` | Quick-start guide for members and staff | available, v1.1 |
| `docs/15-demo-plan.md` | Demonstration plan and preparation for the individual defense | draft |
| `docs/evidence/jira/` | Jira export: items and status history (CSV) | available |
| `docs/meetings/` | Meeting notes | available |
| `docs/uml/` | Source and export of the use case diagram | available |

## How the tools work together

| Step | Tool | What links it to the other steps |
|------|------|----------------------------------|
| Work item | Jira (board above) | The key, for example `KAN-64`; acceptance criteria and the owner are on the card |
| Branch | Git, GitHub | The branch name starts with the key (`KAN-64-…`); Jira shows the branch and the pull request on the card (*Development*) |
| Commits | Git | Every message starts with the key, for example `[KAN-48] Red: …`; TDD cycles are kept as Red, Green and Refactor commits (`docs/06-tdd-defect-log.md`) |
| Pull request | GitHub | The title comes from the branch name; the description follows `.github/pull_request_template.md` (acceptance criteria, tests, Definition of Done); one approval by another member; merged with "Create a merge commit" |
| CI run | GitHub Actions, `ci.yml` | Runs on every pull request and every push to `main`: `backend` (`./mvnw -B verify`: all tests, JaCoCo 80 % check, NFR-01, NFR-02, NFR-05), `frontend` (`npm ci`, lint, build), `docker` (images, start, NFR-06 restart check). All three are required for a merge into `main` |
| Image | GitHub Actions, `release.yml`; GitHub Container Registry | A tag `vX.Y.Z` on `main` runs the same three checks, builds `ghcr.io/fevzibagriacik/library-study-room-api` and `…/library-study-room-web` with the version and the commit as labels, publishes them and starts them on a clean runner (`scripts/release-check.sh`) |
| Release | Git tag, `docs/12-deployment.md` | The tag names the release revision; the deployment records and the upgrade and rollback steps are in `docs/12-deployment.md` |

## External libraries and licences

Versions as resolved for `main` on 2026-12-21 (Spring Boot 4.2.0 manages the Java versions; the
frontend versions are in `lms-front/package-lock.json`). Licences as declared by each project.

| Library | Version | Used for | Licence |
|---------|---------|----------|---------|
| Spring Boot (web MVC, data JPA, security, actuator) | 4.2.0 | Backend framework | Apache-2.0 |
| Spring Framework / Spring Security | 7.1.0 / 7.2.0 | Part of Spring Boot | Apache-2.0 |
| Hibernate ORM with `hibernate-community-dialects` | 7.4.15.Final | JPA and the SQLite dialect | Apache-2.0 |
| SQLite JDBC (`org.xerial:sqlite-jdbc`) | 3.53.4.0 | Database driver | Apache-2.0 |
| HikariCP | 7.1.0 | Connection pool | Apache-2.0 |
| Jackson | 3.1.8 | JSON | Apache-2.0 |
| Apache Tomcat (embedded) | 11.0.27 | Web server of the API | Apache-2.0 |
| Logback | 1.6.6 | Logging | EPL-2.0 or LGPL-2.1 |
| Lombok | 1.18.48 | Generated getters and constructors (build time only) | MIT |
| JUnit Jupiter | 6.1.3 | Tests | EPL-2.0 |
| Mockito | 5.24.0 | Tests | MIT |
| AssertJ | 3.27.7 | Tests | Apache-2.0 |
| JaCoCo Maven plugin | 0.8.16 | Coverage check (DEV-05) | EPL-2.0 |
| React, React DOM | 19.3.1 | Web client (the only libraries in the built web client, with `scheduler` 0.28.0) | MIT |
| Vite, `@vitejs/plugin-react` | 8.4.1, 6.3.1 | Build of the web client | MIT |
| ESLint and its plugins | 10.16.0 | Lint (build time only) | MIT |

The 172 packages of `lms-front/package-lock.json` are build and lint tools apart from the three
above; their licences are MIT, ISC, Apache-2.0, BSD-2-Clause, BSD-3-Clause, BlueOak-1.0.0,
MPL-2.0 (`lightningcss`, used by Vite) and CC-BY-4.0 (`caniuse-lite`, browser data); none of them
is shipped in the image. Base images of the Dockerfiles: `eclipse-temurin:21-jdk` and `21-jre`,
`node:24-alpine` (build only), `nginx:stable-alpine`. All test data are synthetic.

## Contribution rules

- Every change goes through a pull request; nobody pushes directly to `main`.
- Branch names and commit messages start with the Jira key (for example
  `[KAN-17] Add pull request template`); the pull request title is the one GitHub creates
  from the branch name (DEV-04).
- `main` requires one approval from another member and the passing CI checks `backend`,
  `frontend` and `docker`.
- Pull requests are merged with "Create a merge commit".
