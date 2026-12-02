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

Date: 2026-12-02 · Format: face to face · Duration: 25 min
Simulated client: Library Manager (role-played by Serhat)
Interviewer: Ömer · Note taker: Ömer

> All client statements in this section are simulated and do not come from a real organization.

### 2.1 Questions and Answers

| Q-ID | Topic | Question | Source | Answer (simulated) |
|------|-------|----------|--------|--------------------|
| Q-01 | Scope | Should all 324 places be bookable in the first version? | 1.5, BR-01 | Yes, all open seats, individual rooms and group rooms. |
| Q-02 | Scope | Do open seats and rooms follow the same booking rules? | BR-02–BR-05 | Yes, the same rules apply to all place types. |
| Q-03 | Duration and daily limit | Can one booking last 1 to 3 full hours, and may a member book at most 3 hours per day in total, across all place types? | BR-02, BR-03, BR-05 | Yes. The daily limit is 3 hours, not 2. |
| Q-04 | Daily limit | Do cancelled or partly used hours still count toward the daily limit? | BR-05, BR-07 | Yes. Booked hours count in full, also after a cancellation or if the member leaves early. Otherwise members could book and cancel again and again. |
| Q-05 | Booking window | Does "up to 14 days ahead" include today? | BR-04 | Yes: today and the next 13 days. |
| Q-06 | Started hour | If a member books an hour that has already started, does it count as a full hour? | BR-08 | Yes. |
| Q-07 | Planned maintenance | When staff close a place for planned maintenance, what happens to the bookings in that period? | BR-12 | Each booking is moved to a free place of the same type (for group rooms, the same or a larger capacity) for the same hours. If no place is free, the booking is cancelled. The member sees the change in their booking list. |
| Q-08 | Emergency maintenance | Should emergency maintenance work the same way as planned maintenance? | BR-13, OT-02 | Yes, the same rule applies. |
| Q-09 | No-shows | Should the system decide when a booking is a no-show? | BR-14 | No. Staff decide and cancel an unused booking by hand. |
| Q-10 | Warn and block | When is a member warned or blocked, for how long, and who removes a block? | BR-15, OT-08 | Staff decide everything. Staff warn, block and unblock members by hand; a block does not end automatically. |
| Q-11 | Group rooms | Which data of group members may we store? How many people must a group room booking have? Do the hours count toward every group member's daily limit? | BR-09, OT-03, OT-04 | The name and email of each group member are stored. The number of people must equal the room capacity. The daily limit question is still open (OT-03). |
| Q-12 | Accessibility | How should the priority of seats 95–100 work in the system? | 1.5 | The seats are marked. Any member may book them; the system does not check the priority. |
| Q-13 | Closed days | Who enters public holidays and other closed days? | 1.4 | Staff. |
| Q-14 | Exception | Is the booking-rate exception (BR-06) part of the first version? | BR-06, OT-07 | No. |
| Q-15 | Usage report | Which numbers should the usage report show? | BR-16, 1.12 | The number of bookings per day and per place type. No-shows are not shown. |
| Q-16 | Priorities | If not everything is ready by 2027-01-01, which features can wait? | 1.11 | The usage report. |
| Q-17 | Acceptance | How will you decide that the first version is acceptable? | G1–G5 | The main scenario (search, book, overlap rejected, cancel) works end to end in a demo. |

### 2.2 Differences from Proposal Assumptions (proposal v1.1)

The proposal recorded the team's initial assumptions before the client profile and this
interview. It is not changed; the client's statements below replace those assumptions
in the requirements.

| Proposal assumption | Client statement (simulated) | Result |
|---------------------|------------------------------|--------|
| University library with 6 group study rooms (2–8 people) | District library with 324 places: 288 open seats, 20 individual rooms, 16 group rooms (profile 1.5) | The profile values are used |
| Only rooms are booked | All places are bookable under the same rules (Q-01, Q-02) | REQ-C4 |
| Reservations of 30–180 minutes (REQ-C2) | Full hours, 1–3 hours per booking (Q-03) | REQ-C5 replaces the duration part of REQ-C2 |
| No daily limit in the MVP | At most 3 hours per member per day; cancelled hours count (Q-03, Q-04) | REQ-C6. Change challenge (1) "at most 2 bookings per day" is still valid |
| Effect of maintenance decided by the client | Relocation to a free place of the same type, otherwise cancellation (Q-07, Q-08) | REQ-C9 |
| Roles: student and administrator | Members and library staff; the client decides which staff members are administrators (profile 1.2) | Roles are defined in the SRS |

### 2.3 Findings

- F-01: All place types use one rule set, so the system needs one place model with a type, floor and capacity (Q-01, Q-02).
- F-02: The daily limit counts booked hours, not used hours, to stop members from booking and cancelling repeatedly (Q-04).
- F-03: No-shows, warnings, blocks and closed days are staff decisions; the system records them but uses no automatic thresholds (Q-09, Q-10, Q-13).
- F-04: Maintenance needs relocation logic, which the proposal did not include (Q-07, Q-08).
- F-05: A group room booking always lists exactly as many people as the room capacity (Q-11).
- F-06: The usage report has the lowest priority (Q-15, Q-16).
- F-07: The final acceptance is a demo of the main scenario; acceptance tests follow this scenario (Q-17).
- F-08: Several answers change facts of profile version 1.2: BR-05 (3 hours per day instead of 2), BR-06 (removed), BR-09 (group size equals capacity), BR-12 and BR-13 (relocation or cancellation), the priorities in 1.11 and the usage report in 1.12. The profile (Section 1) and `docs/08-change-and-risk-log.md` are updated in a separate Jira item; until then, the answers in this section apply.

### 2.4 Assumptions

- A-01: All times use the library's local time; "today" is the library's calendar day.
- A-02: A relocated booking may move to another floor.
- A-03: If several places are free for a relocation, the system chooses the one with the lowest place number.
- A-04: Group members do not need their own accounts; only the member who books logs in (see OT-05).

### 2.5 Open Topics after the Interview

| ID | Topic | State after the interview |
|----|-------|---------------------------|
| OT-02 | Emergency maintenance when no free place of the same type exists | Decided 2026-12-02: the booking is cancelled (Q-07, Q-08) |
| OT-03 | Group bookings and the daily limit | Still open (Q-11) |
| OT-04 | Minimum number of people for a group study room | Decided 2026-12-02: equal to the room capacity (Q-11) |
| OT-05 | Must group members be registered library members | Still open; assumption A-04 |
| OT-07 | Booking rate in BR-06 | Not needed: BR-06 is not in the first version (Q-14) |
| OT-08 | Block duration and automatic end | Decided 2026-12-02: no automatic end; staff remove a block (Q-10) |
| OT-09 | What happens to the future bookings of a blocked member | New; not decided |

OT-03, OT-05, OT-09 and assumptions A-02–A-04 go to the next client session.

### 2.6 Requirement Candidates

| ID | Requirement candidate | Source | Priority (MoSCoW) |
|----|-----------------------|--------|-------------------|
| REQ-C4 | The system shall offer all 324 places (open seats, individual rooms, group rooms) for booking, each with a type, floor and capacity, under the same booking rules. | Q-01, Q-02 | Must |
| REQ-C5 | A booking shall start and end on full hours within opening hours (08:00–22:00) and last 1, 2 or 3 hours. | Q-03, BR-02, BR-03 | Must |
| REQ-C6 | The total booked hours of a member on one day shall not exceed 3 hours across all place types. Cancelled and partly used hours count toward this limit. | Q-03, Q-04, BR-05 | Must |
| REQ-C7 | A member shall be able to book only for today and the next 13 days. | Q-05, BR-04 | Must |
| REQ-C8 | A member shall be able to book an hour that has already started; it counts as a full hour. | Q-06, BR-08 | Must |
| REQ-C9 | When staff close a place for maintenance, the system shall move each affected booking to a free place of the same type (for group rooms, the same or a larger capacity) for the same hours, or cancel it if no place is free. The member shall see the change in their booking list. | Q-07, Q-08, BR-12, BR-13 | Must |
| REQ-C10 | Staff shall be able to cancel any booking, for example a no-show. | Q-09, BR-14 | Must |
| REQ-C11 | Staff shall be able to warn, block and unblock a member. A blocked member cannot create bookings. | Q-10, BR-15 | Must |
| REQ-C12 | A group room booking shall include the name and email of each group member, and the number of people shall equal the room capacity. | Q-11, BR-09 | Must |
| REQ-C13 | Staff shall be able to enter closed days; no bookings are possible on closed days. | Q-13 | Must |
| REQ-C14 | Accessibility seats (95–100) shall be marked in the place list. | Q-12 | Should |
| REQ-C15 | The system shall show staff a usage report with the number of bookings per day and per place type. | Q-15, Q-16, BR-16 | Could |

## 3. Scenario Analysis

*To be completed in KAN-19.*

## 4. Independent Requirement Review

*Reviewer and date to be arranged in KAN-20.*

## 5. Weekly Client Feedback

| Date | Topic | Feedback (simulated) | Action |
|------|-------|----------------------|--------|
| – | – | – | – |
