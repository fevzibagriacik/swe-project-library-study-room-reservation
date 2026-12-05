# Software Requirements Specification: Library Study Room Reservation System

Jira: KAN-32 · Version: 0.1 (draft) · Date: 2026-12-05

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
  `Domain` knowledge of the problem domain.
- All times are the library's local time; "today" is the library's calendar day (A-01).

### 1.4 References

| Document | Content |
|----------|---------|
| `docs/00-working-agreement.md` | Board rules, Definition of Done |
| `docs/01-proposal.md` (v1.1) | Initial scope, MVP, risks, stack |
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
- A member's own booking list.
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
| Group member | A person listed in a group room booking (name and email) |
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

*To be written in KAN-32.*

## 6. System Requirements

*To be written in KAN-32.*

## 7. Non-functional Requirements

*To be written in KAN-24 (IDs `NFR-xx`).*

## 8. Interfaces

*To be written in KAN-32.*

## 9. Models

UML models are kept in `docs/03-uml.md` (KAN-25).

## 10. Development Requirements

*To be written in KAN-32. These are organizational requirements (review, CI,
test-first) and are kept separate from the product requirements.*

## 11. Assumptions

*To be written in KAN-32.*

## 12. Traceability

*To be written in KAN-26.*

## 13. Change History

| Version | Date | Change | Jira |
|---------|------|--------|------|
| 0.1 | 2026-12-05 | Skeleton: sections, conventions, scope, stakeholders, glossary | KAN-32 |
