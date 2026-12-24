# Software Requirements Specification: Library Study Room Reservation System

Jira: KAN-32, KAN-20, KAN-26, KAN-29, KAN-24, KAN-30, KAN-35, KAN-34, KAN-31, KAN-33, KAN-37, KAN-38, KAN-43, KAN-45, KAN-39, KAN-36, KAN-40, KAN-53, KAN-41, KAN-47, KAN-57, KAN-56, KAN-42, KAN-48, KAN-52, KAN-50, KAN-49, KAN-58, KAN-46, KAN-59, KAN-61, KAN-64, KAN-72, KAN-73 · Version: 1.35 · Date: 2026-12-23

> The client of this project is simulated (see `docs/04-client-reviews.md`, Section 1).
> Client statements used as sources in this document are simulated and are not evidence
> from a real organization.

---

## 1. Introduction

### 1.1 Purpose

This document specifies the requirements of the Library Study Room Reservation System.
It turns the requirement candidates from the client interview and the scenario analysis
(`docs/04-client-reviews.md`, Sections 2.6 and 3.7) into classified, traceable user and
system requirements. It is the requirements baseline for development, tests and reviews.

### 1.2 Readers

- The development team: to implement and test the requirements.
- The simulated client (Library Manager): to check that the requirements match the needs.
- The independent reviewer (KAN-20) and the instructor.

### 1.3 Conventions

- "Shall" marks a mandatory requirement. "Should" and "may" are not used in requirement
  statements; optional features are expressed by the priority.
- Requirement IDs: `REQ-U-xx` user requirements (Section 5), `REQ-S-xx` system
  requirements (Section 6), `NFR-xx` non-functional requirements (Section 7),
  `DEV-xx` development requirements (Section 10).
- Classification is recorded on two separate dimensions: level (user / system) and
  type (functional / non-functional).
- Priority uses MoSCoW: Must, Should, Could, Won't (this version).
- Status values: **Proposed** (waits for a client decision) · **Accepted** ·
  **Implemented** · **Verified** · **Rejected** · **Deferred**.
- Source codes: `Q-xx` interview question (04, Section 2.1), `SQ-xx` scenario question
  (04, Section 3.8), `BR-xx` booking rule (04, Section 1.9), `S-xx Ex` scenario and
  variation (04, Section 3), `CR-xx` change (08), `A-xx` assumption (Section 11),
  `Domain` knowledge of the problem domain, `IR-xx` independent review finding
  (04, Section 4).
- All times are the library's local time; "today" is the library's calendar day (A-01).

### 1.4 References

| Document | Content |
|----------|---------|
| `docs/00-working-agreement.md` | Board rules, Definition of Done |
| `docs/01-proposal.md` (v1.2) | Initial scope, MVP, risks, stack |
| `docs/04-client-reviews.md` | Client profile, interview, scenario analysis, reviews |
| `docs/08-change-and-risk-log.md` | Change log (CR-xx) and risk register (R-xx) |
| `docs/03-uml.md` | UML models (KAN-25) |

## 2. Scope and System Boundary

### 2.1 Product

A web application with which the members of Kuzeypark District Library (fictional) book
study places, and with which library staff manage bookings and places. It replaces the
paper sheet at the front desk (profile 1.7, problems P1–P6).

### 2.2 Inside the system

- Place catalogue: 324 places (288 open seats, 20 individual rooms, 16 group rooms)
  with type, floor and capacity (profile 1.5).
- Free place search by date, hour, floor and type.
- Booking creation under the booking rules; group member list for group rooms.
- Cancellation by the booker or by staff.
- A member's own booking list, with the group bookings in which the member is listed.
- Staff functions: all bookings, cancel any booking, close places for maintenance with
  relocation of affected bookings, closed days, warn and block members.
- Usage report (lowest priority).
- Simple role-based login for members and staff.

### 2.3 Outside the system

- Login integration with city systems: replaced by seeded synthetic accounts (profile 1.10).
- Real member data: only synthetic data is used (profile 1.2, 1.10).
- Not in this version (profile 1.11, proposal Section 6): calendar integration, recurring
  bookings, email or SMS reminders, automatic no-show detection, the booking-rate
  exception (CR-02).

### 2.4 Interfaces (summary)

| Interface | Users | Details |
|-----------|-------|---------|
| Web user interface (React SPA) | Members, staff | Section 8 |
| REST API (Spring Boot) | Web user interface | Section 8 |
| SQLite database | REST API | Places, users, bookings |

## 3. Stakeholders

All stakeholders are simulated and role-played by team members (proposal Section 7,
profile Section 1).

| Stakeholder | Type | Goals | Possible conflicts | Decision authority |
|-------------|------|-------|--------------------|--------------------|
| Library Manager | Client | Fair use (G1), no double bookings (G2), less front-desk work (G3), usage data (G5) | Wants strict limits; members want flexibility | Scope, booking rules, acceptance (profile 1.2) |
| Library staff | Operate the system | Simple screens, quick handling of exceptions | Want fewer manual steps; the manager wants control | Daily operations; which staff are administrators is decided by the manager |
| Members (mostly students) | Use the system | See free places (G4), book quickly, long sessions | Want more hours than the daily limit allows | None; give feedback |
| Security staff | Affected without using | All places empty at 22:00 (profile 1.4) | Late bookings delay closing checks | None |
| Municipality IT unit | Affected without using | Standard containerized deployment, low maintenance | May restrict hosting | Hosting and login integration (profile 1.2) |
| City library directorate | Affected without using | – | – | Opening hours (profile 1.2) |

## 4. Glossary

| Term | Meaning |
|------|---------|
| Place | Anything bookable: an open seat, an individual study room or a group study room |
| Place type | `SEAT`, `INDIVIDUAL_ROOM` or `GROUP_ROOM` |
| Capacity | Number of people a place holds (1 for seats and individual rooms) |
| Member | A registered library user who books places |
| Staff | A library employee who uses the staff functions; the Library Manager decides which employees get this role (profile 1.2) |
| Booking | A reservation of one place by one member for an interval of full hours |
| Booker | The member who created a booking |
| Group member | A registered library member listed in a group room booking (name and email); the booker is one of the group members (SQ-09, SQ-16) |
| Interval | Start and end time of a booking, treated as [start, end) |
| Overlap | Two intervals [s1, e1) and [s2, e2) overlap when s1 < e2 and s2 < e1 |
| Daily limit | The maximum booked hours of a member on one day (3 hours, CR-01) |
| Booking window | Today and the next 13 days (Q-05) |
| Closed day | A day on which the library is closed, entered by staff (Q-13) |
| Maintenance closure | A period in which staff close one place; it cannot be booked |
| Relocation | Moving a booking affected by a maintenance closure to another free place |
| Block | A staff action that stops a member from creating bookings until staff remove it |
| Confirmed / Cancelled / Completed | Booking states (state diagram in `docs/03-uml.md`) |

## 5. User Requirements

User requirements describe what members, staff and the manager can do, in the users'
language. Each one is refined by the system requirements in Section 6.

| ID | Statement | Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----|-----------|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| REQ-U-01 | A member shall be able to see which places are free for a chosen date and time, filtered by floor and place type. | User · Functional | G4, profile 1.11, Q-01 | Members check availability before coming to the library (P3) | Must | REQ-U-11 | Accepted | 1 | Acceptance test, demo |
| REQ-U-02 | A member shall be able to book a free place for 1 to 3 full hours, within the booking rules. | User · Functional | BR-01 … BR-04, BR-08, BR-10, Q-03 | Replaces the paper sheet; prevents disputes (P1, P6) | Must | REQ-U-01 | Accepted | 1 | Acceptance test, demo |
| REQ-U-03 | A member shall be able to book a group study room for a group by listing the group members. | User · Functional | BR-09, Q-11 | Group rooms are the busiest place type (profile 1.6) | Must | REQ-U-02 | Accepted | 1 | Acceptance test |
| REQ-U-04 | A member shall be able to see their upcoming and past bookings, including the group bookings in which they are listed and changes made by staff or by a relocation. | User · Functional | profile 1.11, Q-07 | Members must know where and when they booked, also after a change | Must | REQ-U-02 | Accepted | 1 | Acceptance test, demo |
| REQ-U-05 | A member shall be able to cancel their own booking or a group booking in which they are listed, also during the booked time. | User · Functional | BR-07, BR-11, CR-09 | Unused hours become free for others (P5) | Must | REQ-U-04 | Accepted | 1 | Acceptance test, demo |
| REQ-U-06 | Staff shall be able to see all bookings and cancel any booking, for example a no-show. | User · Functional | BR-14, Q-09, profile 1.11 | Staff handle exceptions instead of sheets (G3) | Must | REQ-U-11 | Accepted | 1 | Acceptance test |
| REQ-U-07 | Staff shall be able to close a place for maintenance; affected bookings are moved to another place or cancelled. | User · Functional | BR-12, BR-13, Q-07, Q-08, CR-04 | Maintenance must not leave members without a place | Must | REQ-U-06 | Accepted | 1 | Acceptance test |
| REQ-U-08 | Staff shall be able to enter the days on which the library is closed. | User · Functional | Q-13, CR-06 | Public holidays and other closed days | Must | REQ-U-11 | Accepted | 1 | Acceptance test |
| REQ-U-09 | Staff shall be able to warn and block a member and remove a block. | User · Functional | BR-15, Q-10, Q-16, CR-06 | Repeated no-shows and rule breaking (G1) | Must | REQ-U-11 | Accepted | 1 | Acceptance test |
| REQ-U-10 | The Library Manager shall be able to see a usage report. | User · Functional | BR-16, Q-15, Q-16, CR-05 | Planning information (G5, P7) | Could | REQ-U-02 | Accepted | 1 | Demo |
| REQ-U-11 | Members and staff shall be able to log in; what they see and do depends on their role. | User · Functional | profile 1.10, proposal Section 5 | Members' and staff functions must be separated | Must | – | Accepted | 1 | Acceptance test |
| REQ-U-12 | A member shall receive a message in their message box when one of their bookings is changed or cancelled by someone else, and shall see how many messages are new. | User · Functional | client review 2026-12-06, CR-10 | Members learn about changes without checking every booking; email and SMS are out of scope | Should | REQ-U-04 | Accepted | 1 | Acceptance test |

## 6. System Requirements

System requirements state what the system does in detail. Each one lists its
boundaries and error outcomes. A rejected request never creates or changes a booking.
Rejection reasons are given as codes (for example `OVERLAP`); how the reason is shown
to the member is REQ-S-22.

The scenario questions SQ-01 … SQ-16 were answered in the client session on 2026-12-05
(`docs/04-client-reviews.md`, Section 3.8). The requirements below follow those answers
and the changes CR-06 … CR-08 (`docs/08-change-and-risk-log.md`). Points that the client
has not been asked yet are listed as open points and are not answered by the team.

### 6.1 Places and search

#### REQ-S-01 Place catalogue

The system shall store 324 places, each with a code, type (`SEAT`, `INDIVIDUAL_ROOM`,
`GROUP_ROOM`), floor and capacity, as listed in profile Section 1.5, and shall apply the
same booking rules to all place types.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-C4, Q-01, Q-02, profile 1.5 | One place model for all types (F-01) | Must | – | Accepted | 1 | Integration test |

**Boundaries and errors:** 288 seats (capacity 1), 20 individual rooms (capacity 1),
16 group rooms (G-01 and G-16: 8; G-02 and G-15: 6; G-03 … G-14: 4); 384 people in total.
Loading the synthetic data twice does not create duplicate places.

#### REQ-S-02 Accessibility seats

The system shall mark seats 95–100 as accessibility seats in the place list. Any member
shall be able to book them; the system shall not check the priority.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-C14, Q-12, client review 2026-12-06 | Members with disabilities find these seats | Should | REQ-S-01 | Accepted | 1 | Integration test |

**Boundaries and errors:** seats 94 and 101 are not marked; seats 95 and 100 are marked.

#### REQ-S-03 Free place search

The system shall list the places that are free for a whole requested interval on a
requested date, and shall filter the list by floor and place type.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-U-01, profile 1.11, S-01 | Availability before coming to the library (G4) | Must | REQ-S-01, REQ-S-09, REQ-S-18, REQ-S-20 | Accepted | 1 | Integration test, acceptance test |

**Boundaries and errors:** a place is free when it has no Confirmed booking that
overlaps the interval and no maintenance closure in it. On a closed day no place is
listed. If no place is free, the list is empty and a message says so. The search
interval follows REQ-S-04, REQ-S-06 and REQ-S-07; an invalid interval is rejected with
the same reason codes. REQ-S-05 and REQ-S-08 do not apply to a search: it may be longer
than 3 hours and may include hours of today that have passed; an end that is not after
the start is rejected with `INVALID_DURATION` (KAN-38, confirmed in review 2026-12-15).

### 6.2 Booking rules

#### REQ-S-04 Full hours

The system shall accept a booking only if its start and end are full hours.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-C5, BR-02, Q-03, IR-06 | Simple, comparable slots | Must | – | Accepted | 2 | Unit test (TDD) |

**Boundaries and errors:** 10:00–12:00 accepted. 10:30–12:00 and 10:00–11:30 rejected
with `NOT_FULL_HOUR`. A request without a start or end time is rejected with
`MISSING_TIME` (IR-06).

#### REQ-S-05 Booking duration

The system shall accept a booking only if it lasts 1, 2 or 3 hours.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-C5, BR-03, Q-03 | Nobody holds a place for the whole day (G1, P4) | Must | REQ-S-04 | Accepted | 1 | Unit test (TDD) |

**Boundaries and errors:** 1 and 3 hours accepted. 0 hours, 4 hours, and an end before
the start rejected with `INVALID_DURATION`.

#### REQ-S-06 Opening hours

The system shall accept a booking only if it starts at or after 08:00 and ends at or
before 22:00 on the same day.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-C5, profile 1.4, IR-06 | All places must be empty at 22:00 (security staff) | Must | REQ-S-04 | Accepted | 2 | Unit test (TDD) |

**Boundaries and errors:** 08:00–09:00 and 21:00–22:00 accepted. 07:00–08:00 and
21:00–23:00 rejected with `OUTSIDE_OPENING_HOURS`. A booking over midnight (21:00 to 00:00
of the next day) is rejected with `OUTSIDE_OPENING_HOURS` (IR-06).

#### REQ-S-07 Booking window

The system shall accept a booking only if its date is today or one of the next 13 days.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-C7, BR-04, Q-05 | Fair access; no booking far in advance | Must | – | Accepted | 1 | Unit test (TDD, fixed clock) |

**Boundaries and errors:** with today = Monday 2026-12-14: 2026-12-14 and 2026-12-27
accepted; 2026-12-13 and 2026-12-28 rejected with `OUTSIDE_BOOKING_WINDOW`. "Today"
follows A-01.

#### REQ-S-08 Started hour

The system shall accept a booking for an hour that has already started; the booking
starts at that full hour and the whole hour counts toward the daily limit.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-C8, BR-08, Q-06 | Nobody waits for an empty place | Must | REQ-S-04, REQ-S-11 | Accepted | 2 | Unit test (TDD, fixed clock) |

**Boundaries and errors:** at 10:20, 10:00–11:00 is accepted and counts 1 hour. A
booking that ends at or before the current time (for example 09:00–10:00 at 10:20 or
10:00), or starts in an hour that has already ended (for example 09:00–11:00 at 10:20),
is rejected with `ENDED` (Domain: a past interval cannot be used; confirmed in the client
review of 2026-12-06; 09:00–11:00 boundary added in KAN-29).

#### REQ-S-09 No overlapping bookings for a place

The system shall reject a booking whose interval overlaps a Confirmed booking for the
same place. Intervals [s1, e1) and [s2, e2) overlap when s1 < e2 and s2 < e1.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-C1, BR-10, S-02 | No double bookings (G2, P1) | Must | REQ-S-01 | Accepted | 1 | Unit and integration test (TDD) |

**Boundaries and errors:** with a Confirmed booking 10:00–12:00: identical, inner
(10:00–11:00), enclosing (09:00–12:00) and partial (11:00–13:00) requests rejected with
`OVERLAP`; adjacent 09:00–10:00 and 12:00–13:00 accepted; the same hours for another place
accepted. A Cancelled booking does not block the place (S-02 E6). The existing booking
stays unchanged.

#### REQ-S-10 Simultaneous requests for a place

When several requests for the same place and overlapping intervals arrive at the same
time, the system shall create at most one booking and reject the others with `OVERLAP`.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-C17, BR-10, S-02 E7, R-01, SQ-05 | BR-10 must also hold under concurrent requests (SF-02) | Must | REQ-S-09 | Accepted | 1 | Multi-threaded integration test (TDD) |

**Boundaries and errors:** with 2 and with 50 parallel requests, exactly one booking
exists afterwards. The request processed first wins; the others are rejected with
`OVERLAP` (SQ-05).

#### REQ-S-11 Daily limit

The system shall reject a booking if the member's booked hours on the day the place is
used, including the new booking, would exceed 3 hours, or if the member's counted bookings
on that day, including the new booking, would exceed 2 (CR-11), across all place types.
Both limits apply. The following hours count toward the hour limit:

- hours of the member's Confirmed and Completed bookings;
- all hours of bookings the member cancelled or left early: booked hours count in full
  (Q-04, IR-10);
- hours of bookings cancelled by staff, if the staff member chose that they count
  (REQ-S-18);
- hours of a group booking, for every group member.

Hours lost through maintenance never count (REQ-S-19).

The following bookings count toward the booking limit (CR-11, client meeting of 2026-12-18):

- the member's Confirmed and Completed bookings, of every place type;
- bookings the member cancelled or left early (as Q-04 for the hours);
- bookings cancelled by staff, if the staff member chose that they count (the same choice as
  for the hours, REQ-S-18);
- a group booking, as one booking for every group member (as SQ-15 for the hours).

A booking that is cancelled or ended through maintenance never counts (REQ-S-19, CR-08). A
booking trimmed through maintenance counts once, as its kept hours do (SQ-11). A relocated booking stays the same booking and counts once. Bookings count on the day
on which the place is used (SQ-02).

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-C6, BR-05, Q-03, Q-04, CR-01, CR-08, SQ-02, SQ-07, SQ-11, SQ-13, SQ-15, IR-10, CR-11 | Fair access (G1); booking and cancelling again and again is not possible (F-02); hours lost through maintenance are not the member's fault (CR-08); more members get a place on a busy day (CR-11) | Must | REQ-S-05, REQ-S-18, REQ-S-19 | Accepted (revised by CR-11) | 3 | Unit test (TDD) |

**Boundaries and errors:** with 2 hours booked, a 1-hour booking is accepted (3 hours)
and a 2-hour booking is rejected with `DAILY_LIMIT`. After a 3-hour booking cancelled by
the member, any new booking on that day is rejected with `DAILY_LIMIT`. A booking made on
Monday for Wednesday counts on Wednesday (SQ-02). A 2-hour booking cancelled by staff
with "does not count" adds 0 hours. A 2-hour group booking for G-03 adds 2 hours to each
of its 4 group members (SQ-15).
A group booking that would bring any group member, not only the booker, over 3 hours is
rejected with `DAILY_LIMIT` (client review 2026-12-06).

**Booking limit (CR-11):** with 09:00–10:00 and 12:00–13:00 booked (2 hours, 2 bookings), a
booking 15:00–16:00 is rejected with `DAILY_BOOKING_COUNT`. After one 1-hour booking cancelled
by the member, one more booking is accepted and a further one is rejected with
`DAILY_BOOKING_COUNT`. A booking cancelled by staff with "does not count" and a booking lost
through maintenance add no booking. A group booking for G-03 adds one booking to each of its 4
group members; it is rejected with `DAILY_BOOKING_COUNT` if any of them already has 2 counted
bookings. A request that breaks both limits is rejected with `DAILY_LIMIT`, because the hour
limit is checked first (team decision, 2026-12-18; the client did not set an order). The
member sees the reason only, for example "You can make at most 2 bookings for this day"
(SQ-04). Implemented in KAN-46.

#### REQ-S-12 Simultaneous requests of one member

When several booking requests of the same member arrive at the same time, the system
shall still keep the hour limit and the booking limit of REQ-S-11.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-C18, S-02 E8, SF-02, Q-03 (IR-14), CR-11 | Two browser tabs must not bypass the limit | Must | REQ-S-11 | Accepted (team decision, 04 Section 3.7; revised by CR-11) | 2 | Multi-threaded integration test |

**Boundaries and errors:** a member with 2 hours booked sends two 1-hour requests at the
same time: at most one is accepted, the other is rejected with `DAILY_LIMIT`. A member with
one 1-hour booking sends two 1-hour requests at the same time: at most one is accepted, the
other is rejected with `DAILY_BOOKING_COUNT` (CR-11, KAN-46).

#### REQ-S-13 One place at a time for a member

The system shall reject a booking that overlaps another Confirmed booking of the same
member, also for a different place. A member listed in a group booking holds that booking.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-C16, S-01 E9, SF-01, SQ-01, Q-16 | A member uses one place at a time (P2, P4) | Must | REQ-S-09 | Accepted | 1 | Unit test |

**Boundaries and errors:** seat 12 at 10:00–11:00 and I-05 at 10:00–11:00 for the same
member → second request rejected with `MEMBER_OVERLAP`; I-05 at 11:00–12:00 accepted.
A member listed in a group booking for G-03 at 10:00–12:00 → their own booking for seat 12
at 10:00–11:00, or a second group booking listing them at 11:00–12:00, is rejected with
`MEMBER_OVERLAP` (client review 2026-12-06).

### 6.3 Group bookings

#### REQ-S-14 Group member list

For a group room booking the system shall require the name and email of each group
member; the booker is counted as one of them. The number of people shall equal the room
capacity, each email shall appear only once, and each email shall belong to a registered
library member. The booker's email is taken from the logged-in account and is one of the listed
emails (IR-09).

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-C12, BR-09, Q-11, CR-03, SQ-09, SQ-10, SQ-16, IR-09 | Group rooms are used by full groups | Must | REQ-S-01 | Accepted | 2 | Unit test |

**Boundaries and errors:** for G-03 (capacity 4) the booker and 3 others are accepted;
3 or 5 people rejected with `INVALID_GROUP_SIZE`; a missing name or an invalid email
rejected with `INVALID_GROUP_MEMBER`; the same email twice rejected with
`DUPLICATE_GROUP_MEMBER`; an email that belongs to no registered member rejected with
`NOT_A_MEMBER`. A relocation keeps the group size valid, because a group moves only to a
room with the same capacity (REQ-S-19, CR-07).

### 6.4 Cancellation

#### REQ-S-15 Cancellation authority

The system shall allow only the booker, a member listed in the group booking (group rooms)
or a staff member to cancel a booking.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-C3, BR-11, CR-09 | Members cannot cancel bookings they are not part of; any person of a group can free the room (CR-09) | Must | REQ-S-23 | Accepted | 1 | Unit test (TDD), integration test |

**Boundaries and errors:** a cancel request of a member who is neither the booker nor
listed in the group booking is rejected with `NOT_AUTHORIZED`; the booking stays unchanged
(S-03 E1). When a listed group member cancels a group booking, the cancelled hours count
toward the daily limit of every group member (REQ-S-11, Q-04), and the booker and the other
group members receive a message (REQ-S-26). Client review of the wireframes, 2026-12-14
(UQ-04, CR-09).

#### REQ-S-16 Effect of a cancellation

When a booking is cancelled, the system shall set its state to Cancelled and the place
shall become free for the cancelled hours immediately. A member shall also be able to
cancel during the booked time; then the hour that has started and all later hours become
free.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | BR-07, REQ-C21, S-03, SQ-06 | Unused hours are available to others (P5) | Must | REQ-S-15 | Accepted | 1 | Unit test |

**Boundaries and errors:** after a cancellation another member can book the same hours.
A member who cancels at 11:20 during 10:00–13:00 frees 11:00–13:00 (SQ-06). The hours of
a booking cancelled by the member still count toward the member's daily limit
(REQ-S-11, Q-04). How such a booking is stored (SF-03) is modelled in the state diagram
(`docs/03-uml.md`, KAN-25).

#### REQ-S-17 Cancellable bookings

The system shall allow cancelling only a Confirmed booking that has not ended.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-C20, S-03 E4, E5, SQ-08, Q-16 | Past and cancelled bookings stay as records | Must | REQ-S-16 | Accepted | 1 | Unit test |

**Boundaries and errors:** cancelling a Cancelled booking or a booking that ended
yesterday is rejected with `NOT_CANCELLABLE`.

#### REQ-S-18 Staff cancellation

The system shall allow staff to cancel any Confirmed booking, also during the booked time.
When cancelling, the staff member shall choose whether the booking's hours count toward
the member's daily limit.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-C10, BR-14, Q-09, SQ-07, CR-08 | No-shows are decided by staff, not by the system (F-03); staff judge each case (CR-08) | Must | REQ-S-15, REQ-S-16 | Accepted | 1 | Integration test |

**Boundaries and errors:** the system does not detect no-shows automatically. The
member sees in their booking list that the booking was cancelled, but not who cancelled
it (SQ-07), and receives a message (REQ-S-26). A cancellation caused by maintenance
(REQ-S-19) is not a staff cancellation in this sense: its hours never count. A staff
cancellation without the choice is rejected with `MISSING_LIMIT_CHOICE`; the booking stays
unchanged (team decision in KAN-41, 2026-12-18).

### 6.5 Closures

#### REQ-S-19 Maintenance closure and relocation

When staff close a place for a period, the system shall reject new bookings for that
place in the period and shall handle each affected Confirmed booking as follows:

1. The booking moves as a whole to a place of the same type that is free for all its
   hours (for group rooms: a room with the same capacity). If several places are valid,
   the one with the lowest place number is chosen, also on another floor.
2. If no such place is free, the booking keeps its hours outside the closed period: the
   hours before the period if it starts before it (SQ-11), or the hours after the period
   if it starts inside it and ends after it (client review 2026-12-06); its other hours
   are cancelled.
3. Otherwise the booking is cancelled.

A booking that starts before the closed period and ends after it keeps only the hours
before the period; a booking is one interval and is not split into two parts (IR-02).

A closure starts and ends on full hours, ends after it starts and starts at the earliest
at the current hour; it may cover several days. Any other closure is rejected with
`INVALID_CLOSURE` (IR-03).

Staff can also close a place at once while a booking is in use: that booking ends
immediately and is not moved. Hours lost through maintenance never count toward the
daily limit (REQ-S-11). The member sees the change in their booking list and receives a
message (REQ-S-26).

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-C9, BR-12, BR-13, Q-07, Q-08, CR-04, CR-07, CR-08, SQ-11 … SQ-14, IR-02, IR-03 | Members keep a place when maintenance is needed (F-04); "people = capacity" (REQ-S-14) always holds (CR-07) | Must | REQ-S-09, REQ-S-11, REQ-S-14 | Accepted | 2 | Integration test, acceptance test |

**Boundaries and errors:** a booking request for a closed period is rejected with
`PLACE_CLOSED`. A relocation must not create an overlap (REQ-S-09, S-05 E4). Planned and
emergency maintenance follow the same rule (Q-08). Examples (S-05):

- G-05 is closed 10:00–14:00. X (4 people, 10:00–12:00) moves to G-06 (4 people), not to
  G-02 (6 people) or G-01 (8 people) (SQ-12). Y (12:00–13:00) is cancelled because no
  4-person room is free; its hour does not count (CR-08).
- A booking 09:00–11:00 with a closure from 10:00 moves as a whole if a place is free
  09:00–11:00; otherwise it keeps 09:00–10:00, which counts 1 hour (SQ-11).
- At 10:30 staff close a place from 10:00 while a booking 10:00–12:00 is in use: the
  booking ends at once, is not moved, and none of its hours count (SQ-13).

- A booking 13:00–15:00 with a closure 10:00–14:00 moves as a whole if a place is free
  13:00–15:00; otherwise it keeps 14:00–15:00, which counts 1 hour (client review
  2026-12-06).
- A booking 09:00–12:00 with a closure 10:00–11:00 and no place free 09:00–12:00 keeps
  09:00–10:00, which counts 1 hour; 10:00–12:00 is cancelled and does not count (IR-02).
- A closure 14:00–10:00, a closure that ended before the current hour, or a closure
  10:30–12:00 is rejected with `INVALID_CLOSURE`; a closure from Monday 10:00 to
  Wednesday 22:00 is accepted (IR-03).

#### REQ-S-20 Closed days

The system shall allow staff to enter closed days and shall reject every booking on a
closed day. If a day is entered as closed while bookings exist on it, the system shall
cancel all of them automatically; their hours do not count toward the daily limit, and the
members see the cancellation in their booking list and receive a message (REQ-S-26).
A past day cannot be entered as closed. If today is entered as closed, bookings that have
ended stay, a booking in use ends at once and is not moved, and later bookings are
cancelled; none of their hours count (IR-07).

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-C13, Q-13, profile 1.4, client review 2026-12-06, IR-07 | The library is closed on public holidays | Must | REQ-S-11, REQ-S-23, REQ-S-24 | Accepted | 2 | Unit test |

**Boundaries and errors:** a request on a closed day is rejected with `CLOSED_DAY`.
Staff enter 2026-12-31 as closed while three bookings exist on that day → all three are
cancelled, none of their hours count, and each member sees the cancelled booking in their
list and has a message in their message box (client review 2026-12-06). Entering yesterday as
closed is rejected with `PAST_DAY`; a day that is already closed is rejected with
`ALREADY_CLOSED` (UQ-08, KAN-57). At 10:30 staff enter today as closed: a booking 08:00–10:00
stays, a booking 10:00–12:00 ends at once and none of its hours count, and a booking
14:00–15:00 is cancelled (IR-07). The booking in use is stored as Cancelled with the reason
`CLOSED_DAY`, like the later bookings (KAN-57 decision). A booking the member had already
cancelled stays as it was.

### 6.6 Members and roles

#### REQ-S-21 Warn and block

The system shall allow staff to record a warning for a member, to block a member and to
remove a block. A blocked member's booking requests shall be rejected. A block shall end
only when staff remove it. A booking request whose group member list contains a blocked
member shall also be rejected (IR-04). A warning is a record with date, reason and staff
member; it has no automatic effect on bookings, it is visible only to staff, and it creates no
message for the member (IR-11).

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-C11, BR-15, Q-10, Q-16, CR-06, SQ-03, IR-04, IR-11 | Repeated no-shows and rule breaking (G1) | Must | REQ-S-23 | Accepted | 2 | Unit test |

**Boundaries and errors:** a request by a blocked member is rejected with
`MEMBER_BLOCKED`; after unblocking, the member can book again. The future bookings of a
blocked member stay; staff cancel them by hand if needed (SQ-03, OT-09). Deniz books G-03 for
Deniz, Ali, Can and Ece while Ali is blocked → rejected with `MEMBER_BLOCKED` (IR-04).
`MEMBER_BLOCKED` is step 9 of REQ-S-22: after the daily limit of every participant (step 8),
before the closed day (step 10). A blocked member can still log in, see their bookings and
cancel them. Only members can be warned or blocked; a staff account is answered with 404 like
an unknown id. Blocking a member who is already blocked, or unblocking a member who is not,
changes nothing and is not rejected (KAN-49 decision). A warning without a reason is rejected
with `MISSING_REASON` (KAN-49 decision). The block is stored as a state only; when it was set
and by whom is not stored (KAN-49).

#### REQ-S-22 Rejection reason

When the system rejects a request, it shall tell the member the reason only; it shall not
suggest another place or time. When a request breaks more than one rule, the checks run in
the order below and only the first failed check gives the reason (IR-01).

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-C19, S-01, S-02, SQ-04, Q-16, IR-01, D-06, CR-11 | Members understand what to change; fewer questions at the front desk (G3) | Must | REQ-S-04 … REQ-S-21 | Accepted (revised by CR-11) | 4 | Integration test |

**Boundaries and errors:** the API returns the reason code with the error (Section 8);
the user interface shows a text for each code (KAN-33). A booking request without a place is
rejected with `MISSING_PLACE` before the place look-up, so before the 13 checks (D-17, KAN-73).

**Order of the booking checks** (scenario S-01, step 4; `docs/04-client-reviews.md`,
Section 4.3; steps 5 and 6 swapped per D-06 in KAN-29):

| Step | Check | Reason code | Requirement |
|------|-------|-------------|-------------|
| 1 | Start and end time are given | `MISSING_TIME` | REQ-S-04 |
| 2 | Start and end are full hours | `NOT_FULL_HOUR` | REQ-S-04 |
| 3 | The booking lasts 1, 2 or 3 hours | `INVALID_DURATION` | REQ-S-05 |
| 4 | Inside the opening hours on one day | `OUTSIDE_OPENING_HOURS` | REQ-S-06 |
| 5 | Inside the booking window | `OUTSIDE_BOOKING_WINDOW` | REQ-S-07 |
| 6 | The booking has not ended | `ENDED` | REQ-S-08 |
| 7 | Group list valid (group rooms only) | `INVALID_GROUP_SIZE`, `INVALID_GROUP_MEMBER`, `DUPLICATE_GROUP_MEMBER`, `NOT_A_MEMBER` | REQ-S-14 |
| 8 | Daily limit of the booker and of every group member: first the hours, then the number of bookings (CR-11) | `DAILY_LIMIT`, `DAILY_BOOKING_COUNT` | REQ-S-11 |
| 9 | Neither the booker nor a group member is blocked | `MEMBER_BLOCKED` | REQ-S-21 |
| 10 | Not a closed day | `CLOSED_DAY` | REQ-S-20 |
| 11 | The place is not closed for maintenance | `PLACE_CLOSED` | REQ-S-19 |
| 12 | No overlapping booking for the place | `OVERLAP` | REQ-S-09 |
| 13 | No overlapping booking of the booker or a group member | `MEMBER_OVERLAP` | REQ-S-13 |

Example: 10:30–14:30 is not on full hours and lasts 4 hours; it is rejected with
`NOT_FULL_HOUR`.

#### REQ-S-23 Login and roles

The system shall require login for all functions except the login itself, and shall
allow staff functions (REQ-S-18 … REQ-S-21, REQ-S-25) only to staff.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | profile 1.10, proposal Section 5 | Members' and staff functions are separated | Must | – | Accepted | 1 | Integration test |

**Boundaries and errors:** a request without login is rejected (HTTP 401); a member
calling a staff function is rejected (HTTP 403). Accounts are seeded synthetic accounts.
The health status (`GET /actuator/health`, which returns the status and the names of the
health groups, no details) is open
without login for the deployment health check (proposal Section 10, KAN-45); all other
actuator endpoints need a login. Login (KAN-53, AD-06): the password is checked once, at
`POST /api/auth/login` (wrong password or unknown account: 401); later requests carry only the
session cookie; after `POST /api/auth/logout` the old session is rejected with 401. HTTP Basic is not
accepted. A POST without the CSRF token is rejected with 403.

#### REQ-S-24 Booking list

The system shall show a member their bookings with place, date, hours and state, split
into upcoming and past, including the group bookings in which the member is listed and
bookings changed by a relocation or cancelled by staff.
The list does not show who cancelled a booking.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-U-04, Q-07, SQ-07, profile 1.11, CR-09 | Members see changes without visiting the desk | Must | REQ-S-16, REQ-S-19 | Accepted | 1 | Integration test, demo |

**Boundaries and errors:** a member sees only their own bookings and the group bookings in
which they are listed (CR-09); staff see all bookings.
A booking whose end time has passed is shown as Completed (proposal Section 5; confirmed in
the client review of 2026-12-06).

#### REQ-S-25 Usage report

The system shall show staff the number of bookings per day and per place type for a
selected date range. No-shows are not shown. Only Confirmed and Completed bookings are counted;
a group booking counts as one booking and a relocated booking counts once (IR-08).

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-C15, BR-16, Q-15, Q-16, CR-05, IR-08 | Planning information (G5) | Could | REQ-S-23 | Accepted | 2 | Demo |

**Boundaries and errors:** a date range with no bookings shows zero counts. An end date
before the start date is rejected. On a day with 10 seat bookings, 4 of them cancelled, the
report shows 6 (IR-08). A booking belongs to the day on which it starts. There is no booking
state `Requested`: bookings need no staff approval (client, 2026-12-18), so only the states
above occur.

#### REQ-S-26 Message box

The system shall put a message in a member's message box whenever one of the member's
bookings is changed or cancelled by someone other than the member: a staff cancellation
(REQ-S-18), a cancellation of a group booking by another member of the group (REQ-S-15,
CR-09), a relocation or cancellation because of a closure (REQ-S-19) and a cancellation
because of a closed day (REQ-S-20). The message names the booking, what happened and
whether the hours count toward the daily limit. A member sees only their own messages. A
message is new until the member opens the message box; the number of new messages is
shown in the menu (CR-10).

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Functional | REQ-U-12, client review 2026-12-06, CR-09, CR-10 | Members are notified without email or SMS, which are out of scope (proposal) | Should | REQ-S-15, REQ-S-18, REQ-S-19, REQ-S-20, REQ-S-23 | Accepted | 1 | Integration test |

**Boundaries and errors:** a booking cancelled by the member themselves creates no
message for that member; when a group member cancels a group booking, the booker and the
other group members get the message. When a group booking is affected by one of these cases, every group member gets
the message. A member reaches only their own messages: no request opens a single message,
and staff get 403 on both message requests (REQ-S-23; team decision 2026-12-19, KAN-52). Opening the message box (`GET /api/messages/mine`) marks all messages of the
member as read; a member with no new messages sees no number in the menu.

### 6.7 Form-based specifications

The two operations with the most rules are specified as forms. The forms summarize the
system requirements above; if a form and a requirement disagree, the requirement is
correct and the form is fixed.

#### FS-01 Create booking

| Field | Content |
|-------|---------|
| Function | Create booking |
| Description | Creates a Confirmed booking of one place for one interval of 1 to 3 full hours on one day, for the logged-in member and, for a group room, for the listed group members. |
| Inputs | `placeId`; `start` and `end` (date and time); for a group room the list of group members (name and email of each person, the booker included). |
| Source | The member, through the web UI (`POST /api/bookings`, Section 8.2). The booker comes from the login session (REQ-S-23). The current time comes from the system clock, in the library's local time (A-01). |
| Outputs | Accepted: HTTP 201 with the booking (id, place, date, start, end, state Confirmed, participants). Rejected: HTTP 400 with the reason code, for example `{"reason": "OVERLAP"}` (REQ-S-22). Destination: the member's web UI and the database. |
| Action | The system runs the 13 booking checks in the order of REQ-S-22 (decision table DT-01, Section 6.8). Checks 1–6 use only the request and the clock; checks 7–13 use stored data and run in one write transaction (`docs/03-uml.md`, Section 5). The first failed check rejects the request with its reason code, and no further check runs. If every check passes, the system stores the booking with state Confirmed and its participants: the booker alone for a seat or an individual room, all listed people for a group room. |
| Requires | The place catalogue (REQ-S-01); the member's bookings and the bookings of the group members on that day (REQ-S-11, REQ-S-13); closed days (REQ-S-20); closures of the place (REQ-S-19); the block state of the booker and of the group members (REQ-S-21). |
| Pre-condition | The member is logged in with the member role (REQ-S-23). The place exists. |
| Post-condition | Accepted: exactly one new Confirmed booking exists for the place and the interval, with its participants; no other booking has changed; no two Confirmed bookings of the place overlap (REQ-S-09, REQ-S-10); no participant holds two overlapping bookings (REQ-S-13) or more than 3 counted hours or 2 counted bookings on that day (REQ-S-11, REQ-S-12). Rejected: no booking is created or changed (Section 6). |
| Side effects | The booked hours and the booking count toward the daily limit of every participant on the day of use (REQ-S-11). The place is no longer listed as free for those hours (REQ-S-03). The booking appears in the booking list of every participant (REQ-S-24). No message is created (REQ-S-26). |
| Error outcomes | HTTP 401 without login (REQ-S-23). HTTP 400 with `MISSING_PLACE` for a request without a place (D-17, KAN-73) and HTTP 404 for a place that does not exist, both before the 13 checks (Section 8.2). HTTP 400 with one of: `MISSING_TIME`, `NOT_FULL_HOUR`, `INVALID_DURATION`, `OUTSIDE_OPENING_HOURS`, `OUTSIDE_BOOKING_WINDOW`, `ENDED`, `INVALID_GROUP_SIZE`, `INVALID_GROUP_MEMBER`, `DUPLICATE_GROUP_MEMBER`, `NOT_A_MEMBER`, `DAILY_LIMIT`, `DAILY_BOOKING_COUNT` (CR-11), `MEMBER_BLOCKED`, `CLOSED_DAY`, `PLACE_CLOSED`, `OVERLAP`, `MEMBER_OVERLAP`. Which one is returned follows DT-01. |

#### FS-02 Close a place for maintenance

| Field | Content |
|-------|---------|
| Function | Close a place for maintenance |
| Description | A staff member closes one place for a period. New bookings for the place in the period are rejected, and every Confirmed booking of the place that overlaps the period is relocated, trimmed, ended or cancelled (REQ-S-19). |
| Inputs | `placeId`; closure `start` and `end` (date and time). |
| Source | The staff member, through the web UI (`POST /api/places/{id}/closures`, Section 8.2). The staff member comes from the login session (REQ-S-23). The current time comes from the system clock (A-01). |
| Outputs | Accepted: HTTP 201 with the stored closure; the response does not list the affected bookings, the staff member sees them in the list of all bookings (`GET /api/bookings`, REQ-S-18). Rejected: HTTP 400 with `{"reason": "INVALID_CLOSURE"}`. Destination: the staff member's web UI; the changed bookings and the messages go to the database. |
| Action | 1. The system checks the closure: start and end on full hours, end after start, start at the earliest at the current hour; it may cover several days (IR-03). Otherwise the closure is rejected with `INVALID_CLOSURE` and nothing changes.<br>2. The system stores the closure and handles each Confirmed booking of the place that overlaps it:<br>a. A booking in use (it has started and the closure covers the current time) ends at once and is not moved; it becomes Cancelled with reason MAINTENANCE (SQ-13, `docs/03-uml.md` Section 4).<br>b. Otherwise the booking moves as a whole to a place of the same type that is free for all its hours; for a group room only to a room with the same capacity (CR-07). If several places are free, the lowest place number is chosen, also on another floor (A-02, A-03).<br>c. If no such place is free, the booking keeps its hours outside the closure: the hours before the closure if it starts before it (SQ-11), or the hours after the closure if it starts inside it and ends after it (client review 2026-12-06). A booking that starts before and ends after the closure keeps only the hours before it; it is never split (IR-02).<br>d. Otherwise the booking is cancelled with reason MAINTENANCE.<br>The affected bookings belong to one place and do not overlap each other, so the order in which they are handled does not change the result. |
| Requires | The bookings of the place (REQ-S-09); the free places of the same type or capacity for each affected interval (REQ-S-03); the participants of each affected booking (REQ-S-26). |
| Pre-condition | The staff member is logged in with the staff role (REQ-S-23). The place exists. |
| Post-condition | The closure is stored. No Confirmed booking of the place overlaps the closure. Every relocated booking keeps its interval and participants, and no two Confirmed bookings of its new place overlap (REQ-S-09, S-05 E4). Every group booking still has as many people as its room capacity (REQ-S-14, CR-07). A later booking request for the place in the closure is rejected with `PLACE_CLOSED`. |
| Side effects | Every participant of a relocated, trimmed, ended or cancelled booking receives a message that names the booking, what happened and that the lost hours do not count (REQ-S-26). The booking lists show the new place, the new hours or the cancellation (REQ-S-24). Hours lost through the closure never count toward the daily limit (REQ-S-11, CR-08). The place is not listed as free in the closure (REQ-S-03). |
| Error outcomes | HTTP 401 without login, HTTP 403 for a member (REQ-S-23). HTTP 404 for a place that does not exist (Section 8.2). HTTP 400 with `INVALID_CLOSURE` for a closure that is not on full hours, does not end after its start, or starts before the current hour (IR-03). |

### 6.8 Decision table

#### DT-01 Booking request validation

DT-01 shows which outcome and which reason code a booking request (FS-01) gets. The
conditions are the 13 checks of REQ-S-22 in their order; step 7 is split into its four
group checks, and step 8 into the hour limit (C11) and the booking limit (C11a, CR-11). A
request is handled by exactly one rule column: R1 … R16 and R11a cover the requests whose
first false condition is C1 … C16 and C11a, and R17 covers the requests where every condition
is true. C11a and R11a got the suffix "a" so that the numbers of the other columns and the
tests that name them stay the same. Together they cover every combination of the conditions (IR-01).

Before the table is used, a request without login is rejected with 401, a request without a
place with 400 `MISSING_PLACE` (D-17, KAN-73) and a request for a place that does not exist
with 404 (FS-01, Section 8.2).

**Legend:** Y = the condition is true; N = the condition is false; – = not checked, because an
earlier condition is false. For a seat or an individual room, C7 … C10 count as Y.

| Condition (REQ-S-22 step) | R1 | R2 | R3 | R4 | R5 | R6 | R7 | R8 | R9 | R10 | R11 | R11a | R12 | R13 | R14 | R15 | R16 | R17 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| C1 Start and end are given (1) | N | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y |
| C2 Start and end are full hours (2) | – | N | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y |
| C3 The booking lasts 1, 2 or 3 hours (3) | – | – | N | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y |
| C4 Inside the opening hours, on one day (4) | – | – | – | N | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y |
| C5 Inside the booking window (5) | – | – | – | – | N | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y |
| C6 The booking has not ended (6) | – | – | – | – | – | N | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y |
| C7 Group: number of people equals the room capacity (7) | – | – | – | – | – | – | N | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y |
| C8 Group: every person has a name and a valid email (7) | – | – | – | – | – | – | – | N | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y |
| C9 Group: no email appears twice (7) | – | – | – | – | – | – | – | – | N | Y | Y | Y | Y | Y | Y | Y | Y | Y |
| C10 Group: every email belongs to a registered member (7) | – | – | – | – | – | – | – | – | – | N | Y | Y | Y | Y | Y | Y | Y | Y |
| C11 The booker and every group member stay within the daily limit (8) | – | – | – | – | – | – | – | – | – | – | N | Y | Y | Y | Y | Y | Y | Y |
| C11a The booker and every group member stay within the booking limit of 2 (8, CR-11) | – | – | – | – | – | – | – | – | – | – | – | N | Y | Y | Y | Y | Y | Y |
| C12 Neither the booker nor a group member is blocked (9) | – | – | – | – | – | – | – | – | – | – | – | – | N | Y | Y | Y | Y | Y |
| C13 The day is not a closed day (10) | – | – | – | – | – | – | – | – | – | – | – | – | – | N | Y | Y | Y | Y |
| C14 The place is not closed for maintenance (11) | – | – | – | – | – | – | – | – | – | – | – | – | – | – | N | Y | Y | Y |
| C15 No Confirmed booking of the place overlaps (12) | – | – | – | – | – | – | – | – | – | – | – | – | – | – | – | N | Y | Y |
| C16 No booking of the booker or a group member overlaps (13) | – | – | – | – | – | – | – | – | – | – | – | – | – | – | – | – | N | Y |
| **Outcome** | Reject | Reject | Reject | Reject | Reject | Reject | Reject | Reject | Reject | Reject | Reject | Reject | Reject | Reject | Reject | Reject | Reject | **Accept** (201, Confirmed) |
| **Reason code** | `MISSING_TIME` | `NOT_FULL_HOUR` | `INVALID_DURATION` | `OUTSIDE_OPENING_HOURS` | `OUTSIDE_BOOKING_WINDOW` | `ENDED` | `INVALID_GROUP_SIZE` | `INVALID_GROUP_MEMBER` | `DUPLICATE_GROUP_MEMBER` | `NOT_A_MEMBER` | `DAILY_LIMIT` | `DAILY_BOOKING_COUNT` | `MEMBER_BLOCKED` | `CLOSED_DAY` | `PLACE_CLOSED` | `OVERLAP` | `MEMBER_OVERLAP` | – |

**Notes:**

- The order of the four group checks inside step 7 (C7 … C10) follows the order in which
  REQ-S-22 lists their codes (team decision, 2026-12-10); the membership check comes last
  because it needs stored data. A list without the booker cannot occur: the booker's entry is
  taken from the logged-in account (IR-09).
- Simultaneous requests (REQ-S-10, REQ-S-12) are not a separate column: C11 … C16 run in one
  write transaction (FS-01), so a second request sees the booking of the first one and is
  rejected by R11, R11a, R15 or R16.
- Example (REQ-S-22): 10:30–14:30 is false for C2 and C3; the first false condition is C2,
  so R2 applies and the reason is `NOT_FULL_HOUR`.

**Tests of the rule columns:**

| Column | Reason code | Requirement | Test | Work item |
|---|---|---|---|---|
| R1 | `MISSING_TIME` | REQ-S-04 | `BookingTimeRulesTest#rejectsMissingTimes` | KAN-28 |
| R2 | `NOT_FULL_HOUR` | REQ-S-04 | `BookingTimeRulesTest#rejectsTimesNotOnFullHours` | KAN-28 |
| R3 | `INVALID_DURATION` | REQ-S-05 | `BookingTimeRulesTest#rejectsInvalidDuration` | KAN-28 |
| R4 | `OUTSIDE_OPENING_HOURS` | REQ-S-06 | `BookingTimeRulesTest#rejectsBookingsOutsideOpeningHours`, `BookingTimeRulesTest#rejectsBookingOverMidnight` | KAN-28 |
| R5 | `OUTSIDE_BOOKING_WINDOW` | REQ-S-07 | `BookingTimeRulesTest#rejectsBookingsOutsideFourteenDayWindow` | KAN-29 |
| R6 | `ENDED` | REQ-S-08 | `BookingTimeRulesTest#rejectsBookingThatHasAlreadyEnded` | KAN-29 |
| R7 | `INVALID_GROUP_SIZE` | REQ-S-14 | `GroupBookingIntegrationTest#rejectsGroupOfWrongSize`, `#rejectsFourOthersBecauseTheBookerIsCounted`, `BookingControllerIntegrationTest#groupRoomWithoutGroupMembersIsRejectedWith400AndInvalidGroupSize` | KAN-40 |
| R8 | `INVALID_GROUP_MEMBER` | REQ-S-14 | `GroupBookingIntegrationTest#rejectsMissingNameOrInvalidEmail`, `#rejectsEmptyListEntry` | KAN-40 |
| R9 | `DUPLICATE_GROUP_MEMBER` | REQ-S-14 | `GroupMemberRulesTest#rejectsSamePersonTwice`, `#rejectsSameEmailWithAnotherName` | KAN-40 |
| R10 | `NOT_A_MEMBER` | REQ-S-14 | `GroupBookingIntegrationTest#rejectsEmailOfNoRegisteredMember` | KAN-40 |
| R11 | `DAILY_LIMIT` | REQ-S-11, REQ-S-12 | `MemberBookingRulesIntegrationTest#withTwoHoursBookedTwoMoreHoursAreRejectedWithDailyLimit`, `MemberBookingRulesIntegrationTest#withTwoHoursBookedOneMoreHourIsAccepted`, counted hours `#hoursOfBookingCancelledByMemberCountInFull`, `#staffCancellationCountsWhenStaffChoseSo`, `#staffCancellationDoesNotCountWhenStaffChoseSo`, `#hoursLostThroughMaintenanceNeverCount`, `#completedBookingCounts`, day of use `#bookingMadeOnMondayForWednesdayCountsOnWednesday`; simultaneous requests `MemberDailyLimitConcurrencyIntegrationTest#twoSimultaneousRequestsKeepTheDailyLimit`; group members `GroupBookingIntegrationTest#groupHoursCountForEveryGroupMember`, `#groupBookingIsRejectedIfOneMemberExceedsTheDailyLimit`, `#hoursOfCancelledGroupBookingCountForEveryGroupMember` | KAN-36; group members KAN-40 |
| R11a | `DAILY_BOOKING_COUNT` | REQ-S-11, REQ-S-12 (CR-11) | `MemberBookingRulesIntegrationTest#thirdBookingOfADayIsRejectedWithDailyBookingCount`, `#bookingsOfAllPlaceTypesCountTogether`, `#completedBookingCountsAsABooking`, day of use `#bookingsCountOnTheDayOfUse`; which cancelled bookings count `#bookingCancelledByMemberCountsAsABooking`, `#bookingCancelledByStaffCountsAsABookingWhenStaffChoseSo`, `#bookingCancelledByStaffIsNoBookingWhenStaffChoseSo`; maintenance `MaintenanceClosureIntegrationTest#aBookingCancelledThroughMaintenanceIsNoBookingOfTheDay`, `#aTrimmedBookingCountsAsOneBooking`, `#aRelocatedBookingCountsAsOneBooking`; group members `GroupBookingIntegrationTest#groupBookingCountsAsOneBookingForEveryGroupMember`, `#groupBookingIsRejectedIfOneMemberAlreadyHasTwoBookings`; simultaneous requests `MemberDailyLimitConcurrencyIntegrationTest#twoSimultaneousRequestsKeepTheBookingCount`; HTTP `BookingControllerIntegrationTest#thirdBookingOfTheDayIsRejectedWith400AndDailyBookingCount` | KAN-46 |
| R12 | `MEMBER_BLOCKED` | REQ-S-21 | `MemberBlockIntegrationTest#blockedMemberIsRejectedUntilUnblocked`, `#groupRequestListingABlockedMemberIsRejected` (IR-04) | KAN-49 |
| R13 | `CLOSED_DAY` | REQ-S-20 | `ClosedDayBookingRulesIntegrationTest#aBookingOnAClosedDayIsRejectedWithClosedDay`, `#theDayAfterAClosedDayCanBeBooked` | KAN-57 |
| R14 | `PLACE_CLOSED` | REQ-S-19 | `MaintenanceClosureIntegrationTest#bookingInAClosureIsRejectedWithPlaceClosed`, `#bookingAfterTheClosureOrAtAnotherPlaceIsAccepted`; order `#closedDayComesBeforePlaceClosed`, `#placeClosedComesBeforeOverlap` | KAN-48 |
| R15 | `OVERLAP` | REQ-S-09, REQ-S-10 | `BookingServiceIntegrationTest#rejectsOverlappingBookingForSamePlace`; simultaneous requests `BookingConcurrencyIntegrationTest#simultaneousRequestsCreateExactlyOneBooking` | KAN-30; simultaneous requests KAN-31 |
| R16 | `MEMBER_OVERLAP` | REQ-S-13 | `MemberBookingRulesIntegrationTest#sameHourAtAnotherPlaceIsRejectedWithMemberOverlap`, `#nextHourAtAnotherPlaceIsAccepted`, `#cancelledBookingDoesNotBlockTheMember`; group members `GroupBookingIntegrationTest#listedGroupMemberCannotBookAnotherPlaceAtTheSameTime`, `#secondGroupBookingWithTheSamePeopleAtTheSameTimeIsRejected`, `#groupBookingIsRejectedIfOneMemberHasAnotherPlaceAtTheSameTime` | KAN-36; group members KAN-40 |
| R17 | Accept | REQ-S-04 … REQ-S-08 | `BookingTimeRulesTest#acceptsOneToThreeHours`, `BookingTimeRulesTest#acceptsBookingsTouchingOpeningOrClosingTime`, `BookingTimeRulesTest#acceptsBookingsWithinFourteenDayWindow`, `BookingTimeRulesTest#acceptsBookingForHourThatHasAlreadyStarted` (time rules only) | KAN-28, KAN-29 |
| Order | first false condition | REQ-S-22 | `BookingTimeRulesTest#missingTimeComesBeforeNotFullHour`, `BookingTimeRulesTest#notFullHourComesBeforeInvalidDuration` (the example above), `BookingTimeRulesTest#invalidDurationComesBeforeOutsideOpeningHours`, `BookingServiceIntegrationTest#timeRulesComeBeforeOverlapCheck` (time rules before R15), `MemberBookingRulesIntegrationTest#dailyLimitIsCheckedBeforeMemberOverlap` (R11 before R16), `GroupBookingIntegrationTest#timeRulesComeBeforeGroupRules` (R6 before R7), `#groupSizeComesBeforeInvalidMember` (R7 before R8), `GroupMemberRulesTest#invalidMemberComesBeforeDuplicate` (R8 before R9), `GroupBookingIntegrationTest#duplicateComesBeforeNotAMember` (R9 before R10), `#notAMemberComesBeforeDailyLimit` (R10 before R11), `#dailyLimitOfGroupComesBeforeOverlap` (R11 before R15), `MemberBookingRulesIntegrationTest#dailyLimitComesBeforeDailyBookingCount` and `GroupBookingIntegrationTest#dailyLimitOfOneMemberComesBeforeBookingCountOfAnother` (R11 before R11a), `MemberBookingRulesIntegrationTest#dailyBookingCountComesBeforeOverlap` (R11a before R15), `GroupBookingIntegrationTest#overlapComesBeforeMemberOverlap` (R15 before R16), `ClosedDayBookingRulesIntegrationTest#dailyLimitComesBeforeClosedDay` (R11 before R13), `#closedDayComesBeforeOverlap` (R13 before R15), `MemberBlockIntegrationTest#dailyLimitComesBeforeMemberBlocked` (R11 before R12), `#memberBlockedComesBeforeClosedDay` (R12 before R13); other pairs planned: one test per pair of neighbouring columns | KAN-35 (R1 … R4, time rules before R15), then each item that connects its rule |

The KAN-28 tests checked each time rule alone through its error message. KAN-35 changed them
to check the reason code (IR-01, IR-06). The codes and the order were already implemented in
KAN-29 (`f78d657`), so these tests passed on the first run and are not a TDD cycle
(`docs/06-tdd-defect-log.md`, KAN-35). KAN-35 also connected the time rules to
`BookingService.create`: after the place and member look-ups (404 first, FS-01), a booking
request runs steps 1–6 before the overlap check. Its second pull request added
`POST /api/bookings`, which returns the reason of the first failed check as HTTP 400
`{"reason": "<CODE>"}`.

## 7. Non-functional Requirements

Each non-functional requirement names an observable measure, a threshold and the
conditions under which it is measured. The thresholds were proposed by the team and
accepted by the client in the review of PR #20 on 2026-12-11 (`docs/04-client-reviews.md` §5);
the client lowered the priority of NFR-03 from Must to Should. The checks are shown first for the interim report
(week 3) and repeated for the final delivery; a check that cannot be run is reported as a
limitation with its reason.

Data set used by NFR-01 and NFR-02 (synthetic, profile 1.10): the 324 places of profile 1.5,
6,000 member accounts (profile 1.4) and the bookings of a 14-day booking window in an exam
period, 95 % of places booked from 09:00 to 21:00 with 2-hour bookings (profile 1.6), about
26,000 Confirmed bookings.

### NFR-01 Booking response time

The system shall answer a booking request (`POST /api/bookings`) within 500 ms for 95 % of
the requests under the workload below.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Non-functional (performance) | G4, profile 1.6, team proposal, client review 2026-12-11 | Booking happens at the busiest times of the exam period; members book from a phone between classes | Should | REQ-S-04 … REQ-S-14 | Accepted | 1 | Automated load test in CI |

**Measurement:**

- Measure: response time of each request as seen by the load-test client; share of
  responses with HTTP 5xx.
- Threshold: 95th percentile ≤ 500 ms; 0 % HTTP 5xx. Rejections with HTTP 400 are valid
  answers.
- Workload: 20 concurrent clients send booking requests without pause until at least 1,000
  requests are answered; about half of the requests are accepted and half are rejected
  (overlap, daily limit).
- Data size: the data set above.
- Environment: an automated test in the CI pipeline (GitHub Actions, `ubuntu-latest` runner).
  The test seeds the data set, starts the application with its test database file and sends
  the requests from the same runner; the runner type is recorded with the result. For the
  final delivery the measurement is repeated with the Docker Compose setup on one team
  member's laptop; CPU, memory and operating system are recorded with the result.
- Planned in: KAN-43 (after KAN-35); repeated with the Docker Compose setup (KAN-45).

**Results (KAN-43):** automated check `PerformanceNfrIntegrationTest#nfr01BookingResponseTime`,
run by `./mvnw -B verify` in CI. Environment: GitHub Actions `ubuntu-latest` (image ubuntu26 20261129.15.1, Linux X64, 2 CPUs available to the JVM, max heap 1,984 MB, Java 21.0.13.1); application and load client on the same runner; SQLite file, pool size 5; JaCoCo agent attached as in every CI run. Runner details were printed from the third run on; the first two runs used the same workflow and runner label. About half of the requests target a free
slot (201) and half a booked slot (400 `OVERLAP`); the daily limit rule is not implemented
yet, so no request is rejected for the daily limit.

| Date | Commit | Answered | Throughput | p50 | p95 | HTTP 5xx | Threshold | Result |
|------|--------|----------|------------|-----|-----|----------|-----------|--------|
| 2026-12-15 | `c78db69` | 1,019 | – | – | 1,154 ms | 0 | p95 ≤ 500 ms, 0 % 5xx | Not met |
| 2026-12-15 | `188c9a8` | 1,019 | – | – | 1,292 ms | 0 | p95 ≤ 500 ms, 0 % 5xx | Not met |
| 2026-12-15 | `0098874` | 1,019 (510 × 201, 509 × 400) | 18.0 requests/s | 1,077 ms | 1,405 ms | 0 | p95 ≤ 500 ms, 0 % 5xx | Not met |
| 2026-12-18 | `144404e` (KAN-53) | 1,019 (510 × 201, 509 × 400) | 143.8 requests/s | 107 ms | 224 ms | 0 | p95 ≤ 500 ms, 0 % 5xx | **Met** |

Cause of the first three results: every request was authenticated with HTTP Basic and verified one
BCrypt hash (cost 10, 73 ms on the runner), which limited the runner to about 27 requests/s (root
cause analysis: `docs/06-tdd-defect-log.md`, KAN-43, D-12). Until the fix a missed p95 was a CI
warning, not a failure (team decision in the KAN-43 review, 2026-12-15).

**Results (KAN-53):** since KAN-53 the password is checked once, at login, and later requests
carry only the session cookie (decision AD-06 in `docs/03-uml.md`). The test logs in each load
test member once before the measurement (1,040 logins in 40.3 s, not measured) and then sends the
requests with the session cookie and the CSRF token. Environment of the 2026-12-18 run: GitHub
Actions (image ubuntu26 20261214.36.1, Linux X64, 2 CPUs available to the JVM, max heap 1,944 MB,
Java 21.0.13.1), otherwise as above. The longest single answer was 3,173 ms; the p95 is not
affected. D-12 is closed: from `3023438` a p95 above 500 ms fails the build again, like HTTP 5xx,
unexpected status codes and NFR-05. The workload sentence above about the daily limit was written
before KAN-36 and is kept as measured. For comparison only (not the verification environment): on
a team member's laptop (Apple silicon, 10 CPUs, Java 25) the same test gave p95 247 ms with HTTP
Basic and 41 ms with the session on 2026-12-18.

**Results (KAN-61, final check on `v0.9.0`, `7d0bfd3`):**

*CI:* the release run of the tag `v0.9.0` runs `./mvnw -B verify` (`release.yml` calls
`ci.yml`).

| Date | Commit | Environment | Answered | Throughput | p50 | p95 | HTTP 5xx | Threshold | Result |
|------|--------|-------------|----------|------------|-----|-----|----------|-----------|--------|
| 2026-12-21 | `7d0bfd3` (`v0.9.0`) | GitHub Actions `ubuntu-latest` (image ubuntu26 20261214.36.1, 2 CPUs available to the JVM, max heap 1,984 MB, Java 21.0.13.1), job `checks / backend` of the release run | 1,019 (510 × 201, 509 × 400) | 100.8 requests/s | 144 ms | 361 ms | 0 | p95 ≤ 500 ms, 0 % 5xx | **Met** |

The longest single answer in CI was 4,231 ms; all 338 tests of the run passed.

*Laptop:* the same test on a team member's laptop, run three times on 2026-12-21 from the
files of the tag (`git archive v0.9.0`): run 1 with `./mvnw -B verify` (338 tests, 0
failures), runs 2 and 3 with `./mvnw -B test -Dtest=PerformanceNfrIntegrationTest`.
Environment: Intel Core i5-13420H (8 cores, 12 threads, 12 CPUs available to the JVM),
31.7 GB memory, max heap 8,128 MB, Windows 11 Home 10.0.26300, Java 21.0.13.1; application
and load client in the same JVM, SQLite file, pool size 5 (1 since KAN-73).

| Run | Answered | Throughput | p50 | p95 | Longest answer | HTTP 5xx | Threshold | Result |
|-----|----------|------------|-----|-----|----------------|----------|-----------|--------|
| 1 | 1,019 (510 × 201, 509 × 400) | 131.1 requests/s | 116 ms | 190 ms | 5,104 ms | 0 | p95 ≤ 500 ms, 0 % 5xx | Met |
| 2 | 1,019 (510 × 201, 509 × 400) | 129.9 requests/s | 111 ms | 230 ms | 5,959 ms | 0 | p95 ≤ 500 ms, 0 % 5xx | Met |
| 3 | 1,019 (510 × 201, 509 × 400) | 132.6 requests/s | 110 ms | 217 ms | 4,534 ms | 0 | p95 ≤ 500 ms, 0 % 5xx | Met |

The longest single answers of 4.5–6.0 s are the long waiting for the write lock described
as the first cause of D-18 (`docs/06-tdd-defect-log.md`, KAN-63); the p95 is not affected
and no run had an HTTP 5xx.

*After the fix of D-18 (KAN-73, pool size 1):* the same laptop on 2026-12-23, 4 runs (3 with
`./mvnw -B test -Dtest=PerformanceNfrIntegrationTest`, 1 within `./mvnw -B verify`, 340 tests):
NFR-01 p95 164–204 ms, longest answer 267–356 ms; NFR-02 p95 89–104 ms; 0 HTTP 5xx. This is not
a check of a release; the final check stays the one on `v0.9.0` above
(`docs/06-tdd-defect-log.md`, KAN-73).

*Docker Compose:* NFR-01 and NFR-02 were **not** repeated with the Docker Compose setup. The
load test is an integration test: it seeds the data set of this section (6,000 members,
about 26,000 bookings) into its own test database and sends the requests from the same
JVM. The Docker Compose setup starts with the seed data of the README (324 places, 22
accounts, no bookings), and the project has no load client that can send the workload to
a running system from outside. The laptop runs above therefore use the test as in CI.

### NFR-02 Free place search response time

The system shall answer a free place search for one day (`GET /api/places/free`) within
500 ms for 95 % of the requests under the workload below.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Non-functional (performance) | G4, profile 1.6, team proposal, client review 2026-12-11 | Members check free places from a phone before coming to the library (G4) | Should | REQ-S-03 | Accepted | 1 | Automated load test in CI |

**Measurement:**

- Measure: response time of each request as seen by the load-test client; share of
  responses with HTTP 5xx.
- Threshold: 95th percentile ≤ 500 ms; 0 % HTTP 5xx.
- Workload: 20 concurrent clients search without pause until at least 1,000 requests are
  answered, each request for one day of the booking window with a random start hour, all
  place types and both floors.
- Data size: the data set above.
- Environment: as NFR-01.
- Planned in: KAN-43 (after KAN-38), in the same test as NFR-01.

**Results (KAN-43):** automated check `PerformanceNfrIntegrationTest#nfr02FreePlaceSearchResponseTime`,
run by `./mvnw -B verify` in CI. Environment: as NFR-01. Each search is for one day of the
window (tomorrow to day 13), a random start hour from 08:00 to 20:00 and 2 hours, with no type
or floor filter.

| Date | Commit | Answered | Throughput | p50 | p95 | HTTP 5xx | Threshold | Result |
|------|--------|----------|------------|-----|-----|----------|-----------|--------|
| 2026-12-15 | `c78db69` | 1,019 | – | – | 1,144 ms | 0 | p95 ≤ 500 ms, 0 % 5xx | Not met |
| 2026-12-15 | `188c9a8` | 1,019 | – | – | 1,292 ms | 0 | p95 ≤ 500 ms, 0 % 5xx | Not met |
| 2026-12-15 | `0098874` | 1,019 (all 200) | 17.2 requests/s | 1,120 ms | 1,315 ms | 0 | p95 ≤ 500 ms, 0 % 5xx | Not met |
| 2026-12-18 | `144404e` (KAN-53) | 1,019 (all 200) | 284.1 requests/s | 67 ms | 136 ms | 0 | p95 ≤ 500 ms, 0 % 5xx | **Met** |

Cause of the first three results and the fix: as NFR-01 (D-12, KAN-53). For comparison only: on
the same laptop p95 232 ms on 2026-12-15 (HTTP Basic) and 27 ms on 2026-12-18 (session).

**Results (KAN-61, final check on `v0.9.0`, `7d0bfd3`):** same runs and environments as
NFR-01; not repeated with Docker Compose for the reason given there.

| Run | Environment | Answered | Throughput | p50 | p95 | Longest answer | HTTP 5xx | Threshold | Result |
|-----|-------------|----------|------------|-----|-----|----------------|----------|-----------|--------|
| CI | as NFR-01 (release run, 2026-12-21) | 1,019 (all 200) | 207.7 requests/s | 89 ms | 201 ms | 321 ms | 0 | p95 ≤ 500 ms, 0 % 5xx | **Met** |
| Laptop 1 | as NFR-01 | 1,019 (all 200) | 566.2 requests/s | 33 ms | 52 ms | 198 ms | 0 | p95 ≤ 500 ms, 0 % 5xx | Met |
| Laptop 2 | as NFR-01 | 1,019 (all 200) | 535.5 requests/s | 34 ms | 58 ms | 190 ms | 0 | p95 ≤ 500 ms, 0 % 5xx | Met |
| Laptop 3 | as NFR-01 | 1,019 (all 200) | 562.1 requests/s | 33 ms | 51 ms | 118 ms | 0 | p95 ≤ 500 ms, 0 % 5xx | Met |

### NFR-03 Staff closing a place without training

A staff member using the system for the first time shall close a place for maintenance
without help.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Non-functional (usability) | profile 1.1, profile 1.10, G3, client review 2026-12-11 | Staff are not technical and must use the system without training | Should | REQ-S-19 | Accepted | 1 | Usability test |

**Measurement:**

- Participants: 3 people who are not members of the team and have not seen the staff
  screens, in the staff role.
- Task: "Close group room G-05 tomorrow from 10:00 to 14:00 for maintenance." The
  participant starts logged in on the staff start page; the task is given in one sentence;
  nobody helps.
- Measure: task completed (yes / no) and time from the start page to the confirmation.
- Threshold: 3 of 3 participants complete the task, each in at most 2 minutes.
- Environment: laptop, desktop browser, seed data.
- Planned in: the acceptance and usability checks of week 5 (KAN-61), on the
  implemented staff closure page (KAN-58).

**Results (KAN-61):** usability test UT-07 (`docs/10-ui-design.md`, Section 6) on `v0.9.0`
(`7d0bfd3`). Participants are recorded as P1 … P3 without names or personal data. Before
each participant the database is reset to the seed data (README, "Resetting the synthetic
seed data"), so that G-05 is open again; the participant is logged in as
`staff@library.test` and starts on the staff start page. The time runs from the moment the
task has been read until the confirmation is shown.

| Participant | Date | Laptop and browser | Completed without help | Time | Wrong clicks or pages | Remarks |
|-------------|------|--------------------|------------------------|------|-----------------------|---------|
| P1 | 2026-12-22 | Team member's laptop, desktop browser | Yes | 66.3 s | Not counted | Looked for the word "Closures"; the place list is long and not filtered; unsure about the box "Close now" and the second confirmation ("Yes, close G-05"); missed a field for the reason of the closure and a way to remove a closure |
| P2 | 2026-12-22 | Team member's laptop, desktop browser | Yes | 15.6 s | Not counted | The database was not reset after P1, so G-05 was already closed for the same hours; the second closure was saved without a warning; missed a way to remove a closure |
| P3 | 2026-12-22 | Team member's laptop, desktop browser | Yes | 35 s | Not counted | Unsure whether to use the box "Close now" or the button to close |

Result: 3 of 3 completed without help, longest time 66.3 s (threshold: 3 of 3, each at most
2 minutes): **Met**. Deviation from the procedure: no reset before P2 (see P2).

### NFR-04 Member group booking on a phone

A member using the system for the first time on a phone shall book a group room without
help.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Non-functional (usability) | G4, profile 1.10, client review 2026-12-11 | Members use phones; group rooms are the busiest place type (profile 1.6) | Must | REQ-S-14 | Accepted | 1 | Usability test |

**Measurement:**

- Participants: 3 students who are not members of the team and have not seen the member
  screens, in the member role.
- Task: "Book a 4-person group room for tomorrow from 10:00 to 12:00 for yourself and the
  three members on this card." The card gives three names and emails of seeded members.
  The participant starts logged in on the member start page; nobody helps.
- Measure: task completed (yes / no) and time from the start page to the confirmation.
- Threshold: 3 of 3 participants complete the task, each in at most 3 minutes.
- Environment: the participant's own phone and its default browser, seed data.
- Planned in: the acceptance and usability checks of week 5 (KAN-61), on the
  implemented member booking pages (KAN-39) with group bookings (KAN-40, KAN-56).

**Results (KAN-61):** usability test UT-12 (`docs/10-ui-design.md`, Section 6) on `v0.9.0`
(`7d0bfd3`), run on a laptop in the same local network as the phones. Participants are
recorded as P1 … P3 without names or personal data. Before each participant the database
is reset to the seed data, so that the daily limits of the seeded members are free again;
the participant is logged in as `ayse.yilmaz@library.test` and starts on the member start
page (02d). The card names Zeynep Kaya, Emre Çelik and Elif Şahin with their emails
(synthetic seed accounts). The time runs from the moment the task has been read until the
confirmation is shown.

| Participant | Date | Phone and browser | Completed without help | Time | Wrong clicks or pages | Remarks |
|-------------|------|-------------------|------------------------|------|-----------------------|---------|
| P1 | 2026-12-22 | **Not a phone:** desktop Chrome in phone view (390 × 844) on the laptop | Yes | 115 s (55 s of input) | Not counted | The table is wider than the screen and the button *Book* is cut off; no filter for the room size; the three members are typed into six fields; the booking button stays inactive without a reason; English interface |
| P2 | 2026-12-22 | **Not a phone:** desktop Chromium in phone view (390 × 844) on the laptop | No | 41.4 s | Not counted | The database was not reset after P1, so the booking was rejected with `DAILY_LIMIT` because of P1's booking; the rejection is shown above the visible part of the page, so the participant did not see it; the button *Book* is cut off |
| P3 | 2026-12-22 | Own phone, browser not recorded | No | 50 s | Not counted | Entered the details of the group members wrongly (rejected with `INVALID_GROUP_MEMBER`) |
| P3, second attempt | 2026-12-22 | Own phone, Android, Chrome | Yes | 42 s | Not counted | Had difficulty seeing the confirmation message; otherwise no problem. The participant had seen the task once before |

Result of the first run: 1 of 3 completed without help, longest time of a completed task
115 s (threshold: 3 of 3, each at most 3 minutes): **Not met**. Deviations from the
procedure: P1 and P2 did not use their own phones but a desktop browser in phone view, and
there was no reset before P2, so P2 failed because of the test setup; only P3 used the
environment of this requirement.

*Follow-up (review of the KAN-61 pull request):* UT-12 was repeated on the same day with
three new participants P4 … P6 who had not seen the member screens, each on their own
phone, with a reset before each participant, as the procedure above requires. P3's second
attempt is listed above but not counted, because P3 had seen the task before. Each result
was checked against the bookings stored on the server.

| Participant | Date | Phone and browser | Completed without help | Time | Wrong clicks or pages | Remarks |
|-------------|------|-------------------|------------------------|------|-----------------------|---------|
| P4 | 2026-12-22 | Own phone, Android, Chrome | No | 20 s | Not counted | The first request was rejected with `INVALID_DURATION`; then booked the individual room I-01 for the member alone, without the three group members, and took the confirmation as the end of the task |
| P5 | 2026-12-22 | Own phone, Android, Chrome | Yes | 41 s | Not counted | No problem; group room G-03 with four participants booked in the first request |
| P6 | 2026-12-22 | Own phone, Android, Chrome | Yes | 55 s | Not counted | Typing `@library.test` in every email field was tiring; group room G-03 with four participants booked in the first request |

Result of the repeat: 2 of 3 completed without help, longest time 55 s (threshold: 3 of 3,
each at most 3 minutes): **Not met**. Both completed tasks are well within the time limit;
the failed task is a wrong booking (individual room instead of a group room), not a slow
one. The problems seen are listed in `docs/10-ui-design.md` Section 9.1.

### NFR-05 Stored passwords

The system shall store account passwords only as BCrypt hashes.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Non-functional (security) | Domain, profile 1.2, client review 2026-12-11 | A copy of the database file must not reveal passwords; personal data rules apply also to synthetic accounts | Must | REQ-S-23 | Accepted | 1 | Automated test, inspection |

**Measurement:**

- Measure: number of accounts in the database whose stored password is not a BCrypt hash.
- Threshold: 0.
- Conditions: an automated test creates an account and checks that the stored value is a
  BCrypt hash that matches the password and differs from it; after seeding, all accounts of
  the database file are inspected with a query.
- Planned in: KAN-34 (login and roles); checked in CI with KAN-43.

**Results (KAN-43):** `PerformanceNfrIntegrationTest#nfr05NoStoredPasswordIsNotABcryptHash`
inspects all accounts of the load-test data set with a query: 0 of 6,022 stored passwords are
not a BCrypt hash (threshold 0): **met** (CI, 2026-12-15, commits `c78db69`, `188c9a8` and
`0098874`; environment as NFR-01).

**Results (KAN-61, final check on `v0.9.0`, `7d0bfd3`):** the same check in CI (release run of
`v0.9.0`, 2026-12-21): 0 of 6,022 stored passwords are not a BCrypt hash: **met**. On the laptop of NFR-01 in all three runs of
2026-12-21: 0 of 6,022 (threshold 0): met. The account tests of KAN-34 passed in the same
`verify` run.

### NFR-06 Data kept after a restart

The system shall keep all stored data when the application containers are stopped and
started again.

| Classification | Source | Rationale | Priority | Depends on | Status | Version | Verification |
|----------------|--------|-----------|----------|------------|--------|---------|--------------|
| System · Non-functional (reliability) | Proposal 8, profile 1.10, client review 2026-12-11 | The municipality server is restarted for updates; bookings must not be lost | Must | – | Accepted | 1 | Automated check script |

**Measurement:**

- Measure: share of bookings, places and accounts that are unchanged after the restart.
- Threshold: 100 %.
- Conditions: 100 bookings are created through the API; all bookings, places and accounts
  are read through the API; `docker compose down` (without removing volumes) and
  `docker compose up` are run; the data is read again and compared.
- Environment: the Docker Compose setup with the database file in a Docker volume
  (proposal 8).
- Planned in: KAN-45 (Docker Compose, week 4).

**Results (KAN-45):** automated check `scripts/nfr06-restart-check.sh`, run in CI (job
`docker`) on every pull request after `docker compose up`. Environment: GitHub Actions
`ubuntu-latest`, Docker Compose with the images of `lms-back/Dockerfile` and
`lms-front/Dockerfile`, database file in the named volume `db-data` (`docs/12-deployment.md`).
There is no booking list endpoint yet, so bookings are read through the free place search:
each booked place must be missing from the free list of its hour.

| Date | Commit | Bookings created | Places unchanged | Accounts unchanged | Bookings present before / after | Free lists of the booked hours unchanged | Threshold | Result |
|------|--------|------------------|------------------|--------------------|---------------------------------|------------------------------------------|-----------|--------|
| 2026-12-15 | `4c4c044` | 100 of 100 | 324 of 324 | 22 of 22 | 100 / 100 of 100 | 5 of 5 | 100 % | Met |
| 2026-12-21 | `7d0bfd3` (`v0.9.0`, KAN-61) | 100 of 100 | 324 of 324 | 22 of 22 | 100 / 100 of 100 | 5 of 5 | 100 % | **Met** |

The KAN-61 row is the job `checks / docker` of the release run of the tag `v0.9.0`
(`7d0bfd3`).

## 8. Interfaces

### 8.1 User interface

A web application (React single-page application) that runs in the browser on phones and
laptops; no mobile app (profile 1.10). Staff screens must be usable without training
(profile 1.1, 1.10). The screens are designed as wireframes in `docs/10-ui-design.md`
(KAN-33).

### 8.2 REST API

The web interface uses a JSON REST API under `/api`. All endpoints below exist in `main`
(checked against the controllers and `security/SecurityConfig.java` on 2026-12-21, KAN-64);
there is no other endpoint. The last column names the work items that implemented them; the
tests are in the traceability table (Section 12).

| Endpoint | Purpose | Role | Requirements | Implemented in |
|----------|---------|------|--------------|------------|
| `POST /api/auth/login` | Log in with email and password (`{"email", "password"}`); answers the account and its role and starts the session | No login | REQ-U-11, REQ-S-23 | KAN-53 |
| `POST /api/auth/logout` | End the session (204) | Member, staff | REQ-S-23 | KAN-53 |
| `GET /api/auth/csrf` | Hand out the CSRF token in the `XSRF-TOKEN` cookie (204); every POST sends it back in the `X-XSRF-TOKEN` header | No login | REQ-S-23 | KAN-53 |
| `GET /api/auth/me` | The account of the current session and its role (the UI uses it after a page reload) | Member, staff | REQ-U-11, REQ-S-23 | KAN-34, KAN-53 |
| `GET /actuator/health` | Health status for the deployment health check (`"status": "UP"`, no details) | No login | REQ-S-23, NFR-06 | KAN-45 |
| `GET /api/users`, `GET /api/users/{id}` | Account list and account details | Staff | REQ-S-23 | KAN-34 |
| `GET /api/places?type=&floor=` | List places | Member, staff | REQ-S-01, REQ-S-02 | KAN-27 |
| `GET /api/places/free?date=&start=&end=&type=&floor=` | Free place search; a place closed in a part of the interval is not listed, on a closed day no place is listed | Member, staff | REQ-S-03 | KAN-38 (closed days: KAN-57; closures: KAN-48) |
| `POST /api/bookings` | Create a booking (group members for group rooms) | Member | REQ-S-04 … REQ-S-14 | KAN-35 (group members: KAN-40) |
| `GET /api/bookings/mine` | Own booking list: `{"upcoming": [...], "past": [...]}`; a booking is upcoming until its end time has passed; an ended Confirmed booking has the state `COMPLETED`; no cancel reason (SQ-07); `countedHours` per booking (UQ-01) | Member | REQ-S-24 | KAN-41 |
| `POST /api/bookings/{id}/cancel` | Cancel a booking (200 with the booking); a member sends no body, staff send `{"countsTowardLimit": true\|false}`; 400 with `NOT_CANCELLABLE`, `NOT_AUTHORIZED` or `MISSING_LIMIT_CHOICE`, in this order (KAN-41 decision) | Booker, group member, staff | REQ-S-15 … REQ-S-18 | KAN-41 |
| `GET /api/bookings?date=&place=&member=&state=` | All bookings of one day (without `date`: today), sorted by start and place code; `place` is the full place code, `member` a part of the name or email of the booker or a listed group member, `state` one of `CONFIRMED`, `CANCELLED`, `COMPLETED` as shown (an unknown state: 400 without a reason); case is ignored | Staff | REQ-U-06, REQ-S-18, REQ-S-24 | KAN-47 |
| `POST /api/places/{id}/closures` | Close a place for maintenance `{"start", "end"}` (date and time on full hours, may cover several days); 201 with the stored closure (`id`, `placeId`, `placeCode`, `start`, `end`, `closedBy`, `closedAt`), without the affected bookings (FS-02); 400 with `INVALID_CLOSURE` (also without start or end, KAN-48 decision); 404 for a place that does not exist | Staff | REQ-U-07, REQ-S-19 | KAN-48 |
| `GET /api/closures` | The current and planned closures (end after now), sorted by start, in the same form as above (screen 07, UQ-08) | Staff | REQ-U-07, REQ-S-19 | KAN-48 |
| `POST /api/closed-days` | Enter a closed day `{"date"}` (201 with the day, who entered it, when, and `cancelledBookings`); 400 with `PAST_DAY` or `ALREADY_CLOSED`, in this order | Staff | REQ-U-08, REQ-S-20 | KAN-57 |
| `GET /api/closed-days` | The closed days sorted by date, with who entered them and when (screen 08; the search page uses them to say that the library is closed) | Member, Staff | REQ-U-08, REQ-S-03, REQ-S-20 | KAN-57 |
| `GET /api/members?search=` | Members only (no staff accounts), sorted by name: `[{"id", "name", "email", "blocked", "warningCount"}]`; `search` is a part of the name or the email, case ignored (`Locale.ROOT`); without `search` every member is listed (screen 09) | Staff | REQ-U-09, REQ-S-21 | KAN-49 |
| `POST /api/members/{id}/block`, `POST /api/members/{id}/unblock` | Block a member or remove the block; 200 with the member in the form above; repeating it changes nothing and also answers 200 (KAN-49 decision); 404 for an unknown id or a staff account | Staff | REQ-U-09, REQ-S-21 | KAN-49 |
| `POST /api/members/{id}/warnings` | Record a warning `{"reason"}`; 201 with `{"id", "createdAt", "reason", "staff"}` (`staff` is the name of the staff member of the session); 400 with `MISSING_REASON` for an empty or missing reason (KAN-49 decision); 404 for an unknown id or a staff account, before the reason is checked | Staff | REQ-U-09, REQ-S-21 | KAN-49 |
| `GET /api/members/{id}/warnings` | The warnings of a member, newest first, in the form above; visible only to staff (IR-11, UQ-08) | Staff | REQ-U-09, REQ-S-21 | KAN-49 |
| `GET /api/reports/usage?from=&to=` | Usage report (dates as `yyyy-MM-dd`, both included): `{"from", "to", "days": [{"date", "seats", "individualRooms", "groupRooms", "total"}], "totals": {...}}`, one entry per day, also without bookings; 400 without a reason if a date is missing or `to` is before `from` | Staff | REQ-U-10, REQ-S-25 | KAN-50 |
| `GET /api/messages/mine` | Own message box, newest first: `[{"id", "bookingId", "text", "createdAt", "unread"}]`; `unread` is true for a message that was new when the box was opened; marks the messages as read | Member | REQ-S-26 | KAN-52 |
| `GET /api/messages/mine/unread-count` | Number of new messages for the menu: `{"count": n}` | Member | REQ-S-26 | KAN-52 |

**Error format:** a rejected request returns HTTP 400 with the reason code, for example
`{"reason": "OVERLAP"}` (REQ-S-22). A request without login returns 401; a request for a
function of another role returns 403 (REQ-S-23); a POST without a valid CSRF token returns 403 (KAN-53). A request that names a place, booking or
member that does not exist returns 404, before any rule check (team decision, 2026-12-10;
the existing code already returns 404 for an unknown user). A booking request without a place
returns 400 `{"reason": "MISSING_PLACE"}` before the place look-up (D-17, KAN-73).

### 8.3 Database

SQLite file database accessed through Spring Data JPA (proposal Section 10). Tests use a
separate database file, not the development database.

### 8.4 External systems

None. Login with city systems is replaced by seeded synthetic accounts (Section 2.3).

## 9. Models

UML models are kept in `docs/03-uml.md` (KAN-25).

## 10. Development Requirements

These are organizational requirements on how the system is developed. They are not
product functions and are decided by the team (change log 1.2, step 3).

| ID | Statement | Classification | Source | Rationale | Priority | Status | Version | Verification |
|----|-----------|----------------|--------|-----------|----------|--------|---------|--------------|
| DEV-01 | Every pull request shall be approved by a member other than its author before it is merged into `main`. | Development · Organizational | Working agreement 4, proposal 10 | Defects and misunderstandings are found before merge | Must | Accepted | 1 | Inspection (GitHub branch rule, pull request history) |
| DEV-02 | The CI pipeline shall build the backend and frontend and run all tests on every pull request; a pull request shall be merged only when CI passes. | Development · Organizational | Proposal 10, KAN-13 | Broken code does not reach `main` | Must | Accepted | 1 | Inspection (GitHub Actions runs) |
| DEV-03 | Business rules (Section 6.2–6.5) shall be developed test-first; the Red, Green and Refactor commits shall stay in the branch and be recorded in `docs/06-tdd-defect-log.md`. | Development · Organizational | Working agreement 5 (Definition of Done 2), proposal 1 | Tests drive the rules and show the TDD evidence | Must | Accepted | 1 | Inspection (commit history, TDD log) |
| DEV-04 | Branch names and commit messages shall start with the Jira key; the pull request title is the one GitHub creates from the branch name. | Development · Organizational | Working agreement 4, IR-12 | Work items, code and reviews can be traced | Must | Accepted | 2 | Inspection (Git history, Jira) |
| DEV-05 | Line coverage of the core business logic (booking rules and services) shall be at least 80 %, measured with JaCoCo. | Development · Organizational | Proposal 10 | Shows that the core rules are tested | Must | Accepted | 2 | Automated JaCoCo check in CI (`./mvnw verify`) |

## 11. Assumptions

Assumptions are used where the client did not decide or cannot decide (profile 1.2).
Each one is confirmed or replaced in a client session; a replaced assumption is recorded in
`docs/08-change-and-risk-log.md`.

| ID | Assumption | Source | Affects | State |
|----|------------|--------|---------|-------|
| A-01 | All times use the library's local time; "today" is the library's calendar day. | 04, Section 2.4 | REQ-S-07, REQ-S-08, REQ-S-11 | Open |
| A-02 | A relocated booking may move to another floor. | 04, Section 2.4 | REQ-S-19 | Confirmed by the client, 2026-12-05 (SQ-14) |
| A-03 | If several places are free for a relocation, the place with the lowest number is chosen. | 04, Section 2.4 | REQ-S-19 | Confirmed by the client, 2026-12-05 (SQ-14) |
| A-04 | Group members do not need their own accounts; only the booker logs in. | 04, Section 2.4 | REQ-S-14 | Replaced, 2026-12-05 (SQ-16): every group member must be a registered library member (REQ-S-14) |
| A-05 | Opening hours 08:00–22:00 every day stay the same during the project; they are decided by the city library directorate, not by the client. | Profile 1.2, 1.4 | REQ-S-06 | Open |
| A-06 | The municipality IT unit accepts a deployment with Docker Compose on one server. | Profile 1.2, 1.10; proposal 8 | Deployment | Open |

## 12. Traceability

**Update rule:** Every code work item updates its own rows in this traceability matrix (Tests, Code, Jira and Status) before moving to Done (Definition of Done, item 5: *"Related documents are updated"* in `docs/00-working-agreement.md`). Status values: `Implemented` (code and tests merged into `main`), `Deferred` (not in the release; the row gives the reason and the client decision), `Partially implemented` (some refining system requirements are merged while others remain planned), `Planned` (not yet merged into `main`). For the release, every row is `Implemented` or `Deferred`. The status of an NFR also gives the result of its last check, **Met** or **Not met** (Section 7, KAN-61).

**Check of 2026-12-21 (KAN-64).** Every test class, test method and code file named in the table was compared with `main` (commit `9457f5a`; the merge `8dae79a` of KAN-61 changed only documents) by a script: all exist. Two tests of REQ-S-18 were listed under the wrong test class and are corrected. Rows whose status was out of date are updated: REQ-U-02 (all refining rules are implemented), REQ-U-04 and REQ-S-24 (a relocated booking is shown with its new place, checked by the acceptance test of S-05). One row is not final yet: REQ-U-01 (floor plan view, KAN-72), which is updated by that item (done in version 1.34). NFR-03 and NFR-04 were checked in KAN-61.

| Requirement | Source | Acceptance criteria | Tests | Code | Jira | Status |
|---|---|---|---|---|---|---|
| REQ-U-01 Free place visibility | G4, profile 1.11, Q-01 | Given a date, full-hour interval, floor and type, when a member searches, then only free places matching the filter are listed (S-01, refined by REQ-S-01 … REQ-S-03) | `PlaceControllerIntegrationTest` (catalogue filter, KAN-27); `FreePlaceSearchIntegrationTest` (free place search, KAN-38; `#aPlaceClosedInTheIntervalIsNotListed`, KAN-48; `#noPlaceIsListedOnAClosedDay`, KAN-57); manual acceptance check in browser (KAN-39); manual check of the floor view with the seed data at laptop and phone width, light and dark (KAN-72, `docs/10-ui-design.md` Section 9); acceptance (KAN-59): `AcceptanceScenariosIntegrationTest#S01_freeIndividualRoomIsFoundAndBooked`; `AcceptanceScenariosIntegrationTest#Q17_searchBookOverlapRejectedCancelPlaceFreeAgain`; `AcceptanceScenariosIntegrationTest#S04_groupRoomIsBookedForItsCapacity` | `PlaceController.java` (`GET /api/places`, KAN-27; `GET /api/places/free`, KAN-38); `lms-front/src/pages/SearchPage.jsx`, `lms-front/src/api/client.js` (KAN-39); floor view: `lms-front/src/floorplan/` (static layout file `layout.js`, counters, plans) and the view switch in `SearchPage.jsx` (KAN-72) | KAN-27, KAN-38, KAN-39, KAN-48, KAN-57, KAN-59, KAN-72 | Implemented (list view 02d and floor view 02, 02b, 02c, both with closures and closed days) |
| REQ-U-02 Book a free place | BR-01 … BR-04, BR-08, BR-10, Q-03 | Given a free place and a valid 1–3 h full-hour slot within rules, when a member books it, then a Confirmed booking is created; invalid or conflicting requests are rejected (S-01, S-02, refined by REQ-S-04 … REQ-S-13) | `BookingTimeRulesTest` (time, window & started-hour rules, KAN-28, KAN-29); `BookingServiceIntegrationTest` (overlap for a place, KAN-30); `BookingConcurrencyIntegrationTest` (simultaneous requests, KAN-31); `BookingControllerIntegrationTest` (`POST /api/bookings`, KAN-35); manual acceptance screenshots (normal booking & `10:30` rejection, KAN-39); the other rules: the tests of the refining rows REQ-S-04 … REQ-S-13 (KAN-36, KAN-40, KAN-46); acceptance (KAN-59): `AcceptanceScenariosIntegrationTest#S01_freeIndividualRoomIsFoundAndBooked`; `AcceptanceScenariosIntegrationTest#Q17_searchBookOverlapRejectedCancelPlaceFreeAgain`; `AcceptanceScenariosIntegrationTest#S02_overlappingRequestIsRejectedWithTheReason`; `AcceptanceScenariosIntegrationTest#S02_E1_backToBackRequestIsAccepted` | `BookingTimeRules.java`, `BookingRejectionReason.java` (KAN-28, KAN-29); `BookingServiceImpl.java`, `Booking.java` (KAN-30); `application.properties` (`IMMEDIATE` transactions, KAN-31); `BookingController.java` (KAN-35); `lms-front/src/pages/BookingPage.jsx`, `lms-front/src/api/client.js` (KAN-39); the other rules: the code of the refining rows REQ-S-04 … REQ-S-13 | KAN-28, KAN-29, KAN-30, KAN-31, KAN-35, KAN-36, KAN-39, KAN-40, KAN-46, KAN-59 | Implemented |
| REQ-U-03 Group room booking | BR-09, Q-11 | Given a free group room and a member list matching room capacity with unique registered emails, when booked, then a Confirmed group booking is created (S-04, refined by REQ-S-14) | `GroupBookingIntegrationTest#acceptsBookerAndThreeOthersForCapacityFour`, `BookingControllerIntegrationTest#groupBookingIsAnsweredWithAllParticipants` (KAN-40); manual check in the browser: G-03 booked with 4 people, laptop and phone width (KAN-56); acceptance (KAN-59): `AcceptanceScenariosIntegrationTest#S04_groupRoomIsBookedForItsCapacity`; `AcceptanceScenariosIntegrationTest#S04_E1_fewerPeopleThanTheCapacityIsRejected` | `POST /api/bookings` with `groupMembers`: `BookingController.java`, `BookingServiceImpl.java` (KAN-40); group form: `lms-front/src/pages/BookingPage.jsx`, `lms-front/src/pages/SearchPage.jsx`, `lms-front/src/api/client.js` (KAN-56) | KAN-40, KAN-56, KAN-59 | Implemented |
| REQ-U-04 Member booking list | profile 1.11, Q-07 | Given a logged-in member with upcoming, past, relocated or staff-cancelled bookings and a group booking in which the member is listed, when viewing their list, then all these bookings and current states appear without showing who cancelled (S-01, S-05, refined by REQ-S-24) | `MyBookingsApiIntegrationTest` (KAN-41); relocated booking shown with its new place and booking cancelled by a closure shown as Cancelled: `AcceptanceScenariosIntegrationTest#S05_closureMovesXAndCancelsY` (KAN-59); manual check in the browser (KAN-41) | `GET /api/bookings/mine`: `BookingController.java`, `BookingServiceImpl.java` (`myBookings`), `BookingRepository.java` (`findByMember`), `MyBookingDto.java`, `MyBookingsDto.java`, `BookingMapper.java`; `lms-front/src/pages/MyBookingsPage.jsx` (KAN-41) | KAN-41, KAN-48 (relocations), KAN-59 | Implemented |
| REQ-U-05 Member self-cancellation | BR-07, BR-11, CR-09 | Given a member's own Confirmed booking or a group booking in which the member is listed (before or during the slot), when cancelled, then state becomes Cancelled and remaining hours become free immediately (S-03, S-03 E3, refined by REQ-S-15 … REQ-S-17) | `service/BookingCancellationIntegrationTest`, `BookingCancellationApiIntegrationTest` (KAN-41); manual check in the browser (KAN-41); acceptance (KAN-59): `AcceptanceScenariosIntegrationTest#Q17_searchBookOverlapRejectedCancelPlaceFreeAgain`; `AcceptanceScenariosIntegrationTest#S03_cancellationFreesThePlaceAndTheHoursStillCount`; `AcceptanceScenariosIntegrationTest#S03_E1_anotherMemberCannotCancel` | `POST /api/bookings/{id}/cancel`: `BookingController.java`, `BookingServiceImpl.java` (`cancel`), `CancelRequest.java`; `lms-front/src/pages/MyBookingsPage.jsx` (KAN-41) | KAN-41, KAN-59 | Implemented |
| REQ-U-06 Staff booking overview & cancellation | BR-14, Q-09, profile 1.11 | Given a staff user, when viewing bookings or cancelling any Confirmed booking (e.g. no-show), then all bookings are visible and cancellation updates state and daily-limit counting per staff choice (S-03 E2, refined by REQ-S-18) | `StaffBookingsApiIntegrationTest` (12 tests), `BookingCancellationIntegrationTest#staffChoiceForAGroupBookingAppliesToEveryGroupMember`, `#staffCancelDuringTheBookedTime` (KAN-47); staff cancellation tests of KAN-41; manual check in the browser (KAN-47) | `GET /api/bookings`: `BookingController.java`, `BookingServiceImpl.java` (`allBookings`, `matchesMember`, `displayState`), `StaffBookingDto.java`, `DisplayState.java`; `lms-front/src/pages/StaffBookingsPage.jsx`, `AppBar.jsx` (KAN-47) | KAN-41, KAN-47 | Implemented |
| REQ-U-07 Maintenance closure & relocation | BR-12, BR-13, Q-07, Q-08, CR-04 | Given a place closed for maintenance by staff, new bookings are blocked and affected bookings are moved to a free same-type/same-capacity place or partially/fully cancelled with no daily-limit penalty (S-05, S-05 E1–E6, refined by REQ-S-19) | Backend: the tests of REQ-S-19 (KAN-48); staff page: manual check in the browser with the S-05 bookings (KAN-58); acceptance (KAN-59): `AcceptanceScenariosIntegrationTest#S05_closureMovesXAndCancelsY`; `AcceptanceScenariosIntegrationTest#S05_E2_partlyAffectedBookingKeepsTheHoursOutside` | `controller/ClosureController.java` (`POST /api/places/{id}/closures`, `GET /api/closures`), `service/impl/ClosureServiceImpl.java` (KAN-48); `lms-front/src/pages/ClosePlacePage.jsx`, `ClosuresPage.jsx`, `StaffBookingsPage.jsx` (day of the closure), `lms-front/src/api/client.js` (KAN-58); message in `ClosureServiceImpl.java` (`handle`, KAN-52) | KAN-48, KAN-58, KAN-52, KAN-59 | Implemented |
| REQ-U-08 Closed days | Q-13, CR-06 | Given a date marked closed by staff, no places can be booked on that day and existing bookings on it are cancelled with messages sent (S-01 E7, refined by REQ-S-20) | `ClosedDaysApiIntegrationTest` (9 tests), `ClosedDayBookingRulesIntegrationTest` (4 tests), `FreePlaceSearchIntegrationTest#noPlaceIsListedOnAClosedDay` (KAN-57); manual check in the browser (KAN-57) | `ClosedDayController.java`, `ClosedDayServiceImpl.java`, `ClosedDay.java`, `ClosedDayRepository.java`; `lms-front/src/pages/ClosedDaysPage.jsx`, `SearchPage.jsx` (KAN-57), tab of `ClosuresPage.jsx` (KAN-58); message in `ClosedDayServiceImpl.java` (`cancelBookingsOn`, KAN-52) | KAN-57, KAN-58, KAN-52 | Implemented |
| REQ-U-09 Warn and block member | BR-15, Q-10, Q-16, CR-06 | Given a staff user, when warning, blocking or unblocking a member, then blocked members cannot create bookings until unblocked by staff (S-01 E6, refined by REQ-S-21) | `MembersApiIntegrationTest` (10 tests), `MemberWarningsApiIntegrationTest` (5 tests), `MemberBlockIntegrationTest` (4 tests) (KAN-49); manual check in the browser (KAN-49) | `MemberController.java`, `MemberServiceImpl.java`, `Warning.java`, `WarningRepository.java`; `lms-front/src/pages/MembersPage.jsx` (KAN-49) | KAN-49 | Implemented |
| REQ-U-10 Usage report | BR-16, Q-15, Q-16, CR-05 | Given a date range selected by the Library Manager, when requesting the usage report, then Confirmed and Completed booking counts per day and place type are displayed (refined by REQ-S-25) | `UsageReportApiIntegrationTest` (8 tests: counts per day and place type, zero counts, cancelled not counted, group and relocated booking once, end before start, 403, 401) (KAN-50); manual check in the browser (KAN-50) | `controller/ReportController.java`, `service/UsageReportService.java`, `service/impl/UsageReportServiceImpl.java`, `dto/UsageReportDto.java`, `dto/UsageCountDto.java`, `BookingRepository.java` (`findByStateAndStartGreaterThanEqualAndStartBefore`); `lms-front/src/pages/UsageReportPage.jsx`, `AppBar.jsx` (KAN-50) | KAN-50 | Implemented |
| REQ-U-11 Login and roles | profile 1.10, proposal Section 5 | Given synthetic member and staff accounts, unauthenticated requests are rejected (401) and member calls to staff functions are rejected (403) (refined by REQ-S-23) | `SecurityIntegrationTest#requestWithoutLoginIsRejectedWith401`, `SecurityIntegrationTest#memberCallingStaffFunctionIsRejectedWith403`, `SecurityIntegrationTest#staffCallingStaffFunctionGets200`, `SecurityIntegrationTest#loginCheckReturnsTheAccountAndItsRole`, `SessionLoginIntegrationTest#loginCreatesSessionThatLaterRequestsUseWithoutPassword`, `SessionLoginIntegrationTest#afterLogoutTheOldSessionIsRejectedWith401` (KAN-53) | `lms-back/.../security/SecurityConfig.java`, `controller/AuthController.java` (`GET /api/auth/me`, KAN-34; login, logout and CSRF token, KAN-53); `lms-front/src/pages/LoginPage.jsx`, `lms-front/src/components/AppBar.jsx` (KAN-39), `lms-front/src/api/client.js`, `lms-front/src/App.jsx` (session login, KAN-53) | KAN-34, KAN-39, KAN-53 | Implemented |
| REQ-U-12 Member message box | client review 2026-12-06, CR-10 | Given a staff cancellation, a cancellation by another group member, maintenance relocation/cancellation or closed-day cancellation, when it occurs, then each affected member receives a message in their own message box, and the menu shows the number of new messages (refined by REQ-S-26) | `MessagesApiIntegrationTest` (17 tests, KAN-52); manual check in the browser (KAN-52) | `controller/MessageController.java`, `service/impl/MessageServiceImpl.java`, `entity/Message.java`, `repository/MessageRepository.java`; `lms-front/src/pages/MessagesPage.jsx`, `components/AppBar.jsx`, `App.jsx` (KAN-52) | KAN-52 | Implemented |
| REQ-S-01 Place catalogue | REQ-C4, Q-01, Q-02, profile 1.5 | Given startup on an empty DB, 324 places (288 seats, 20 individual rooms, 16 group rooms; total capacity 384) are seeded with floor/type/capacity; re-running seed does not duplicate; `GET /api/places` filters by `type` and `floor` | `PlaceSeedIntegrationTest#loadsAll324PlacesWithExpectedCountsCapacitiesAndAccessibility`, `PlaceSeedIntegrationTest#runningSeedTwiceDoesNotDuplicatePlaces`, `PlaceControllerIntegrationTest#listsAll324PlacesWhenNoFilterIsGiven`, `PlaceControllerIntegrationTest#filtersPlacesByType`, `PlaceControllerIntegrationTest#filtersPlacesByFloorAndType` | `lms-back/.../entity/Place.java`, `PlaceType.java`, `Floor.java`, `repository/PlaceRepository.java`, `seed/PlaceSeedLoader.java`, `dto/PlaceDto.java`, `mapper/PlaceMapper.java`, `service/PlaceService.java`, `service/impl/PlaceServiceImpl.java`, `controller/PlaceController.java` | KAN-27 | Implemented |
| REQ-S-02 Accessibility seats | REQ-C14, Q-12, client review 2026-12-06 | Given the seeded ground-floor seats, `S-095`–`S-100` have `accessible=true` while boundary seats `S-094` and `S-101` have `accessible=false`, and any member may book them | `PlaceSeedIntegrationTest#loadsAll324PlacesWithExpectedCountsCapacitiesAndAccessibility`, `PlaceControllerIntegrationTest#marksAccessibilitySeatsInGroundFloorSeatList` | `lms-back/.../entity/Place.java`, `seed/PlaceSeedLoader.java`, `controller/PlaceController.java` | KAN-27 | Implemented |
| REQ-S-03 Free place search | REQ-U-01, profile 1.11, S-01 | Given a valid date/interval and optional floor/type, returns only places with no overlapping Confirmed booking and no closure; empty on closed days; invalid intervals rejected with booking-time reason codes (S-01, S-01 E7) | `FreePlaceSearchIntegrationTest#placeWithOverlappingConfirmedBookingIsNotListed`, `#placeBookedUntilTheSearchStartIsListed`, `#cancelledBookingDoesNotHideThePlace`, `#filtersByFloorAndType`, `#invalidIntervalIsRejectedWithItsReason`, `#missingStartIsRejectedWithMissingTime`, `#endNotAfterStartIsRejectedWithInvalidDuration`, `#searchIsNotLimitedByBookingDurationOrEndedHours`, `#listIsEmptyWhenNoPlaceIsFree`; `#noPlaceIsListedOnAClosedDay` (KAN-57); `#aPlaceClosedInTheIntervalIsNotListed` (KAN-48); acceptance (KAN-59): `AcceptanceScenariosIntegrationTest#S01_freeIndividualRoomIsFoundAndBooked`; `AcceptanceScenariosIntegrationTest#Q17_searchBookOverlapRejectedCancelPlaceFreeAgain`; `AcceptanceScenariosIntegrationTest#S05_closureMovesXAndCancelsY` | `controller/PlaceController.java`, `service/impl/PlaceServiceImpl.java`, `repository/BookingRepository.java`, `rules/BookingTimeRules.java` (`validateSearch`); closed days in `PlaceServiceImpl.java` and the message in `lms-front/src/pages/SearchPage.jsx` (KAN-57); closures: `repository/ClosureRepository.java` (`findPlaceIdsClosedBetween`) (KAN-48) | KAN-38, KAN-57, KAN-48, KAN-59 | Implemented |
| REQ-S-04 Full hours | REQ-C5, BR-02, Q-03, IR-06 | Given start/end times, full hours (`10:00–12:00`) are accepted; non-full hours (`10:30–12:00`, `10:00–11:30`, `10:00:30–11:00:30`) are rejected with `NOT_FULL_HOUR` (S-01 E1), and missing start/end times are rejected with `MISSING_TIME` (IR-06) | `BookingTimeRulesTest#acceptsOneToThreeHours`, `BookingTimeRulesTest#rejectsTimesNotOnFullHours`, `BookingTimeRulesTest#rejectsMissingTimes` | `lms-back/.../rules/BookingTimeRules.java`, `exception/BookingRejectionReason.java`, `exception/InvalidBookingTimeException.java` | KAN-28, KAN-29, KAN-35 | Implemented |
| REQ-S-05 Booking duration | REQ-C5, BR-03, Q-03 | Given start/end times, 1, 2 or 3 h bookings are accepted; 0 h, 4 h (`10:00–14:00`) and end before start (`12:00–10:00`) are rejected (S-01 E2, `INVALID_DURATION`) | `BookingTimeRulesTest#acceptsOneToThreeHours`, `BookingTimeRulesTest#rejectsInvalidDuration` | `lms-back/.../rules/BookingTimeRules.java`, `exception/BookingRejectionReason.java`, `exception/InvalidBookingTimeException.java` | KAN-28, KAN-29, KAN-35 | Implemented |
| REQ-S-06 Opening hours | REQ-C5, profile 1.4, IR-06 | Given start/end times, same-day bookings within `08:00–22:00` (`08:00–09:00`, `19:00–22:00`) are accepted; outside `08:00–22:00` (`07:00–09:00`, `21:00–23:00`) or crossing midnight (`21:00–00:00`) are rejected (S-01 E3, `OUTSIDE_OPENING_HOURS`) | `BookingTimeRulesTest#acceptsBookingsTouchingOpeningOrClosingTime`, `BookingTimeRulesTest#rejectsBookingsOutsideOpeningHours`, `BookingTimeRulesTest#rejectsBookingOverMidnight` | `lms-back/.../rules/BookingTimeRules.java`, `exception/BookingRejectionReason.java`, `exception/InvalidBookingTimeException.java` | KAN-28, KAN-29, KAN-35 | Implemented |
| REQ-S-07 Booking window | REQ-C7, BR-04, Q-05 | Given today = `2026-12-14`, dates `2026-12-14` through `2026-12-27` are accepted; `2026-12-13` and `2026-12-28` are rejected with `OUTSIDE_BOOKING_WINDOW` (S-01 E4) | `BookingTimeRulesTest#acceptsBookingsWithinFourteenDayWindow`, `BookingTimeRulesTest#rejectsBookingsOutsideFourteenDayWindow` | `lms-back/.../rules/BookingTimeRules.java`, `exception/BookingRejectionReason.java`, `exception/InvalidBookingTimeException.java` | KAN-29 | Implemented |
| REQ-S-08 Started hour | REQ-C8, BR-08, Q-06 | Given current time `10:20`, booking `10:00–11:00` is accepted and counts 1 h; an interval ending at or before current time (`09:00–10:00` at `10:20` or `10:00`) or starting in an ended hour (`09:00–11:00` at `10:20`) is rejected with `ENDED` (S-01 E8) | `BookingTimeRulesTest#acceptsBookingForHourThatHasAlreadyStarted`, `BookingTimeRulesTest#rejectsBookingThatHasAlreadyEnded` | `lms-back/.../rules/BookingTimeRules.java`, `exception/BookingRejectionReason.java`, `exception/InvalidBookingTimeException.java` | KAN-29 | Implemented |
| REQ-S-09 No overlapping bookings for a place | REQ-C1, BR-10, S-02 | Given Confirmed `10:00–12:00`, identical/inner/enclosing/partial overlaps are rejected with `OVERLAP` (S-02 E3–E5); back-to-back `09:00–10:00` / `12:00–13:00` and Cancelled slots are accepted (S-02 E1, E2, E6) | `BookingServiceIntegrationTest#rejectsOverlappingBookingForSamePlace`, `BookingServiceIntegrationTest#acceptsAdjacentBooking`, `BookingServiceIntegrationTest#acceptsSameHoursForAnotherPlace`, `BookingServiceIntegrationTest#rejectedRequestKeepsExistingBookingAndCreatesNone`, `BookingServiceIntegrationTest#cancelledBookingDoesNotBlockThePlace`; acceptance (KAN-59): `AcceptanceScenariosIntegrationTest#Q17_searchBookOverlapRejectedCancelPlaceFreeAgain`; `AcceptanceScenariosIntegrationTest#S02_overlappingRequestIsRejectedWithTheReason`; `AcceptanceScenariosIntegrationTest#S02_E1_backToBackRequestIsAccepted` | `lms-back/.../service/impl/BookingServiceImpl.java`, `repository/BookingRepository.java`, `entity/Booking.java`, `entity/BookingState.java`, `exception/BookingOverlapException.java`, `exception/BookingRejectionReason.java` | KAN-30, KAN-59 | Implemented |
| REQ-S-10 Simultaneous requests for a place | REQ-C17, BR-10, S-02 E7, R-01, SQ-05 | Given 2 to 50 concurrent overlapping requests for the same place, exactly one booking is created and all others are rejected with `OVERLAP` (S-02 E7) | `BookingConcurrencyIntegrationTest#simultaneousRequestsCreateExactlyOneBooking` (5 simultaneous requests from 5 members, repeated 10 times) | `lms-back/src/main/resources/application.properties` (`transaction_mode=IMMEDIATE`, `busy_timeout=10000`; decision AD-07), `service/impl/BookingServiceImpl.java` (overlap check and insert in one transaction) | KAN-31 | Implemented |
| REQ-S-11 Daily limit | REQ-C6, BR-05, Q-03, Q-04, CR-01, CR-08, SQ-02, SQ-07, SQ-11, SQ-13, SQ-15, IR-10, CR-11 | Given a member's counted hours on the day of use (Confirmed, Completed, member-cancelled, staff-counted, group bookings; excluding maintenance), exceeding 3 h is rejected with `DAILY_LIMIT` (S-01 E5, S-04 E4) **Revised by CR-11 (version 3):** a third counted booking on the day of use (Confirmed, Completed, member-cancelled, staff-counted, group bookings for every member; maintenance never) is rejected with `DAILY_BOOKING_COUNT`; the hour limit is checked first | `MemberBookingRulesIntegrationTest` (boundaries, counted hours, day of use; KAN-36); `GroupBookingIntegrationTest` (every group member; KAN-40); version 3 (KAN-46): the tests of column R11a in Section 6.8; acceptance (KAN-59): `AcceptanceScenariosIntegrationTest#S01_CR11_thirdBookingOfTheDayIsRejected`; `AcceptanceScenariosIntegrationTest#S03_cancellationFreesThePlaceAndTheHoursStillCount` | `BookingServiceImpl.java` (`ensureWithinDailyLimit`, for every participant), `Booking.java` (`countedHours`, `countsTowardLimit`), `CancelReason.java`, `DailyLimitException.java` (KAN-36); `Booking.java` (`participants`), `BookingRepository.java` (`findByMemberStartingBetween`) (KAN-40); `BookingServiceImpl.java` (`ensureWithinDailyLimit`, `countedBookingsOfTheDay`), `Booking.java` (`isCounted`), `DailyBookingCountException.java`, `lms-front/src/pages/SearchPage.jsx`, `lms-front/src/utils/format.js` (counted bookings of the day) (KAN-46) | KAN-36, KAN-40, KAN-46, KAN-59 | Implemented (version 3) |
| REQ-S-12 Simultaneous requests of one member | REQ-C18, S-02 E8, SF-02, Q-03 (IR-14), CR-11 | Given a member with 2 h booked sending two concurrent 1 h requests, at most one succeeds and the other is rejected with `DAILY_LIMIT` (S-02 E8) **Revised by CR-11 (version 2):** given a member with 1 booking sending two concurrent requests, at most one succeeds and the other is rejected with `DAILY_BOOKING_COUNT` | `MemberDailyLimitConcurrencyIntegrationTest` (two simultaneous 1 h requests, 10 repetitions; hours KAN-36, number of bookings `#twoSimultaneousRequestsKeepTheBookingCount` KAN-46) | `application.properties` (`IMMEDIATE` transactions, KAN-31); `BookingServiceImpl.java` (KAN-36, KAN-46) | KAN-31, KAN-36, KAN-46 | Implemented (version 2) |
| REQ-S-13 One place at a time for a member | REQ-C16, S-01 E9, SF-01, SQ-01, Q-16 | Given a member holding Confirmed `10:00–11:00` (solo or in a group), an overlapping request for another place is rejected with `MEMBER_OVERLAP`; adjacent `11:00–12:00` is accepted (S-01 E9) | `MemberBookingRulesIntegrationTest` (`MEMBER_OVERLAP`, adjacent hour, check order; KAN-36); `GroupBookingIntegrationTest` (every group member; KAN-40) | `BookingServiceImpl.java` (`ensureMemberHasNoOverlap`, for every participant), `BookingRepository.java` (`existsByMemberOverlapping`), `MemberOverlapException.java` (KAN-36, KAN-40) | KAN-36, KAN-40 | Implemented |
| REQ-S-14 Group member list | REQ-C12, BR-09, Q-11, CR-03, SQ-09, SQ-10, SQ-16, IR-09 | Given a group room of capacity N, list (including booker) of size N with valid unique registered emails is accepted; wrong size (`INVALID_GROUP_SIZE`), missing/invalid fields (`INVALID_GROUP_MEMBER`), duplicate (`DUPLICATE_GROUP_MEMBER`) or unregistered email (`NOT_A_MEMBER`) rejected (S-04 E1–E3) | `GroupMemberRulesTest`, `GroupBookingIntegrationTest`, `BookingControllerIntegrationTest#groupRoomWithoutGroupMembersIsRejectedWith400AndInvalidGroupSize` (KAN-40); manual check of the rejection texts in the browser (KAN-56); acceptance (KAN-59): `AcceptanceScenariosIntegrationTest#S04_groupRoomIsBookedForItsCapacity`; `AcceptanceScenariosIntegrationTest#S04_E1_fewerPeopleThanTheCapacityIsRejected` | `rules/GroupMemberRules.java`, `BookingServiceImpl.java` (`participantsOf`, `withBooker`, `registeredMembers`), `InvalidGroupException.java`, `GroupMemberRequest.java`, `Booking.java` (`participants`) (KAN-40); `lms-front/src/pages/BookingPage.jsx` (one row per person, row 1 from the account, KAN-56) | KAN-40, KAN-56, KAN-59 | Implemented |
| REQ-S-15 Cancellation authority | REQ-C3, BR-11, CR-09 | Given a booking by member A, cancellation by A or staff succeeds; given a group booking by A that lists member C, cancellation by C succeeds; cancellation by member B (not listed) is rejected with `NOT_AUTHORIZED` and booking stays unchanged (S-03 E1) | `service/BookingCancellationIntegrationTest` (`listedGroupMemberCancelsGroupBooking`, `memberWhoIsNotPartOfTheBookingIsRejectedWithNotAuthorized`), `BookingCancellationApiIntegrationTest#otherMemberGets400NotAuthorized` (KAN-41); `MessagesApiIntegrationTest#aGroupMembersCancellationCreatesAMessageForTheOthersButNotForTheCanceller`, `#theMessageOfAGroupMembersCancellationSaysThatTheHoursCount` (KAN-52); acceptance (KAN-59): `AcceptanceScenariosIntegrationTest#S03_E1_anotherMemberCannotCancel` | `BookingServiceImpl.java` (`ensureMayCancel`), `Booking.java` (`involves`), `CancellationRejectedException.java` (KAN-41); messages to the other listed people in `MessageServiceImpl.java` (`bookingCancelledByMember`, KAN-52) | KAN-41, KAN-52, KAN-59 | Implemented |
| REQ-S-16 Effect of a cancellation | BR-07, REQ-C21, S-03, SQ-06 | Given a Confirmed booking cancelled before or during the slot (e.g. `11:20` during `10:00–13:00`), state becomes Cancelled and started+later hours (`11:00–13:00`) become free immediately while member's hours still count (S-03, S-03 E3) | `service/BookingCancellationIntegrationTest` (`bookerCancelsOwnBooking`, `cancelledHoursAreFreeForAnotherMember`, `cancellingDuringTheBookedTimeFreesTheStartedHourAndLaterHours`) (KAN-41); acceptance (KAN-59): `AcceptanceScenariosIntegrationTest#Q17_searchBookOverlapRejectedCancelPlaceFreeAgain`; `AcceptanceScenariosIntegrationTest#S03_cancellationFreesThePlaceAndTheHoursStillCount` | `BookingServiceImpl.java` (`cancel`; the overlap check looks only at Confirmed bookings) (KAN-41) | KAN-41, KAN-59 | Implemented |
| REQ-S-17 Cancellable bookings | REQ-C20, S-03 E4, E5, SQ-08, Q-16 | Given an already Cancelled booking or a booking whose end time has passed, cancellation is rejected with `NOT_CANCELLABLE` (S-03 E4, E5) | `service/BookingCancellationIntegrationTest` (`cancelledBookingIsNotCancellable`, `endedBookingIsNotCancellable`, `notCancellableComesBeforeNotAuthorized`) (KAN-41) | `BookingServiceImpl.java` (`ensureCancellable`) (KAN-41) | KAN-41 | Implemented |
| REQ-S-18 Staff cancellation | REQ-C10, BR-14, Q-09, SQ-07, CR-08 | Given staff cancelling any Confirmed booking with a count/no-count choice, booking becomes Cancelled, daily-limit counting follows staff choice, member receives a message and does not see who cancelled (S-03 E2) | `service/BookingCancellationIntegrationTest` (`staffCancelsAnyBookingAndChoosesWhetherHoursCount`, `staffWithoutLimitChoiceIsRejected`), `BookingCancellationApiIntegrationTest` (staff tests) (KAN-41); `BookingCancellationIntegrationTest#staffChoiceForAGroupBookingAppliesToEveryGroupMember` (UQ-06), `#staffCancelDuringTheBookedTime` (KAN-47); `MessagesApiIntegrationTest#afterAStaffCancellationTheUnreadCountIsOne`, `#theMessageSaysThatTheHoursCountWhenStaffChoseSo`, `#aStaffCancellationOfAGroupBookingReachesEveryGroupMember` (KAN-52) | `BookingServiceImpl.java` (`ensureMayCancel`), `CancelRequest.java` (KAN-41); count choice without default in `lms-front/src/pages/StaffBookingsPage.jsx` (KAN-47); message in `MessageServiceImpl.java` (`bookingCancelledByStaff`, KAN-52) | KAN-41, KAN-47, KAN-52 | Implemented |
| REQ-S-19 Maintenance closure and relocation | REQ-C9, BR-12, BR-13, Q-07, Q-08, CR-04, CR-07, CR-08, SQ-11 … SQ-14, IR-02, IR-03 | Given a valid closure, new bookings in it return `PLACE_CLOSED`; affected bookings move to lowest-numbered free same-type/same-capacity place (no overlap under concurrency), or trim/cancel with 0 daily-limit penalty; active booking ends immediately without move (S-05, S-05 E1–E6) | `MaintenanceClosureIntegrationTest#scenarioS05MovesXToG06AndCancelsY`, `#aSeatBookingMovesToTheLowestFreeSeatAlsoOnAnotherFloor`, `#aRelocationSkipsPlacesThatAreBookedOrClosed`, `#aBookingThatStartsBeforeTheClosureKeepsTheHoursBefore`, `#aBookingThatStartsInsideTheClosureKeepsTheHoursAfter`, `#aBookingAroundTheClosureKeepsOnlyTheHoursBefore`, `#aBookingInUseEndsAtOnceIsNotMovedAndNoneOfItsHoursCount`, `#bookingInAClosureIsRejectedWithPlaceClosed`, `#bookingAfterTheClosureOrAtAnotherPlaceIsAccepted`, `#placeClosedComesBeforeOverlap`, `#closedDayComesBeforePlaceClosed`; `ClosuresApiIntegrationTest` (11 tests: IR-03 examples, Monday 10:00 to Wednesday 22:00, 403, 404, 401, list of closures); `ClosureConcurrencyIntegrationTest#closureAndBookingsAtTheSameTimeCreateNoOverlap` (10 repetitions); `FreePlaceSearchIntegrationTest#aPlaceClosedInTheIntervalIsNotListed` (KAN-48); `MessagesApiIntegrationTest#aMovedBookingCreatesAMessageWithTheNewPlace`, `#aTrimmedBookingCreatesAMessageWithTheKeptHours`, `#aBookingCancelledByAClosureCreatesAMessage`, `#aBookingEndedByAClosureCreatesAMessage` (KAN-52); acceptance (KAN-59): `AcceptanceScenariosIntegrationTest#S05_closureMovesXAndCancelsY`; `AcceptanceScenariosIntegrationTest#S05_E2_partlyAffectedBookingKeepsTheHoursOutside` | `entity/Closure.java`, `repository/ClosureRepository.java`, `service/ClosureService.java`, `service/impl/ClosureServiceImpl.java` (`close`, `ensureValid`, `handle`, `freePlaceFor`, `currentAndPlannedClosures`), `controller/ClosureController.java`, `entity/Booking.java` (`keepHoursOutside`, `isInUseAt`), `exception/ClosureRejectedException.java`, `exception/PlaceClosedException.java`, `service/impl/BookingServiceImpl.java` (`ensureNotClosedForMaintenance`), `service/impl/PlaceServiceImpl.java`, `mapper/ClosureMapper.java`, `dto/ClosureRequest.java`, `dto/ClosureDto.java` (KAN-48); messages in `ClosureServiceImpl.handle` and `MessageServiceImpl.java` (KAN-52) | KAN-48, KAN-58 (staff page), KAN-52, KAN-59 | Implemented |
| REQ-S-20 Closed days | REQ-C13, Q-13, profile 1.4, client review 2026-12-06, IR-07 | Given a closed day entered by staff, bookings on that day return `CLOSED_DAY`, existing bookings on it are cancelled with 0 daily-limit penalty, and affected members receive messages (S-01 E7) | `ClosedDaysApiIntegrationTest` (past day, already closed, 2026-12-31 with three bookings, today at 10:30 per IR-07), `ClosedDayBookingRulesIntegrationTest`, `FreePlaceSearchIntegrationTest#noPlaceIsListedOnAClosedDay` (KAN-57); `MessagesApiIntegrationTest#aClosedDayCancellationCreatesAMessageForEveryListedPerson`, `#aClosedDayCreatesNoMessageForBookingsOnOtherDays` (KAN-52) | `ClosedDayServiceImpl.java` (`ensureCanBeClosed`, `cancelBookingsOn`), `Booking.java` (`cancel`, `isCancellableAt`), `BookingServiceImpl.java` (`ensureNotClosedDay`), `ClosedDayException.java`, `ClosedDayRejectedException.java`, `PlaceServiceImpl.java` (KAN-57); message in `cancelBookingsOn` (KAN-52) | KAN-57, KAN-52 | Implemented |
| REQ-S-21 Warn and block | REQ-C11, BR-15, Q-10, Q-16, CR-06, SQ-03, IR-04, IR-11 | Given a blocked member (or blocked group member), booking requests return `MEMBER_BLOCKED`; future bookings stay; after staff unblock, member can book again; warnings are recorded (S-01 E6) | `MemberBlockIntegrationTest#blockedMemberIsRejectedUntilUnblocked`, `#groupRequestListingABlockedMemberIsRejected`, `#dailyLimitComesBeforeMemberBlocked`, `#memberBlockedComesBeforeClosedDay`; `MembersApiIntegrationTest#staffBlockAndUnblockAMember`, `#repeatingABlockOrAnUnblockChangesNothing`, `#futureBookingsOfABlockedMemberStay`, `#memberCannotBlock`, `#unknownIdAndStaffAccountGet404`; `MemberWarningsApiIntegrationTest#staffRecordAWarningAndSeeItInTheList` (no message, IR-11), `#emptyReasonIsRejectedWithMissingReason`, `#memberCannotAddOrSeeWarnings`, `#aWarnedMemberCanStillBook` (KAN-49) | `User.java` (`blocked`), `BookingServiceImpl.java` (`ensureNotBlocked`), `MemberBlockedException.java`, `MemberServiceImpl.java`, `Warning.java`, `MissingReasonException.java` (KAN-49) | KAN-49 | Implemented |
| REQ-S-22 Rejection reason | REQ-C19, S-01, S-02, SQ-04, Q-16, IR-01, CR-11 | Given any rejected request, API returns HTTP 400 with `{"reason": "<CODE>"}` in the defined check order without suggesting another place or time (S-01, S-02) **Revised by CR-11 (version 4):** step 8 also gives `DAILY_BOOKING_COUNT`, after `DAILY_LIMIT` (KAN-46) | `BookingTimeRulesTest#rejectsMissingTimes`, `#rejectsTimesNotOnFullHours`, `#rejectsInvalidDuration`, `#rejectsBookingsOutsideOpeningHours`, `#missingTimeComesBeforeNotFullHour`, `#notFullHourComesBeforeInvalidDuration`, `#invalidDurationComesBeforeOutsideOpeningHours`, `BookingServiceIntegrationTest#rejectsTimeNotOnFullHoursAndCreatesNone`, `BookingServiceIntegrationTest#timeRulesComeBeforeOverlapCheck`, `BookingServiceIntegrationTest#unknownPlaceIsReportedBeforeTimeRules`, `BookingServiceIntegrationTest#unknownMemberIsReportedBeforeTimeRules`, `TimeConfigTest#clockUsesTheLibraryTimeZone`, `BookingControllerIntegrationTest#timeNotOnFullHoursIsRejectedWith400AndReason`, `BookingControllerIntegrationTest#overlappingRequestIsRejectedWith400AndOverlap`, `BookingControllerIntegrationTest#unknownPlaceIsRejectedWith404`, `BookingControllerIntegrationTest#requestWithoutPlaceIsRejectedWith400AndMissingPlace` (D-17, KAN-73); `ClosedDayBookingRulesIntegrationTest#dailyLimitComesBeforeClosedDay`, `#closedDayComesBeforeOverlap` (step 10, KAN-57); `MaintenanceClosureIntegrationTest#closedDayComesBeforePlaceClosed`, `#placeClosedComesBeforeOverlap` (step 11, KAN-48); `MemberBlockIntegrationTest#dailyLimitComesBeforeMemberBlocked`, `#memberBlockedComesBeforeClosedDay` (step 9, KAN-49); `BookingControllerIntegrationTest#thirdBookingOfTheDayIsRejectedWith400AndDailyBookingCount`, `MemberBookingRulesIntegrationTest#dailyLimitComesBeforeDailyBookingCount` (step 8, KAN-46) | `lms-back/.../rules/BookingTimeRules.java`, `config/TimeConfig.java`, `service/impl/BookingServiceImpl.java`, `exception/BookingRejectionReason.java`, `exception/BookingRejectedException.java`, `exception/BookingExceptionHandler.java`, `exception/MissingPlaceException.java` (KAN-73), `controller/BookingController.java`; `lms-front/src/api/rejectionMessages.js` (readable UI messages for all reason codes, KAN-39) | KAN-29, KAN-30, KAN-35, KAN-39, KAN-57, KAN-48, KAN-49, KAN-46, KAN-73 | Implemented (steps 1–13) and UI message mapping for all reason codes |
| REQ-S-23 Login and roles | profile 1.10, proposal Section 5 | Given protected endpoints, unauthenticated calls return HTTP 401 and member calls to staff endpoints return HTTP 403; synthetic accounts can log in | `SecurityIntegrationTest#requestWithoutLoginIsRejectedWith401`, `SecurityIntegrationTest#healthEndpointIsOpenWithoutLoginAndOtherActuatorEndpointsAreNot` (KAN-45), `SecurityIntegrationTest#wrongPasswordOrUnknownAccountIsRejectedWith401`, `SecurityIntegrationTest#memberCallingStaffFunctionIsRejectedWith403`, `SecurityIntegrationTest#staffCallingStaffFunctionGets200`, `SecurityIntegrationTest#memberCanUseMemberFunctions`, `UserSeedIntegrationTest#seedsTwentyMembersAndTwoStaffAccounts`, `UserSeedIntegrationTest#libraryManagerIsAStaffAccount`, `UserSeedIntegrationTest#runningSeedTwiceDoesNotDuplicateAccounts`, `SessionLoginIntegrationTest#loginCreatesSessionThatLaterRequestsUseWithoutPassword`, `#afterLogoutTheOldSessionIsRejectedWith401`, `#basicHeaderWithCorrectPasswordIsNoLongerAccepted`, `#requestWithSessionButWithoutCsrfTokenIsRejectedWith403`, `#csrfTokenIsHandedOutWithoutLogin`, `#loginWithWrongPasswordIsRejectedWith401` (KAN-53) | `lms-back/.../security/SecurityConfig.java`, `security/LibraryUserDetailsService.java`, `security/LibraryUserPrincipal.java`, `entity/Role.java`, `entity/User.java`, `seed/UserSeedLoader.java`, `service/impl/UserServiceImpl.java`, `controller/UserController.java` (staff only), `controller/AuthController.java`, `dto/LoginRequest.java` (KAN-53) | KAN-34, KAN-45, KAN-53 | Implemented |
| REQ-S-24 Booking list | REQ-U-04, Q-07, SQ-07, profile 1.11, CR-09 | Given a logged-in member, returns only their own bookings and the group bookings in which they are listed, split into upcoming and past (past ended bookings shown as Completed), including relocations/staff cancellations without actor name; staff see all bookings | `MyBookingsApiIntegrationTest` (KAN-41); `StaffBookingsApiIntegrationTest` (KAN-47); relocated booking with its new place: `AcceptanceScenariosIntegrationTest#S05_closureMovesXAndCancelsY` (KAN-59) | `BookingServiceImpl.java` (`myBookings`), `BookingRepository.java` (`findByMember`), `MyBookingDto.java`, `MyBookingsDto.java`, `BookingMapper.java` (`mapToMyBookingDto`) (KAN-41); `allBookings`, `StaffBookingDto.java`, `DisplayState.java` (KAN-47) | KAN-41, KAN-47, KAN-48 (relocations), KAN-59 | Implemented |
| REQ-S-25 Usage report | REQ-C15, BR-16, Q-15, Q-16, CR-05, IR-08 | Given a valid date range, counts only Confirmed and Completed bookings per day and place type (group = 1, relocated = 1, zero counts for empty range); end date before start date rejected | `UsageReportApiIntegrationTest` (8 tests: counts per day and place type, zero counts, cancelled not counted, group and relocated booking once, end before start, 403, 401) (KAN-50); manual check in the browser (KAN-50) | `controller/ReportController.java`, `service/UsageReportService.java`, `service/impl/UsageReportServiceImpl.java`, `dto/UsageReportDto.java`, `dto/UsageCountDto.java`, `BookingRepository.java` (`findByStateAndStartGreaterThanEqualAndStartBefore`); `lms-front/src/pages/UsageReportPage.jsx`, `AppBar.jsx` (KAN-50) | KAN-50 | Implemented |
| REQ-S-26 Message box | REQ-U-12, client review 2026-12-06, CR-09, CR-10 | Given staff cancellation, cancellation by another group member, maintenance change or closed-day cancellation, every affected member (including all group members) receives a message naming booking, event and daily-limit effect; self-cancellation creates no message for the canceller; the unread count shows new messages and is 0 after `GET /api/messages/mine`; a member reaches only their own messages and staff get 403 | `MessagesApiIntegrationTest` (17 tests: staff cancellation and the hours choice, group member's cancellation without a message for the canceller, staff cancellation of a group booking, closed day, closure moved, trimmed, cancelled and ended, own messages only, own cancellation, 403 for staff, 401) (KAN-52) | `controller/MessageController.java`, `service/MessageService.java`, `service/impl/MessageServiceImpl.java`, `entity/Message.java`, `repository/MessageRepository.java`, `dto/MessageDto.java`, `dto/UnreadCountDto.java`; calls in `BookingServiceImpl.cancel`, `ClosedDayServiceImpl.cancelBookingsOn`, `ClosureServiceImpl.handle`; `lms-front/src/pages/MessagesPage.jsx` (KAN-52) | KAN-52 | Implemented |
| NFR-01 Booking response time | G4, profile 1.6, team proposal | With the data set of Section 7 and 20 concurrent clients, at least 1,000 booking requests are answered with p95 ≤ 500 ms and 0 % HTTP 5xx | `PerformanceNfrIntegrationTest#nfr01BookingResponseTime` (KAN-43, CI; fails the build above the threshold from KAN-53); measured 2026-12-15: p95 1,405 ms, not met (D-12); 2026-12-18 after the login fix: p95 224 ms, **met**; final check on `v0.9.0` (KAN-61): CI p95 361 ms; laptop p95 190–230 ms in 3 runs, 0 HTTP 5xx; not repeated with Docker Compose (reason in Section 7) | endpoint under test: `controller/BookingController.java` (`POST /api/bookings`, KAN-35); login once per session: `security/SecurityConfig.java`, `controller/AuthController.java` (KAN-53) | KAN-43, KAN-53, KAN-61 | Implemented; **Met** on `v0.9.0` (KAN-61) |
| NFR-02 Free place search response time | G4, profile 1.6, team proposal | With the data set of Section 7 and 20 concurrent clients, at least 1,000 free place searches are answered with p95 ≤ 500 ms and 0 % HTTP 5xx | `PerformanceNfrIntegrationTest#nfr02FreePlaceSearchResponseTime` (KAN-43, CI; fails the build above the threshold from KAN-53); measured 2026-12-15: p95 1,315 ms, not met (D-12); 2026-12-18 after the login fix: p95 136 ms, **met**; final check on `v0.9.0` (KAN-61): CI p95 201 ms; laptop p95 51–58 ms in 3 runs, 0 HTTP 5xx; not repeated with Docker Compose (reason in Section 7) | endpoint under test: `controller/PlaceController.java` (`GET /api/places/free`, KAN-38); login once per session: `security/SecurityConfig.java`, `controller/AuthController.java` (KAN-53) | KAN-43, KAN-53, KAN-61 | Implemented; **Met** on `v0.9.0` (KAN-61) |
| NFR-03 Staff closing a place without training | profile 1.1, profile 1.10, G3 | 3 of 3 participants outside the team close G-05 for maintenance without help, each in at most 2 minutes | usability test UT-07 on `v0.9.0` (KAN-61): 3 of 3 without help, longest time 66.3 s (Section 7) | `lms-front/src/pages/ClosePlacePage.jsx`, `ClosuresPage.jsx` (KAN-58) | KAN-48, KAN-58, KAN-61 | Implemented; **Met** on `v0.9.0` (KAN-61) |
| NFR-04 Member group booking on a phone | G4, profile 1.10 | 3 of 3 participants outside the team book a 4-person group room on their phone without help, each in at most 3 minutes | usability test UT-12 on `v0.9.0` (KAN-61): 1 of 3 without help (115 s); P1 and P2 in a desktop browser in phone view, P2 without reset; repeat on own phones with P4 … P6: 2 of 3 without help, longest 55 s; P4 booked an individual room (Section 7) | Page under test: `lms-front/src/pages/BookingPage.jsx` with group members and phone layout (KAN-39, KAN-56) | KAN-39, KAN-40, KAN-56, KAN-61 | Implemented; **Not met** on `v0.9.0` (KAN-61) |
| NFR-05 Stored passwords | Domain, profile 1.2 | 0 accounts whose stored password is not a BCrypt hash | `UserServiceIntegrationTest#createdAccountStoresABcryptHashThatMatchesAndDiffersFromThePassword`, `UserSeedIntegrationTest#databaseQueryFindsNoPasswordThatIsNotABcryptHash`, `UserSeedIntegrationTest#everyStoredPasswordIsABcryptHashThatMatchesAndDiffersFromThePassword` (KAN-34, run in CI by `./mvnw -B verify`); `PerformanceNfrIntegrationTest#nfr05NoStoredPasswordIsNotABcryptHash` (KAN-43: 0 of 6,022 accounts, met) | `lms-back/.../security/SecurityConfig.java` (`BCryptPasswordEncoder`), `service/impl/UserServiceImpl.java` (`createAccount`), `seed/UserSeedLoader.java`, `entity/User.java` (`password_hash`) | KAN-34, KAN-43, KAN-61 | Implemented; **Met** on `v0.9.0` (KAN-61: CI 0 of 6,022; laptop 0 of 6,022) |
| NFR-06 Data kept after a restart | Proposal 8, profile 1.10 | 100 % of 100 bookings, all places and all accounts are unchanged after `docker compose down` and `up` | `scripts/nfr06-restart-check.sh` (CI job `docker`); measured 2026-12-15: 100 of 100 bookings, 324 of 324 places, 22 of 22 accounts, **met** (Section 7) | `docker-compose.yml` (volume `db-data`), `lms-back/Dockerfile`, `lms-front/Dockerfile` | KAN-45, KAN-61 | Implemented; **Met** on `v0.9.0` (KAN-61, CI job `checks / docker`: 100 of 100 bookings, 324 of 324 places, 22 of 22 accounts) |
| DEV-05 Core business logic coverage | Proposal 10 | Line coverage (`LINE COVEREDRATIO`) of the core business logic (`rules` and `service` packages) is at least 0.80; `./mvnw verify` fails when coverage drops below 80 % | `jacoco-maven-plugin` `check` goal in CI (`./mvnw -B verify`); verified failure on deliberately lowered coverage and pass on current code | `lms-back/pom.xml` (`jacoco-maven-plugin` `check` execution scoped to `rules/**/*.class` and `service/**/*.class`) | KAN-37 | Implemented |

**Acceptance tests (KAN-59).** `lms-back/src/test/java/net/softwareengineering/lms_back/acceptance/AcceptanceScenariosIntegrationTest.java` runs the scenarios of `docs/04-client-reviews.md` Section 3 at API level (course guide Section 7, proposal Section 10). Every step is an HTTP request; the date is fixed to Monday 2026-12-14, 09:00, as in Section 3; the tables are emptied before each test, so the tests do not depend on each other. The tests describe behaviour that already exists and are not TDD cycles. Each test name starts with its scenario ID.

| Scenario | Test | Requirements |
|---|---|---|
| S-01 main flow | `S01_freeIndividualRoomIsFoundAndBooked` | REQ-U-01, REQ-U-02, REQ-S-03 |
| S-01 with CR-11 (third booking of the day) | `S01_CR11_thirdBookingOfTheDayIsRejected` | REQ-S-11 |
| Q-17 main workflow (search, book, overlapping request rejected, cancel, place free again) | `Q17_searchBookOverlapRejectedCancelPlaceFreeAgain` | REQ-U-01, REQ-U-02, REQ-U-05, REQ-S-03, REQ-S-09, REQ-S-16 |
| S-02 main flow | `S02_overlappingRequestIsRejectedWithTheReason` | REQ-U-02, REQ-S-09 |
| S-02 E1 | `S02_E1_backToBackRequestIsAccepted` | REQ-S-09 |
| S-03 main flow | `S03_cancellationFreesThePlaceAndTheHoursStillCount` | REQ-U-05, REQ-S-11, REQ-S-16 |
| S-03 E1 | `S03_E1_anotherMemberCannotCancel` | REQ-S-15 |
| S-04 main flow | `S04_groupRoomIsBookedForItsCapacity` | REQ-U-01, REQ-U-03, REQ-S-14 |
| S-04 E1 | `S04_E1_fewerPeopleThanTheCapacityIsRejected` | REQ-U-03, REQ-S-14 |
| S-05 main flow | `S05_closureMovesXAndCancelsY` | REQ-U-07, REQ-S-03, REQ-S-19 |
| S-05 E2 | `S05_E2_partlyAffectedBookingKeepsTheHoursOutside` | REQ-U-07, REQ-S-19 |

In S-05 the other 4-person rooms are made unavailable with staff closures instead of bookings, so that the scenario needs only the seeded members; the result for G-05 is the same as in Section 3.5.

**Trace from source to release (KAN-64).** Three requirements were followed from the client
statement to the release by Ömer, who did not implement any of them (his code items are
KAN-40 and KAN-46), on 2026-12-21. Every step was checked in the repository: the commits and
merge commits with `git log`, the release with `git tag --contains <merge commit>`, the tests
in the tagged revision.

| Step | REQ-S-19 Maintenance closure and relocation | REQ-S-20 Closed days | REQ-S-26 Message box |
|---|---|---|---|
| Source | Interview of 2026-12-02, Q-07 and Q-08 (`docs/04-client-reviews.md`, Section 2.1): bookings move to a free place of the same type, otherwise they are cancelled; emergency maintenance works the same | Interview of 2026-12-02, Q-13: staff enter public holidays and other closed days (`docs/04-client-reviews.md`, Sections 1.15 and 2.1) | Client review of SRS v0.4 on 2026-12-06 (`docs/04-client-reviews.md`, Section 5): no email; each member gets a message box with a message whenever someone else changes or cancels one of the member's bookings |
| Requirement candidate and changes | REQ-C9; CR-04 (2026-12-02, same rule for planned and emergency maintenance); CR-07 (2026-12-05, SQ-12: a group room only moves to a room of the same capacity, before: same or larger); SQ-11 … SQ-14, IR-02, IR-03 (`docs/08-change-and-risk-log.md`, Section 1) | REQ-C13; CR-06 (priority Must); IR-07 (closing today) | New in SRS v1.0; CR-09 (2026-12-14: every listed group member gets the message); CR-10 (2026-12-14: new messages are marked and counted) |
| SRS | REQ-S-19, acceptance criteria S-05, S-05 E1 … E6; FS-02 | REQ-S-20, S-01 E7; DT-01 R13 | REQ-S-26 (Section 6.6) |
| Work item and author | KAN-48, Hasan | KAN-57, Taşkın (messages: KAN-52, Fevzi) | KAN-52, Fevzi |
| Branch and TDD | `KAN-48-implement-maintenance-closure-and-relocation-with-tdd`; first Red `215586d`, last Green `81f3d42` (`docs/06-tdd-defect-log.md`) | `KAN-57-implement-closed-da`; first Red `f5ef38e`, last Green `2fb61ac` | `KAN-52-Implement-the-message-box`; first Red `6a88f1a`, last Green `e63a9f6` |
| Pull request and merge | PR #45, approved by Fevzi and merged by Hasan on 2026-12-19 (merge commit `c8231e9`); CI on the pull request: `backend`, `frontend`, `docker` passed | PR #43, approved by Fevzi and merged by Taşkın on 2026-12-18 (merge commit `9cef856`); CI: the three checks passed | PR #46, approved and merged by Hasan on 2026-12-19 (merge commit `f90c8b2`); CI: the three checks passed |
| Tests (run by `./mvnw -B verify` in the CI job `backend`) | `MaintenanceClosureIntegrationTest`, `ClosuresApiIntegrationTest`, `ClosureConcurrencyIntegrationTest`; acceptance `S05_closureMovesXAndCancelsY`, `S05_E2_partlyAffectedBookingKeepsTheHoursOutside` | `ClosedDaysApiIntegrationTest`, `ClosedDayBookingRulesIntegrationTest`, `FreePlaceSearchIntegrationTest#noPlaceIsListedOnAClosedDay` | `MessagesApiIntegrationTest` |
| Later items | Messages (KAN-52, PR #46); staff page (KAN-58, PR #49) | Messages (KAN-52, PR #46); tab of the closures page (KAN-58, PR #49) | – |
| Release | Tag `v0.9.0` (commit `7d0bfd3`, 2026-12-21) contains `c8231e9`; workflow *Release* run #4 for `v0.9.0` passed (checks, images `library-study-room-api` and `library-study-room-web` `0.9.0` published, started on a clean runner) | Tag `v0.9.0` contains `9cef856`; not in `v0.1.0` (`c626a89`) | Tag `v0.9.0` contains `f90c8b2` |
| Found in the trace | The client's first answer (Q-07: "the same or a larger capacity") differs from REQ-S-19 (same capacity); the difference is explained by CR-07, so no defect | No difference | No difference |

## 13. Change History

| Version | Date | Change | Jira |
|---------|------|--------|------|
| 0.1 | 2026-12-05 | Skeleton: sections, conventions, scope, stakeholders, glossary | KAN-32 |
| 0.2 | 2026-12-05 | User requirements REQ-U-01 … REQ-U-11, system requirements REQ-S-01 … REQ-S-25 | KAN-32 |
| 0.3 | 2026-12-05 | Interfaces, development requirements DEV-01 … DEV-05, assumptions A-01 … A-06 | KAN-32 |
| 0.4 | 2026-12-05 | Aligned with the client session of 2026-12-05 (SQ-01 … SQ-16) and CR-06 … CR-08: REQ-U-09, REQ-S-10 … REQ-S-14, REQ-S-16 … REQ-S-19, REQ-S-21, REQ-S-22, REQ-S-24, glossary, A-02 … A-04; remaining open points not asked yet | KAN-32 |
| 1.0 | 2026-12-06 | Client review of v0.4 (`docs/04-client-reviews.md`, Section 5): open points of REQ-S-11, REQ-S-13, REQ-S-19 and REQ-S-20 decided; REQ-S-02, REQ-S-08, REQ-S-14 and REQ-S-24 confirmed; new REQ-U-12 and REQ-S-26 (message box). First SRS baseline | KAN-32 |
| 1.1 | 2026-12-07 | Populate traceability rows for REQ-S-01 (REQ-C4) and REQ-S-02 (REQ-C14) | KAN-27 |
| 1.2 | 2026-12-07 | Independent review of v1.0 (`docs/04-client-reviews.md`, Section 4), all findings accepted by the client on 2026-12-07: order of the booking checks (REQ-S-22, IR-01); relocation around a short closure and valid closures (REQ-S-19, IR-02, IR-03); blocked group member and warnings (REQ-S-21, IR-04, IR-11); bookings over midnight and missing times (REQ-S-04, REQ-S-06, IR-06); closing a past day or today (REQ-S-20, IR-07); usage report counts (REQ-S-25, IR-08); booker email (REQ-S-14, IR-09); daily limit wording (REQ-S-11, IR-10); DEV-04 (IR-12); proposal reference v1.2 (IR-13); source of REQ-S-12 (IR-14) | KAN-20 |
| 1.3 | 2026-12-08 | Add full requirements traceability matrix (REQ-U-01 … REQ-U-12, REQ-S-01 … REQ-S-26) and update rule in Section 12 | KAN-26 |
| 1.4 | 2026-12-12 | Swap REQ-S-22 steps 5 and 6 (booking window before ENDED, D-06), clarify REQ-S-08 boundary (09:00–11:00 at 10:20 → ENDED), and update Section 12 traceability for REQ-S-04 … REQ-S-08 | KAN-29 |
| 1.5 | 2026-12-12 | Non-functional requirements NFR-01 … NFR-06 (Section 7; NFR-01 and NFR-02 measured in CI for KAN-43; thresholds accepted by the client on 2026-12-11, NFR-03 priority Should); form-based specifications FS-01 Create booking and FS-02 Close a place for maintenance (Section 6.7); decision table DT-01 Booking request validation (Section 6.8; C5/C6 and FS-01 error outcomes in the D-06 order of v1.4, R5, R6 and R17 linked to the KAN-29 tests); 404 for an unknown place, booking or member (Section 8.2, team decision); traceability rows for NFR-01 … NFR-06 with status Planned (Section 12) | KAN-24 |
| 1.6 | 2026-12-13 | REQ-S-09 implemented: overlap check for a place with reason `OVERLAP`, Booking entity with states Confirmed and Cancelled (Section 12; DT-01 R15 linked to the KAN-30 test) | KAN-30 |
| 1.7 | 2026-12-13 | REQ-S-04 … REQ-S-06 tests check reason codes; order tests for DT-01 R1 … R4 and for the time rules before the overlap check; `BookingService.create` looks up the place and the member first (404, FS-01) and then runs the time rules (REQ-S-22 steps 1–6) before the overlap check, with the clock in the library time zone `Europe/Istanbul` (A-01) (Section 6.8 notes, Section 12) | KAN-35 |
| 1.8 | 2026-12-14 | REQ-S-23 and REQ-U-11 implemented: login with HTTP Basic, roles MEMBER and STAFF, 20 member and 2 staff synthetic accounts (one is the Library Manager's staff account), 401 without login and 403 for a member calling a staff function; NFR-05 implemented: passwords stored only as BCrypt hashes, checked by a test that creates an account and by a query over all seeded accounts; `GET /api/auth/me` and the staff-only `GET /api/users` added to Section 8.2 (Section 12) | KAN-34 |
| 1.9 | 2026-12-14 | REQ-S-10 implemented: simultaneous requests for a place create exactly one booking and the others are rejected with `OVERLAP`; SQLite transactions start as `IMMEDIATE` (decision AD-07, R-01) (Section 12; DT-01 R15 linked to the KAN-31 test) | KAN-31 |
| 1.10 | 2026-12-14 | Client review of the wireframes (`docs/10-ui-design.md` v1.0, `docs/04-client-reviews.md` Section 5): any member listed in a group booking may cancel it and sees it in their booking list (CR-09: REQ-U-04, REQ-U-05, REQ-S-15, REQ-S-24, REQ-S-26); new messages are marked and counted in the menu, opening the message box marks them as read (CR-10: REQ-U-12, REQ-S-26, new endpoint `GET /api/messages/mine/unread-count` in Section 8.2); traceability rows updated | KAN-33 |
| 1.11 | 2026-12-14 | Enforce DEV-05 in CI via `jacoco-maven-plugin` `check` goal (>= 80 % line coverage for `rules` and `service` packages) and add DEV-05 row to Section 12 traceability | KAN-37 |
| 1.12 | 2026-12-14 | `POST /api/bookings` implemented: the booker comes from the login (REQ-S-23), 201 with the booking, 400 `{"reason": "<CODE>"}` for a rejected request, 404 for an unknown place, 403 for staff; REQ-S-22 implemented for the existing checks (steps 1–6 and 12); NFR-01 row names the endpoint under test; Section 8.2 row planned in KAN-35 (Section 12) | KAN-35 |
| 1.13 | 2026-12-14 | `GET /api/places/free` implemented: places with an overlapping Confirmed booking are not listed, type and floor filters, empty list when no place is free; the interval follows REQ-S-04, REQ-S-06 and REQ-S-07 with their reason codes (no 1–3 hour limit and no `ENDED` in a search; an end not after the start is rejected with `INVALID_DURATION`, confirmed in review; stated in the boundaries of REQ-S-03); closures and closed days in the search planned; NFR-02 row names the endpoint under test (Section 8.2, Section 12) | KAN-38 |
| 1.14 | 2026-12-15 | NFR-01, NFR-02 and NFR-05 checked automatically in CI (`PerformanceNfrIntegrationTest`): NFR-05 met; NFR-01 (p95 1,405 ms) and NFR-02 (p95 1,315 ms) **not met** on the 2-CPU CI runner, recorded as measured with environment, date and commit; cause BCrypt verification on every request (D-12), login fix in KAN-53; until then a missed p95 is a CI warning, not a failure (team decision in review); NFR-01 and NFR-02 Partially implemented (Section 7, Section 12) | KAN-43 |
| 1.15 | 2026-12-15 | Docker Compose setup (proposal Section 10): `/actuator/health` open without login, all other actuator endpoints still need a login (REQ-S-23 boundaries, Section 8.2); NFR-06 checked automatically in CI after `docker compose down` and `up`: met (Section 7, Section 12) | KAN-45 |
| 1.16 | 2026-12-16 | Member browser screens implemented in `lms-front` (login, free place search list view, create booking) with readable UI messages for all `REQ-S-22` reason codes; Section 12 traceability updated for `REQ-U-01`, `REQ-U-02`, `REQ-U-11` and `REQ-S-22` | KAN-39 |
| 1.17 | 2026-12-17 | Daily limit and one place at a time for a member: counted hours on the day of use (Confirmed, Completed, member-cancelled, staff-counted; maintenance never) above 3 h rejected with `DAILY_LIMIT` (REQ-S-11), an overlapping booking of the same member at another place rejected with `MEMBER_OVERLAP` (REQ-S-13), two simultaneous requests of one member keep the limit (REQ-S-12); REQ-S-22 steps 8 and 13 connected; Section 6.8 R11 and R16 name their tests; group members planned (KAN-40); Section 12 updated | KAN-36 |
| 1.18 | 2026-12-17 | Group bookings: the group list of a group room is checked with `INVALID_GROUP_SIZE`, `INVALID_GROUP_MEMBER`, `DUPLICATE_GROUP_MEMBER` and `NOT_A_MEMBER` (REQ-S-14, REQ-S-22 step 7), the booker's entry comes from the logged-in account (IR-09), the booking is stored and answered with its participants (FS-01); the daily limit (REQ-S-11) and one place at a time (REQ-S-13) apply to every group member; Section 6.8 R7 … R11, R16 and the check order name their tests; Section 12 updated (REQ-U-03 backend only, group form in the web UI planned) | KAN-40 |
| 1.19 | 2026-12-18 | Login once per session (decision AD-06 replaced): `POST /api/auth/login`, `POST /api/auth/logout` and `GET /api/auth/csrf` (Section 8.2), HTTP Basic no longer accepted, 403 for a POST without the CSRF token (REQ-S-23 boundaries, Section 8.2); NFR-01 (p95 224 ms) and NFR-02 (p95 136 ms) **met** on the 2-CPU CI runner, D-12 closed, a missed p95 fails the build again (Section 7); NFR-01 and NFR-02 Implemented, REQ-U-11 and REQ-S-23 rows name the new tests (Section 12) | KAN-53 |
| 1.20 | 2026-12-18 | Cancellation and own booking list: `POST /api/bookings/{id}/cancel` and `GET /api/bookings/mine` (Section 8.2); `NOT_CANCELLABLE` is checked before `NOT_AUTHORIZED`; new reason code `MISSING_LIMIT_CHOICE` for a staff cancellation without the choice (REQ-S-18); REQ-U-05, REQ-S-15 … REQ-S-17 implemented, REQ-U-04, REQ-S-18 and REQ-S-24 partially implemented (Section 12) | KAN-41 |
| 1.21 | 2026-12-18 | Staff list of all bookings: `GET /api/bookings` with the filters date (default today), place, member and state (Section 8.2); REQ-U-06 implemented, REQ-S-18 and REQ-S-24 updated (Section 12); the approval of Requested bookings named in the KAN-47 card is not implemented, because the client rejected the approval step (CR-11, KAN-42) | KAN-47 |
| 1.22 | 2026-12-18 | Closed days: `POST` and `GET /api/closed-days` (Section 8.2); new reason codes `PAST_DAY` and `ALREADY_CLOSED` for entering a closed day (UQ-08); the booking in use on a day closed today is stored as Cancelled (REQ-S-20); `CLOSED_DAY` is checked at step 10 (DT-01 R13); REQ-U-08 and REQ-S-20 partially implemented (message planned), REQ-S-03 and REQ-S-22 updated (Section 12) | KAN-57 |
| 1.23 | 2026-12-19 | Group members in the web client: the booking page shows one row per person of a group room, row 1 from the logged-in account (IR-09), and group rooms can be booked from the search; REQ-U-03 implemented, REQ-S-14 and NFR-04 rows name the page (Section 12); the NFR-04 usability test stays planned | KAN-56 |
| 1.24 | 2026-12-19 | Requirement change CR-11 (change challenge 1 of the proposal, decided by the client in a meeting with the team on 2026-12-18; `docs/08-change-and-risk-log.md` Section 1.5, `docs/04-client-reviews.md` Section 5): a member may hold at most 2 counted bookings per day of use, in addition to the 3-hour limit; new reason code `DAILY_BOOKING_COUNT` after `DAILY_LIMIT` in step 8. Revised with a new version: REQ-S-11 (3), REQ-S-12 (2), REQ-S-22 (4); FS-01 and DT-01 (condition C11a, column R11a) updated; Section 12 rows of REQ-S-11, REQ-S-12 and REQ-S-22 note the change. A booking cancelled or ended through maintenance never counts; a booking trimmed through maintenance counts once, as its kept hours do (SQ-11; client answer in the same meeting, CD-03). The code follows in KAN-46 | KAN-42 |
| 1.25 | 2026-12-19 | Maintenance closure: `POST /api/places/{id}/closures` and `GET /api/closures` (Section 8.2; a closure without start or end is rejected with `INVALID_CLOSURE`, the list is for staff only, KAN-48 decisions); a booking for a closed place is rejected with `PLACE_CLOSED` at step 11 (DT-01 R14); the free place search leaves out a place closed in a part of the interval; REQ-S-19 partially implemented (message planned), REQ-U-07 backend implemented (staff page in KAN-58), REQ-S-03 implemented, REQ-S-22 updated (Section 12) | KAN-48 |
| 1.26 | 2026-12-19 | Message box: `GET /api/messages/mine` and `GET /api/messages/mine/unread-count` implemented (Section 8.2, answer formats); a message is created for staff cancellation, cancellation by another member of the group, closed-day cancellation and a booking moved, trimmed, cancelled or ended by a closure; REQ-S-26 boundary: no request opens a single message, so the 403 for another member's message is replaced by "a member reaches only their own messages; staff get 403" (team decision 2026-12-19); REQ-U-12, REQ-S-26, REQ-S-18, REQ-S-19, REQ-S-20 and REQ-U-08 implemented, REQ-S-15 and REQ-U-07 updated (Section 12) | KAN-52 |
| 1.27 | 2026-12-19 | Usage report: `GET /api/reports/usage?from=&to=` implemented (Section 8.2, answer format; 400 without a reason for an end date before the start date); REQ-S-25 boundaries: a booking belongs to the day on which it starts, and there is no state `Requested` (no staff approval, client 2026-12-18); REQ-U-10 and REQ-S-25 implemented (Section 12) | KAN-50 |
| 1.28 | 2026-12-19 | Warn and block: `GET /api/members?search=`, `POST /api/members/{id}/block`, `/unblock`, `POST` and `GET /api/members/{id}/warnings` implemented (Section 8.2, answer formats); new reason code `MISSING_REASON`; REQ-S-21 boundaries: step 9 of REQ-S-22, a blocked member can still log in and cancel, only members can be warned or blocked (404 for a staff account), a repeated block or unblock changes nothing, the block is stored as a state only (KAN-49 decisions); DT-01 R12 tests and the order R11 before R12 before R13; REQ-U-09 and REQ-S-21 implemented, REQ-S-22 implemented for all 13 steps (Section 12) | KAN-49 |
| 1.29 | 2026-12-19 | Staff page for closing a place (screen 07) with the list of current and planned closures; closed days are the second tab of the page; REQ-U-07 implemented, REQ-U-08 and NFR-03 rows name the page (Section 12); the NFR-03 measurement refers to KAN-58 and the usability test stays planned; no requirement text changed | KAN-58 |
| 1.30 | 2026-12-19 | Requirement change CR-11 implemented: a third counted booking on the day of use is rejected with `DAILY_BOOKING_COUNT`, after the hour limit of every participant; the search page shows the counted bookings of the day. DT-01 column R11a and the order tests, REQ-S-11 (version 3), REQ-S-12 (version 2) and REQ-S-22 (version 4) updated (Sections 6 and 12); no requirement text changed | KAN-46 |
| 1.31 | 2026-12-19 | Acceptance tests at API level for Q-17 and S-01 … S-05 (main flow and one exception or variation each; S-01 with the limit of 2 bookings, CR-11) linked in Section 12 | KAN-59 |
| 1.32 | 2026-12-22 | Final NFR checks on `v0.9.0`: results of NFR-01, NFR-02, NFR-05 and NFR-06 in CI and of NFR-01, NFR-02 and NFR-05 on a team member's laptop, with the reason why NFR-01 and NFR-02 were not repeated with Docker Compose; usability tests UT-07 (NFR-03) and UT-12 (NFR-04) with procedure and results, and the follow-up of NFR-04 (repeat of UT-12 on own phones); each NFR marked Met or Not met in Section 12; no requirement text changed | KAN-61 |
| 1.33 | 2026-12-22 | Aligned with the product: Section 8.2 lists the endpoints that exist in `main` (column *Implemented in*, no endpoint missing or extra); Section 12: status `Deferred` added, every named test and file checked against `main`, two REQ-S-18 tests moved to their class, REQ-U-02, REQ-U-04 and REQ-S-24 implemented (relocation shown, S-05 acceptance test); trace of REQ-S-19, REQ-S-20 and REQ-S-26 from source to release `v0.9.0`; the update rule also names the results Met and Not met of the NFR checks (KAN-61); REQ-U-01 names KAN-72 for the floor plan view; no requirement text changed | KAN-64 |
| 1.34 | 2026-12-23 | Section 12: REQ-U-01 implemented with the floor view 02, 02b, 02c of the web client (static layout file, no API change; closed places are shown like booked ones, `docs/10-ui-design.md` Section 9); no requirement text changed | KAN-72 |
| 1.35 | 2026-12-23 | Deferred defects fixed (KAN-73): reason code `MISSING_PLACE` for a booking request without a place, before the place look-up (FS-01 error outcomes and note of DT-01, REQ-S-22, Section 8.2 error format; D-17); Section 7: NFR-01 and NFR-02 on the laptop after the fix of D-18 (pool size 1); REQ-S-22 row: new test and file; no requirement version changed | KAN-73 |
