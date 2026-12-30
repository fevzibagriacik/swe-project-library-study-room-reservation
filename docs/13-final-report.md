# Final Report

Jira: KAN-67, KAN-74 · Version: 1.1 · Data as of: 2026-12-30 (product as on `main` at `d6107da`; final release [`v1.0.0`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/releases/tag/v1.0.0)), process metrics until 2026-12-30 17:35

This report explains the result of the project and the decisions behind it (course guide
Section 10). Details and evidence stay in the linked documents; the
[evidence index](07-evidence-index.md) leads to all of them. How to use the product is in the
[quick-start guide](14-quick-start.md). The same text is also available as
[`13-final-report.pdf`](13-final-report.pdf).

> **The client of this project is simulated.** The Library Manager is role-played by Serhat, a
> team member ([client profile](04-client-reviews.md#1-simulated-client-profile)). Client
> decisions named in this report are decisions of this role.

**Contents**

1. [Summary](#1-summary)
2. [Project Context](#2-project-context)
3. [Product Scope](#3-product-scope)
4. [Requirements Engineering](#4-requirements-engineering)
5. [Design and Architecture](#5-design-and-architecture)
6. [Requirement Changes](#6-requirement-changes)
7. [Testing Outcomes](#7-testing-outcomes)
8. [Continuous Integration and Delivery](#8-continuous-integration-and-delivery)
9. [Unresolved Limitations](#9-unresolved-limitations)
10. [Deviations from the Plan](#10-deviations-from-the-plan)
11. [Risks](#11-risks)
12. [Process Learning](#12-process-learning)
13. [Change History](#13-change-history)
- [Appendix A. Jira work items](#appendix-a-jira-work-items)
- [Appendix B. System requirements](#appendix-b-system-requirements)

## 1. Summary

- **Product:** library members find and book study places; library staff manage bookings,
  closures, closed days and member blocks.
- **Requirements:** all 12 user requirements and all 26 system requirements are implemented
  ([traceability](02-srs.md#12-traceability)).
- **Quality:** 340 automated tests pass at the end of KAN-73
  ([log](06-tdd-defect-log.md#kan-73-deferred-defects-d-17-d-18-and-d-20-fixed-fevzi)). Five of six non-functional
  requirements are met. **NFR-04, group booking on a phone, is not met** (Section 7.4).
- **Requirement changes:** 11 accepted changes; CR-11 changed a rule that was already
  implemented (Section 6).
- **Client acceptance:** the simulated client accepted the product without corrections on
  2026-12-23, after all ten steps of the acceptance scenario
  ([record](meetings/acceptance-review-plan.md#record-of-the-session)). The version shown did
  not include the fixes of KAN-73, merged on 2026-12-24.
- **Delivery:** versioned images, a rehearsed upgrade and a rehearsed rollback (Section 8.4).
- **Known defects:** none open. All 20 recorded defects are fixed (Section 7.5).
- **Final release:** [`v1.0.0`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/releases/tag/v1.0.0) contains the floor plans (KAN-72) and the last
  three defect fixes (KAN-73), which came after `v0.9.0`. The final checks were made on `v0.9.0`,
  before them (Section 9).
- **Evidence:** all links are in the [evidence index](07-evidence-index.md). The repository and
  the two container packages are public; the Jira items and their status history are also
  exported to [`docs/evidence/jira/`](evidence/jira/).

**Key figures**

| Measure | Value | Source |
|---------|------:|--------|
| Jira work items, all Done | 62 | [Jira export](evidence/jira/KAN-issues-2026-12-30.csv) |
| Status changes of these items (rows of the history file without the 62 "(created)" rows) | 388 | [Status history](evidence/jira/KAN-status-history-2026-12-30.csv) |
| User / system / non-functional requirements | 12 / 26 / 6 | [SRS](02-srs.md) |
| Accepted requirement changes | 11 | [Change log](08-change-and-risk-log.md#13-changes) |
| TDD cycles (in 20 work items) | 74 | [TDD log](06-tdd-defect-log.md) |
| Automated tests at the end of KAN-73 | 340 | [TDD log](06-tdd-defect-log.md#kan-73-deferred-defects-d-17-d-18-and-d-20-fixed-fevzi) |
| Recorded defects / open defects | 20 / 0 | [Defect summary](06-tdd-defect-log.md#defect-summary) |
| Workflow runs in GitHub Actions (passed / failed / never started) | 197 (182 / 13 / 2) | Section 8.2 |
| Released versions | `v0.1.0`, `v0.9.0`, `v1.0.0` | Section 8.3 |
| Synthetic places / accounts | 324 / 22 | [REQ-S-01](02-srs.md#req-s-01-place-catalogue), [README](../README.md) |

## 2. Project Context

### 2.1 Client and problem

The simulated client is the Library Manager of a mid-sized university library
([proposal, Section 2](01-proposal.md#2-client-profile)). Before the project, places were booked
with a paper sheet at the front desk or taken on a first-come basis. The proposal names the
problems that follow from this: double bookings and disputes, students who cannot see
availability before they come to the library, places that a few users block for long
periods, and staff time spent on the sheet
([proposal, Section 3](01-proposal.md#3-problem-and-expected-value)).

The expected value was:

- members see the free places and book online;
- the system prevents overlapping bookings, also under simultaneous requests;
- clear limits (opening hours, duration, cancellation authority) make use fair;
- staff get a view of all bookings and can take a place out of use.

The client interview of 2026-12-02 changed the picture of the library. The proposal assumed
6 group study rooms; the client described 324 places of three types on two floors, with
relocation after maintenance, closed days, warnings and blocks
([interview](04-client-reviews.md#2-client-interview)). Section 10 shows how this changed the
plan.

### 2.2 Team and method

| Member | GitHub | Roles in this project |
|--------|--------|----------------------|
| Fevzi | @fevzibagriacik | Meeting notes and weekly flow metrics; development; owner of risk R-05 |
| Hasan | @Cehang17 | Development; owner of risk R-01 |
| Serhat | @SlainST | Role-player of the simulated client; development; owner of risk R-06 |
| Ömer | @Omergezici | Development; owner of risks R-03 and R-04 |
| Taşkın | @taskinkus27 | Development; owner of risks R-02 and R-07 |

There are no fixed areas of ownership: any member may pull any ready item, and every member
completed TDD cycles and contributed to code and documents
([proposal, Section 1](01-proposal.md#1-team-and-method)).

**Kanban with XP practices.** The members have different course schedules, so the team chose a
continuous flow instead of fixed Sprints. The board has the columns Backlog, Ready,
In Progress, Review and Done, with written entry rules and WIP limits
([working agreement, Section 3](00-working-agreement.md#3-column-rules)):

| Column | Limit | Entry rule |
|--------|------:|------------|
| Backlog | – | Items in priority order |
| Ready | 5 | Goal and acceptance criteria agreed, dependencies known |
| In Progress | 4 | The member who starts the item assigns it to themselves |
| Review | 2 | Code written, tests pass, pull request open |
| Done | – | Approved and merged |

Before pulling new work, members first check the pull requests in Review. Every item has its
own branch named after its Jira key, every pull request is reviewed by another member, and CI
runs on every pull request. Test-driven development (Red, Green, Refactor) is used for the
booking rules. Pair programming is not used.

### 2.3 Stakeholders

All stakeholders are simulated and role-played by team members
([proposal, Section 7](01-proposal.md#7-stakeholders)).

| Stakeholder | Interest | Decision authority |
|-------------|----------|--------------------|
| Library Manager (client) | Fair use, fewer disputes, usage data | Approves scope, rules and the final product |
| Library staff | A simple overview, quick handling of problems | Daily operation |
| Students (members) | Easy and quick booking | None; give feedback |
| Library security staff | Know which rooms are in use; empty rooms at closing time | None; input on opening hours |
| University IT unit | Low maintenance, secure data, standard deployment | Approves the deployment environment |

### 2.4 Timeline

The project ran for five weeks, from 2026-11-28 to 2027-01-01. A week runs from Saturday to
Friday ([process metrics](05-process-metrics.md)).

| Date | Event | Evidence |
|------|-------|----------|
| 2026-11-26 | Repository created (KAN-1) | [Jira export](evidence/jira/KAN-issues-2026-12-30.csv) |
| 2026-11-28 | First team meeting; working agreement | [Meeting note](meetings/2026-11-28.md) |
| 2026-12-02 | Client interview (Q-01 … Q-17); proposal done | [Interview](04-client-reviews.md#2-client-interview) |
| 2026-12-05 | Scenario session with the client (SQ-01 … SQ-16); SRS v0.4 | [Scenarios](04-client-reviews.md#3-scenario-analysis) |
| 2026-12-06 | Client review of the SRS; first baseline, SRS v1.0 | [SRS history](02-srs.md#13-change-history) |
| 2026-12-07 | Independent requirement review (IR-01 … IR-14); SRS v1.2 | [Review](04-client-reviews.md#4-independent-requirement-review) |
| 2026-12-11 | Client accepts the NFR thresholds | [SRS Section 7](02-srs.md#7-non-functional-requirements) |
| 2026-12-14 | Client accepts the wireframes (CR-09, CR-10); concurrency fix (KAN-31) | [UI design](10-ui-design.md) |
| 2026-12-15 | First NFR measurement in CI; Docker Compose setup; data of the progress report | [Progress report](11-progress-report.md) |
| 2026-12-18 | Client meeting: requirement change CR-11; login with a session (KAN-53) | [Meeting note](meetings/2026-12-18.md) |
| 2026-12-19 | First release `v0.1.0` | [Deployment](12-deployment.md#44-release-records) |
| 2026-12-20 | Risk review; the client keeps the floor plans; three defects deferred | [Change and risk log](08-change-and-risk-log.md) |
| 2026-12-21 | Release `v0.9.0` (feature freeze) | [Deployment](12-deployment.md#44-release-records) |
| 2026-12-23 | Floor plans (KAN-72) merged; client acceptance | [Acceptance record](meetings/acceptance-review-plan.md#record-of-the-session) |
| 2026-12-24 | Deferred defects D-17, D-18 and D-20 fixed (KAN-73) | [Defect log](06-tdd-defect-log.md#kan-73-deferred-defects-d-17-d-18-and-d-20-fixed-fevzi) |
| 2026-12-26 | AI usage log (KAN-65); demonstration plan (KAN-69); final report v1.0 (KAN-67) | [AI usage log](09-ai-usage-log.md) |
| 2026-12-30 | Version 1.0.0 (KAN-68); repository and packages public; Jira export (KAN-74) | [Evidence index](07-evidence-index.md) |
| After the merge of KAN-74 | Release `v1.0.0`; its date and commit are on the [release page](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/releases/tag/v1.0.0) | [Release page](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/releases/tag/v1.0.0) |
| 2027-01-01 | Final delivery | – |

## 3. Product Scope

| Users | What they can do | Requirements |
|-------|------------------|--------------|
| Members | Search free places in a list or on a floor plan, book 1 to 3 hours, book a group room for a group, see and cancel bookings, read messages about changes | REQ-U-01 … REQ-U-05, REQ-U-12 |
| Staff | See and cancel all bookings, close a place for maintenance, enter closed days, warn and block members, see the usage report | REQ-U-06 … REQ-U-10 |
| Both | Log in; the role decides what a user sees and does | REQ-U-11 |

The catalogue holds 324 synthetic places: 288 seats, 20 individual rooms and 16 group rooms
([REQ-S-01](02-srs.md#req-s-01-place-catalogue)). The main workflow (search, book, reject an
overlapping request, cancel, place free again) runs as an automated acceptance test together with
scenarios S-01 to S-05 ([traceability](02-srs.md#12-traceability)).

**Booking rules in short.** A booking covers 1 to 3 full hours between 08:00 and 22:00, today
or in the next 13 days. A member may hold at most 3 counted hours and at most 2 counted
bookings per day (CR-11), and only one place at a time. A group room is booked for exactly as
many people as it holds; every group member must be a registered member, and the limits apply
to each of them. A request that breaks a rule is rejected with a reason code, and the web client
shows a readable text for it ([REQ-S-22](02-srs.md#req-s-22-rejection-reason)).

**Not in this version.** The client agreed to each of these deferrals
([deferred features](08-change-and-risk-log.md#3-deferred-features)):

| Feature | Effect for the users |
|---------|----------------------|
| Integration with external calendars | Members enter a booking in their own calendar themselves |
| Recurring bookings | A weekly booking is made one by one |
| Email or SMS notifications | Members learn about a change only when they open the web client |
| Automatic no-show detection | Staff cancel the booking of a member who does not come |
| Ending a closure early, removing a closed day | The place or day stays closed until the end that was entered |

### 3.1 The product in use

The screenshots below were taken on 2026-12-30 from the application built from `main`, with
the synthetic seed data and the seeded test accounts. The booking day is Thursday,
31 December 2026. The wireframes that came before these screens are in the
[UI design](10-ui-design.md).

**Members: search, floor plans and booking**

![Search in the list view](figures/screens/search-list.png)

*Figure 1. Search in the list view (screen 02d). The box under the filters shows the member's
counted hours and bookings of the day.*

![Floor overview](figures/screens/floors.png)

*Figure 2. Floor view (screen 02): free places per type and the two floor plans.*

![Floor plan of the first floor](figures/screens/first-floor-plan.png)

*Figure 3. Plan of the first floor (screen 02c) with the reading salon and the group rooms
G-01 … G-16. A place is chosen on the plan and booked from it (KAN-72).*

![Group room booking](figures/screens/booking-group.png)

*Figure 4. Booking a 4-person group room (screen 03). Row 1 comes from the logged-in account;
the other rows must be registered members (REQ-S-14).*

![Rejected booking: daily limit](figures/screens/rejected-daily-limit.png)

*Figure 5. The same group booking rejected: one group member already had 3 hours that day
(`DAILY_LIMIT`, REQ-S-11). The limit applies to every member of the group.*

![Rejected booking: at most 2 bookings](figures/screens/rejected-two-bookings.png)

*Figure 6. A third booking on one day is rejected with `DAILY_BOOKING_COUNT`, the rule of
requirement change CR-11.*

![My bookings](figures/screens/my-bookings.png)

*Figure 7. My bookings (screen 04): the group booking appears in the list of every group
member, and each of them may cancel it (CR-09).*

![Message box](figures/screens/messages.png)

*Figure 8. Message box (screen 05) of a member whose seat was closed for maintenance: the
booking was moved to another seat of the same type for the same hour (REQ-S-19, REQ-S-26).*

**Staff: bookings, closures, members and the usage report**

![All bookings](figures/screens/staff-bookings.png)

*Figure 9. All bookings of a day (screen 06), with filters by place, member and state.*

![Staff cancellation](figures/screens/staff-cancel-dialog.png)

*Figure 10. A staff cancellation, for example of a no-show: staff decide whether the hours
count toward the member's daily limit (REQ-S-18, CR-08).*

![Close a place](figures/screens/close-place-confirm.png)

*Figure 11. Closing a place for maintenance (screen 07). The confirmation says what happens
to the bookings in that period.*

![Members](figures/screens/members.png)

*Figure 12. Members (screen 09): warnings, block and unblock (REQ-S-21).*

![Usage report](figures/screens/usage-report.png)

*Figure 13. Usage report (screen 10): bookings per day and place type; a group booking counts
once (REQ-S-25).*

**Phone**

![Phone layout](figures/screens/phone-search.png)

*Figure 14. The search on a phone (screen 11). Usability on a phone is where NFR-04 was not met
(Section 7.4).*

## 4. Requirements Engineering

### 4.1 Elicitation and reviews

The requirements come from two elicitation techniques, two reviews and the weekly feedback of
the simulated client. Every answer of the client is recorded in
[docs/04-client-reviews.md](04-client-reviews.md); the team did not answer open questions on
the client's behalf.

| Step | Date | Who | Result | Record |
|------|------|-----|--------|--------|
| Client profile | Before 2026-12-02 (KAN-9) | Serhat (role-player) | Fixed client brief: library, places, booking rules BR-01 … BR-16, priorities | [Section 1](04-client-reviews.md#1-simulated-client-profile) |
| Client interview (technique 1) | 2026-12-02 | Ömer asked, the client answered | Answers Q-01 … Q-17; changes CR-01 … CR-05 | [Section 2](04-client-reviews.md#2-client-interview) |
| Scenario analysis (technique 2) | 2026-12-03 … 2026-12-05 | Taşkın prepared S-01 … S-05 | Open questions SQ-01 … SQ-16, answered by the client on 2026-12-05; CR-07, CR-08 | [Section 3](04-client-reviews.md#3-scenario-analysis) |
| Client review of SRS v0.4 | 2026-12-06 | Client and team | Open points decided; message box added (REQ-U-12); SRS v1.0 baseline | [Section 5](04-client-reviews.md#5-weekly-client-feedback) |
| Independent requirement review | 2026-12-07 | Fevzi, who did not write the SRS | 14 findings IR-01 … IR-14, all accepted by the client; SRS v1.2 | [Section 4](04-client-reviews.md#4-independent-requirement-review) |
| Review of the wireframes | 2026-12-14 | Client | Questions UQ-01 … UQ-12; CR-09, CR-10 | [Section 5](04-client-reviews.md#5-weekly-client-feedback) |
| Change challenge | 2026-12-18 | Client and all members, face to face | CR-11 and its details CD-01 … CD-08 | [Meeting note](meetings/2026-12-18.md) |
| Acceptance review | 2026-12-23 | Client and all members, Teams | Accepted without corrections; the fixes of KAN-73 came on 2026-12-24 | [Record](meetings/acceptance-review-plan.md#record-of-the-session) |

The independent review checked SRS v1.0 against the criteria of the course guide: validity,
consistency, completeness, realism, verifiability, comprehensibility and traceability. For
each requirement the reviewer asked whether a test with one exact expected result can be
written. The most important finding, IR-01, fixed the order of the booking checks, so that a
request that breaks several rules always gets the same reason code
([Section 4.3](04-client-reviews.md#43-order-of-the-booking-checks-ir-01)).

### 4.2 Requirements in the SRS

| Kind | Count | Notes |
|------|------:|-------|
| User requirements | 12 | REQ-U-01 … REQ-U-12; 10 Must, 1 Should (message box), 1 Could (usage report) |
| System requirements | 26 | REQ-S-01 … REQ-S-26, each with boundaries and error outcomes (Appendix B) |
| Non-functional requirements | 6 | NFR-01 … NFR-06, each with a measurable threshold accepted by the client |
| Development requirements | 5 | DEV-01 … DEV-05, for example 80 % line coverage of the rules and services |
| Form-based specifications | 2 | FS-01 Create booking, FS-02 Close a place for maintenance |
| Decision table | 1 | DT-01 Booking request validation |
| Assumptions | 6 | A-01 … A-06, for example the library time zone `Europe/Istanbul` |

The user requirements:

| ID | Requirement (short) | Priority |
|----|---------------------|----------|
| REQ-U-01 | Members see the free places for a date and time, by floor and type | Must |
| REQ-U-02 | Members book a free place for 1 to 3 full hours | Must |
| REQ-U-03 | Members book a group room for a group | Must |
| REQ-U-04 | Members see their upcoming and past bookings | Must |
| REQ-U-05 | Members cancel their own or their group's booking | Must |
| REQ-U-06 | Staff see all bookings and cancel any booking | Must |
| REQ-U-07 | Staff close a place for maintenance; bookings are moved or cancelled | Must |
| REQ-U-08 | Staff enter closed days | Must |
| REQ-U-09 | Staff warn and block members and remove a block | Must |
| REQ-U-10 | The Library Manager sees a usage report | Could |
| REQ-U-11 | Members and staff log in; the role decides what they see | Must |
| REQ-U-12 | Members get a message when someone else changes their booking | Should |

### 4.3 How the SRS evolved

The SRS reached version 1.35 on 2026-12-23. Every version names its Jira item
([change history](02-srs.md#13-change-history)). The main steps:

| Version | Date | Step |
|---------|------|------|
| 0.1 – 0.4 | 2026-12-05 | Structure, requirements, interfaces; aligned with the scenario session |
| 1.0 | 2026-12-06 | First baseline after the client review |
| 1.2 | 2026-12-07 | Findings of the independent review |
| 1.3 | 2026-12-08 | Full traceability matrix |
| 1.5 | 2026-12-12 | NFR-01 … NFR-06, FS-01, FS-02, DT-01 |
| 1.6 – 1.23 | 2026-12-13 … 2026-12-19 | Implementation state recorded item by item |
| 1.24 | 2026-12-19 | Requirement change CR-11 |
| 1.25 – 1.35 | 2026-12-19 … 2026-12-23 | Final state of the implementation, NFR results, KAN-72 and KAN-73 |

### 4.4 Traceability

Section 12 of the SRS has one row for every requirement: its source (client answer, rule or
change), its acceptance criterion, the tests that check it, the code and its state. The update
rule of Section 12 asks every pull request that changes a requirement or its tests to update its
row. In the final state, all user and system requirements are implemented, and
five of the six non-functional requirements are met.

An example row, REQ-U-03 (group room booking): source BR-09 and Q-11 → acceptance criterion
in S-04 → tests of KAN-40 and the acceptance test of S-04 → code in `BookingServiceImpl` and the
booking page of KAN-56 → implemented.

### 4.5 Decisions of the simulated client

| Date | About | Decision | Effect |
|------|-------|----------|--------|
| 2026-12-02 … 2026-12-05 | Interview and scenarios | CR-01 … CR-08 | The first requirements |
| 2026-12-06 | SRS v0.4 | Accepted; a message box instead of email | SRS v1.0, REQ-U-12 |
| 2026-12-07 | Findings of the independent review | All accepted | SRS v1.2 |
| 2026-12-11 | NFR-01 … NFR-06 | Accepted (NFR-03 as Should) | SRS v1.5 |
| 2026-12-14 | Wireframes | Accepted; CR-09 and CR-10 | Wireframes v1.0 |
| 2026-12-18 | Change challenge | At most 2 bookings per day (CR-11); CD-01 … CD-08 | KAN-42, KAN-46 |
| 2026-12-20 | Team proposal to leave out the floor plans | Not accepted: the floor plans stay | KAN-72 |
| 2026-12-23 | Acceptance review | Accepted without corrections | Final product |

## 5. Design and Architecture

### 5.1 Architecture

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

*Figure 15. Architecture ([UML document, Section 7](03-uml.md#7-architecture-description)).*

| Part | Responsibility |
|------|----------------|
| Web UI (`lms-front`) | Screens for members and staff; a readable text for each reason code |
| Controllers | HTTP mapping, JSON, login and role check (401, 403), reason code to HTTP 400 |
| Services | One use case per method (book, cancel, close a place, …); transactions; messages |
| Rules | The booking checks as plain Java classes, without Spring or a database |
| Repositories | Reading and writing entities with Spring Data JPA |
| SQLite database | Places, users, bookings, closures, closed days, warnings, messages, in a Docker volume |

In Docker Compose the web client runs in an nginx container that also forwards `/api` to the
API container; the database file lives in a named volume, so it survives a restart
([deployment, Section 1](12-deployment.md#1-setup)).

### 5.2 Booking states

```mermaid
stateDiagram-v2
    [*] --> Confirmed : create [all 13 booking checks pass]
    Confirmed --> Confirmed : relocate or trim
    Confirmed --> Cancelled : cancel
    Confirmed --> Completed : end time passed
    Cancelled --> [*]
    Completed --> [*]
```

*Figure 16. States of a booking, simplified. A booking is cancelled by the booker, by staff, by a
maintenance closure or by a closed day; a closure can also move (relocate) or shorten (trim) it.
The full diagram with the reason of each cancellation is in the
[UML document, Section 4](03-uml.md#4-state-diagram-booking).*

Completed is derived from the time and not stored, so no scheduled job is needed. A booking
moved after a maintenance closure keeps its identity, so the usage report counts it once. A
booking ended by a closure or a closed day becomes Cancelled, not Completed, because its hours
must not count toward the daily limit.

### 5.3 Use cases

![Use case diagram](uml/use-case.svg)

*Figure 17. Use case diagram ([UML document, Section 2](03-uml.md#2-use-case-diagram)).*

### 5.4 Important decisions

The full list with alternatives is in the
[architecture decisions](03-uml.md#72-decisions-and-trade-offs).

| Decision | Reason | Price we paid |
|----------|--------|---------------|
| Kanban with XP practices ([proposal](01-proposal.md#1-team-and-method)) | Members have different course schedules; a continuous flow with WIP limits fits better than fixed Sprints | No Sprint Review as a fixed checkpoint; we use weekly flow metrics instead (Section 12.1) |
| One API, one web client, SQLite (AD-01, AD-02) | One system that is easy to build, test and deploy; no database server | One writer at a time; the system runs on one machine |
| Booking rules as plain Java classes (AD-03) | Rules can be developed test-first, with fast tests and a fixed clock | Services must load the data and pass it to the rules |
| Completed derived from the end time (AD-04) | No background job to test or monitor; the state is always current | Every query for Completed bookings compares with the current time |
| Seeded synthetic accounts with two roles (AD-05) | City login is out of scope; synthetic data only | No real identity check |
| Login once with a server session (AD-06) | HTTP Basic checked the password hash on every request and made NFR-01 and NFR-02 fail (D-12) | Sessions are in memory: everybody logs in again after a restart |
| Every transaction takes the write lock at its start (AD-07) | Simultaneous requests for one place run one after another, so exactly one is accepted | Under heavy load requests wait for the lock; this led to D-18, fixed in KAN-73 |

AD-06 replaced our own first decision. HTTP Basic was simple to build, and only the measurement
in CI showed its cost ([root cause analysis](06-tdd-defect-log.md#root-cause-analysis-d-12)).
A session was chosen over a JWT because logout is simply enforced by the server and the
browser keeps only an HttpOnly cookie; the price is CSRF protection on every POST.

## 6. Requirement Changes

CR-01 to CR-11 are recorded with reason, impact and client decision in the
[change log](08-change-and-risk-log.md#13-changes). CR-01 to CR-10 came before the affected rules
were implemented, so they changed documents only. CR-11 changed working code.

| ID | Date | Change | Source |
|----|------|--------|--------|
| CR-01 | 2026-12-02 | Daily limit raised from 2 to 3 hours | Interview, Q-03 |
| CR-02 | 2026-12-02 | Exception for a low booking rate removed | Interview, Q-14 |
| CR-03 | 2026-12-02 | A group room is booked for exactly its capacity | Interview, Q-11 |
| CR-04 | 2026-12-02 | Bookings move to a free place of the same type after maintenance, otherwise they are cancelled | Interview, Q-07, Q-08 |
| CR-05 | 2026-12-02 | Usage report reduced to bookings per day and type | Interview, Q-15, Q-16 |
| CR-06 | 2026-12-03 | Warn and block, and closed days, are Must | Team finding, client answer Q-16 |
| CR-07 | 2026-12-05 | Group rooms move only to a room of the same capacity | Scenario session, SQ-12 |
| CR-08 | 2026-12-05 | Hours lost through maintenance never count; staff decide for other cancellations | Scenario session, SQ-07, SQ-11, SQ-13 |
| CR-09 | 2026-12-14 | Every member of a group may see and cancel the group booking | Wireframe review, UQ-04 |
| CR-10 | 2026-12-14 | New messages are marked and counted in the menu | Wireframe review, UQ-05 |
| CR-11 | 2026-12-18 | At most 2 counted bookings per day | Change challenge, meeting |

### 6.1 CR-11: at most 2 bookings per day

The client chose this change in the meeting of 2026-12-18. All details are in the
[impact analysis](08-change-and-risk-log.md#15-cr-11-impact-analysis-at-most-2-bookings-per-day).

| | |
|---|---|
| **Old criterion** (REQ-S-11, version 2) | More than 3 counted hours on one day are rejected with `DAILY_LIMIT`. The number of bookings is not limited |
| **New criterion** (REQ-S-11, version 3) | As before, and a third counted booking on one day is rejected with `DAILY_BOOKING_COUNT`. Example: with 09:00–10:00 and 12:00–13:00 booked, 15:00–16:00 is rejected |
| **Also revised** | REQ-S-12 (simultaneous requests), REQ-S-22 (rejection reasons), FS-01 and DT-01 |
| **Implementation** | KAN-46, three TDD cycles ([log](06-tdd-defect-log.md#kan-46-at-most-2-bookings-per-day-requirement-change-cr-11-ömer)) |
| **Revised tests** | 17 new test methods (30 runs). No existing test was changed or removed, because the 3-hour limit stays |

| Regression run | Tests | Failed |
|----------------|------:|-------:|
| `main` before the change (`f90c8b2`) | 264 | 0 |
| New tests, old code (`99a440d`) | 281 | 20, all of them new tests |
| End of the code change (`9c217ba`) | 291 | 0 |
| End of the item, with the 3 NFR tests | 294 | 0 |
| After merging `main` (`2427b49`) | 321 | 0 |

The second and third run leave out the 3 NFR tests. Figure 6 shows the rule in the web client.

## 7. Testing Outcomes

### 7.1 Test-driven development

The [TDD log](06-tdd-defect-log.md) records 74 cycles in 20 work items, and every member has
their own cycles:

| Member | Cycles | Items |
|--------|-------:|-------|
| Taşkın | 31 | KAN-35, 38, 41, 45, 47, 49, 53, 57, 60 |
| Hasan | 12 | KAN-29, 48, 50 |
| Ömer | 11 | KAN-40, 46 |
| Fevzi | 10 | KAN-30, 31, 52, 73 |
| Serhat | 10 | KAN-28, 36 |

The numbers show where the rules were implemented, not how much each member contributed; the
[contribution table](07-evidence-index.md#3-contribution-of-each-member) covers the other work.
Tests that passed on their first run are marked in the log and not counted as Red. The first
cycle of KAN-28 has no separate Red commit.

### 7.2 A representative TDD cycle: simultaneous requests (KAN-31)

| Step | Content |
|------|---------|
| Rule | REQ-S-10: when several overlapping requests for the same place arrive at the same time, exactly one booking is created and all others are rejected with `OVERLAP` |
| Test | `BookingConcurrencyIntegrationTest`: 5 threads start together and 5 seeded members request G-03 for the same two hours; the test is repeated 10 times; connection pool of 5 as in production, own SQLite file, fixed clock |
| Red | 10 of 10 repetitions failed: the other requests ended with `CannotAcquireLockException … [SQLITE_BUSY] The database file is locked` instead of `OVERLAP`. No double booking was stored, but members would have got a server error (D-10) |
| Green | Every transaction starts as `IMMEDIATE` and waits up to 10 s for the write lock (AD-07, `cf11b4a`); no Java code changed |
| Result | 10 of 10 repetitions pass; the test runs in every CI build. KAN-48 showed that such a test can fail: with the old transaction mode all 10 repetitions of the closure concurrency test failed |

The cycle shows why the team wrote the test first: a manual check with one browser could not
have produced five requests in the same moment.

### 7.3 Automated checks

- **Tests:** 338 run, 0 failed on `v0.9.0`, in CI and on a laptop on 2026-12-21
  ([SRS, NFR-01](02-srs.md#nfr-01-booking-response-time)). 340 run, 0 failed on a laptop on
  2026-12-23, after the two new tests of KAN-73
  ([log](06-tdd-defect-log.md#kan-73-deferred-defects-d-17-d-18-and-d-20-fixed-fevzi)).
- **Web client:** it has no automated tests of its own. CI checks its code style and its build;
  the screens, also the floor plans, were checked by hand
  ([UI review](10-ui-design.md#9-ui-review-after-implementation)).
- **Coverage:** the build fails below 80 % line coverage of the booking rules and services
  ([DEV-05](02-srs.md#12-traceability)).
- **Acceptance:** 11 automated tests for Q-17 and S-01 to S-05
  ([traceability](02-srs.md#12-traceability)).
- **Fault injection:** a wrong comparison in the overlap rule was found by 2 failing tests of 114
  ([KAN-54](06-tdd-defect-log.md#kan-54-controlled-fault-injection-on-the-overlap-rule-fevzi)).
- **A real CI failure and its fix:** the login change broke the restart check. Only the `docker`
  job noticed it (D-16, [analysis](06-tdd-defect-log.md#d-16-restart-check-used-the-old-login-configuration)).

### 7.4 Non-functional requirements

Final checks on `v0.9.0`; conditions and all runs are in
[SRS Section 7](02-srs.md#7-non-functional-requirements).

| Requirement | Threshold | First result | Result on `v0.9.0` | State |
|-------------|-----------|--------------|--------------------|-------|
| NFR-01 Booking response time | p95 ≤ 500 ms, 0 % HTTP 5xx | 1,405 ms (2026-12-15) | 361 ms, 0 HTTP 5xx (CI) | Met |
| NFR-02 Search response time | p95 ≤ 500 ms, 0 % HTTP 5xx | 1,315 ms (2026-12-15) | 201 ms, 0 HTTP 5xx (CI) | Met |
| NFR-03 Staff close a place without training | 3 of 3 participants, each ≤ 2 min | – | 3 of 3, longest 66.3 s | Met |
| NFR-04 Group booking on a phone | 3 of 3 participants, each ≤ 3 min | 1 of 3 | 2 of 3 in the repeat, longest 55 s | **Not met** |
| NFR-05 Stored passwords | 0 passwords without a BCrypt hash | 0 of 6,022 | 0 of 6,022 | Met |
| NFR-06 Data kept after a restart | 100 % | 100 of 100 bookings | 100 of 100 bookings, 324 places, 22 accounts | Met |

![NFR-01 and NFR-02 response times](figures/nfr-response-times.svg)

*Figure 18. 95th percentile response times of NFR-01 and NFR-02 on the 2-CPU CI runner: the
first check, the check after the login change of KAN-53 (2026-12-18) and the check of `v0.9.0`.*

Limits of these results:

- **NFR-01 varies between runs.** One CI run of 2026-12-19 gave 691 ms and failed the build
  ([KAN-46 findings](06-tdd-defect-log.md#kan-46-at-most-2-bookings-per-day-requirement-change-cr-11-ömer)).
- **The database connection changed after these checks.** Since KAN-73 the application uses one
  connection instead of five. Four runs on a laptop gave a p95 of 164–204 ms for NFR-01 and
  89–104 ms for NFR-02, with 0 HTTP 5xx. The SRS does not count them as a check of a release.
- **NFR-01 and NFR-02 were not repeated with Docker Compose,** because no load client can send
  the workload to a running system from outside.
- **NFR-03:** the database was not reset before the second participant.
- **NFR-04:** two participants of the first run used a desktop browser in phone view, and one of
  them failed because the database was not reset. The repeat followed the procedure. There the one
  failure was a wrong booking, an individual room instead of a group room, not a slow one.

### 7.5 Defects

The [defect summary](06-tdd-defect-log.md#defect-summary) lists 20 defects: 5 High, 5 Medium and
10 Low. All are fixed. On 2026-12-20 the team deferred the last three (D-17, D-18, D-20); KAN-73
fixed them on 2026-12-23. The most serious was D-18: after a lock timeout a booking could be stored
although the member got an error. A test that failed before the fix now checks this in every build.

| ID | Defect in short | Class | Severity | Fixed in |
|----|-----------------|-------|----------|----------|
| D-01 | The midnight test hid the missing same-day check | Boundary | Medium | KAN-28 |
| D-02 | Old duration check left above the new one, wrong message | Logic | Low | KAN-28 |
| D-03 | Null check after the first use of the value | Logic | Medium | KAN-28 |
| D-04 | Test row broke two rules at once | Boundary | Low | KAN-28 |
| D-05 | Test depended on the real date | Configuration | Low | KAN-29 |
| D-06 | SRS check order contradicted REQ-S-07 | Requirement | Medium | KAN-29 |
| D-07 | Service tests depended on the real date | Configuration | Low | KAN-35 |
| D-08 | Time rules ran before the 404 look-ups | Logic | Medium | KAN-35 |
| D-09 | Clock followed the time zone of the server | Configuration | High | KAN-35 |
| D-10 | Simultaneous requests failed with `SQLITE_BUSY` | Concurrency | High | KAN-31 |
| D-11 | Rejection without a reason code would give HTTP 500 | Logic | Low | KAN-35 |
| D-12 | Password hash checked on every request, p95 1.2–1.4 s | Performance | High | KAN-53 |
| D-13 | Test data would let the daily limit hide `OVERLAP` | Logic | Low | KAN-36 |
| D-14 | Draft booked without a transaction, double bookings in the test | Concurrency | High | KAN-40 |
| D-15 | Load test left rows of the new participant table | Integration | Low | KAN-40 |
| D-16 | NFR-06 restart check still used the old login | Configuration | Medium | KAN-53 |
| D-17 | Booking request without `placeId` answers 500 instead of 400 | Boundary | Low | KAN-73 |
| D-18 | After a lock timeout a booking is stored although the member gets an error | Concurrency | High | KAN-73 |
| D-19 | Message box loaded twice in development, no message shown as "New" | Integration | Low | KAN-52 |
| D-20 | Cancel dialog of a 1-hour booking: "All 1 booked hours still count" | Boundary | Low | KAN-73 |

By class: 1 requirement, 5 logic, 4 boundary, 2 integration, 4 configuration, 3 concurrency and
1 performance defect. Four of the five High defects were concurrency or time problems (D-09,
D-10, D-14, D-18).

Three findings changed how we work:

| Defect | What we changed |
|--------|-----------------|
| D-10: simultaneous requests ended in a server error instead of `OVERLAP` | Every transaction takes the write lock first (AD-07); concurrency tests run on every pull request |
| D-05, D-07, D-09: tests and code depended on the date or time zone of the computer | Tests use a fixed clock; the application uses the library's time zone |
| D-12: the password hash was checked on every request | Login with a session (AD-06); a p95 above 500 ms fails the build |

## 8. Continuous Integration and Delivery

### 8.1 Pipeline

The pipeline is stored in the repository (`.github/workflows/ci.yml` and `release.yml`) and runs
on GitHub Actions.

| Workflow | Job | Runs when | Content |
|----------|-----|-----------|---------|
| CI | `backend` | Every pull request and every push to `main` | `./mvnw -B verify`: all tests, the coverage check and the NFR tests; uploads `junit-reports`, `jacoco-report` and `nfr-results`, also when tests fail |
| CI | `frontend` | Same | `npm ci`, `npm run lint`, `npm run build` |
| CI | `docker` | Same | Builds both images, starts the system, checks health and the NFR-06 restart check, checks that the web client forwards `/api`, prints the container logs when a step failed |
| Release | `checks` | A tag `v*` is pushed | The same three CI jobs |
| Release | `publish` | All checks passed | Checks the tag and pushes both images to the GitHub Container Registry with the version and `sha-<commit>` tags |
| Release | `test-deploy` | The images are published | On a new runner: starts the published images, compares their commit with the tag, checks health and one login |

A failed check stops the packaging: the controlled exercise with the tag
`v0.0.1-exercise.1` failed in `checks`, so `publish` and `test-deploy` did not run
([deployment, Section 4.5](12-deployment.md#45-a-failed-check-stops-the-packaging)).

### 8.2 CI history

![CI runs per week](figures/ci-runs.svg)

*Figure 19. Workflow runs of CI and Release per week, from the GitHub Actions API on
2026-12-30.*

From 2026-12-02 to 2026-12-30 GitHub Actions ran 197 workflow runs: 182 passed, 13 failed and 2
never started (they stayed queued on 2026-12-07). Week 3 had the most runs, 96, as most of the
booking rules were implemented then.

| Failed runs | Count | What happened |
|-------------|------:|---------------|
| Pull requests before their merge | 10 | KAN-27, KAN-34, KAN-37, KAN-43 (4), KAN-53, KAN-55 and KAN-46. The checks stopped the change before it reached `main`; the KAN-43 runs measured NFR-01 and NFR-02 for the first time, and the KAN-46 run is the NFR-01 run of 691 ms (Section 7.4) |
| Release of the exercise tag | 1 | The controlled failure exercise of Section 8.1 |
| Pushes to `main` | 2 | The `backend` job (`./mvnw -B verify`) failed after the merge of pull request #57 on 2026-12-21 (`a0e545d`) and after the merge of pull request #62 on 2026-12-24 (`421b957`) |

The run logs of the two failures on `main` were not saved in the repository, so the failing test
is not recorded. The next commit on `main` passed all checks both times
(`7d0bfd3`, the commit of `v0.9.0`, on 2026-12-21; `2b201a9` on 2026-12-26). A test that varies
between runs, such as NFR-01 (Section 7.4), is a possible cause; this was not checked.

### 8.3 Releases

| Version | Date | Commit | Release run | Content |
|---------|------|--------|-------------|---------|
| `v0.1.0` | 2026-12-19 | `c626a89` | [50514765989](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/actions/runs/50514765989) | First published images |
| `v0.9.0` | 2026-12-21 | `7d0bfd3` | [50749823034](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/actions/runs/50749823034) | Feature freeze; the final checks of Section 7.4 |
| `v1.0.0` | See the release page | See the [release page](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/releases/tag/v1.0.0) | See the release page | Floor plans (KAN-72), the last three defect fixes (KAN-73) and the final documents |

Each image carries its commit in the label `org.opencontainers.image.revision`, and a published
version is never rebuilt from another commit. The images
`ghcr.io/fevzibagriacik/library-study-room-api` and
`ghcr.io/fevzibagriacik/library-study-room-web` are public since 2026-12-30, so a release can be
started without an account ([deployment, Section 4.3](12-deployment.md#43-start-a-published-version)).

### 8.4 Deployment and recovery

| Check | Result | Record |
|-------|--------|--------|
| Upgrade `v0.1.0` → `v0.9.0` with data | 38 s; 8 of 8 bookings unchanged | [Section 9](12-deployment.md#9-upgrade-and-rollback-rehearsal) |
| Rollback to `v0.1.0` | 75 s; the 8 bookings are back, the 1 booking made on `v0.9.0` is lost, as expected | [Section 9](12-deployment.md#9-upgrade-and-rollback-rehearsal) |
| Backup and restore after a deleted volume | 6 s and 7 s; 8 of 8 bookings unchanged | [Section 6.1](12-deployment.md#61-rehearsal) |
| Broken deployment (controlled exercise) | Detected after 7 s, repaired in 9 s, no data lost | [Section 8](12-deployment.md#8-failed-deployment-exercise-controlled) |
| Setup of `v0.9.0` by a member who did not build it | About 3 min from `git clone`, after about 21 min for Docker and WSL | [Section 10](12-deployment.md#10-independent-setup-of-v090) |

The last setup was planned with the README only. The member also had help from an AI assistant, so
it does not prove that the README alone is enough.

The application writes operational logs for rejected requests, cancellations, closures, closed
days and unexpected errors (KAN-60), and `/actuator/health` serves as the health check of Docker Compose and of the release pipeline
([deployment, Section 5](12-deployment.md#5-operational-logs)).

## 9. Unresolved Limitations

State of `v1.0.0`: the code of `main` on 2026-12-26, with KAN-72 and KAN-73. No defect is open
([defect log](06-tdd-defect-log.md#open-defects)).

| Limitation | Practical effect | Workaround |
|------------|------------------|------------|
| NFR-04 is not met | Some first-time users will not manage a group booking on a phone. On a narrow screen the *Book* button is cut off, and messages can be above the visible part ([problems seen](10-ui-design.md#91-usability-checks-on-v090-kan-61)) | Scroll sideways and up, or use a laptop |
| The final checks were made on `v0.9.0`, before KAN-72 and KAN-73 | No repeat of the usability tests, the upgrade and the rollback with the later changes is recorded | The automated tests and the restart check (NFR-06) run in CI on every pull request |
| Two failed CI runs on `main` were not analysed (Section 8.2) | The failing test of those runs is unknown | The next commit passed all checks; every pull request runs the same checks |
| Floor plans show closed places like booked ones | Members cannot see why a place is not available ([UI review](10-ui-design.md#9-ui-review-after-implementation)) | Choose another place or time |
| No automated tests of the web client | Mistakes on the screen are found only by hand, as D-20 was | Manual check before a release |
| SQLite on one machine | No second instance to take over; one writer at a time | Backup before every upgrade |
| Sessions in memory | Every restart logs all users out | Log in again |
| Images for `linux/amd64` only | Slower start on Apple Silicon, under emulation | [Setting in Section 4.3](12-deployment.md#43-start-a-published-version) |
| Simulated client, synthetic data | The rules were never checked by a real library | None in this project |

## 10. Deviations from the Plan

| Plan | What happened | Reason and effect |
|------|---------------|-------------------|
| 6 group study rooms ([proposal](01-proposal.md#2-client-profile)) | 324 places of three types, with relocation, closed days, warnings and a message box | The client interview showed a larger need. More staff functions than planned; scope growth (R-03) stayed one of the highest risks |
| Six weeks in the course guide | Five weeks, 2026-11-28 to 2027-01-01 ([schedule](01-proposal.md#15-schedule)) | The progress report was given in the middle of the project, in week 3 |
| A team meeting every week | Three team meetings of week 1 and the client meeting of 2026-12-18 in week 3 have [notes](meetings/); the rule was removed on 2026-12-15 ([working agreement 1.3](00-working-agreement.md#8-changing-this-agreement)) | Metrics, improvements and changes to the agreement may be decided in a pull request instead |
| A risk review at every checkpoint | Weeks 2 and 3 not held; the review of week 5 was held early, on 2026-12-20 ([risk reviews](08-change-and-risk-log.md#21-risk-reviews-at-checkpoints)) | Between the reviews of 2026-12-05 and 2026-12-20 only R-01 and R-04 were updated, each in its own work item |
| Change challenge (1) or (2) of the proposal | The client chose (1), CR-11 | An early draft named (2) and a client session that did not take place. The review of pull request #34 found the error and the text was corrected |
| Floor plans as part of the search | Not in `v0.9.0`; built in KAN-72 on 2026-12-23; in `v1.0.0` | The team proposed to leave the plans out; the client did not accept this on 2026-12-20 ([feedback](04-client-reviews.md#5-weekly-client-feedback)). They were built after the usability tests, so they were not part of them |
| Client acceptance on the published images of `v0.9.0` | The session on 2026-12-23 showed the newest `main` of that day | The exact commit was not noted. KAN-73, with the fixes of D-17, D-18 and D-20, was merged on 2026-12-24, so the client did not see these fixes ([record](meetings/acceptance-review-plan.md#record-of-the-session)) |

## 11. Risks

The [risk register](08-change-and-risk-log.md#2-risk-register) started with the six risks of
the proposal; R-07 was added on 2026-12-03.

| ID | Risk | Final likelihood / impact | Final status |
|----|------|---------------------------|--------------|
| R-01 | Two simultaneous requests create a double booking | Medium / High | Open, controlled: write lock at the start of every transaction (AD-07), concurrency tests in every build; D-18 fixed on 2026-12-23 |
| R-02 | The team is new to Spring Boot, TDD or Docker | Low / Medium | Closed on 2026-12-20: every member finished TDD items; CI, Docker Compose and release images run |
| R-03 | Scope grows beyond the MVP | High / High | Open: the scope grew from 6 rooms to 324 places; deferred features and the change log kept it under control |
| R-04 | Requirements are ambiguous because the client is simulated | Low / Medium | Closed on 2026-12-20: no open question to the client |
| R-05 | Schedules conflict; reviews and merges wait too long | Medium / Medium | Open: weekly flow metrics and the pull request template; the last two weeks include the holidays |
| R-06 | Answers of the simulated client change without a record | Low / Medium | Open: every client decision is recorded, and rule changes go through the change log |
| R-07 | Rules are implemented before open questions are answered | Medium / Medium | Closed on 2026-12-05: all scenario questions answered by the client |

Two risks showed up during the project. The scope grew as R-03 feared, and the deferred features
and the change log kept it under control. The concurrency risk R-01 showed up as the defects D-10
and D-18, both found by tests; D-18 was in `v0.1.0` and `v0.9.0` and is fixed in `v1.0.0`.

## 12. Process Learning

### 12.1 Flow

The figures in this section are drawn from the [Jira export](evidence/jira/) of 2026-12-30 and
follow the definitions of the [process metrics](05-process-metrics.md): cycle time runs from the
first move to In Progress to the move to Done.

![Cumulative flow diagram](figures/cfd.svg)

*Figure 20. Cumulative flow diagram: the number of items in each column at the end of every
day. The board filled up in week 2 and was worked off in weeks 3 and 4; at the data cutoff all
62 items are Done.*

![Weekly throughput and cycle time](figures/weekly-flow.svg)

*Figure 21. Items done and average cycle time per week.*

| Week | Items done | Average cycle time (days) | Returned from Review |
|------|-----------:|--------------------------:|---------------------:|
| 1 | 9 | 1.42 | 6 of 9 |
| 2 | 8 | 0.90 | 2 of 8 |
| 3 | 22 | 1.39 | 7 of 22 |
| 4 | 18 | 1.13 | 7 of 18 |
| 5 (until 2026-12-30 17:35) | 4 | 2.88 | 2 of 4 |

Week 5 was recorded before its end, with the data until 2026-12-30 17:35. It has only four items,
three documents and the version change for the release, so it cannot be compared with the other
weeks. KAN-74 (this update, the tag and the release `v1.0.0`) started after that time.

![Cycle time per item](figures/cycle-time-items.svg)

*Figure 22. Cycle time of every item by the week in which it was done. Items above the 2-day
line are named.*

Most items took less than one day. Of the 14 items above 2 days, 9 are documents or records
(KAN-2, KAN-8, KAN-20, KAN-24, KAN-33 wireframes, KAN-42, KAN-65, KAN-67, KAN-70); the other 5 are the CI setup,
two rules, the deferred defect fixes and the deployment rehearsal (KAN-13, KAN-36, KAN-40,
KAN-73, KAN-60). The
board shows no WIP limit that stayed broken: the 10 recorded breaches lasted between a few
seconds and 54 minutes ([process metrics](05-process-metrics.md#2-weekly-summary)).

Source: [process metrics](05-process-metrics.md#2-weekly-summary).

### 12.2 Process improvements

| Improvement | Before | After | What we can say |
|-------------|--------|-------|-----------------|
| 1. Pull request template with a self-review list | Week 1: 6 of 9 items returned from Review; average cycle time 1.42 days | Week 2: 2 of 8, 0.90 days. Week 3: 7 of 22, 1.39 days. Week 4: 7 of 18, 1.13 days. Week 5: 2 of 4, 2.88 days | In weeks 2 to 4 the share of returns stayed below week 1 (67 %), but it rose from week 2 on: 25 %, 32 %, 39 %. The cycle time was lower in weeks 2 and 4 and about the same in week 3. Week 5 has too few items to compare |
| 2. Large items are split before they start | 2 of 10 items took more than 2 days; average 2.08 days | First measurement (2026-12-19): 0 of 14 items, average 0.28 days. End of week 4: 4 of 24 items, average 0.94 days. 2026-12-26: 5 of 26 items, average 1.13 days. 2026-12-30: 6 of 28 items, average 1.22 days | The average is still lower, but the share of items over 2 days did not fall (20 % before, 21 % on 2026-12-30). The first measurement covered a short period and looked too good. Only 4 of the 28 items came from a split, so we cannot credit the splitting alone |

Source: [process improvements](05-process-metrics.md#6-process-improvements).

### 12.3 Contribution

![Work items and TDD cycles per member](figures/members.svg)

*Figure 23. Jira items assigned to each member and TDD cycles in the TDD log.*

Every member has Jira items, TDD cycles, code, documents and reviews; one example of each per
member is in the [contribution table](07-evidence-index.md#3-contribution-of-each-member).
The item counts do not measure effort: a document item and a rule with five TDD cycles count the
same. Appendix A lists every item with its assignee.

### 12.4 Use of AI tools

All five members used AI assistants, mainly Anthropic Claude; GPT was used in KAN-55, KAN-65 and KAN-70,
and recorded what the tool
produced and how the result was checked in the [AI usage log](09-ai-usage-log.md). The tools
drafted texts, tests, code and analyses; the members decided the requirements, ran the tests
and the Git commands, and checked the drafts against the SRS, the client decisions and the test
results. Corrections of AI drafts are recorded there, for example D-19. The last setup of
Section 8.4 also had help from an AI assistant, which is why it does not prove that the README
alone is enough.

### 12.5 What each member learned

In the members' own words.

**Serhat:** "Tracking cycle times and review returns helped me understand how to identify
bottlenecks and evaluate process improvements using actual project data. Managing versioned
releases also taught me the importance of automated CI checks, reproducible deployments and clear
release records, especially when other team members depend on a stable version to continue their
work."

**Ömer:** "Working with small, reviewed pull requests showed me that documents need the same care
as code: two parallel items that both raised the SRS and UI design versions conflicted, and a file
committed with different line endings looked fully changed, so keeping the branch up to date with
main and checking the diff before review saves time."

**Hasan:** "Working with CI checks, test-first development with a fixed Clock and regular pull
request reviews helped us catch mismatches between the SRS and the code before integration, and the
reviews I received showed that a reviewer also finds problems in plans and documents, such as a test
step that would have blocked the later ones. Updating the traceability matrix with each card showed
me the practical value of keeping requirements, code and tests in sync, and that documents must be
checked against main again before merging because they go out of date quickly."

**Fevzi:** "Writing the failing test first (Red, Green, Refactor) made the business rules and their
edge cases clear before the code, and the concurrency test of KAN-31 found server errors for
simultaneous requests that manual checks would have missed. The usability tests of KAN-61 showed
that passing tests are not enough: real users booked the wrong room type and missed messages above
the visible part of the phone screen, so a requirement is only verified when real users try it."

**Taşkın:** "Measuring the response times in CI showed me that the slow part was not the booking
logic but the password check on every request, so I learned to look for the cause with data before
changing the code. Rehearsing the upgrade, the rollback and the restore showed me that a recovery
plan is reliable only after someone has tried it: only then did we see that the published images
need an extra setting on my Mac. A review also found a time zone error that my tests could not show,
because my laptop was already set to Istanbul time."

## 13. Change History

| Version | Date | Change | Jira |
|---------|------|--------|------|
| 0.1 | 2026-12-24 | First draft with the data of 2026-12-23 | KAN-67 |
| 0.2 | 2026-12-24 | Floor plans (KAN-72) and the fixes of D-17, D-18 and D-20 (KAN-73) included | KAN-67 |
| 0.3 | 2026-12-26 | Process metrics of week 4; both process improvements measured again (Section 12) | KAN-67 |
| 1.0 | 2026-12-26 | Process metrics of week 5 (until 2026-12-26 16:50); third measurement of process improvement 2; list of open points removed | KAN-67 |
| 1.1 | 2026-12-30 | Final release `v1.0.0`; week 5 with all items until 2026-12-30 17:35; fourth measurement of process improvement 2; Jira export, public repository and packages, client acceptance of 2026-12-23. Extended with the project context, requirements engineering, design, CI history, risks, screenshots of the running product, figures from the Jira and CI data, Appendices A and B, and a PDF of the report | KAN-74 |

## Appendix A. Jira work items

All 62 items of the [Jira export](evidence/jira/KAN-issues-2026-12-30.csv) of 2026-12-30, all in
the state Done. *Week* is the week in which the item was done for the process metrics; *Cycle* is
the cycle time in days; *Returns* counts the moves from Review back to work. KAN-1 was done on
2026-11-26, before the first week. The keys KAN-3 … KAN-7, KAN-12, KAN-14, KAN-16, KAN-21,
KAN-23 and KAN-71 belong to deleted items. KAN-74, this update, started after the export.
*Resolved* is the date Jira gives, the last Done. KAN-55 was done on 2026-12-18 and reopened on
2026-12-21; its cycle time and week use the first Done. KAN-70 was moved back to Review three
seconds after its first Done on 2026-12-19; its cycle time uses the second Done, on 2026-12-21. Both
follow the [process metrics](05-process-metrics.md#71-items-done).

| Key | Summary | Assignee | Resolved | Week | Cycle | Returns |
|-----|---------|----------|----------|-----:|------:|--------:|
| KAN-1 | Initialize repository with README | Fevzi | 2026-11-26 | – | – | – |
| KAN-2 | Define team working agreement | Fevzi | 2026-11-29 | 1 | 3.92 | 1 |
| KAN-8 | Write project proposal and submit for approval | Ömer | 2026-12-02 | 1 | 2.92 | 2 |
| KAN-9 | Create simulated client profile | Serhat | 2026-12-02 | 1 | 0.60 | 0 |
| KAN-10 | Set up backend skeleton with SQLite database (Spring Boot) | Serhat | 2026-12-02 | 1 | 1.18 | 1 |
| KAN-11 | Set up frontend skeleton (React Vite) | Fevzi | 2026-12-02 | 1 | 0.21 | 0 |
| KAN-13 | Set up Continuous Integration (CI) pipeline (build, test) | Hasan | 2026-12-04 | 1 | 2.46 | 2 |
| KAN-15 | Create change and risk log | Taşkın | 2026-12-04 | 1 | 0.66 | 1 |
| KAN-17 | Set up repository conventions and the process metrics document | Fevzi | 2026-12-06 | 2 | 0.58 | 0 |
| KAN-18 | Prepare and conduct client interview | Ömer | 2026-12-02 | 1 | 0.07 | 0 |
| KAN-19 | Conduct scenario analysis | Taşkın | 2026-12-03 | 1 | 0.80 | 1 |
| KAN-20 | Arrange independent requirement review | Fevzi | 2026-12-08 | 2 | 2.46 | 0 |
| KAN-22 | Review open questions with the simulated client and update the change and risk log | Ömer | 2026-12-05 | 2 | 1.13 | 1 |
| KAN-24 | Specify NFRs, form-based specifications and a decision table | Taşkın | 2026-12-13 | 3 | 4.21 | 2 |
| KAN-25 | Create UML models | Fevzi | 2026-12-08 | 2 | 0.13 | 0 |
| KAN-26 | Create traceability matrix | Hasan | 2026-12-08 | 2 | 0.98 | 0 |
| KAN-27 | Implement place model with synthetic seed data | Hasan | 2026-12-07 | 2 | 0.46 | 0 |
| KAN-28 | Implement booking duration and opening hours rules with TDD | Serhat | 2026-12-06 | 2 | 0.26 | 0 |
| KAN-29 | Implement booking window and started hour rules with TDD | Hasan | 2026-12-13 | 3 | 1.32 | 1 |
| KAN-30 | Implement overlap check for bookings with TDD | Fevzi | 2026-12-13 | 3 | 1.98 | 0 |
| KAN-31 | Prevent double booking under concurrent requests with TDD | Fevzi | 2026-12-14 | 3 | 0.98 | 0 |
| KAN-32 | Write initial SRS: user and system requirements | Taşkın | 2026-12-06 | 2 | 1.23 | 1 |
| KAN-33 | Design main screens as wireframes | Ömer | 2026-12-14 | 3 | 8.14 | 1 |
| KAN-34 | Implement login and roles | Serhat | 2026-12-14 | 3 | 1.68 | 0 |
| KAN-35 | Implement booking creation endpoint | Taşkın | 2026-12-14 | 3 | 1.94 | 0 |
| KAN-36 | Implement daily limit and one place at a time for a member with TDD | Serhat | 2026-12-17 | 3 | 2.87 | 1 |
| KAN-37 | Enforce coverage of the core business logic in CI | Hasan | 2026-12-14 | 3 | 0.34 | 0 |
| KAN-38 | Implement free place search | Taşkın | 2026-12-15 | 3 | 0.03 | 0 |
| KAN-39 | Implement member screens: login, free place search and booking | Hasan | 2026-12-16 | 3 | 1.32 | 2 |
| KAN-40 | Implement group bookings with TDD | Ömer | 2026-12-17 | 3 | 2.17 | 0 |
| KAN-41 | Implement cancellation and the member's booking list with TDD | Taşkın | 2026-12-18 | 3 | 0.08 | 0 |
| KAN-42 | Record and analyse the requirement change challenge | Hasan | 2026-12-19 | 4 | 2.26 | 3 |
| KAN-43 | Implement measurable NFR checks | Taşkın | 2026-12-15 | 3 | 0.15 | 1 |
| KAN-44 | Write the integrated progress report | Fevzi | 2026-12-16 | 3 | 1.11 | 0 |
| KAN-45 | Package with Docker Compose and make the first test deployment | Taşkın | 2026-12-16 | 3 | 0.36 | 1 |
| KAN-46 | Implement the requirement change with regression tests | Ömer | 2026-12-19 | 4 | 0.95 | 0 |
| KAN-47 | Implement staff booking management with TDD | Taşkın | 2026-12-18 | 3 | 0.07 | 0 |
| KAN-48 | Implement maintenance closure and relocation with TDD | Hasan | 2026-12-19 | 4 | 0.49 | 0 |
| KAN-49 | Implement warn and block with TDD | Taşkın | 2026-12-19 | 4 | 0.59 | 0 |
| KAN-50 | Implement the usage report | Hasan | 2026-12-19 | 4 | 0.03 | 0 |
| KAN-51 | Record a process improvement | Fevzi | 2026-12-18 | 3 | 0.11 | 0 |
| KAN-52 | Implement the message box | Fevzi | 2026-12-19 | 4 | 0.08 | 0 |
| KAN-53 | Check the password once per login to meet NFR-01 and NFR-02 | Taşkın | 2026-12-18 | 3 | 0.58 | 0 |
| KAN-54 | Run a controlled fault-injection check on the overlap rule | Fevzi | 2026-12-18 | 3 | 0.94 | 0 |
| KAN-55 | Publish versioned images from CI | Serhat | 2026-12-21 | 3 | 0.07 | 0 |
| KAN-56 | Add group members to the booking screen | Serhat | 2026-12-19 | 4 | 0.03 | 1 |
| KAN-57 | Implement closed days with TDD | Taşkın | 2026-12-18 | 3 | 0.08 | 0 |
| KAN-58 | Add the staff page for closing a place | Serhat | 2026-12-19 | 4 | 0.74 | 2 |
| KAN-59 | Automate the acceptance scenarios at API level | Fevzi | 2026-12-19 | 4 | 0.30 | 0 |
| KAN-60 | Rehearse deployment, recovery and rollback | Taşkın | 2026-12-23 | 4 | 3.87 | 0 |
| KAN-61 | Run the final NFR and usability checks | Fevzi | 2026-12-22 | 4 | 0.94 | 1 |
| KAN-62 | Hold the client acceptance review | Hasan | 2026-12-21 | 4 | 1.82 | 3 |
| KAN-63 | Complete the defect analysis, risk reviews and deferrals | Ömer | 2026-12-21 | 4 | 1.60 | 0 |
| KAN-64 | Align the SRS, UML models and README with the product | Ömer | 2026-12-22 | 4 | 1.36 | 0 |
| KAN-65 | Compile the AI usage log | Serhat | 2026-12-26 | 5 | 5.10 | 1 |
| KAN-66 | Write the evidence index and open access for the instructor | Hasan | 2026-12-19 | 4 | 0.07 | 0 |
| KAN-67 | Write the final report and the quick-start guide | Taşkın | 2026-12-28 | 5 | 3.80 | 1 |
| KAN-68 | Publish release v1.0.0 | Hasan | 2026-12-30 | 5 | 0.92 | 0 |
| KAN-69 | Prepare and rehearse the demonstration and defense | Ömer | 2026-12-26 | 5 | 1.71 | 0 |
| KAN-70 | Measure the effect of process improvement 2 | Serhat | 2026-12-21 | 4 | 2.41 | 2 |
| KAN-72 | Build the floor plan view (screens 02, 02b, 02c) in the design of the web client | Ömer | 2026-12-23 | 4 | 0.81 | 0 |
| KAN-73 | Fix the open defects that the team deferred on 2026-12-20 | Fevzi | 2026-12-24 | 4 | 2.02 | 1 |

## Appendix B. System requirements

Each requirement in the [SRS](02-srs.md#6-system-requirements) lists its boundaries, its error
outcomes and its tests; all 26 are implemented.

| ID | Requirement | ID | Requirement |
|----|-------------|----|-------------|
| REQ-S-01 | Place catalogue | REQ-S-14 | Group member list |
| REQ-S-02 | Accessibility seats | REQ-S-15 | Cancellation authority |
| REQ-S-03 | Free place search | REQ-S-16 | Effect of a cancellation |
| REQ-S-04 | Full hours | REQ-S-17 | Cancellable bookings |
| REQ-S-05 | Booking duration | REQ-S-18 | Staff cancellation |
| REQ-S-06 | Opening hours | REQ-S-19 | Maintenance closure and relocation |
| REQ-S-07 | Booking window | REQ-S-20 | Closed days |
| REQ-S-08 | Started hour | REQ-S-21 | Warn and block |
| REQ-S-09 | No overlapping bookings for a place | REQ-S-22 | Rejection reason |
| REQ-S-10 | Simultaneous requests for a place | REQ-S-23 | Login and roles |
| REQ-S-11 | Daily limit | REQ-S-24 | Booking list |
| REQ-S-12 | Simultaneous requests of one member | REQ-S-25 | Usage report |
| REQ-S-13 | One place at a time for a member | REQ-S-26 | Message box |
