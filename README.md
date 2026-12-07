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

Backend (requires JDK 21), starts on http://localhost:8080:

```
cd lms-back
./mvnw spring-boot:run      # Windows: mvnw.cmd spring-boot:run
./mvnw verify               # run the tests and create the JaCoCo report
```

The backend uses SQLite (`lms-back/data/app.db`), created on the first start and not committed to Git. On startup, `PlaceSeedLoader` loads the 324 synthetic places (288 seats, 20 individual rooms, 16 group rooms; total capacity 384) when the `places` table is empty; restarting the backend does not duplicate rows.

### Resetting the synthetic seed data

1. Stop the running backend application.
2. Delete `lms-back/data/app.db` (`Remove-Item lms-back/data/app.db` on Windows, `rm -f lms-back/data/app.db` on Linux/macOS).
3. Start the backend again (`./mvnw spring-boot:run` or `mvnw.cmd spring-boot:run`). Hibernate recreates the schema and `PlaceSeedLoader` inserts all 324 places cleanly.

Integration tests use separate SQLite databases under `lms-back/target/` (`target/test.db` and `target/test-api.db`) configured in `lms-back/src/test/resources/application.properties`, so running tests leaves `lms-back/data/app.db` untouched.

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
| `docs/meetings/` | Meeting notes | available |

## Contribution rules

- Every change goes through a pull request; nobody pushes directly to `main`.
- Branch names, commit messages and pull request titles start with the Jira key
  (for example `[KAN-17] Add pull request template`).
- `main` requires one approval from another member and passing CI checks
  (`backend`, `frontend`).
- Pull requests are merged with "Create a merge commit".
