# Deployment

Jira: KAN-45, KAN-55, KAN-60, KAN-64, KAN-73, KAN-74 · Version: 0.11 · Date: 2026-12-30

The system runs on one machine with Docker Compose (proposal Section 10): an API container
and a web client container, with the SQLite database file in a Docker volume. How to run it
is in `README.md`, "Run with Docker Compose"; this document describes the setup and records
the deployments.

## 1. Setup

| Part | File | Content |
|------|------|---------|
| API image | `lms-back/Dockerfile` | Stage 1 builds the jar with the Maven wrapper on `eclipse-temurin:21-jdk` (tests run in CI, not in the image build); stage 2 runs it on `eclipse-temurin:21-jre` as the non-root user `app`, with `curl` for the health check |
| Web client image | `lms-front/Dockerfile`, `lms-front/nginx.conf` | Stage 1 builds the React app with Vite on `node:24-alpine`; stage 2 serves `dist/` with `nginx:stable-alpine`, forwards `/api/` to the `api` service and loads `index.html` for unknown paths |
| Compose file | `docker-compose.yml` | Services `api` (port 8080) and `web` (port 3000 → 80); named volume `db-data` mounted at `/data`; `web` starts when `api` is healthy |
| Health check | `docker-compose.yml`, `security/SecurityConfig.java` | `curl -fs http://localhost:8080/actuator/health` every 5 s; `/actuator/health` is the only actuator endpoint open without login (KAN-45 TDD cycle, `SecurityIntegrationTest`) |
| Restart check | `scripts/nfr06-restart-check.sh` | NFR-06: 100 bookings through the API, `docker compose down` and `up`, then compares places, accounts and bookings |
| CI | `.github/workflows/ci.yml`, job `docker` | On every pull request: builds both images, starts the system, runs the restart check, checks that the web client answers and forwards `/api`, then removes the test volume. Becomes a required check for `main` after the KAN-45 merge (team decision in the review, 2026-12-15) |

Configuration:

- Database: `SPRING_DATASOURCE_URL=jdbc:sqlite:/data/app.db` (set in the API image). All other
  settings come from `lms-back/src/main/resources/application.properties` (pool size 1 since
  KAN-73, `IMMEDIATE` transactions, AD-07).
- Seed data: on the first start with an empty volume, `PlaceSeedLoader` and `UserSeedLoader`
  add the 324 places and the 22 test accounts; later starts add nothing.
- Data is deleted only by `docker compose down -v` (removes the volume).

The restart check reads the bookings through the free place search: each booked place must be
missing from the free list of its hour before and after the restart. It was written before the
staff list of bookings `GET /api/bookings` existed (KAN-47); the check through the search still
holds.

## 2. Deployment records

Each deployment by a team member is recorded here: who, when, on which machine, how long
from `git clone` to a working web client, and every problem with its fix.

### 2.1 First test deployment (author)

| Date | Member | Machine (OS, CPU, memory, Docker version) | Steps followed | Time | Result |
|------|--------|-------------------------------------------|----------------|------|--------|
| 2026-12-15 | Taşkın | macOS 27.2.1, Apple M5, 16 GB; Docker Desktop with Docker Engine 29.10.2 and Compose v5.8.1 (10 CPUs and 7.7 GB for Docker) | README, "Run with Docker Compose", in a fresh clone of `KAN-45-docker-compose-deployment` (`4c4c044` and later) | 5 min 32 s (16:14:44 `git clone` → 16:20:16 checks done); first image build 157 s | Works: `api` healthy, health `UP`, web client on port 3000, `/api` forwarded (401 without login, 200 with a member account) |

Problems and fixes:

1. Right after installing Docker Desktop, `docker compose version` gave `zsh: command not found: docker`. Cause: Docker Desktop was installed for the user only and added `~/.docker/bin` to `~/.zprofile`, which a terminal opened before the installation does not read. Fix: open a new terminal window (or run `source ~/.zprofile`). The README now says this.
2. Docker Desktop had to be started once (licence screen) before the first command; until then the CLI could not reach the Docker engine. The README says to start it and wait for "Engine running".

The longest build steps were `apt-get install curl` in the API runtime image (124 s) and the Maven dependency download (118 s), which ran in parallel. A second `docker compose up -d --build` reuses the cached layers.

### 2.2 Independent deployment by another member (KAN-45 acceptance criterion 4)

The member follows only `README.md`, without help, on their own machine, and records the time
and every problem.

| Date | Member | Machine (OS, CPU, memory, Docker version) | Steps followed | Time | Result |
|------|--------|-------------------------------------------|----------------|------|--------|
| 2026-12-15 | Fevzi | Windows 11 Home (10.0.26300), Intel Core i5-13420H, 32 GB; Docker Desktop 4.86.0 with Docker 29.7.2 and Compose v5.3.1 (12 CPUs and 15.5 GB for Docker) | README, "Run with Docker Compose", in his own clone at `abbe37c` | `docker compose up -d --build`: about 10 s (Docker records: build started 19:50:31, web container up 19:50:39). Not a first-build time: the images were cached from the trial run below. The clone was made earlier, at 17:47, and is not included | Works: `api` healthy, web client opens at http://localhost:3000 without errors |

Problems: none in this run.

Note from the trial run before it (same machine, 2026-12-15): the first build was slow on a slow connection. Base images downloaded at about 0.4 MB/s, the Maven dependencies took 296 s, and `docker compose up -d --build` took 11 min 47 s, while the README said "a few minutes". Fix: the README now says the first build can take more than 10 minutes on a slow connection.

## 3. Checks in CI

| Date | Commit | Images built | Health | NFR-06 restart check | Web client and `/api` forwarding |
|------|--------|--------------|--------|----------------------|----------------------------------|
| 2026-12-15 | `4c4c044` | Yes (API and web client) | UP | Met: 100 of 100 bookings created; places 324 of 324, accounts 22 of 22, bookings 100 / 100 of 100 before / after, free lists 5 of 5 unchanged | Yes (`/` answers, `/api/places` forwarded: 401 without login) |

Job time: 1 min 25 s (GitHub Actions `ubuntu-latest`).

## 4. Releases

A version tag publishes the API and web client images from CI, so every release belongs to one
commit (`.github/workflows/release.yml`).

### 4.1 Pipeline

| Job | Runs when | Content |
|-----|-----------|---------|
| `checks` | A tag `v*` is pushed | Calls `ci.yml`: the same `backend`, `frontend` and `docker` jobs as on a pull request |
| `publish` | All three checks passed | Checks the tag, builds both images and pushes them to the GitHub Container Registry |
| `test-deploy` | The images are published | On a new runner, with only the compose file and the check script: starts the published images, compares their commit with the tag, checks health `UP` and one login (`scripts/release-check.sh`) |

Images: `ghcr.io/fevzibagriacik/library-study-room-api` and
`ghcr.io/fevzibagriacik/library-study-room-web`. Each one has two tags, the version (`0.1.0`)
and `sha-<commit>`, and the commit in the label `org.opencontainers.image.revision`. There is no
`latest` tag.

Rules:

- A final version (`v0.1.0`) must be on `main`. A test version (`v0.1.0-rc.1`) may be on a branch.
- A published version is never rebuilt from another commit; a fix gets a new version.
- A version counts as released only when `test-deploy` is also green, because the images are
  already published when that job starts.
- Credentials: the pipeline uses only the `GITHUB_TOKEN` that GitHub creates for each run. No
  registry password or token is stored in the repository. The passwords in `README.md` belong to
  synthetic test accounts and give no access to a real system.

### 4.2 Release procedure

1. Check that CI is green on `main`.
2. Create and push the tag: `git switch main`, `git pull`, `git tag -a v0.1.0 -m "Release v0.1.0"`,
   `git push origin v0.1.0`.
3. Wait until all jobs of the "Release" run are green (GitHub → Actions → Release).
4. Check who can download the images. The packages are private, like the repository: a download
   needs `docker login ghcr.io` with an account that has read access (Section 4.3). Making them public
   shows the images to everyone and cannot be undone, so the team decides it together before `v0.1.0`.
5. Record the release in Section 4.4.

### 4.3 Start a published version

Needs Docker and `docker-compose.release.yml`; nothing is built. Stop the development setup first
(`docker compose down`), because both use ports 8080 and 3000.

While the packages are private, run `docker login ghcr.io` once: the user name is the GitHub
account, the password is a personal access token (classic) with only the scope `read:packages`.
The token stays on that machine and is never committed.

```
# Windows PowerShell
$env:APP_VERSION = "0.1.0"
docker compose -f docker-compose.release.yml up -d

# Linux, macOS
export APP_VERSION=0.1.0
docker compose -f docker-compose.release.yml up -d
```

The web client is on http://localhost:3000. `docker compose -f docker-compose.release.yml down`
stops it and keeps its database (volume `library-release_db-data`, separate from the development
volume). To change the version, set `APP_VERSION` and run `up -d` again.

Apple Silicon (M1 and later): the images are built for `linux/amd64` only, and the pull fails with
`no matching manifest for linux/arm64`. Run `export DOCKER_DEFAULT_PLATFORM=linux/amd64` first;
Docker Desktop then emulates the images. They work, but start more slowly: the API of `v0.1.0`
needed about 40 s to become healthy on an M5 (Section 9). A build for both platforms would remove
the emulation; it is not part of the release pipeline yet.

### 4.4 Release records

| Version | Date | Commit | CI run | Result |
|---------|------|--------|--------|--------|
| `v0.1.0` | 2026-12-19 | `c626a89` (on `main`) | [50514765989](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/actions/runs/50514765989) | All five jobs passed: `checks / backend`, `checks / frontend`, `checks / docker`, `publish` and `test-deploy`. The images `library-study-room-api` and `library-study-room-web` were published as `0.1.0` and started in the pipeline |
| `v0.9.0` | 2026-12-21 | `7d0bfd3` (on `main`) | [50749823034](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/actions/runs/50749823034) | All five jobs passed. The images were published as `0.9.0` and started in the pipeline (feature freeze) |

The record of the final release `v1.0.0` (date, commit, release run and the attached archive) is on
its [release page](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/releases/tag/v1.0.0).

### 4.5 A failed check stops the packaging

| Date | Type | Tag and commit | CI run | Failed check | Result |
|------|------|----------------|--------|--------------|--------|
| 2026-12-18 | Controlled exercise (deliberate failure) | `v0.0.1-exercise.1`, `eb6b337` (not on `main`) | [50382463301](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/actions/runs/50382463301) | `backend`: a test that always fails | `checks / backend` failed, `checks / frontend` and `checks / docker` passed; `publish` and `test-deploy` were skipped, so no image was published |

## 5. Operational logs

KAN-60 (course guide Section 8). The API writes these lines to standard output; with Docker
Compose they are read with `docker compose logs api` (times in UTC, the container time zone).

| Event | Level | Example line | Code |
|-------|-------|--------------|------|
| A request is rejected with a reason code (HTTP 400 `{"reason"}`: bookings, cancellations, closures, closed days, warnings) | INFO | `Request rejected: POST /api/bookings reason=OVERLAP user=4` | `exception/BookingExceptionHandler.java` |
| A booking is cancelled by a member or by staff | INFO | `Booking cancelled: booking=5 user=4 by=MEMBER countsTowardLimit=true` | `BookingServiceImpl.cancel` |
| Staff close a place | INFO | `Place closed: place=S-001 from=2026-12-16T09:00 to=2026-12-16T12:00 user=1 affectedBookings=1` | `ClosureServiceImpl.close` |
| Staff enter a closed day | INFO | `Closed day entered: day=2026-12-17 user=1 cancelledBookings=1` | `ClosedDayServiceImpl.enter` |
| An unexpected error (HTTP 500) | ERROR | `Unexpected error: POST /api/bookings user=4 error=org.springframework.dao.InvalidDataAccessApiUsageException` | `logging/UnexpectedErrorLogger.java` |

Rules:

- A user appears only as the account number (`user=4`; `-` without a login), never as an email
  address or a name. The number comes from the login session
  (`logging/CurrentUser.java`).
- No line holds a password, a session id or a request body. A rejection logs the reason code,
  not its message, and an unexpected error logs the error class, not its message, because a
  message may name a person.
- A refused request (HTTP 403) is not logged as an unexpected error.
- Tests: `logging/OperationalLogIntegrationTest` (4 tests) and
  `logging/UnexpectedErrorLogIntegrationTest` (2 tests) check each line and that the captured
  output holds no email address, no password and no `JSESSIONID`.

Limitation: for an unexpected error, the web server (Tomcat) writes its own ERROR line after
ours, with the error message and the stack trace. Seen in Docker on 2026-12-19 with defect D-17
(`POST /api/bookings` with `{}`; fixed in KAN-73, the request now answers 400 `MISSING_PLACE`): the message was `The given id must not be null`, with no
personal data; the whole API log held no email address, password or `JSESSIONID`. A future error
message that contains personal data would appear in that line.

## 6. Backup and restore

The database is one SQLite file, `/data/app.db`, in the volume `db-data`. The scripts work on
the Docker Compose deployment; run them from the repository root or any other folder.

| Step | Command | What it does |
|------|---------|--------------|
| Back up | `bash scripts/backup-db.sh` | Stops the API, copies `/data/app.db` to `backups/app-YYYYMMDD-HHMMSS.db`, prints its SHA-256, starts the API and waits until it is healthy |
| Restore | `bash scripts/restore-db.sh backups/app-YYYYMMDD-HHMMSS.db` | Stops the API, saves the current database as `backups/pre-restore-YYYYMMDD-HHMMSS.db`, puts the backup in place (owner: the API user `app`), starts the API and waits until it is healthy |
| Check the procedure | `bash scripts/backup-restore-check.sh` (on a fresh volume) | Makes bookings, backs up, makes one more booking, deletes the volume on purpose, restores and compares the bookings |

Rules:

- The API is stopped during the copy, so no write is half done in the file. The web client shows
  errors while the API is stopped (about 6 s in the rehearsal below), and every user has to log in
  again afterwards, because sessions are kept in the API's memory (KAN-53).
- A restore loses everything written after the backup was made. The file it replaces is kept as
  `pre-restore-…`, so a wrong restore can be undone with the same script.
- Backups hold personal data (names, email addresses, password hashes). `backups/` is in
  `.gitignore`; backups are never committed or shared.
- Another folder: `BACKUP_DIR=/path bash scripts/backup-db.sh`. For the published images, set
  `COMPOSE_FILE=docker-compose.release.yml` and `APP_VERSION` first (Section 4.3). Tried in the
  rehearsal of Section 9: both scripts work unchanged with the published images.

### 6.1 Rehearsal

| Date | Who, machine | Command | Before the backup | Backup | After the loss | Restore | After the restore | Result |
|------|--------------|---------|-------------------|--------|----------------|---------|-------------------|--------|
| 2026-12-19 18:04 | Taşkın's Mac (Section 2.1), separate Compose project `kan60check` | `bash scripts/backup-restore-check.sh` on the branch `KAN-60-rehearse-deployment-recovery-and-rollback` | 8 bookings, 1 of them cancelled | 6 s; SHA-256 `5c4d7027…cd1e60fa` | `docker compose down -v` and `up`: 0 bookings | 7 s; the restored file has the same SHA-256 | 8 of 8 bookings unchanged (all fields of `GET /api/bookings?date=`); the booking made after the backup is missing, as expected | Met |

The first two runs stopped in the check script itself, not in the procedure: macOS bash 3.2 split
a JSON body written inside `$( … )`, and a member session ended with the API stop. Both are fixed
in the script.

## 7. Data compatibility

The schema is made by Hibernate from the entities (`spring.jpa.hibernate.ddl-auto=update`):

- A new version adds the tables and columns it needs to the existing file when it starts. It
  never deletes or renames a table or a column, and it does not change a column type.
- Replacing the image with an older one does not undo these changes: the older version starts on
  the newer schema. Extra tables and columns are left alone, but rows written by the newer version
  can hold values the older one does not know (for example a new enum value in `bookings.state`
  or `cancel_reason`, stored as text), and the older version is expected to fail when it reads them.
  From `v0.9.0` back to `v0.1.0` there is no such value: both versions have the same enum
  constants, and `v0.1.0` read the rows written by `v0.9.0` (Section 9). A failure with an
  unknown value was not tried.
- A new column on an existing table needs a database default, or the rows that already exist
  break the insert of an older version and the reading of a newer one. Example: `users.blocked`
  has `@ColumnDefault("false")` (KAN-49).

Therefore:

1. Back up the database (Section 6) right before every upgrade.
2. Upgrade by changing the image version only; check health, one login and the bookings.
3. Roll back by starting the older images **and** restoring the backup from step 1. Data written
   on the newer version is lost; it is recorded and, if needed, entered again by hand.

There is no migration tool (Flyway, Liquibase) in this version; the change log of the schema is
the Git history of the entity classes.

## 8. Failed deployment exercise (controlled)

**Controlled exercise:** the failure was caused on purpose, to check that the health check
detects a broken deployment and that the previous configuration can be restored. It is not an
incident.

Setup: a separate Compose project (`kan60fail`) on Taşkın's Mac, branch
`KAN-60-rehearse-deployment-recovery-and-rollback`. First a normal deployment and one booking
through the API; then the same deployment with an extra Compose file that points the database to
a folder that does not exist:

```
services:
  api:
    environment:
      SPRING_DATASOURCE_URL: jdbc:sqlite:/missing-folder/app.db
```

| Date | Step | Command | Observed | Time |
|------|------|---------|----------|------|
| 2026-12-19 18:07:02 | Broken deployment | `docker compose -f docker-compose.yml -f compose.broken.yml up -d --wait --wait-timeout 120` | Exit code 1, `dependency failed to start: container kan60fail-api-1 is unhealthy`; the API restarts again and again (`restart: unless-stopped`); `GET /actuator/health` gets no answer; the web client container from the earlier deployment still serves the page (200) but `/api` answers 502 | Detected after 7 s |
| | Cause in the log | `docker compose logs api` | `[SQLITE_CANTOPEN] Unable to open the database file` | – |
| 2026-12-19 18:07:14 | Repair | `docker compose up -d --wait` (the correct configuration) | Exit code 0, `api` healthy | 9 s |
| | Data | Staff `GET /api/bookings?date=2026-12-22` before and after | The same 1 booking, all fields equal; no data lost (the broken API never opened the real file) | – |

Lessons:

- `docker compose up --wait` is the deployment check: a non-zero exit code means the deployment
  failed. Without `--wait`, `up -d` returns at once and the failure shows only in
  `docker compose ps` (`Restarting`, `health: starting`).
- A running `web` container is not replaced when `api` fails, so the page still opens while the
  API is down. Users see errors only when they log in or search.

## 9. Upgrade and rollback rehearsal

From `v0.1.0` with data to `v0.9.0`, and back to `v0.1.0`, with the published images
(Section 4.3) and the procedure of Section 7.

Setup: Taşkın's Mac (macOS 27.3, Apple M5, 16 GB; Docker Engine 29.10.2, Compose v5.8.1), a
separate Compose project `kan60upg` with `docker-compose.release.yml` and the scripts of `main`
at `8dae79a`, so the development volume was not touched. The images are `linux/amd64` only, so
they ran under emulation with `DOCKER_DEFAULT_PLATFORM=linux/amd64` (Section 4.3). Both versions
were pulled first (4 min 41 s for the four images); the times below do not include the download.
Data on `v0.1.0`: 8 bookings through the API (4 seeded members, 2 days, 10:00–11:00), 1 of them
cancelled. "Bookings" means all fields of the staff list `GET /api/bookings?date=` for both days.
After every step: image revision label, health `UP`, one staff login and the web client (HTTP 200).

| Date | Step | Version | Time | Steps | Bookings before / after | Data lost | Result |
|------|------|---------|------|-------|-------------------------|-----------|--------|
| 2026-12-22 22:27:33 | Backup (Section 7, step 1) | `v0.1.0` | 38 s | `bash scripts/backup-db.sh` with `COMPOSE_FILE=docker-compose.release.yml` | 8 / 8 | None | SHA-256 `2e540bc9…b16952a7` |
| 2026-12-22 22:28:11 | Upgrade (step 2) | `v0.1.0` → `v0.9.0` | 38 s | 1: `APP_VERSION=0.9.0`, `docker compose up -d --wait` | 8 / 8, all fields equal | None | **Met.** Revision `7d0bfd3`, health `UP`, login and web client work; the booking list has no new fields |
| 2026-12-22 22:28:51 – 22:30:08 | Rollback (step 3) | `v0.9.0` → `v0.1.0` | 75 s (38 s images, 37 s restore) | 2: `APP_VERSION=0.1.0`, `docker compose up -d --wait`; `bash scripts/restore-db.sh backups/app-20261222-222733.db` | 9 / 8 | 1 booking made on `v0.9.0`, as expected (Section 7) | **Met.** Revision `c626a89`; the 8 bookings are byte-identical to those before the upgrade; the restored file has the SHA-256 of the backup |

Observed:

- The upgrade changed the schema as Section 7 says: the backup has the tables `bookings`,
  `booking_participants`, `places` and `users`; the file that the restore replaced (kept as
  `pre-restore-…`) also has `closed_days`, `closures`, `messages` and `warnings`, and the column
  `users.blocked`. After the restore the old schema is back.
- Between the two rollback steps `v0.1.0` ran on the `v0.9.0` database without a restore: it
  became healthy, logged in and listed all 9 bookings, including the one written by `v0.9.0`. It
  did not fail because the two versions store the same values: `BookingState` and `CancelReason`
  have the same constants in both. This is why a rollback needs the restore anyway: without it,
  data that `v0.1.0` cannot manage (closures, closed days, blocks) stays in the file unseen.
- Every stop of the API ends all sessions (KAN-53): users log in again after each step.
- Afterwards the project was removed with `docker compose down -v` and the test backups deleted.
- The commands were run by Claude on Taşkın's Mac (`docs/09-ai-usage-log.md`).

## 10. Independent setup of v0.9.0

A member who did not build the Docker setup installs `v0.9.0` with `README.md` only, without
help, and records the time, every problem and what was changed because of it.

| Date | Member | Machine (OS, CPU, memory, Docker version) | Steps followed | Time | Problems | Improvements |
|------|--------|-------------------------------------------|----------------|------|----------|--------------|
| 2026-12-23 | Hasan | Windows 11 Pro (10.0.26300), Intel Core i7-1165G7, 16 GB; Docker 29.10.2, Compose v5.8.1, WSL 3.0.5.0 | `git clone --branch v0.9.0`, then README, "Run with Docker Compose": `docker compose up -d --build` | About 3 min from `git clone` to the working system (11:26 → 11:29; image build 140 s). Before that, about 21 min for installing Docker Desktop and repairing WSL (11:05 → 11:26) | 3 (below) | README: note for Windows on "Virtual Machine Platform" and `wsl --update` |

Result: works. `api` healthy, the web client opened at http://localhost:3000, login with a member
test account, 324 free places listed.

Help used: Hasan had help from an AI assistant for the Docker installation, the WSL problems and
the commands. The setup was therefore done by a member who did not build the Docker setup, but
not with `README.md` only.

Problems and fixes:

1. Docker Desktop reported "Virtual Machine Platform is not enabled". Fix: turned the Windows
   feature on in PowerShell as administrator and restarted the computer. Not in the README of
   `v0.9.0`; added now.
2. Docker Desktop reported "WSL is unresponsive". `wsl --update` said that the WSL installation
   appears to be corrupted (`REGDB_E_CLASSNOTREG`) and repaired it. Not in the README of `v0.9.0`;
   added now.
3. A terminal opened before the Docker installation did not find the `docker` command. Fix: a new
   terminal. The README already says this (Section 2.1).

## 11. Change history

| Version | Date | Change | Jira |
|---------|------|--------|------|
| 0.1 | 2026-12-15 | Setup, health check, restart check, CI job; deployment records prepared | KAN-45 |
| 0.2 | 2026-12-15 | First test deployment (Taşkın) and the first CI check recorded; README note on a new terminal after installing Docker Desktop | KAN-45 |
| 0.3 | 2026-12-15 | Independent deployment by Fevzi (Windows) recorded; README notes on starting Docker Desktop and on the first build time | KAN-45 |
| 0.4 | 2026-12-15 | §2.2: Fevzi's deployment from his own clone (review of KAN-45); the earlier trial run kept as a note on the first build time; `docker` becomes a required check after the merge | KAN-45 |
| 0.5 | 2026-12-18 | Section 4: release pipeline, procedure, start of a published version, release records; the change history is now Section 5 | KAN-55 |
| 0.6 | 2026-12-19 | Sections 5–10: operational logs, backup and restore with its rehearsal, data compatibility, controlled failed deployment exercise; upgrade/rollback and independent setup tables prepared; the change history is now Section 11 | KAN-60 |
| 0.7 | 2026-12-19 | §4.4: release `v0.1.0` recorded; §4.5: controlled exercise `v0.0.1-exercise.1` recorded | KAN-55 |
| 0.8 | 2026-12-21 | §1: the sentence "there is no endpoint that lists bookings" replaced (the staff list exists since KAN-47; the restart check still reads the bookings through the free place search) | KAN-64 |
| 0.9 | 2026-12-22 | Section 9: upgrade `v0.1.0` → `v0.9.0` and rollback rehearsed with the published images; §4.3: note on Apple Silicon; §6 and §7: the backup scripts with the published images and an older version on a newer schema were tried; Section 10: independent setup of `v0.9.0` by Hasan (Windows) recorded, README note on Virtual Machine Platform and WSL. (0.8 is used by KAN-64.) | KAN-60 |
| 0.10 | 2026-12-23 | §1: pool size 1 (KAN-73, D-18); §5: D-17 is fixed | KAN-73 |
| 0.11 | 2026-12-30 | §4.4: release `v0.9.0` recorded; the record of `v1.0.0` is on its release page | KAN-74 |
