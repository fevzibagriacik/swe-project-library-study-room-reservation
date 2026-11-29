# Project Proposal: Library Study Room Reservation System

Course: Software Engineering Semester Project · Topic 1 (Study Room and Laboratory Reservation)
Version: 1.0 · Date: 2026-11-29 · Status: Submitted for instructor approval

## 1. Team and Method

| Member | GitHub |
|--------|--------|
| Fevzi  | @fevzibagriacik |
| Hasan  | @Cehang17       |
| Serhat | @SlainST        |
| Ömer   | @Omergezici     |
| Taşkın | @taskinkus27    |

**Roles:** There are no fixed areas of ownership; any member may pull any ready item.
Every member completes at least one TDD cycle and contributes to both code and
documentation. Serhat role-plays the simulated client (see Section 2) and also takes
development work. Fevzi records the meeting notes and the weekly flow metrics.

**Primary method: Kanban.** Our members have different course schedules, so a
continuous flow with explicit WIP limits fits us better than fixed-length Sprints.
The board (Backlog, Ready, In Progress, Review, Done) has written entry and exit
policies, WIP limits (Ready 5, In Progress 4, Review 2), a blocked policy and a
Definition of Done (see `docs/00-working-agreement.md`). We will use flow measures
(cycle time, throughput, WIP, work item age) to find bottlenecks.

We also use XP engineering practices: test-driven development (Red–Green–Refactor)
for core rules, code review of every pull request by another member, and continuous
integration on every pull request. Pair programming is not used.

## 2. Client Profile

**Simulated client:** Library Manager of a mid-sized university library.
This is a simulated client role-played by Serhat, a team member; statements from the
client are labeled as simulated and are not presented as evidence from a real organization.
Serhat prepares a fixed client brief from which requirements are elicited; the other
members ask the questions in client interviews.

- **Context:** The library has 6 group study rooms with different capacities
  (2–8 people). It is open 08:00–22:00. Rooms are currently booked with a paper
  sheet at the front desk or taken on a first-come basis.
- **Goals:** fair access to rooms, no double bookings, less work at the front desk,
  and basic usage information for planning.
- **Decision authority:** approves scope, booking rules and acceptance of the final product.

## 3. Problem and Expected Value

**Problem:** Paper-based booking causes double bookings and disputes, students cannot
see availability before coming to the library, rooms are blocked for long periods by
a few users, and staff spend time managing the sheet.

**Expected value:**
- Students see real-time availability and book a room online.
- The system prevents overlapping bookings, also under simultaneous requests.
- Clear limits (opening hours, duration, cancellation authority) make use fair.
- Staff get an administrator view of all reservations and can take a room out of use.

## 4. System Boundary and Interfaces

**Inside the system:** room catalogue, availability search, reservation creation,
cancellation, a student's own reservation list, administrator view and room maintenance status.

**Interfaces:**
- Web user interface (React single-page application) for students and staff.
- REST API (Spring Boot) used by the web interface.
- PostgreSQL database for rooms, users and reservations.

**Simulated or out of scope:** university single sign-on is replaced by seeded
synthetic users and simple role-based login; no real student data is used.

## 5. Core Capabilities (MVP)

1. **Room availability:** list rooms and free time slots for a chosen date.
2. **Create reservation:** book a room for a time interval, checked against all rules.
3. **Cancel reservation:** the owner or an administrator cancels a reservation; the slot becomes free.
4. **My reservations:** a student sees their upcoming and past reservations.
5. **Administrator view:** see all reservations and mark a room as under maintenance.

**Reservation states:** Requested → Confirmed → Cancelled or Completed.

## 6. Deferred Features

- Integration with external calendars (Google, Outlook).
- Recurring bookings (for example, every Monday 10:00–12:00).
- Email or SMS notifications and reminders.

## 7. Stakeholders

| Stakeholder | Type | Goals | Possible conflicts | Decision authority | Contact |
|-------------|------|-------|--------------------|--------------------|---------|
| Library Manager | Client | Fair use, fewer disputes, usage data | Wants strict limits; students want flexibility | Approves scope and rules | Weekly session (simulated, Serhat) |
| Library staff (administrator) | Operates the system | Simple overview, quick handling of problems | Wants fewer manual steps; manager wants control | Handles daily operations | Via the Library Manager |
| Students | Use the system | Easy and quick booking, long sessions | Want longer and more bookings than limits allow | None; give feedback | Interview and scenario sessions |
| Library security staff | Affected without using | Know which rooms are in use; all rooms empty at closing time | Late bookings delay closing checks | None; input on opening-hour rules | Via the Library Manager (simulated) |
| University IT unit | Affected without using | Low maintenance, secure data, standard deployment | May restrict hosting and integrations | Approves deployment environment | Assumptions recorded; confirmed by role-player |

## 8. Feasibility

- **Technology:** Java 21, Spring Boot, React and PostgreSQL are well documented; the
  team has used Java and SQL in earlier courses.
- **Team capability:** All members have used Java and SQL in earlier courses; Spring Boot,
  React, Docker and TDD are new to most members. Gaps are covered by early skeleton work,
  code reviews and short knowledge-sharing in the weekly meeting.
- **Data:** synthetic seed data only (rooms, users, reservations).
- **Infrastructure:** Docker Compose runs the API, web client and database on one machine.
- **Time:** the MVP is limited to five capabilities; optional features are deferred.
- **External systems:** none required; single sign-on is simulated.

## 9. Initial Risk Register

| ID | Risk | Likelihood | Impact | Owner | Mitigation |
|----|------|------------|--------|-------|------------|
| R-01 | Two simultaneous requests create a double booking | Medium | High | Hasan | Database constraint plus locking; multi-thread integration test |
| R-02 | Team is new to Spring Boot, TDD or Docker; early work is slow | High | Medium | Taşkın | Skeleton in week 1; small first TDD cycles; knowledge-sharing in weekly meetings |
| R-03 | Scope grows beyond the MVP | Medium | High | Ömer | Deferred feature list; scope changes only through backlog and change log |
| R-04 | Requirements are ambiguous because the client is simulated | Medium | Medium | Serhat | Two elicitation techniques; Given–When–Then criteria; independent review |
| R-05 | Members' schedules conflict; reviews and merges wait too long | High | Medium | Fevzi | WIP limits; check Review before pulling new work; blocked policy |

The highest risks are reviewed at each checkpoint.

## 10. Stack and Planned Toolchain

| Area | Tool |
|------|------|
| Backend | Java 21, Spring Boot, Maven Wrapper |
| Testing | JUnit 5, Spring Boot Test, JaCoCo (≥ 80% line coverage on core logic) |
| Database | PostgreSQL |
| Frontend | React (Vite) |
| Packaging and deployment | Docker Compose; health check via `/actuator/health` |
| Version control | GitHub (protected `main`, pull requests, 1 required review, merge commits) |
| CI | GitHub Actions (build, tests, coverage on every pull request) |
| Work tracking | Jira Cloud (Kanban board with WIP limits) |

**Integration:** Every branch, commit and pull request includes the Jira key
(for example `KAN-12-overlap-rule`, `[KAN-12] Add failing test for overlap rule`).
The GitHub for Jira app shows this development work on each Jira issue.

## 11. Candidate Requirements

- **REQ-C1 (overlap):** The system shall reject a reservation whose interval overlaps
  an active reservation for the same room. Intervals [s1, e1) and [s2, e2) overlap
  when s1 < e2 and s2 < e1. Adjacent intervals (10:00–11:00 and 11:00–12:00) are allowed.
- **REQ-C2 (opening hours and duration):** A reservation shall start and end within
  opening hours (08:00–22:00) and last between 30 and 180 minutes.
  (The exact values are assumptions to be confirmed in the client interview.)
- **REQ-C3 (cancellation authority):** Only the student who made the reservation or an
  administrator shall be able to cancel it. A cancelled reservation frees the time slot.

## 12. Preliminary Scenario

1. Student A searches for free rooms on Monday and sees Room A free from 10:00 to 12:00.
2. Student A books Room A from 10:00 to 11:00. The reservation is Confirmed.
3. Student B tries to book Room A from 10:30 to 11:30. The system rejects the request
   and explains that the room is already booked.
4. Student B books Room A from 11:00 to 12:00. The system accepts it (adjacent interval).
5. Student A cancels the 10:00–11:00 reservation. The slot is shown as free again.

## 13. Example of a Testable Rule

**Given** an active reservation for Room A from 10:00 to 11:00,
**when** another student requests Room A from 10:30 to 11:30,
**then** the system rejects the request, keeps the existing reservation unchanged
and creates no new reservation.

## 14. Feedback and Independent Review

- **Elicitation:** a structured interview with the simulated client (based on the client
  brief) and a scenario analysis session in week 1. Questions, findings, assumptions and
  requirement candidates are recorded in `docs/04-client-reviews.md`.
- **Ongoing feedback:** a short client review in each weekly meeting and a prototype
  review of the web interface.
- **Independent review:** at least one requirement review in week 2 by the instructor
  or another project team; the reviewer and date are arranged in a separate Jira item,
  and issues and decisions are recorded.
- **Planned change challenge:** a daily quota of at most two active reservations per
  student (to be confirmed with the instructor).

## 15. Schedule

Work flows continuously on the Kanban board. The team plans to complete all work in
five weeks, inside the six-week project limit, and keeps the remaining time as a buffer.
Week 1 started on 2026-11-28 with the first team meeting. The exact dates of the
progress report and the final delivery are set by the instructor.

| Week | Focus | Checkpoint |
|------|-------|------------|
| 1 | Setup, proposal, elicitation, first prioritized requirements, CI, first TDD cycle | Project launch |
| 2 | First usable workflow, initial SRS and UML, independent requirement review | First tested increment |
| 3 | First requirement change, change challenge analysis, initial NFR checks, first test deployment | Progress report (end of week 3) |
| 4 | Change challenge implemented, integration and acceptance tests, UI, health check, rollback | Change review |
| 5 | Independent setup, client acceptance, release v1.0.0, evidence index, final report | Release preparation |
| – | Demo rehearsal and buffer | Final delivery and defense (end of project week 6) |

## 16. Use of AI Tools

AI assistants were used to draft parts of this proposal and the project plan.
The team reviewed, edited and agreed on the final content. AI use during the
project is recorded in `docs/09-ai-usage-log.md`.
