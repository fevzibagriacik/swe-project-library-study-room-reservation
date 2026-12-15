# Deployment

Jira: KAN-45 · Version: 0.3 · Date: 2026-12-15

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
| CI | `.github/workflows/ci.yml`, job `docker` | On every pull request: builds both images, starts the system, runs the restart check, checks that the web client answers and forwards `/api`, then removes the test volume |

Configuration:

- Database: `SPRING_DATASOURCE_URL=jdbc:sqlite:/data/app.db` (set in the API image). All other
  settings come from `lms-back/src/main/resources/application.properties` (pool size 5,
  `IMMEDIATE` transactions, AD-07).
- Seed data: on the first start with an empty volume, `PlaceSeedLoader` and `UserSeedLoader`
  add the 324 places and the 22 test accounts; later starts add nothing.
- Data is deleted only by `docker compose down -v` (removes the volume).

Limitation: there is no endpoint that lists bookings yet. The restart check therefore reads
bookings through the free place search: each booked place must be missing from the free list
of its hour before and after the restart.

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
| 2026-12-15 | Fevzi | Windows 11 Home (10.0.26300), Intel Core i5-13420H, 32 GB; Docker Desktop 4.86.0 with Docker 29.7.2 and Compose v5.3.1 (12 CPUs and 15.5 GB for Docker) | README, "Run with Docker Compose", in a fresh clone of `KAN-45-docker-compose-deployment` | 16 min 58 s (17:47:26 `git clone` → 18:04:24 web client open), of which about 4 min 45 s outside the README (see problem 1) and 11 min 47 s for `docker compose up -d --build` | Works: `api` healthy, health `UP`, web client answers (200), `/api` forwarded (401 without login, 200 with a member account) |

How it was done: the member cloned the repository; the README commands and the checks were run by an AI assistant (Claude) on the member's machine, following only the README. This is recorded here and in `docs/09-ai-usage-log.md`.

Problems and fixes (no installation error):

1. Docker Desktop was not running, and it took about 4 min 45 s to find and start it (looked for in the wrong place). Fix: the README now says how to start it on Windows and macOS.
2. The first build was slow on a slow connection: base images downloaded at about 0.4 MB/s, the Maven dependencies took 296 s, and `docker compose up -d --build` took 11 min 47 s, while the README said "a few minutes". Fix: the README now says the first build can take more than 10 minutes on a slow connection.

## 3. Checks in CI

| Date | Commit | Images built | Health | NFR-06 restart check | Web client and `/api` forwarding |
|------|--------|--------------|--------|----------------------|----------------------------------|
| 2026-12-15 | `4c4c044` | Yes (API and web client) | UP | Met: 100 of 100 bookings created; places 324 of 324, accounts 22 of 22, bookings 100 / 100 of 100 before / after, free lists 5 of 5 unchanged | Yes (`/` answers, `/api/places` forwarded: 401 without login) |

Job time: 1 min 25 s (GitHub Actions `ubuntu-latest`).

## 4. Change history

| Version | Date | Change | Jira |
|---------|------|--------|------|
| 0.1 | 2026-12-15 | Setup, health check, restart check, CI job; deployment records prepared | KAN-45 |
| 0.2 | 2026-12-15 | First test deployment (Taşkın) and the first CI check recorded; README note on a new terminal after installing Docker Desktop | KAN-45 |
| 0.3 | 2026-12-15 | Independent deployment by Fevzi (Windows) recorded; README notes on starting Docker Desktop and on the first build time | KAN-45 |
