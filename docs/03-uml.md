# UML Models and Architecture: Library Study Room Reservation System

Jira: KAN-25, KAN-30, KAN-34, KAN-31, KAN-53, KAN-64, KAN-73 · Version: 1.6 · Date: 2026-12-23

> The models explain the requirements in `docs/02-srs.md` (v1.33). They do not replace the
> written rules: when a diagram and the SRS differ, the SRS applies and the diagram is
> corrected (see Section 8).

## 1. Overview

| Section | Model | Explains |
|---------|-------|----------|
| 2 | Use case diagram | System boundary, actors, REQ-U-01 … REQ-U-12 |
| 3 | Class diagram (core domain) | REQ-S-01, REQ-S-02, REQ-S-11, REQ-S-14, REQ-S-18 … REQ-S-21, REQ-S-26 |
| 4 | State diagram for Booking | REQ-S-16 … REQ-S-20, REQ-S-24 |
| 5 | Sequence diagram A: booking a place | REQ-S-04 … REQ-S-13, REQ-S-22, scenario S-01 |
| 6 | Sequence diagram B: competing requests (failure path) | REQ-S-10, REQ-S-12, scenario S-02 E7, risk R-01 |
| 7 | Architecture description | SRS Sections 2.4 and 8, proposal Sections 4 and 8 |

Class, state and sequence diagrams are written in Mermaid and are shown by GitHub. The use
case diagram is written in PlantUML, because Mermaid has no use case diagram; its source is
`docs/uml/use-case.puml` and its export is `docs/uml/use-case.svg`. Nothing has to be
installed to view the diagrams. To change the use case diagram, edit the `.puml` file, paste
it into the PlantUML web editor (https://www.plantuml.com/plantuml), save the result as
`use-case.svg` and commit both files.

All classes, attributes and methods in the diagrams exist in `main` under the same names
(checked against the code on 2026-12-21, KAN-64). The traceability matrix (SRS Section 12)
names the tests.

## 2. Use Case Diagram

![Use case diagram](uml/use-case.svg)

**Actors.** Members and staff are the only users of the system (SRS Section 3). The Library
Manager uses a staff account and has no separate role (REQ-S-23). Security staff, the
municipality IT unit and the city library directorate are stakeholders but do not use the
system, so they are not actors.

**System boundary.** Inside: the functions in SRS Section 2.2. Outside: login with city
systems (replaced by seeded synthetic accounts), email and SMS, calendar integration and
automatic no-show detection (SRS Section 2.3).

| Use case | Actor | Requirements |
|----------|-------|--------------|
| Log in (also log out; the session ends) | Member, Staff | REQ-U-11, REQ-S-23 |
| Search free places | Member, Staff | REQ-U-01, REQ-S-01 … REQ-S-03 |
| Book a place | Member | REQ-U-02, REQ-S-04 … REQ-S-13, REQ-S-22 |
| Enter group members (extends Book a place for group rooms) | Member | REQ-U-03, REQ-S-14 |
| View own bookings | Member | REQ-U-04, REQ-S-24 |
| Cancel own booking | Member | REQ-U-05, REQ-S-15 … REQ-S-17 |
| Read own messages | Member | REQ-U-12, REQ-S-26 |
| View all bookings, Cancel any booking | Staff | REQ-U-06, REQ-S-18, REQ-S-24 |
| Close a place for maintenance (includes Relocate or cancel affected bookings) | Staff | REQ-U-07, REQ-S-19 |
| Enter a closed day | Staff | REQ-U-08, REQ-S-20 |
| Warn, block or unblock a member | Staff | REQ-U-09, REQ-S-21 |
| View usage report | Staff | REQ-U-10, REQ-S-25 |
| Send message to affected members (included by staff cancellation, relocation and closed day; extends Cancel own booking for the other members of a group booking) | – | REQ-S-26, client answer 2026-12-08 |

**Not shown:** the diagram does not define who may do what in detail; the authorization
rules are REQ-S-15 and REQ-S-23 (401 without login, 403 for a member calling a staff
function).

## 3. Class Diagram (Core Domain)

```mermaid
classDiagram
    direction TB

    class User {
        Long id
        String firstName
        String lastName
        String email
        String passwordHash
        Role role
        boolean blocked
        fullName() String
        matches(String text) boolean
    }
    class Role {
        <<enumeration>>
        MEMBER
        STAFF
    }
    class Place {
        Long id
        String code
        PlaceType type
        Floor floor
        int capacity
        boolean accessible
    }
    class PlaceType {
        <<enumeration>>
        SEAT
        INDIVIDUAL_ROOM
        GROUP_ROOM
    }
    class Floor {
        <<enumeration>>
        GROUND
        FIRST
    }
    class Booking {
        Long id
        LocalDateTime start
        LocalDateTime end
        BookingState state
        CancelReason cancelReason
        Boolean countsTowardLimit
        involves(Long memberId) boolean
        isCancellableAt(LocalDateTime now) boolean
        isInUseAt(LocalDateTime now) boolean
        cancel(CancelReason reason, Boolean countsTowardLimit)
        keepHoursOutside(LocalDateTime closureStart, LocalDateTime closureEnd) boolean
        isCounted() boolean
        countedHours() long
    }
    class BookingState {
        <<enumeration>>
        CONFIRMED
        CANCELLED
    }
    class CancelReason {
        <<enumeration>>
        MEMBER
        STAFF
        MAINTENANCE
        CLOSED_DAY
    }
    class Closure {
        Long id
        LocalDateTime start
        LocalDateTime end
        LocalDateTime closedAt
        covers(LocalDateTime time) boolean
    }
    class ClosedDay {
        Long id
        LocalDate day
        LocalDateTime enteredAt
    }
    class Warning {
        Long id
        String reason
        LocalDateTime createdAt
    }
    class Message {
        Long id
        String text
        LocalDateTime createdAt
        boolean read
    }

    Booking "0..*" --> "1" User : booker
    Booking "0..*" --> "1..*" User : participants
    Booking "0..*" --> "1" Place : place
    Closure "0..*" --> "1" Place : place
    Closure "0..*" --> "1" User : closedBy
    ClosedDay "0..*" --> "1" User : enteredBy
    Warning "0..*" --> "1" User : member
    Warning "0..*" --> "1" User : staff
    Message "0..*" --> "1" User : recipient
    Message "0..*" --> "1" Booking : booking
    User ..> Role
    Place ..> PlaceType
    Place ..> Floor
    Booking ..> BookingState
    Booking ..> CancelReason
    note for ClosedDay "Applies to the whole library: no booking on that day (REQ-S-20)"
```

All classes and attributes are JPA entities in `entity/` (KAN-27, KAN-30, KAN-34, KAN-36,
KAN-40, KAN-41, KAN-48, KAN-49, KAN-52, KAN-57). Arrows point in the direction in which the
code holds the reference: a place does not list its closures and a user does not list their
bookings; the repositories find them (for example `ClosureRepository.findPlaceIdsClosedBetween`,
`BookingRepository.findByMember`). Dotted arrows show that a class uses an enumeration as an
attribute type. A closed day, a closure and a warning keep the staff account that entered them
(screens 07, 08 and 09). Completed is not a stored state (Section 4); the lists show it with the
enumeration `DisplayState` (`CONFIRMED`, `CANCELLED`, `COMPLETED`) in `dto/`, which is not a
domain class and is left out.

**Design decisions shown in the diagram:**

- **Participants.** Every booking lists its participants: the booker alone for a seat
  or an individual room, and exactly as many people as the room capacity for a group room,
  the booker included (REQ-S-14). The daily limit (REQ-S-11), the member overlap check
  (REQ-S-13) and the block check (REQ-S-21) therefore use one rule for single and group
  bookings: they look at every participant.
- **A booking keeps its interval.** A cancelled booking keeps `start` and `end`, so the
  daily limit can still count all booked hours of a booking that the member cancelled
  (REQ-S-11, Q-04, IR-10).
- **Counted hours.** `isCounted()` is true when the booking is Confirmed, or when it is
  Cancelled and `countsTowardLimit` is true; `countedHours()` then returns the length of the
  interval, otherwise 0. The daily limit uses both: the hours (3 h) and the number of counted
  bookings (2 per day, CR-11).
  `countsTowardLimit` is true for a member cancellation, chosen by staff for a staff
  cancellation (REQ-S-18), and false for maintenance and closed days (REQ-S-19, REQ-S-20,
  CR-08). The counted hours apply to every participant (SQ-15), also when the booker cancels
  a group booking (client answer 2026-12-08).
- **Who cancelled is not stored.** Only the reason is stored. The member's booking list
  shows that a booking was cancelled but not which staff member cancelled it (SQ-07,
  REQ-S-24).
- **Closures and closed days.** A maintenance closure belongs to one place and may cover
  several days (REQ-S-19, IR-03); `covers(time)` says whether a booking is in it. A closed day
  belongs to the whole library (REQ-S-20); the booking checks look it up by date. Both keep who
  entered them and when.
- **Relocation and trimming change the booking.** A relocation sets a new place; a trim
  (`keepHoursOutside`) keeps the hours before or after the closure (REQ-S-19, SQ-11, IR-02).
- **Warnings and messages.** A warning is a record kept for staff; it creates no message
  (REQ-S-21, IR-11). A message belongs to one member and refers to the booking it is about;
  `read` becomes true when the member opens the message box (REQ-S-26, CR-10).

**Not shown:** the booking checks and their order (REQ-S-22), relocation (REQ-S-19) and
what happens when a transaction fails; see Sections 4 to 6 and the SRS.

## 4. State Diagram: Booking

```mermaid
stateDiagram-v2
    [*] --> Confirmed : create [all 13 booking checks pass]
    Confirmed --> Confirmed : maintenance closure / relocate (place changes) or trim (hours change)
    Confirmed --> Cancelled : cancel by booker / reason MEMBER, hours count for every participant
    Confirmed --> Cancelled : cancel by staff / reason STAFF, staff choose if hours count
    Confirmed --> Cancelled : maintenance closure, no hours kept or booking in use / reason MAINTENANCE, hours do not count
    Confirmed --> Cancelled : closed day entered / reason CLOSED_DAY, hours do not count
    Confirmed --> Completed : [end time has passed]
    Cancelled --> [*]
    Completed --> [*]

    note right of Completed
        Derived from the time:
        the stored state stays CONFIRMED.
    end note
```

| Transition | Rule | Effect |
|------------|------|--------|
| create | REQ-S-04 … REQ-S-14, REQ-S-19 … REQ-S-22 | A Confirmed booking with its participants |
| relocate | REQ-S-19 step 1 | Same booking, new place of the same type (group rooms: same capacity), lowest place number; hours unchanged |
| trim | REQ-S-19 step 2, IR-02 | Still Confirmed; only the hours before or after the closure remain; the removed hours no longer belong to the booking and do not count |
| cancel by booker | REQ-S-15 … REQ-S-17, client answer 2026-12-08 | Cancelled; all booked hours count for every participant (Q-04, IR-10, SQ-15); no message to the booker, a message to the other members of a group booking (REQ-S-26) |
| cancel by staff | REQ-S-18 | Cancelled; staff choose whether the hours count; message to the member (REQ-S-26) |
| maintenance cancellation | REQ-S-19 step 3, SQ-13 | Cancelled; also when a closure starts while the booking is in use; hours do not count; message |
| closed day | REQ-S-20, IR-07 | Cancelled, also a booking in use today; hours do not count; message |
| end time passed | REQ-S-24, proposal Section 5 | Shown as Completed; counted in the usage report (REQ-S-25) |

**Decisions:**

- **Completed is derived, not stored.** A booking is Completed when its state is
  CONFIRMED and its end time has passed. No scheduled job is needed to change the state, and
  the booking list and the usage report use the same rule. The state diagram shows Completed
  as a state because the client and the SRS treat it as one.
- **Freed hours.** The overlap check (REQ-S-09) considers only Confirmed bookings. When a
  member cancels at 11:20 during 10:00–13:00, the hours 11:00–13:00 are free at once
  (REQ-S-16, SQ-06); 10:00–11:00 has already ended and can no longer be booked (REQ-S-08).
  So no separate "freed hours" field is needed.
- **A booking in use that is ended by a closure or a closed day becomes Cancelled, not
  Completed.** A Completed booking counts toward the daily limit (REQ-S-11), but the hours of
  such a booking must not count (SQ-13, IR-07).
- **Relocation keeps the booking.** The booking is moved, not cancelled and created
  again, so the usage report counts it once (IR-08) and the member sees the same booking with
  the new place (REQ-S-24).
- A Cancelled or Completed booking cannot be cancelled again (`NOT_CANCELLABLE`, REQ-S-17).

**Not shown:** the state Requested. The proposal (Section 14) names an approval step as a
possible change challenge; the client did not choose it (meeting of 2026-12-18, CR-11 in
`docs/08-change-and-risk-log.md`), so this diagram does not change.

## 5. Sequence Diagram A: Booking a Place

Scenario S-01: Ayşe (synthetic member) books individual room I-05 on Tuesday 10:00–12:00.
Notation: `break` means the flow stops there when its condition holds; `alt` … `else` means
exactly one of the branches happens; `par` (Section 6) means the messages happen at the same
time.

```mermaid
sequenceDiagram
    actor M as Member (Ayşe)
    participant UI as Web UI (React)
    participant C as BookingController
    participant S as BookingService
    participant R as Booking rules
    participant DB as Repositories (SQLite)

    M->>UI: select I-05, Tuesday 10:00-12:00, confirm
    UI->>C: POST /api/bookings {placeId, start, end} with session cookie and CSRF token
    Note over UI,C: Without login: 401; staff: 403; without CSRF token: 403 (REQ-S-23)
    C->>S: create(placeId, booker, start, end, groupMembers)
    S->>DB: begin write transaction (IMMEDIATE), load place and booker
    break place unknown
        S-->>C: not found
        C-->>UI: 404
    end
    S->>R: checks 1-6 (BookingTimeRules), check 7 (GroupMemberRules, group rooms)
    break a rule check fails
        S->>DB: rollback
        S-->>C: rejected, e.g. NOT_FULL_HOUR
        C-->>UI: 400 {"reason": "NOT_FULL_HOUR"}
        UI-->>M: text for the reason
    end
    S->>DB: checks 8-13 (daily limit, block, closed day, closure, overlaps)
    alt a check fails
        S->>DB: rollback
        S-->>C: rejected, e.g. DAILY_LIMIT
        C-->>UI: 400 {"reason": "DAILY_LIMIT"}
        UI-->>M: text for the reason
    else all checks pass
        S->>DB: insert Booking (CONFIRMED) and participants, commit
        S-->>C: booking
        C-->>UI: 201 booking
        UI-->>M: booking shown in "My bookings"
    end
```

**Explains:** REQ-S-22 (only the first failed check gives the reason, in the order of SRS
Section 6.6; no other place or time is suggested), REQ-S-04 … REQ-S-13 (the checks) and the
error format of SRS Section 8.2. The whole method `BookingServiceImpl.create` is one
transaction; with `IMMEDIATE` (AD-07) it takes the write lock at its start. An unknown place or
member gives 404 before any rule check (FS-01). Checks 1–7 need only the request, the place and
the clock; they run in the plain rule classes `rules/BookingTimeRules.java` and
`rules/GroupMemberRules.java`. Checks 8–13 read stored bookings, closures and closed days.

**Not shown:** each check's boundaries (see the SRS requirement); the group member list only
adds check 7 and more participants, whose daily limit, block and overlaps are checked one by one.

## 6. Sequence Diagram B: Competing Requests (Failure Path)

Scenario S-02 E7: members A and B request free room I-07 for Tuesday 14:00–15:00 at the same
moment.

```mermaid
sequenceDiagram
    actor A as Member A
    actor B as Member B
    participant S as BookingService
    participant DB as SQLite

    par at the same moment
        A->>S: POST /api/bookings I-07, Tuesday 14:00-15:00
    and
        B->>S: POST /api/bookings I-07, Tuesday 14:00-15:00
    end
    Note over S,DB: Overlap check and insert run in one write transaction.<br/>Each transaction starts as IMMEDIATE and takes the write lock first,<br/>so transaction B waits until A commits (AD-07, R-01).
    S->>DB: transaction A: overlapping Confirmed booking for I-07?
    DB-->>S: none
    S->>DB: transaction A: insert Booking (CONFIRMED), commit
    S-->>A: 201 Confirmed
    S->>DB: transaction B: overlapping Confirmed booking for I-07?
    DB-->>S: A's booking
    S->>DB: transaction B: rollback
    S-->>B: 400 {"reason": "OVERLAP"}
```

**Explains:** REQ-S-10: exactly one booking is created, the first request processed wins and
the other one is rejected with `OVERLAP` (SQ-05). The same mechanism covers REQ-S-12: two
requests of one member that together exceed the daily limit run one after the other, and
the second one is rejected with `DAILY_LIMIT`.

**Write lock:** every transaction starts as `IMMEDIATE` and waits up to 10 s for the write
lock (decision AD-07, KAN-31), so the second request waits instead of failing with a database
"busy" error. Verified by the multi-threaded integration test
`BookingConcurrencyIntegrationTest` (5 simultaneous requests, repeated 10 times; R-01).

## 7. Architecture Description

```mermaid
flowchart LR
    Browser["Web UI<br/>React SPA (lms-front)"]
    subgraph API["REST API (lms-back, Spring Boot)"]
        Ctrl["Controllers<br/>HTTP, JSON, roles"]
        Svc["Services<br/>use cases, transactions"]
        Rules["Rules<br/>plain Java booking checks"]
        Repo["Repositories<br/>Spring Data JPA"]
    end
    DB[("SQLite file<br/>Docker volume")]
    Browser -- "JSON over HTTP /api" --> Ctrl
    Ctrl --> Svc
    Svc --> Rules
    Svc --> Repo
    Repo -- "JDBC" --> DB
```

### 7.1 Responsibilities and interfaces

| Part | Responsibility | Interface |
|------|----------------|-----------|
| Web UI (`lms-front`) | Screens for members and staff; shows a text for each reason code | Calls the REST API (SRS Section 8.2); wireframes in `docs/10-ui-design.md` (KAN-33) |
| Controllers (`controller/`) | HTTP mapping, JSON, login and role check (401/403), reason code to HTTP 400 | REST endpoints under `/api` |
| Services (`service/`) | One use case per method (book, cancel, close a place, …); transaction boundaries; messages | Called by controllers; call rules and repositories |
| Rules (`rules/`) | The booking checks as plain Java classes without Spring or a database | Method calls with values; return or throw the first failed check |
| Repositories (`repository/`) | Reading and writing entities | Spring Data JPA, SQLite through the Hibernate community dialect |
| SQLite database | Places, users, bookings, closures, closed days, warnings, messages | File in a Docker volume (proposal Section 8) |

### 7.2 Decisions and trade-offs

| ID | Decision | Alternatives | Reason and trade-off | Requirements |
|----|----------|--------------|----------------------|--------------|
| AD-01 | One Spring Boot application in layers (controller, service, rules, repository) and one React single-page application | Separate services; server-rendered pages | Six weeks and five members: one deployable API is easier to build, test and deploy with Docker Compose. Trade-off: all functions scale together, which is enough for one library | SRS 2.4, proposal Section 8 |
| AD-02 | SQLite with the overlap check and the insert in one write transaction | PostgreSQL with row locks or a unique constraint | No database server to run or back up; the file lives in a Docker volume. SQLite allows one writer at a time; with `IMMEDIATE` transactions (AD-07) competing bookings are serialized (Section 6). Trade-off: write throughput is limited; for 324 places and one library this is accepted | REQ-S-10, REQ-S-12, R-01 |
| AD-03 | Booking checks in plain Java classes (`rules/`) | Checks inside services or controllers | Rules can be developed test-first with fast unit tests and a fixed clock, without Spring or a database (TDD evidence, KAN-28). Trade-off: services must pass the loaded data to the rules | REQ-S-04 … REQ-S-13, REQ-S-22 |
| AD-04 | Completed is derived from the end time (Section 4) | A scheduled job that sets the state | No background job to test or monitor; the result is always current. Trade-off: every query for Completed bookings compares with the current time | REQ-S-24, REQ-S-25 |
| AD-05 | Seeded synthetic accounts with two roles | Login with city systems | City login is out of scope (profile 1.10); synthetic data only. Trade-off: no real identity check | REQ-S-23, SRS 2.3 |
| AD-06 | Login once with `POST /api/auth/login` (email and password, checked with BCrypt); the login is kept in the server session (cookie `JSESSIONID`, HttpOnly, SameSite Lax); `POST /api/auth/logout` ends the session; CSRF protection on (`XSRF-TOKEN` cookie, `X-XSRF-TOKEN` header, token from `GET /api/auth/csrf`); staff functions marked with `@PreAuthorize("hasRole('STAFF')")`; a plain 401 without a `WWW-Authenticate` header. Replaces HTTP Basic without a session (v1.2, KAN-34) | HTTP Basic without a session (v1.2); JWT tokens; a lower BCrypt cost factor | With HTTP Basic every request verified a BCrypt hash (about 73 ms on the 2-CPU CI runner), so NFR-01 and NFR-02 were not met (D-12). A session checks the password once per login. A session was chosen over a JWT because logout and an ended session are simply rejected by the server, Spring Security has the session and logout built in, and the browser keeps only an HttpOnly cookie instead of a token that JavaScript can read; the React app and the API are on the same origin (Vite proxy, nginx), so the cookie needs no CORS setup. A lower cost factor would make the stored hashes cheaper to attack (NFR-05). Trade-offs: the browser sends the cookie by itself, so CSRF protection is needed and every POST carries the token; sessions live in the memory of one application instance and end when it restarts (members log in again); the cookie is not marked `Secure` by default because NFR-04 participants use phones over plain `http://` on the local network: behind HTTPS set `SERVER_SERVLET_SESSION_COOKIE_SECURE=true` | REQ-S-23, REQ-U-11, NFR-01, NFR-02, NFR-05 |
| AD-07 | Every SQLite transaction starts as `IMMEDIATE` and waits up to 10 s for the write lock (`transaction_mode=IMMEDIATE`, `busy_timeout=10000` as Hikari data source properties in both `application.properties` files) | A Java lock (`synchronized`) around booking creation; catching `SQLITE_BUSY` and retrying | The write lock is taken before the overlap check, so a second request reads only after the first one has committed and is rejected with `OVERLAP` (REQ-S-10); without it the later requests failed with `SQLITE_BUSY` (D-10). The lock is in the database, so it also holds if two application instances use the same file; a Java lock would not. Trade-off: all transactions, also reads, run one after another; for one library this is fast enough. A transaction must stay short (no email or other outside call inside it), and a nested new transaction (`REQUIRES_NEW`) would wait for its own outer transaction and fail after 10 s. The two settings must not be removed (for example when the data source is changed for Docker, KAN-45). KAN-73 (D-18): the pool has one connection (`maximum-pool-size=1`), so transactions wait in the pool in order instead of trying for the lock at the same time until `busy_timeout` ends; a connection that got `SQLITE_BUSY` is closed and replaced (`config/SqliteBusyConnectionEviction`, Hikari `exception-override-class-name`), because the driver keeps it marked "in a transaction" after a failed `BEGIN IMMEDIATE` | REQ-S-10, REQ-S-12, R-01 |

## 8. Relation to Requirements and Change History

Each diagram names the requirements it explains. When a requirement changes (`docs/08-change-and-risk-log.md`), the affected diagram is
updated in the same work item and a row is added below. Planned names (classes, endpoints) are replaced by the real names when the code is
merged.

| Version | Date | Change | Jira |
|---------|------|--------|------|
| 1.0 | 2026-12-08 | First models: use case, class, Booking state, two sequence diagrams, architecture with decisions AD-01 … AD-05 | KAN-25 |
| 1.1 | 2026-12-13 | Refer to SRS v1.5; no diagram change: D-06 swaps two checks inside checks 1–6 (SRS v1.4), and the NFRs, FS-01, FS-02 and DT-01 (SRS v1.5) add no model element | KAN-30 |
| 1.2 | 2026-12-13 | Decision AD-06 (login with HTTP Basic); `User` with `passwordHash` and `role` and the `Role` enumeration now exist in `main` | KAN-34 |
| 1.3 | 2026-12-14 | Decision AD-07 (`IMMEDIATE` transactions with `busy_timeout`); Sequence Diagram B note and AD-02 updated; refer to SRS v1.9 | KAN-31 |
| 1.4 | 2026-12-18 | Decision AD-06 replaced: login once with a server session and CSRF protection instead of HTTP Basic on every request (D-12, NFR-01, NFR-02); no diagram change | KAN-53 |
| 1.5 | 2026-12-22 | Compared with the code in `main` (KAN-64). **Class diagram:** attributes and methods as in `entity/` (the planned `isCompleted` does not exist, Completed is derived in the service; `isCounted`, `involves`, `isCancellableAt`, `isInUseAt`, `cancel`, `keepHoursOutside`, `covers`, `fullName`, `matches` added, because the code of KAN-36 … KAN-57 put the rules there); `Closure` points to its place (the place holds no list) and keeps `closedBy` and `closedAt` (KAN-48); `ClosedDay` keeps `enteredBy` and `enteredAt` (KAN-57); `Warning` has `staff` and `createdAt` instead of `recordedBy` and `date` (KAN-49); `Message` has `read` (CR-10, KAN-52). **Sequence diagram A:** the transaction starts before the checks, the unknown place gives 404 first, check 7 runs in `GroupMemberRules`, and the request carries the session cookie and the CSRF token (KAN-35, KAN-40, KAN-53). **Use case diagram:** no change; log out belongs to *Log in*. **State diagram:** no change; there is still no state Requested, because the client did not choose the approval step (CR-11). **Sequence diagram B and architecture:** no change. Refers to SRS v1.32 | KAN-64 |
| 1.6 | 2026-12-23 | Decision AD-07: one pooled connection and the replacement of a connection after `SQLITE_BUSY` (D-18); no diagram change | KAN-73 |
