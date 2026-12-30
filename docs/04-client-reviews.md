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
| Cancel a booking | – | Email or SMS reminders |
| Member's own booking list | – | Automatic no-show detection |
| Staff: see all bookings, cancel any booking, close places for maintenance | – | – |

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

The client did not confirm these contents: in the interview of 2026-12-02 the report was reduced to
the number of bookings per day and place type (CR-05, Q-15, Q-16; SRS REQ-S-25).

### 1.13 Open topics (to settle in KAN-18 / KAN-19)

| ID | Topic | State in the profile | Final decision |
|----|-------|----------------------|----------------|
| OT-01 | No-shows | Decided 2026-12-02 → BR-14, BR-15 | 2026-12-02: staff cancel the booking of a member who does not come (BR-14, BR-15) |
| OT-02 | Emergency maintenance when no free place of the same type exists | Not decided | 2026-12-02: the booking is cancelled (Q-07, Q-08; CR-04) |
| OT-03 | Group bookings and BR-05: do the hours count for every group member or only for the booker | Not decided | 2026-12-05: they count for every group member (SQ-15) |
| OT-04 | Minimum number of people for a group study room | Not decided | 2026-12-02: equal to the room capacity (Q-11; CR-03) |
| OT-05 | Must group members be registered library members | Not decided | 2026-12-05: yes (SQ-16) |
| OT-06 | Usage report | Decided 2026-12-02 → BR-16; contents in Section 1.12 | 2026-12-02: bookings per day and place type (Q-15, Q-16; CR-05) |
| OT-07 | Booking rate in BR-06: whole library or the same place type | Not decided | Not needed: BR-06 is not in the first version (Q-14; CR-02) |
| OT-08 | Block duration and whether a block ends automatically | Not decided | 2026-12-02: no automatic end; staff remove a block (Q-10) |

### 1.14 Answer guide for the role-player

1. Facts in Sections 1.2–1.12 are always answered the same way and are not changed during an interview.
2. Open topics (Section 1.13) are discussed with the team; the decision is recorded with the date.
3. A question not covered here is answered in line with goals G1–G5 and the constraints, and the answer is added to Section 1.15.
4. Technology questions: the client has no preference, as long as it is free, simple for staff and accepted by the IT unit.
5. A changed fact is a requirement change: it is recorded in `docs/08-change-and-risk-log.md` and this profile gets a new version.

### 1.15 Facts added after interviews

| Date | Fact (simulated) | Source |
|------|------------------|--------|
| 2026-12-02 | "Up to 14 days ahead" includes today: a member can book for today and the next 13 days. | Q-05 |
| 2026-12-02 | A member can book an hour that has already started; it counts as a full hour. | Q-06 |
| 2026-12-02 | Staff decide on warnings and blocks. A block does not end automatically; only staff remove it. | Q-10 |
| 2026-12-02 | Seats 95–100 are marked as accessibility seats. Any member may book them; the system does not check the priority. | Q-12 |
| 2026-12-02 | Staff enter public holidays and other closed days. | Q-13 |
| 2026-12-02 | The first version is accepted when the main scenario (search, book, overlap rejected, cancel) works end to end in a demo. | Q-17 |
| 2026-12-05 | A member cannot hold two bookings at the same time, also for different places. | SQ-01 |
| 2026-12-05 | Booked hours count toward the daily limit of the day on which the place is used. | SQ-02 |
| 2026-12-05 | When a member is blocked, the member's future bookings stay; staff cancel them by hand if needed (OT-09 decided). | SQ-03 |
| 2026-12-05 | A rejected request shows the reason only; the system does not suggest another place or time. | SQ-04 |
| 2026-12-05 | When two requests for the same place arrive at the same moment, the first request processed wins; the other is rejected. | SQ-05 |
| 2026-12-05 | When a member cancels during a booking, the started hour becomes free too (cancel at 11:20 during 10:00–13:00 → 11:00–13:00 free). | SQ-06 |
| 2026-12-05 | When staff cancel a booking, staff decide whether its hours count toward the daily limit; hours lost through maintenance never count. The member does not see who cancelled. | SQ-07 |
| 2026-12-05 | Only a Confirmed booking that has not ended can be cancelled. | SQ-08 |
| 2026-12-05 | The booker is counted in the group size (G-01: booker + 7 others). | SQ-09 |
| 2026-12-05 | Each email appears only once in a group list. | SQ-10 |
| 2026-12-05 | A booking only partly inside a maintenance period is moved as a whole to a place that is free for all its hours; if there is none, it keeps the hours before the maintenance and only those hours count. | SQ-11 |
| 2026-12-05 | Staff can close a place at once, also during a booking; the booking in use ends and is not moved, and none of its hours count. | SQ-13 |
| 2026-12-05 | If several places are free for a relocation, the one with the lowest place number is chosen, also on another floor (assumptions A-02 and A-03 confirmed). | SQ-14 |
| 2026-12-05 | The hours of a group booking count toward the daily limit of every group member (OT-03 decided). | SQ-15 |
| 2026-12-05 | Every group member must be a registered library member (OT-05 decided; assumption A-04 replaced). | SQ-16 |

### 1.16 Change history

| Version | Date | Change |
|---------|------|--------|
| 1.0 | 2026-12-02 | Initial profile |
| 1.1 | 2026-12-02 | District library with 2 floors, all places bookable, booking rules BR-01 … BR-13 |
| 1.2 | 2026-12-02 | No-shows handled by staff, warn/block members, usage report (BR-14 … BR-16) |

### 1.17 Team review (KAN-9 acceptance)

| Member | Read and agreed (date) | Comments |
|--------|------------------------|----------|
| Fevzi | 2026-12-05 | Read and agreed in the client session on 2026-12-05; recorded by Ömer |
| Hasan | 2026-12-05 | Read and agreed in the client session on 2026-12-05; recorded by Ömer |
| Serhat (role-player) | 2026-12-05 | Read and agreed in the client session on 2026-12-05; recorded by Ömer |
| Ömer | 2026-12-05 | Read and agreed. Note: the "Profile version" row says 1.1, the change history (1.16) says 1.2 |
| Taşkın | 2026-12-05 | Read and agreed in the client session on 2026-12-05; recorded by Ömer |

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

OT-03, OT-05, OT-09 and assumptions A-02–A-04 go to the next client session. The client decided
them on 2026-12-05 (SQ-15, SQ-16, SQ-03; Section 1.15).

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

Technique: scenario analysis (elicitation technique 2) · Jira: KAN-19
Prepared by: Taşkın · Based on: client profile (Section 1) and client interview (Section 2)
Review with the simulated client: see Section 3.8

The scenarios walk through real use step by step to find rules that the profile and the
interview do not cover. Each scenario lists the initial state, the main flow, exceptions
and variations (including concurrent activity), the final state and the open questions.
Open questions are **not** answered by the team; they are asked to the simulated client
and the answers are recorded in Section 3.8.

Common facts used in the examples: the library is open 08:00–22:00; "today" is
Monday 2026-12-14; times are the library's local time (A-01).

### 3.1 Scenario S-01: Normal booking

**Actor:** Member (Ayşe, synthetic)
**Rules involved:** BR-02, BR-03, BR-04, BR-08, BR-10, REQ-C5, REQ-C6, REQ-C7, REQ-C8, REQ-C11, REQ-C13

**Initial state:** Ayşe is logged in, is not blocked and has no booking for Tuesday
2026-12-15. Individual room I-05 is free on Tuesday from 08:00 to 22:00. Tuesday is not a
closed day.

**Main flow:**
1. Ayşe searches for free places on Tuesday, 10:00–12:00, ground floor, type "individual room".
2. The system lists the free individual rooms for that interval, including I-05.
3. Ayşe selects I-05, 10:00–12:00, and confirms.
4. The system checks: full hours, 1–3 hours, inside opening hours, inside the 14-day window,
   daily total ≤ 3 hours, member not blocked, not a closed day, place not closed for
   maintenance, no overlapping booking for I-05.
5. The system creates the booking with state Confirmed.

**Final state:** One Confirmed booking (Ayşe, I-05, Tuesday 10:00–12:00). I-05 is shown as
booked for 10:00–12:00. Ayşe's booking list shows the booking. Ayşe has 2 of 3 daily hours
used on Tuesday.

**Exceptions and variations:**

| # | Variation | Expected result | Basis |
|---|-----------|-----------------|-------|
| E1 | Ayşe requests 10:30–12:00 | Rejected: not on full hours; no booking created | BR-02, REQ-C5 |
| E2 | Ayşe requests 10:00–14:00 (4 hours) | Rejected: longer than 3 hours | BR-03, REQ-C5 |
| E3 | Ayşe requests 21:00–23:00 | Rejected: ends after closing | REQ-C5 |
| E4 | Ayşe requests a place on Monday 2026-12-28 (today + 14 days) | Rejected: outside today + 13 days | REQ-C7 |
| E5 | Ayşe already has 10:00–12:00 on Tuesday and requests a seat 14:00–16:00 on Tuesday | Rejected: 4 hours > 3-hour daily limit | REQ-C6 |
| E6 | Ayşe is blocked | Rejected: blocked members cannot book | REQ-C11 |
| E7 | Tuesday is entered as a closed day | No place is listed as free; a booking request is rejected | REQ-C13 |
| E8 | Today at 10:20 Ayşe books a free seat for 10:00–11:00 | Accepted; counts as a full hour | BR-08, REQ-C8 |
| E9 | Ayşe already has seat 12 on Tuesday 10:00–11:00 and requests room I-05 for 10:00–11:00 | **Not covered by any rule** (see SQ-01) | – |

**Open questions:** SQ-01, SQ-02, SQ-03 (Section 3.8).

### 3.2 Scenario S-02: Conflicting and simultaneous requests

**Actors:** Member A, Member B (synthetic)
**Rules involved:** BR-10, REQ-C6, risk R-01

**Initial state:** Member A has a Confirmed booking for group room G-05 on Tuesday
10:00–12:00. Member B has no booking on Tuesday.

**Main flow:**
1. Member B selects G-05 on Tuesday 11:00–13:00 and confirms.
2. The system finds that 11:00–13:00 overlaps A's 10:00–12:00.
3. The system rejects the request and shows the reason.

**Final state:** A's booking is unchanged. No booking is created for B. B's daily hours are unchanged.

**Exceptions and variations:**

| # | Variation | Expected result | Basis |
|---|-----------|-----------------|-------|
| E1 | B requests 12:00–13:00 (back-to-back) | Accepted | BR-10 |
| E2 | B requests 09:00–10:00 (ends when A's starts) | Accepted | BR-10 |
| E3 | B requests exactly 10:00–12:00 | Rejected | BR-10 |
| E4 | B requests 10:00–11:00 (inside A's interval) | Rejected | BR-10 |
| E5 | B requests 09:00–12:00 (A's interval is inside B's) | Rejected | BR-10 |
| E6 | A's booking was cancelled; B requests 11:00–13:00 | Accepted: a cancelled booking does not block the place | BR-07 |
| E7 | **Concurrent:** A and B both request free room I-07, Tuesday 14:00–15:00, at the same moment | Exactly one booking is created; the other request is rejected as overlapping | BR-10, R-01 |
| E8 | **Concurrent, same member:** A has 2 hours on Tuesday and sends two 1-hour requests for different places at the same moment (two browser tabs) | At most one may succeed; the daily total must not exceed 3 hours | REQ-C6 |

**Open questions:** SQ-04, SQ-05 (Section 3.8).

### 3.3 Scenario S-03: Cancellation

**Actors:** Member (Ayşe), another member (Can), staff member (synthetic)
**Rules involved:** BR-07, BR-11, BR-14, REQ-C6, REQ-C10

**Initial state:** Ayşe has a Confirmed booking for I-05 on Tuesday 10:00–13:00 (3 hours).
It is Monday, 15:00.

**Main flow:**
1. Ayşe opens her booking list and selects the I-05 booking.
2. Ayşe cancels it.
3. The system checks that Ayşe is the booker and that the booking is Confirmed.
4. The system sets the booking state to Cancelled.

**Final state:** The booking is Cancelled. I-05 is free on Tuesday 10:00–13:00 and another
member can book it. Ayşe still has 3 of 3 daily hours used on Tuesday (REQ-C6: cancelled
hours count).

**Exceptions and variations:**

| # | Variation | Expected result | Basis |
|---|-----------|-----------------|-------|
| E1 | Can tries to cancel Ayşe's booking | Rejected; booking unchanged | BR-11 |
| E2 | Tuesday 10:30: Ayşe has not come and the library is almost full; a staff member cancels the booking as a no-show | Accepted; booking Cancelled; which hours become free follows SQ-06 | BR-14, REQ-C10 |
| E3 | Ayşe cancels on Tuesday at 11:20, during the booking | The remaining hours become free immediately; **which hours are "remaining" is not defined** (see SQ-06) | BR-07 |
| E4 | Ayşe tries to cancel a booking that is already Cancelled | **Not defined** (see SQ-08) | – |
| E5 | Ayşe tries to cancel a booking that ended yesterday | **Not defined** (see SQ-08) | – |

**Open questions:** SQ-06, SQ-07, SQ-08 (Section 3.8).

### 3.4 Scenario S-04: Group room booking

**Actor:** Member (Deniz, synthetic)
**Rules involved:** BR-09, BR-10, REQ-C12, OT-03, OT-05

**Initial state:** Group room G-01 (capacity 8) is free on Wednesday 14:00–16:00. Deniz has
no booking on Wednesday.

**Main flow:**
1. Deniz searches for group rooms on Wednesday 14:00–16:00 and selects G-01.
2. Deniz enters the name and email of the group members.
3. The system checks the number of people against the capacity and the normal booking rules.
4. The system creates the booking with state Confirmed.

**Final state:** One Confirmed booking for G-01 with Deniz as booker and the group member
list stored. Deniz has 2 of 3 daily hours used on Wednesday.

**Exceptions and variations:**

| # | Variation | Expected result | Basis |
|---|-----------|-----------------|-------|
| E1 | Deniz enters fewer people than the capacity | Rejected | REQ-C12 |
| E2 | Deniz enters more people than the capacity | Rejected | BR-09 |
| E3 | The same email appears twice in the list | **Not defined** (see SQ-10) | – |
| E4 | A group member already used 3 hours on Wednesday | Depends on OT-03 (still open) | OT-03 |

**Open questions:** SQ-09, SQ-10, SQ-15 (OT-03), SQ-16 (OT-05) (Section 3.8).

### 3.5 Scenario S-05: Place closed for maintenance

**Actors:** Staff member; members with affected bookings (synthetic)
**Rules involved:** BR-12, BR-13, REQ-C9, assumptions A-02, A-03

**Initial state:** On Thursday 2026-12-17, group room G-05 (capacity 4) has two Confirmed
bookings: X 10:00–12:00 and Y 12:00–13:00. All other 4-person rooms (G-03, G-04,
G-07 … G-14) are booked 10:00–13:00, except G-06, which is free 10:00–12:00 but booked
12:00–13:00. G-01 (capacity 8) is booked all day. G-02 (capacity 6) is free all day.

**Main flow:**
1. A staff member closes G-05 on Thursday 10:00–14:00 for maintenance.
2. The system finds the bookings inside the closed period (X and Y).
3. For X (10:00–12:00) the only valid place is G-06: it has the same capacity (4) and is
   free 10:00–12:00. The system moves X to G-06. G-02 (6 people) is not used, because a
   group moves only to a room with the same capacity (SQ-12).
4. For Y (12:00–13:00) no 4-person room is free. The system cancels Y. The cancelled hour
   does not count toward the daily limit (SQ-07, CR-08).
5. Both members see the change in their booking list.

**Final state:** G-05 cannot be booked on Thursday 10:00–14:00. X is in G-06, 10:00–12:00.
Y is Cancelled. G-02 stays free. The daily hours of X's group members do not change; Y's
hour no longer counts toward the daily limit of Y's group members.

**Exceptions and variations:**

| # | Variation | Expected result | Basis |
|---|-----------|-----------------|-------|
| E1 | No free place of the same type (for group rooms: the same capacity) exists | The booking is cancelled; the member sees it; the cancelled hours do not count toward the daily limit | REQ-C9, OT-02, SQ-12, CR-08 |
| E2 | A booking for 09:00–11:00 is only partly inside the closed period | The whole booking moves to a place that is free 09:00–11:00. If there is none, the booking keeps 09:00–10:00 and 10:00–11:00 is cancelled; only the kept hour counts (resolved by SQ-11) | SQ-11, CR-08 |
| E3 | A group with a list of 4 people would move to G-02 (6 people) | Not allowed: a group moves only to a room with the same capacity, so "people = capacity" always holds (resolved by SQ-12) | REQ-C9, REQ-C12, CR-07 |
| E4 | **Concurrent:** a member books G-06 10:00–11:00 while the system relocates X to G-06 | Only one of them may get G-06; no double booking | BR-10, R-01 |
| E5 | At 10:30 a staff member closes a place from 10:00 while a booking is in use | Allowed. The booking in use ends at once and is not moved; none of its hours count toward the daily limit (resolved by SQ-13) | SQ-13, CR-08 |
| E6 | G-01 (8 people) is also free | Not used: only rooms with the same capacity are valid (resolved by SQ-12). Among several valid places the lowest place number is chosen, also on another floor (SQ-14) | SQ-12, SQ-14, A-02, A-03 |

**Open questions:** SQ-11, SQ-12, SQ-13, SQ-14, answered on 2026-12-05 (Section 3.8).

### 3.6 Findings

- SF-01: The overlap rule (BR-10) is defined per place, but no rule covers one member
  holding two places at the same time (S-01 E9).
- SF-02: Concurrency affects two rules, not one: the place overlap (S-02 E7) and the
  member's daily limit (S-02 E8). Both need a test with two competing requests.
- SF-03: Cancelling during a booking (BR-07) does not define which hours become free,
  and the Confirmed → Cancelled state model has no partly cancelled booking (S-03 E3).
- SF-04: Relocation (REQ-C9) conflicts with the group-size rule (REQ-C12) when a group
  moves to a larger room (S-05 E3).
- SF-05: Bookings that are only partly inside a maintenance period, and closures that
  start in the past, are not covered (S-05 E2, E5).
- SF-06: Assumption A-03 (lowest place number) can move a small group into a larger
  room while a smaller suitable room is free: X goes to G-02 although G-06 is free
  (S-05 main flow), and with G-01 free both would go to the largest room (S-05 E6).
- Resolution of SF-04 (2026-12-05, SQ-12): the client's statements Q-07 ("the same or a
  larger capacity") and Q-11 ("people = capacity") could not both hold when a group moves
  to a larger room. The team proposed to move a group only to a room with the same
  capacity, otherwise to cancel the booking. The simulated client accepted the proposal and
  stated that a move to a larger room is never allowed. REQ-C9 changed (CR-07); REQ-C12
  stays as it is. SF-05 and SF-06 were settled by SQ-11, SQ-13 and SQ-14.

### 3.7 New or Changed Requirement Candidates

These candidates are **not approved**. They are confirmed or rejected with the client in
Section 3.8.

| ID | Requirement candidate | Source | Status |
|----|-----------------------|--------|--------|
| REQ-C16 (new) | A member shall not hold two bookings whose intervals overlap, even for different places. | S-01 E9, SF-01 | Accepted, 2026-12-05 (SQ-01) |
| REQ-C17 (new) | When two requests for the same place and overlapping intervals arrive at the same time, the system shall create at most one booking. | S-02 E7, R-01, SF-02 | Accepted, 2026-12-05 (SQ-05: first request processed wins) |
| REQ-C18 (new) | When several requests by the same member arrive at the same time, the daily limit (REQ-C6) shall still hold. | S-02 E8, SF-02 | Accepted by the team (development requirement), 2026-12-05 |
| REQ-C19 (new) | A rejected booking request shall show the reason (for example overlap, daily limit, outside opening hours). | S-01, S-02 | Accepted, 2026-12-05 (SQ-04: reason only, no suggestion of another place or time) |
| REQ-C20 (new) | Only a Confirmed booking that has not ended shall be cancellable. | S-03 E4, E5 | Accepted, 2026-12-05 (SQ-08) |
| REQ-C21 (new) | A member shall be able to cancel a booking at any time, also during the booked time; the remaining hours become free immediately. Which hours count as "remaining" follows the client's answer. | BR-07, S-03 E3, SF-03 | Accepted, 2026-12-05 (SQ-06: the started hour becomes free too) |
| REQ-C6 (changed) | Defines on which day booked hours count, whether staff-cancelled hours count, and whether group members' hours count. | S-01 E5, S-03 E2, S-04 E4 | Accepted, 2026-12-05: day of use (SQ-02); staff decide for staff cancellations, maintenance never counts (SQ-07, SQ-11, SQ-13, CR-08); every group member (SQ-15) |
| REQ-C9 (changed) | Relocation rules for partly affected bookings, for group size in a larger room, for closures that have already started and for choosing among several free places. | S-05, SF-04, SF-05, SF-06 | Accepted, 2026-12-05: whole booking or keep earlier hours (SQ-11); same capacity only (SQ-12, CR-07); closure at once ends the booking in use (SQ-13); lowest place number (SQ-14) |
| REQ-C12 (changed) | Defines whether the booker is counted in the group size, whether duplicate group members are allowed and whether group members must be registered members. | S-04 | Accepted, 2026-12-05: booker counted (SQ-09); each email once (SQ-10); registered members only (SQ-16) |

### 3.8 Review with the Simulated Client

Date: 2026-12-05, 19:15–19:45 · Format: Face-to-face · Duration: 30 min · Simulated client: Library Manager (role-played by Serhat)
Participants: Fevzi, Hasan, Ömer, Taşkın (questions), Serhat (simulated client) · Note taker: Ömer

> Answers in this table are simulated client statements and are recorded during the session.

| ID | Scenario | Question | Answer (simulated) |
|----|----------|----------|--------------------|
| SQ-01 | S-01 E9 | May a member book two different places for the same hours (for example a seat and an individual room)? | No. A member cannot hold two bookings at the same time, also for different places. |
| SQ-02 | S-01 E5 | Do the daily hours count on the day the place is used, or on the day the booking is made? | On the day the place is used. |
| SQ-03 | S-01 | What happens to the future bookings of a member who is blocked? (OT-09) | They stay. Staff cancel them by hand if needed. |
| SQ-04 | S-02 | When a request is rejected, what should the member see? Should the system suggest another free place or time? | Only the reason (for example overlap or daily limit reached). The system does not suggest another place or time. |
| SQ-05 | S-02 E7 | When two members request the same place at the same moment, is "first request processed wins" acceptable? | Yes. The team's proposal is accepted: the first request processed wins; the other request is rejected as overlapping. |
| SQ-06 | S-03 E3 | If a member cancels at 11:20 during a 10:00–13:00 booking, which hours become free: 11:00–13:00 or 12:00–13:00? | 11:00–13:00: the started hour becomes free too. |
| SQ-07 | S-03 E2 | Do hours cancelled by staff still count toward the member's daily limit? Should the member see who cancelled? | Staff decide in each case whether the hours count. Hours lost through maintenance never count (see SQ-11, SQ-13). The member does not see who cancelled. |
| SQ-08 | S-03 E4, E5 | Can a booking be cancelled after it has ended or after it was already cancelled? | No. Only a Confirmed booking that has not ended can be cancelled. |
| SQ-09 | S-04 | Is the booker counted in the group size (for G-01: booker + 7 others, or booker + 8 others)? | Yes, the booker is counted: booker + 7 others. |
| SQ-10 | S-04 E3 | May the same person (same email) appear twice in a group list? | No. Each email appears only once. |
| SQ-11 | S-05 E2 | If a booking is only partly inside a maintenance period, is the whole booking moved or only the affected hours? | The whole booking is moved to a place that is free for all its hours. If there is none, the booking keeps the hours before the maintenance and the affected hours are cancelled; only the kept hours count toward the daily limit (09:00–11:00 → 09:00–10:00 kept, 1 hour counts, not 2). |
| SQ-12 | S-05 E3 | When a group moves to a larger room, is the rule "people = capacity" waived for that booking? | No. A move to a larger room is never allowed. The team's proposal is accepted: a group room booking is moved only to a free room with the same capacity for the same hours; otherwise it is cancelled. "People = capacity" always holds (CR-07). |
| SQ-13 | S-05 E5 | Can staff close a place for a period that has already started? What happens to the booking that is in use? | Yes, staff can close a place at once. The booking in use ends immediately and is not moved; none of its hours count toward the daily limit. |
| SQ-14 | S-05 E6 | When several places are free for a relocation, which one is chosen: the lowest number (A-03), the smallest suitable capacity, or a place on the same floor (A-02)? | The lowest place number (A-03). The new place may be on another floor (A-02). |
| SQ-15 | S-04 E4 | Do the hours of a group booking count toward the daily limit of every group member or only of the booker? (OT-03) | Every group member. |
| SQ-16 | S-04 | Must group members be registered library members? (OT-05, A-04) | Yes. Each email must belong to a registered library member. |

After the session, the decided answers are added to Section 1.15, the candidates in
Section 3.7 get the status "accepted" or "rejected", and any changed fact is recorded in
`docs/08-change-and-risk-log.md`.

## 4. Independent Requirement Review

*The reviewer is an agreed role-player: a team member who did not write the reviewed
requirements. The SRS v1.0 (`docs/02-srs.md`, KAN-32) is written by Taşkın, so the reviewer
is another member (KAN-20).*

### 4.1 Review details

| Item | Value |
|------|-------|
| Reviewed document | SRS v1.0 (`docs/02-srs.md`, commit `c104cf3`) |
| Reviewer | Fevzi (did not write the SRS) |
| Date | 2026-12-07 |
| Jira | KAN-20 |
| Criteria (course guide) | Validity, consistency, completeness, realism, verifiability, comprehensibility, traceability |
| Method | Each requirement was read against the client profile, the interview, the scenario analysis (Sections 1–3) and the change log. For each requirement the reviewer asked: can a test with one exact expected result be written? |
| Sources for the proposed resolutions | Existing client answers and documents where they settle the point; otherwise a team proposal. All proposed resolutions are reviewed by the simulated client (Section 4.4). |

Sections 7 (non-functional requirements) and 12 (traceability) are planned in KAN-24 and
KAN-26 and were not reviewed.

### 4.2 Findings and proposed resolutions

**Severity:** Major = could lead to wrong code or tests · Minor = wording, reference or a
small gap.
**Status values:** Proposed · Accepted · Rejected

| ID | Requirement | Criterion | Finding | Proposed resolution | Basis | Severity | Status |
|----|-------------|-----------|---------|---------------------|-------|----------|--------|
| IR-01 | REQ-S-22, Section 6.2 | Verifiability | When a request breaks more than one rule, the SRS does not say which reason code is returned. Example: 10:30–14:30 is not on full hours and lasts 4 hours. | The checks run in a fixed order and the first failed check gives the reason (Section 4.3). 10:30–14:30 is rejected with `NOT_FULL_HOUR`. | Scenario S-01, step 4 (Section 3.1) | Major | Accepted (client, 2026-12-07) |
| IR-02 | REQ-S-19 | Completeness | A booking around a short closure is not covered. Example: booking 09:00–12:00, closure 10:00–11:00, no free place for 09:00–12:00. | The booking keeps only the hours before the closure: 09:00–10:00 stays and counts 1 hour; 10:00–12:00 is cancelled and does not count. A booking is one interval and is not split into two parts. | SQ-11, CR-08, SRS glossary ("Booking") | Major | Accepted (client, 2026-12-07) |
| IR-03 | REQ-S-19 | Completeness | Valid closure periods are not defined. Examples: a closure from Monday 10:00 to Wednesday 22:00, an end before the start (14:00–10:00), a closure that lies fully in the past, 10:30–12:00. | A closure starts and ends on full hours, its end is after its start, and its start is at the earliest the current hour. A closure may cover several days. Any other closure is rejected with `INVALID_CLOSURE`. | BR-12 ("closed hours"), SQ-13 (at 10:30 a place is closed from 10:00) | Major | Accepted (client, 2026-12-07) |
| IR-04 | REQ-S-21, REQ-S-14 | Completeness | It is not defined whether a blocked member may be listed in another member's group booking. REQ-S-21 rejects only the blocked member's own requests, but a listed member holds the booking (REQ-S-13) and its hours count for them (SQ-15), so the block could be bypassed. Example: Ali is blocked; Deniz books G-03 for Deniz, Ali, Can and Ece. | A group booking whose list contains a blocked member is rejected with `MEMBER_BLOCKED`. | BR-15, G1, REQ-S-13, SQ-15 | Major | Accepted (client, 2026-12-07) |
| IR-05 | Whole SRS | Realism | 23 system requirements are Must for the time until 2027-01-01. | No change to the SRS. The client set the priorities: only the usage report can wait (Q-16, CR-06). The scope is tracked in risk R-03. | Q-16, CR-06, `docs/08-change-and-risk-log.md` R-03 | Major | Accepted (client, 2026-12-07) |
| IR-06 | REQ-S-04 … REQ-S-06 | Completeness | Bookings that cross midnight and requests without a start or end time are not covered; the KAN-28 code rejects both. | REQ-S-06: a booking starts and ends on the same day; 21:00–00:00 is outside the opening hours and is rejected with `OUTSIDE_OPENING_HOURS`. A request without a start or end time is rejected with `MISSING_TIME` (team decision: technical input check). | REQ-C5 (Q-03), KAN-28 | Minor | Accepted (client, 2026-12-07) |
| IR-07 | REQ-S-20 | Completeness | It is not defined whether staff can enter a past day or today as a closed day. | A past day cannot be entered as closed: ended bookings stay as records (SQ-08). If today is entered, bookings that have ended stay, a booking in use ends at once and is not moved (as in SQ-13), and later bookings are cancelled; none of their hours count. | SQ-08, SQ-13, REQ-S-17 | Minor | Accepted (client, 2026-12-07) |
| IR-08 | REQ-S-25 | Verifiability | It is not defined which bookings the usage report counts. Example: on Monday 10 seat bookings were made and 4 of them were cancelled; does the report show 10 or 6? | The report counts only Confirmed and Completed bookings (6 in the example); cancelled bookings are not counted. A group booking counts as one booking, and a relocated booking counts once. | Q-15, G5 ("how much each place and area was used"), SRS glossary | Minor | Accepted (client, 2026-12-07) |
| IR-09 | REQ-S-14 | Completeness | It is not defined whether the booker's own email must be in the group list. | The booker is one of the listed people (SQ-09); the booker's email is taken from the logged-in account. | SQ-09, SQ-16 | Minor | Accepted (client, 2026-12-07) |
| IR-10 | REQ-S-11 | Comprehensibility | "also partly used hours" can be read in more than one way. | Use the client's wording: booked hours count in full, also after a cancellation or if the member leaves early. | Q-04, F-02 | Minor | Accepted (client, 2026-12-07) |
| IR-11 | REQ-S-21 | Completeness | The effect of a warning and who sees it are not defined. Example: staff warn Ali for leaving his bag on a seat; can Ali still book, and does he see the warning? | A warning is a record with date, reason and staff member. It has no automatic effect on bookings and is visible only to staff; the member is not informed in the system. | Q-10, F-03, REQ-S-26 (message box covers booking changes only) | Minor | Accepted (client, 2026-12-07) |
| IR-12 | DEV-04 | Consistency | DEV-04 and the working agreement (Section 4) say that pull request titles start with the Jira key, but the team keeps the title that GitHub creates from the branch name (for example "Kan 28 implement booking duration …"). | DEV-04: branch names and commit messages start with the Jira key; the pull request title is the one GitHub creates from the branch name. The working agreement is updated in the same way. | Working agreement Section 4, for example pull requests #12 and #15 | Minor | Accepted (client, 2026-12-07) |
| IR-13 | Section 1.4 | Traceability | The references list proposal v1.1; the current version is 1.2 (2026-12-05). | Refer to proposal v1.2. | `docs/01-proposal.md` header | Minor | Accepted (client, 2026-12-07) |
| IR-14 | REQ-S-12 | Validity | The requirement was accepted by the team, not by the client. | Keep it. Add Q-03 to its source: two simultaneous requests must not bypass the 3-hour daily limit that the client set. | Section 3.7 (REQ-C18), Q-03 | Minor | Accepted (client, 2026-12-07) |

### 4.3 Order of the booking checks (IR-01)

A booking request is checked in this order. The first failed check gives the reason code;
later checks are not run. Steps 2–4, 6 and 8–12 follow scenario S-01 (step 4); the other
steps are placed next to the related check.

| Step | Check | Reason code | Requirement |
|------|-------|-------------|-------------|
| 1 | Start and end time are given | `MISSING_TIME` | REQ-S-04 (IR-06) |
| 2 | Start and end are full hours | `NOT_FULL_HOUR` | REQ-S-04 |
| 3 | The booking lasts 1, 2 or 3 hours | `INVALID_DURATION` | REQ-S-05 |
| 4 | Inside the opening hours on one day | `OUTSIDE_OPENING_HOURS` | REQ-S-06 |
| 5 | The booking has not ended | `ENDED` | REQ-S-08 |
| 6 | Inside the booking window | `OUTSIDE_BOOKING_WINDOW` | REQ-S-07 |
| 7 | Group list valid (group rooms only) | `INVALID_GROUP_SIZE`, `INVALID_GROUP_MEMBER`, `DUPLICATE_GROUP_MEMBER`, `NOT_A_MEMBER` | REQ-S-14 |
| 8 | Daily limit of the booker and of every group member | `DAILY_LIMIT` | REQ-S-11 |
| 9 | Neither the booker nor a group member is blocked | `MEMBER_BLOCKED` | REQ-S-21 (IR-04) |
| 10 | Not a closed day | `CLOSED_DAY` | REQ-S-20 |
| 11 | The place is not closed for maintenance | `PLACE_CLOSED` | REQ-S-19 |
| 12 | No overlapping booking for the place | `OVERLAP` | REQ-S-09 |
| 13 | No overlapping booking of the booker or a group member | `MEMBER_OVERLAP` | REQ-S-13 |

The group list (step 7) is checked before the daily limit and the block, because both
checks need the list.

### 4.4 Review by the simulated client

The proposed resolutions are reviewed by the simulated client (Library Manager,
role-played by Serhat). IR-08 and IR-11 are open questions for the client; the other
resolutions follow existing client answers or are team proposals that the client confirms.

| Date | Participants | Findings reviewed | Client decision (simulated) |
|------|--------------|-------------------|-----------------------------|
| 2026-12-07 | Fevzi (reviewer), Serhat (simulated client) | IR-01 … IR-14 | All proposed resolutions accepted, including the client questions IR-08 (only Confirmed and Completed bookings are counted) and IR-11 (a warning is visible only to staff), the business rule IR-04 (a group booking with a blocked member is rejected), closures over several days (IR-03) and closing today (IR-07). |

All findings are accepted. The resolutions are applied in SRS v1.2 (KAN-20, 2026-12-07). They
complete or clarify requirements and change no baseline fact, so no change request is
recorded (`docs/08-change-and-risk-log.md`, Section 1.4). IR-12 changes a team rule; the
working agreement change is reviewed by all members in the KAN-20 pull request
(working agreement, Section 8).

### 4.5 Follow-up outside the SRS

- The KAN-28 code (`BookingTimeRules`) checks the duration before the full hours and
  rejects a booking over midnight with its own message. After IR-01 and IR-06 are
  accepted, the check order and the reason codes are aligned in the next item that changes
  the booking rules.
- Working agreement Section 4 is updated together with DEV-04 (IR-12, working agreement
  v1.2).

## 5. Weekly Client Feedback

| Date | Topic | Feedback (simulated) | Action |
|------|-------|----------------------|--------|
| 2026-12-06 | SRS v0.4, REQ-S-08 | A booking for an hour that has ended is rejected (`ENDED`): yes. | Confirmed; SRS v1.0 (KAN-32) |
| 2026-12-06 | SRS v0.4, REQ-S-24 | A booking whose end time has passed is shown as Completed: yes. | Confirmed; SRS v1.0 |
| 2026-12-06 | SRS v0.4, REQ-S-14 | Separate reasons for a duplicate group member and a non-member: yes. | Confirmed; SRS v1.0 |
| 2026-12-06 | SRS v0.4, REQ-S-11 | A group booking that brings another group member over the daily limit is rejected: yes. | Open point closed; SRS v1.0 |
| 2026-12-06 | SRS v0.4, REQ-S-13 | Being listed in another member's group booking counts as holding a booking: yes. | Open point closed; SRS v1.0 |
| 2026-12-06 | SRS v0.4, REQ-S-19 | A booking that starts inside a closed period and ends after it, with no free place: the part after the closure remains; the lost hours do not count (reverse of SQ-11). | Open point closed; SRS v1.0 |
| 2026-12-06 | SRS v0.4, REQ-S-20 | Bookings on a day entered as closed later are all cancelled automatically, the members are notified, and their hours do not count. | Open point closed; SRS v1.0. "Notified" clarified in the next row. |
| 2026-12-06 | SRS v0.4, notification | No email (too complex). Each member gets a small message box in the system; a message is sent whenever a booking of the member is changed or cancelled by someone else. Priority Should. | New REQ-U-12 and REQ-S-26; REQ-S-18 … REQ-S-20 refer to it; SRS v1.0 |
| 2026-12-06 | SRS v0.4, REQ-S-02 | The system does not need to check the priority of accessibility seats. | Confirmed; SRS v1.0 |
| 2026-12-06 | SRS v0.4, whole document | No other findings. | – |
| 2026-12-07 | Independent review IR-04 | A group booking whose list contains a blocked member is rejected: yes. | Accepted; SRS v1.2, REQ-S-21 |
| 2026-12-07 | Independent review IR-08 | The usage report counts only Confirmed and Completed bookings; a group booking counts once: yes. | Accepted; SRS v1.2, REQ-S-25 |
| 2026-12-07 | Independent review IR-11 | A warning has no automatic effect, is visible only to staff and creates no message for the member: yes. | Accepted; SRS v1.2, REQ-S-21 |
| 2026-12-07 | Independent review IR-03 | A maintenance closure may cover several days: yes. | Accepted; SRS v1.2, REQ-S-19 |
| 2026-12-07 | Independent review IR-07 | A past day cannot be entered as closed; if today is closed, a booking in use ends at once and its hours do not count: yes. | Accepted; SRS v1.2, REQ-S-20 |
| 2026-12-07 | Independent review, other findings | The other proposed resolutions (IR-01, IR-02, IR-05, IR-06, IR-09, IR-10, IR-12, IR-13, IR-14) were reviewed: accepted. | Accepted; SRS v1.2 |
| 2026-12-11 | SRS v1.5, NFR-01 | NFR-01 threshold accepted. | Accepted; SRS v1.5 (KAN-24, PR #20) |
| 2026-12-11 | SRS v1.5, NFR-02 | NFR-02 threshold accepted. | Accepted; SRS v1.5 (KAN-24, PR #20) |
| 2026-12-11 | SRS v1.5, NFR-03 | NFR-03 priority is not Must; it shall be Should. | Priority changed to Should, status Accepted; SRS v1.5 (KAN-24, PR #20) |
| 2026-12-11 | SRS v1.5, NFR-04 | NFR-04 threshold accepted. | Accepted; SRS v1.5 (KAN-24, PR #20) |
| 2026-12-11 | SRS v1.5, NFR-05 | NFR-05 threshold accepted. | Accepted; SRS v1.5 (KAN-24, PR #20) |
| 2026-12-11 | SRS v1.5, NFR-06 | NFR-06 threshold accepted. | Accepted; SRS v1.5 (KAN-24, PR #20) |
| 2026-12-12 | SRS v1.4, REQ-S-22 (D-06) | The booking window is checked before `ENDED` (steps 5 and 6 swapped); 09:00–11:00 at 10:20 is rejected with `ENDED`: yes (approval of PR #21). | Accepted; SRS v1.4 (KAN-29, PR #21) |
| 2026-12-13 | SRS v1.5, NFR-03 | NFR-03 threshold accepted as it is (3 of 3 participants, each in at most 2 minutes); the priority stays Should (approval of PR #20). | Accepted; SRS v1.5 (KAN-24, PR #20) |
| 2026-12-14 | Wireframes v0.7 (KAN-33, PR #22), UQ-10, start page | The list should come first; the floor view stays one click away. | List view 02d is the member start page (01 → 02d); wireframes v1.0 |
| 2026-12-14 | Wireframes v0.7 (KAN-33, PR #22), UQ-01, booked hours | A member should see the hours already booked on the chosen day ("1 of 3"): yes. | Line added to 02d, 02 and 11; computed in the browser from `GET /api/bookings/mine`, no SRS change; wireframes v1.0 |
| 2026-12-14 | Wireframes v0.7 (KAN-33, PR #22), UQ-11, quick booking | There will be no quick booking. Everyone can book the accessibility seats. | Quick booking and screen 02e removed (with UT-11); REQ-S-02 unchanged (accessibility seats are marked, priority is not checked); wireframes v1.0 |
| 2026-12-14 | Wireframes v0.7 (KAN-33, PR #22), UQ-03, rejected group member | The message shows only the reason, not the person: yes (team proposal accepted). | No change; FS-01 unchanged |
| 2026-12-14 | Wireframes v0.7 (KAN-33, PR #22), UQ-04, group bookings | A group booking appears in the lists of the other group members: yes. Any person of the group can cancel it. | CR-09; SRS v1.10 (REQ-U-04, REQ-U-05, REQ-S-15, REQ-S-24, REQ-S-26); screen 04; wireframes v1.0. The booker and the other group members get a message and the hours count for all (existing rules REQ-S-26 and Q-04) |
| 2026-12-14 | Wireframes v0.7 (KAN-33, PR #22), UQ-05, new messages | New messages are marked, with a number in the menu: yes. | CR-10; SRS v1.10 (REQ-U-12, REQ-S-26, Section 8.2); opening the message box marks the messages as read (team decision); screen 05; wireframes v1.0 |
| 2026-12-14 | Wireframes v0.7 (KAN-33, PR #22), UQ-06, staff cancels a group booking | One "hours count" choice for the whole group: yes (team proposal accepted). | No change; CR-08 unchanged |
| 2026-12-14 | Wireframes v0.7 (KAN-33, PR #22), UQ-02, affected bookings after a closure | Showing them in the list of all bookings (06) is enough (team proposal accepted). | No change; FS-02 unchanged |
| 2026-12-14 | Wireframes v0.7 (KAN-33, PR #22), UQ-07, end a closure early, remove a closed day | Not in this version (team proposal accepted). | No change; REQ-S-19 and REQ-S-20 unchanged |
| 2026-12-14 | Wireframes v0.7 (KAN-33, PR #22), UQ-12, colours | Not turquoise and lavender: use the blue colour option (option B of the colour samples). Add a dark mode. | Blue colour scheme; light / dark switch in the menu, choice kept in the browser (no API, not in the SRS); every wireframe also as a dark PNG; wireframes v1.0 |
| 2026-12-14 | Wireframes v0.7 (KAN-33, PR #22), all screens | The screens cover what members and staff need. | Accepted; wireframes v1.0 |
| 2026-12-18 | Change challenge (proposal Section 14), choice; meeting of the client with the team | Bookings need no staff approval, so challenge (2) is not introduced. The client chooses challenge (1): a member may make at most 2 bookings per day. | CR-11; SRS v1.24 (REQ-S-11, REQ-S-12, REQ-S-22, FS-01, DT-01); impact analysis in `docs/08-change-and-risk-log.md` Section 1.5; code in KAN-46 |
| 2026-12-18 | CR-11 details CD-01 … CD-08 (team proposals), same meeting | All accepted: the 3-hour limit stays; a booking the member cancelled counts; for a staff cancellation staff choose; a booking cancelled or ended through maintenance never counts; a booking trimmed through maintenance counts once; a group booking counts as one booking for every group member; a booking counts on the day of use; a relocated booking counts once; all place types together; the member sees only the reason ("You can make at most 2 bookings for this day"). | Accepted; SRS v1.24 (REQ-S-11); `docs/08-change-and-risk-log.md` Section 1.5 |
| 2026-12-20 | Floor plan view (screens 02, 02b, 02c), team proposal to leave it out of `v1.0.0` | Not accepted: members must be able to choose a place directly on the plans of the two floors and not have to search the list for it. | Not deferred (`docs/08-change-and-risk-log.md`, Section 3; KAN-63); agrees with UQ-10 (2026-12-14), no SRS change |
| 2026-12-23 | Client acceptance review (KAN-62): all ten steps of the scenario shown in the web client of the newest `main` of that day, without the fixes of KAN-73 (merged on 2026-12-24); meeting of the client with the team on Microsoft Teams | Accepted, without corrections. No finding; the deferred features were not discussed. | Recorded on 2026-12-30 in `docs/meetings/acceptance-review-plan.md` (KAN-74) |
