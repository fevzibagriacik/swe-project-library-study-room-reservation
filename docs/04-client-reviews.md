# Client Reviews

This document holds the simulated client profile, the client interview, the scenario
analysis, the independent requirement review and the weekly client feedback.

---

## 1. Simulated Client Profile

> **SIMULATED CLIENT. This is a simulated client role-played by Serhat (@SlainST).**
> The library, its manager, all numbers and all statements in this document are
> fictional and were created for this course project. They are **not** evidence from a
> real organization. Every client statement recorded later in this document is marked
> **(simulated)**.

| Item | Value |
|------|-------|
| Client role | Library Manager, Kuzeypark District Library (fictional) |
| Role-player | Serhat (@SlainST) |
| Interviewers | Fevzi, Hasan, Ömer, Taşkın (the role-player does not ask the questions) |
| Profile version | 1.1 · 2026-12-02 |
| Jira | KAN-9 · used by KAN-18 (interview) and KAN-19 (scenario analysis) |

### 1.1 Client

- Position: Library Manager of Kuzeypark District Library, a branch of the city public
  library network.
- Background: library science; not technical.
- Main concerns: fair use of study places and fewer disputes at the front desk.
- Expectations: a free, simple system that staff can use without training.

### 1.2 Decision authority

| The client decides | The client does not decide (who decides) |
|--------------------|------------------------------------------|
| Scope of the system and what is in the MVP | Hosting and deployment environment (municipality IT unit) |
| Booking rules (duration, limits, cancellation, no-shows) | Login integration with city systems (municipality IT unit) |
| Which places are bookable; closing places for maintenance | Opening hours (city library directorate) |
| Which staff members are administrators | Budget beyond the library's own budget (directorate) |
| Acceptance of each increment and of the final product | Use of real member personal data (data protection rules) |

Questions in the right-hand column are recorded as **assumptions**.

### 1.3 Goals

| ID | Goal | Success measure |
|----|------|-----------------|
| G1 | Fair access to study places | No member holds a place for the whole day; daily limits are applied the same way to everyone |
| G2 | No double bookings | No two bookings for the same place at the same time |
| G3 | Less work at the front desk | Staff no longer manage paper sheets; they only handle exceptions |
| G4 | Members see availability | A member can check free places from a phone before coming to the library |
| G5 | Basic usage information | The manager can see how much each place and area was used |

### 1.4 Library

| Item | Value |
|------|-------|
| Type | District branch library, 2 floors |
| Members | About 6,000 registered members; most users are university and high-school students |
| Staff | Library Manager + 6 staff in shifts (2 at the front desk at any time) + security at closing |
| Opening hours | Every day 08:00–22:00; closed on official public holidays |
| Closing | All places must be empty at 22:00 |

### 1.5 Bookable places

Every place in the library is bookable: open-hall seats, individual study rooms and
group study rooms. Capacities follow the number of chairs in the floor plans.

**Ground floor (main entrance)**

| Area | Places | Capacity | Notes |
|------|--------|----------|-------|
| Individual study rooms | I-01 … I-20 | 1 person each | Closed single rooms with desk |
| Reference reading hall | Seats 1–100 | 1 seat each | Open tables of 2–14 seats; seats 95–100 are in the accessibility unit (priority for members with disabilities) |
| Internet access center: computer desks | Seats 101–130 | 1 seat each | Desk with computer |
| Internet access center: study tables | Seats 131–154 | 1 seat each | 3 tables of 8 seats |

Also on the ground floor, not bookable: loan and information desk, training hall, cafeteria.

**First floor (reading salon)**

| Area | Places | Capacity | Notes |
|------|--------|----------|-------|
| Reading salon | Seats 155–288 | 1 seat each | Open tables of 2–12 seats between the bookshelves |
| Group study rooms | G-01, G-16 | 8 people each | One long table |
| Group study rooms | G-02, G-15 | 6 people each | One long table |
| Group study rooms | G-03 … G-14 | 4 people each | One table |

**Totals**

| Place type | Count | People |
|------------|-------|--------|
| Open seats (both floors) | 288 | 288 |
| Individual study rooms | 20 | 20 |
| Group study rooms | 16 | 76 |
| **All** | **324 places** | **384 people** |

### 1.6 Demand

| Period | Occupancy |
|--------|-----------|
| Normal days | About 35–50 % of places booked on average; up to 70 % in the afternoon |
| Exam periods (university finals and national exam season, about 10 weeks per year) | 95–100 % of places in use from 09:00 to 21:00; almost no free place |
| Group study rooms | Busiest place type in every period |

### 1.7 Current method

- Group study rooms and individual study rooms: paper sheet at the front desk, today only.
- Open seats: first come, first served; no booking.
- No written rules for booking length or number of bookings.
- Sheets are thrown away at the end of the day.

### 1.8 Current problems

| ID | Problem | Details |
|----|---------|---------|
| P1 | Double bookings | Two groups write overlapping times for the same room; staff settle disputes |
| P2 | Seat holding | Members leave bags or books on open seats and come back hours later |
| P3 | No visibility | Members come to the library and find no free place, especially in exam periods |
| P4 | Places blocked by a few members | Some members hold a room or seat for the whole day |
| P5 | Unused bookings | A booked room stays empty because the group does not come |
| P6 | Front-desk workload | Staff spend time on sheets and disputes |
| P7 | No usage data | The manager cannot say which areas are needed most |

### 1.9 Booking rules decided by the client

| ID | Rule |
|----|------|
| BR-01 | Every place (open seat, individual room, group room) is booked through the system. |
| BR-02 | Bookings start and end on **full hours** (for example 10:00–12:00). |
| BR-03 | One booking lasts **1 to 3 hours**. |
| BR-04 | A member can book up to **14 days ahead**. |
| BR-05 | A member can book at most **2 hours per day** in total. |
| BR-06 | Exception to BR-05: a member can book more than 2 hours in a day if the library's booking rate is **below 75 %** for each extra hour requested. BR-03 still applies. |
| BR-07 | A member can cancel a booking **at any time**, also during the booked time. The remaining hours become free immediately. |
| BR-08 | A free place can be booked **at any time**, also for the hour that has already started, so nobody waits for an empty place. |
| BR-09 | A group study room is booked by one member for the group. The booker enters the **name and email of every group member**. The number of people cannot exceed the room capacity. |
| BR-10 | Two bookings for the same place cannot overlap. Back-to-back bookings (10:00–11:00 and 11:00–12:00) are allowed. |
| BR-11 | Only the booker or a staff member can cancel a booking. |
| BR-12 | Planned maintenance: staff close the place in the system **beforehand**; closed hours cannot be booked. |
| BR-13 | Emergency maintenance: affected bookings are **moved to a free place of the same type** (same or larger capacity for group rooms) for the same hours, and the booker is informed. |
| BR-14 | No-shows are handled by staff, not automatically. When a member reports an unused booked place, or when the library is almost full, staff cancel the unused booking. When many places are free, the booking stays. |
| BR-15 | Staff can **warn** a member and **block** a member from booking, for example for not showing up on busy days or for breaking library rules. Staff can remove a block. |
| BR-16 | The manager gets a **usage report** that is detailed but easy to read (see Section 1.12). |

### 1.12 Usage report

The client wants useful, detailed numbers that are still easy to read. Proposed
contents, to be confirmed by the client in KAN-18:

| Report item | Breakdown |
|-------------|-----------|
| Occupancy rate (% of available hours booked) | Per day and week; per floor and place type; per place |
| Busiest hours and days | Hour of day × day of week |
| Booked, cancelled and staff-cancelled hours | Per week |
| Group room use | Bookings and average group size per room |
| Members | Number of different members with a booking per week |
| Warnings and blocks | Count per week |

Presentation: summary numbers first, then tables or simple charts; selectable date range.

### 1.10 Constraints

| Area | Constraint |
|------|------------|
| Budget | No money for a commercial product or paid cloud services |
| Hosting | One municipality server; the IT unit expects a standard, containerized deployment |
| Login | No integration with city systems; simple login with test members is acceptable |
| Data | Synthetic data only in development and testing |
| Users | Staff are not technical; admin screens must be simple |
| Devices | Phones and laptops, in a web browser; no mobile app |

### 1.11 Priorities

| Must have | Should have | Not now |
|-----------|-------------|---------|
| See free places by date, hour, floor and type | Usage report (BR-16) | Calendar integration |
| Book a place following BR-01 … BR-11 | Staff warn and block members (BR-15) | Recurring bookings |
| Cancel a booking | | Email or SMS reminders |
| Member's own booking list | | Automatic no-show detection |
| Staff: see all bookings, cancel any booking, close places for maintenance | | |

### 1.13 Open topics (to settle in KAN-18 / KAN-19)

| ID | Topic | Current state |
|----|-------|---------------|
| OT-01 | No-shows | Decided 2026-12-02 → BR-14, BR-15 |
| OT-02 | Emergency maintenance when no free place of the same type exists | Not decided |
| OT-03 | Group bookings and BR-05: do the hours count for every group member or only for the booker | Not decided |
| OT-04 | Minimum number of people for a group study room | Not decided |
| OT-05 | Must group members be registered library members | Not decided |
| OT-06 | Usage report | Decided 2026-12-02 → BR-16; contents in Section 1.12 to be confirmed |
| OT-07 | Booking rate in BR-06: whole library or the same place type | Not decided |
| OT-08 | Block duration and whether a block ends automatically | Not decided |

### 1.14 Answer guide for the role-player

1. Facts in Sections 1.2–1.12 are always answered the same way and are not changed during an interview.
2. Open topics (Section 1.13) are discussed with the team; the decision is recorded with the date.
3. A question not covered here is answered in line with goals G1–G5 and the constraints, and the answer is added to Section 1.15.
4. Technology questions: the client has no preference, as long as it is free, simple for staff and accepted by the IT unit.
5. A changed fact is a requirement change: it is recorded in `docs/08-change-and-risk-log.md` and this profile gets a new version.

### 1.15 Facts added after interviews

| Date | Fact (simulated) | Source |
|------|------------------|--------|
| – | – | – |

### 1.16 Change history

| Version | Date | Change |
|---------|------|--------|
| 1.0 | 2026-12-02 | Initial profile |
| 1.1 | 2026-12-02 | District library with 2 floors, all places bookable, booking rules BR-01 … BR-13 |
| 1.2 | 2026-12-02 | No-shows handled by staff, warn/block members, usage report (BR-14 … BR-16) |

### 1.17 Team review (KAN-9 acceptance)

| Member | Read and agreed (date) | Comments |
|--------|------------------------|----------|
| Fevzi | | |
| Hasan | | |
| Serhat (role-player) | | |
| Ömer | | |
| Taşkın | | |

---

## 2. Client Interview

*To be completed in KAN-18.*

## 3. Scenario Analysis

*To be completed in KAN-19.*

## 4. Independent Requirement Review

*Reviewer and date to be arranged in KAN-20.*

## 5. Weekly Client Feedback

| Date | Topic | Feedback (simulated) | Action |
|------|-------|----------------------|--------|
| – | – | – | – |
