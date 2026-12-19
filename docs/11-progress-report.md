# Integrated Progress Report

Jira: KAN-44, KAN-42 · Version: 0.4 (draft) · Data as of: 2026-12-15 (change request CR-11: 2026-12-18)

Course checkpoint: "Integrated progress review". The course guide places it at the end of
week 3 of a six-week project. This project has five weeks (2026-11-28 to 2027-01-01), so the
report is given at the middle of the project, during week 3. It explains the state of the
project and the decisions behind it. Details stay in the linked documents.

> The client of this project is simulated (`docs/04-client-reviews.md`, Section 1).

## 1. Summary

- **Working today:** login with roles, the place catalogue (324 places), free place search
  and booking creation through the REST API. Double bookings are prevented, also for
  simultaneous requests.
- **In review:** the member screens (KAN-39, pull request #30) and the Docker Compose
  setup (KAN-45, pull request #32).
- **Not met:** the response time targets NFR-01 and NFR-02 on the CI runner (Section 6).
- **Not started or not finished:** daily limit, group bookings, cancellation and all staff
  functions (Section 7).
- **Approved change to an implemented rule:** CR-11 (at most 2 bookings per member per day), chosen by the client in a meeting on 2026-12-18; it will be implemented in KAN-46 (Section 8).

## 2. Updated Feasibility

The proposal (`docs/01-proposal.md`, Section 8) judged the project feasible with six
capabilities. Three points have changed since then.

| Point | Proposal | Now | Effect |
|-------|----------|-----|--------|
| Scope | 6 group study rooms | 324 places of several types, with relocation, closed days, warnings and a message box (client interview and reviews) | More staff functions than planned; main schedule risk (R-03) |
| Technology | Spring Boot, React, Docker and TDD new to most members | Backend, CI and TDD work; the first screens and the Docker setup are in review | Less technical risk (R-02) |
| Performance | Not assessed | The password check on every request is too slow on a 2-CPU machine (D-12) | The login must change (KAN-53) |

**Conclusion:** the core booking workflow is feasible by the deadline (2027-01-01). The full
set of staff functions is feasible only if the weekly throughput stays at its present level,
so the order of deferral is fixed in Section 7.

## 3. Requirements and Design

| Artifact | State | Document |
|----------|-------|----------|
| SRS | Version 1.14; traceability for every requirement | `docs/02-srs.md`, Sections 12 and 13 |
| Independent review | 14 findings, all resolved | `docs/04-client-reviews.md`, Section 4 |
| Client feedback | Interview, scenario review and recorded feedback up to 2026-12-14 | `docs/04-client-reviews.md`, Sections 2, 3.8 and 5 |
| Changes | CR-01 … CR-11 accepted (CR-11: SRS v1.24) | `docs/08-change-and-risk-log.md`, Section 1.3 |
| UML and architecture | Version 1.3; decisions AD-01 … AD-07 | `docs/03-uml.md` |
| UI design | Wireframes v1.0, accepted by the client on 2026-12-14 | `docs/10-ui-design.md` |

Implementation state from the traceability table (`docs/02-srs.md`, Section 12):

| Requirements | Implemented | Partially implemented | Planned | Total |
|--------------|------------:|----------------------:|--------:|------:|
| User requirements (REQ-U) | 1 | 2 | 9 | 12 |
| System requirements (REQ-S) | 10 | 2 | 14 | 26 |
| Non-functional requirements (NFR) | 1 | 2 | 3 | 6 |

REQ-S-22 is counted as partially implemented: only the reason codes of the existing checks
are in the code.

Two design decisions matter most for the rest of the project:

- **AD-07:** every SQLite transaction takes the write lock at its start, so competing
  bookings run one after another (risk R-01, defect D-10).
- **AD-06:** login with HTTP Basic and no session. It was simple to build, but it causes
  D-12 and is reconsidered in KAN-53.

## 4. Working Increment

State of `main` at `2a78c7a`:

| Function | Endpoint | Items |
|----------|----------|-------|
| Login and roles | `GET /api/auth/me`, `GET /api/users` (staff) | KAN-34 |
| Place catalogue | `GET /api/places` | KAN-27 |
| Free place search | `GET /api/places/free` | KAN-38 |
| Create a booking | `POST /api/bookings` | KAN-28 … KAN-31, KAN-35 |

A booking is rejected with a reason code when it breaks a time rule or overlaps another
booking. The web client on `main` is still the start page of the skeleton; the login, search
and booking screens are in pull request #30.

## 5. TDD and CI History

**TDD.** 18 cycles are recorded in `docs/06-tdd-defect-log.md`:

| Item | Rule | Member | Cycles |
|------|------|--------|-------:|
| KAN-28 | Full hours, duration, opening hours | Serhat | 7 |
| KAN-29 | Booking window, started hour | Hasan | 2 |
| KAN-30 | Overlap for a place | Fevzi | 3 |
| KAN-31 | Simultaneous requests | Fevzi | 1 |
| KAN-35 | Reason codes and check order | Taşkın | 3 |
| KAN-38 | Free place search | Taşkın | 2 |

Ömer's first cycle is planned in KAN-40 (group bookings). KAN-28 has no separate Red commit
for its first cycle; this is stated in the log.

**Tests and coverage.** On `2a78c7a`, `./mvnw -B verify` runs 91 tests with 0 failures (local
run, 2026-12-15). Line coverage of the core business logic (`rules` and `service` packages)
is 100 % (76 of 76 lines). CI fails below 80 % (KAN-37).

**CI.** GitHub Actions runs the backend and frontend jobs on every pull request, and both are
required for a merge. On 2026-12-15 there were 81 runs, 7 of them failed:

| Runs | Item |
|------|------|
| #18 | KAN-27 |
| #50 | KAN-34 |
| #57 | KAN-37 |
| #71 – #74 | KAN-43 |

Three of the KAN-43 runs (`c78db69`, `188c9a8`, `0098874`) failed because NFR-01 and NFR-02
were not met. The team analysed the cause (D-12) instead of changing the threshold.

**Defects.** D-01 … D-12 are recorded with cause and fix. D-12 is open. The most important
fixed defect is D-10: simultaneous requests ended in a server error instead of `OVERLAP`.

## 6. Initial NFR Checks

| NFR | Threshold | Result on 2026-12-15 | State |
|-----|-----------|----------------------|-------|
| NFR-01 Booking response time | p95 ≤ 500 ms, 0 % HTTP 5xx | p95 1,405 ms, 0 HTTP 5xx (CI, `0098874`) | **Not met** |
| NFR-02 Free place search response time | p95 ≤ 500 ms, 0 % HTTP 5xx | p95 1,315 ms, 0 HTTP 5xx (CI, `0098874`) | **Not met** |
| NFR-03 Closing a place without training | 3 of 3 participants, at most 2 minutes | – | Planned, week 5 |
| NFR-04 Group booking on a phone | 3 of 3 participants, at most 3 minutes | – | Planned, week 5 |
| NFR-05 Stored passwords | 0 passwords that are not a BCrypt hash | 0 of 6,022 accounts | Met |
| NFR-06 Data kept after a restart | 100 % of bookings, places and accounts | Measured in pull request #32, not merged yet | In review |

NFR-01 and NFR-02 fail because the password is checked with a deliberately slow hash on
every request. KAN-53 changes this to one check per login. Until then CI shows a missed p95
as a warning. Workload and environment: `docs/02-srs.md`, Section 7.

## 7. Remaining Scope Forecast

**Throughput** (`docs/05-process-metrics.md`): 9 items in week 1 and 8 items in week 2.
Week 3 has 10 items up to 2026-12-15 and is not complete.

**Remaining work:** 15 items are open on the board.

| Group | Items |
|-------|-------|
| In progress or in review | KAN-39 member screens, KAN-44 this report, KAN-45 Docker Compose |
| Started, moved back to Ready | KAN-36 daily limit, KAN-40 group bookings |
| Ready | KAN-41 cancellation and booking list, KAN-42 requirement change, KAN-53 login |
| Backlog | KAN-46 change implementation, KAN-47 staff booking management and closed days, KAN-48 maintenance and relocation, KAN-49 warn and block, KAN-50 usage report, KAN-51 process improvement, KAN-52 message box |

**Forecast:** 17 days remain after this report (2026-12-16 to 2027-01-01), about 2.4 weeks. At
8 to 9 items a week the team can finish 19 to 21 items. This covers the 15 open items and
leaves room for 4 to 6 more. The release work is not on the board yet and needs this room:
evidence index, usability checks for NFR-03 and NFR-04, recovery rehearsal, release tag and
final report. The forecast is optimistic, because many finished items were documents, while
most of the remaining items are code with business rules.

**Order of deferral**, if the throughput is lower than forecast:

1. KAN-50 usage report (Could; the client said it can wait, Q-16)
2. KAN-52 message box (Should)

Features deferred from the start are listed in the proposal, Section 6.

**Unfinished work and its risk**

| Work | Risk if it is late | Action |
|------|--------------------|--------|
| KAN-36 daily limit | KAN-40 (limit for group members) waits for it; so does KAN-42 if the client chooses a change of the daily limit | Finish it first |
| KAN-40 group bookings | A Must requirement and Ömer's first TDD cycle are missing | Start it directly after KAN-36 |
| KAN-41 cancellation | Members cannot free a place | Next item in Ready |
| KAN-47 … KAN-49 staff functions | Must requirements are missing in the final product | Start in week 4; usage report and message box give way |
| KAN-53 login | NFR-01 and NFR-02 stay unmet | Week 4, after KAN-39 is merged |

**Highest risks** (`docs/08-change-and-risk-log.md`, Section 2): R-03 scope, R-05 waiting
reviews, R-01 double bookings (the mitigation is implemented and tested).

## 8. Approved Requirement Change

Eleven changes (CR-01 … CR-11) were accepted (`docs/08-change-and-risk-log.md`, Section 1.3).

**CR-11 is the approved change to a rule that is already implemented** (client, meeting with
the team on 2026-12-18): the client said that bookings need no staff approval, so change
challenge (2) of the proposal (Section 14) is not introduced, and chose challenge (1). A member
may make at most 2 bookings per day of use, across all place types, in addition to the 3-hour
limit; a third booking is rejected with `DAILY_BOOKING_COUNT`.

- **Implemented rule that changes:** the daily limit of KAN-36 (for group members since
  KAN-40) counts only hours; it must also count bookings.
- **Details:** the team proposed how bookings are counted (CD-01 … CD-08: cancelled bookings
  count, maintenance never counts, a group booking counts for every group member, and
  others); the client accepted all of them in the same meeting.
- **Impact analysis:** `docs/08-change-and-risk-log.md`, Section 1.5 (old and new acceptance
  criteria, affected requirements, tests and code, regression plan).
- **Documents:** SRS v1.24 revises REQ-S-11, REQ-S-12 and REQ-S-22 and gives them a new
  version; DT-01 gets the condition C11a and the column R11a; the client's answers are in
  `docs/04-client-reviews.md`, Section 5.
- **Next step:** KAN-46 implements the change test-first. No existing test gives a member a
  third booking on one day, so all old tests stay and must still pass.

An earlier draft (0.2) said that the client had chosen challenge (2) on 2026-12-16; no client
session took place that day, and the review of pull request #34 found the error.

CR-01 … CR-10 came before the affected rules were implemented; CR-11 is the change that
affects implemented code, as the course asks.
## 9. Process

- **Week 1 to week 2:** the share of items returned from Review fell from 6 of 9 to 2 of 8
  after the pull request template was introduced. The average cycle time fell from 1.42 to
  0.90 days.
- **Week 3 so far:** 4 of 10 items were returned and the average cycle time is 2.08 days.
  Two large document items (KAN-24 and KAN-33) took 4.21 and 8.14 days; without them the
  average is 1.05 days.
- **Bottleneck in week 2:** no item reached Done between 2026-12-08 23:34 and the end of the
  week, while KAN-24 and KAN-33 were open.
- **Meetings:** three team meetings were held (2026-11-28, 2026-12-01 and 2026-12-04), and none
  in week 2 or so far in week 3, although the working agreement asked for one every week.
  Version 1.3 of the agreement replaces this rule: metrics and improvements are discussed
  every week in a meeting or in the metrics pull request. After the data date, on 2026-12-18,
  the whole team met the client in person to decide CR-11 (`docs/meetings/2026-12-18.md`).
- **Risk reviews:** the review of week 1 is recorded; the reviews of weeks 2 and 3 are still
  missing (`docs/08-change-and-risk-log.md`, Section 2.1).

Figures and definitions: `docs/05-process-metrics.md`.

## 10. Change History

| Version | Date | Change | Jira |
|---------|------|--------|------|
| 0.1 | 2026-12-15 | First draft with the data of 2026-12-15 | KAN-44 |
| 0.2 | 2026-12-17 | CR-11 described as the approved change to an implemented rule (Sections 1, 3 and 8) | KAN-42 |
| 0.3 | 2026-12-18 | Correction: no client session took place on 2026-12-16; CR-11 is the client's choice of challenge (1), at most 2 bookings per day, from the meeting of 2026-12-18 (Sections 1, 3 and 8) | KAN-42 |
| 0.4 | 2026-12-19 | Section 9: the meeting with the client on 2026-12-18 and its notes | – |
