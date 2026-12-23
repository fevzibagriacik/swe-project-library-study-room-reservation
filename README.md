# Library Study Room Reservation System

Software Engineering Semester Project (2026 Fall), Topic 1: Study Room and Laboratory
Reservation. A web application where library members book study places and library staff
manage places, closures and member blocks. The client is a simulated Library Manager
(role-played by a team member); see `docs/04-client-reviews.md`.

Current state: backend and frontend skeletons with CI; booking features are in progress.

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
| `lms-back/` | Backend: Java 21, Spring Boot, Maven, SQLite |
| `lms-front/` | Frontend: React + Vite |
| `docs/` | Project documents (see the file map below) |
| `.github/` | CI workflow and pull request template |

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
Integration tests use separate SQLite databases under `lms-back/target/` (`target/test.db` , `target/test-api.db` , `target/test-booking.db` , `target/test-security.db` and `target/test-users.db`) configured in `lms-back/src/test/resources/application.properties`, so running tests leaves `lms-back/data/app.db` untouched.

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
| `docs/00-working-agreement.md` | Team working agreement | available |
| `docs/01-proposal.md` | Project proposal | available |
| `docs/02-srs.md` | Software requirements specification | planned |
| `docs/03-uml.md` | UML models | planned |
| `docs/04-client-reviews.md` | Client profile, interviews, scenario analysis | available |
| `docs/05-process-metrics.md` | Weekly flow metrics | available |
| `docs/06-tdd-defect-log.md` | TDD cycles and defect log | planned |
| `docs/07-evidence-index.md` | Evidence index | planned |
| `docs/08-change-and-risk-log.md` | Change log and risk register | available |
| `docs/09-ai-usage-log.md` | AI usage log (added at the end of the project) | planned |
| `docs/10-ui-design.md` | UI design and wireframes | planned |
| `docs/12-deployment.md` | Docker Compose deployment and deployment records | available |
| `docs/meetings/` | Meeting notes | available |

## Contribution rules

- Every change goes through a pull request; nobody pushes directly to `main`.
- Branch names, commit messages and pull request titles start with the Jira key
  (for example `[KAN-17] Add pull request template`).
- `main` requires one approval from another member and passing CI checks
  (`backend`, `frontend`).
- Pull requests are merged with "Create a merge commit".
