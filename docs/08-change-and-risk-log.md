# Change and Risk Log

Jira: KAN-15 · Created: 2026-12-03

This document holds the requirement change log and the risk register
(working agreement, Section 7). Client statements referred to here are simulated
(see `docs/04-client-reviews.md`, Section 1).

---

## 1. Requirement Change Log

### 1.1 Baseline

The first baseline is the state of 2026-12-02 before the client interview:

- Proposal v1.1 (`docs/01-proposal.md`): candidate requirements REQ-C1 … REQ-C3.
- Client profile v1.2 (`docs/04-client-reviews.md`, Section 1): booking rules BR-01 … BR-16.

Every later change to a fact or rule of this baseline is recorded below (client profile 1.14,
rule 5). Differences between the proposal's initial assumptions and the
client's facts are elicitation results, not changes; they are listed in
`docs/04-client-reviews.md`, Section 2.2. When the SRS baseline is created, it is added here.

- SRS v1.0 (`docs/02-srs.md`): user and system requirements, KAN-32.

### 1.2 How a change is recorded

1. The change gets the next ID (CR-xx) and the decision "Requested".
2. The team writes the affected requirements and the impact on documents, code and tests.
3. The client decides on scope and booking rules (profile 1.2); the team decides on
   development requirements. The decision is written with its date and source.
4. The implementation status is updated with the Jira item and the pull request.
5. If the change affects an implemented rule, the original criterion, the revised
   acceptance criteria and tests, the implementation change and the regression results
   are linked here. Tests replaced because the old behavior is no longer required are named.

- **Decision values:** Requested · Accepted · Rejected · Deferred
- **Implementation values:** Not started · In progress (KAN-x) · Done (PR) · Not needed

### 1.3 Changes

| ID | Date | Requester | Change | Reason | Affected requirements | Impact | Decision | Implementation status |
|----|------|-----------|--------|--------|-----------------------|--------|----------|-----------------------|
| CR-01 | 2026-12-02 | Library Manager (simulated), client interview Q-03 | Daily limit raised from 2 to 3 booked hours per member, across all place types | Client decision in the interview; no further reason stated | BR-05 → REQ-C6 | Documents only (profile 1.9, SRS); no code or tests yet | Accepted by the client, 2026-12-02 (Q-03) | Profile v1.2 kept as the baseline; the change applies through this log (decision: 2026-12-04); code not started |
| CR-02 | 2026-12-02 | Library Manager (simulated), Q-14 | Booking-rate exception (more than the daily limit when the booking rate is below 75 %) removed from the first version | Client decision in the interview; no further reason stated | BR-06; OT-07 no longer needed | Removes one rule from the MVP; no code or tests yet | Accepted by the client, 2026-12-02 (Q-14) | Profile v1.2 kept as the baseline; the change applies through this log (decision: 2026-12-04); not needed in code |
| CR-03 | 2026-12-02 | Library Manager (simulated), Q-11 | Group room booking: the number of people must equal the room capacity (before: cannot exceed it) | Settles OT-04 (minimum group size) | BR-09 → REQ-C12 | Stricter validation for group bookings; conflicts with relocation into a larger room (SF-04, risk R-07) | Accepted by the client, 2026-12-02 (Q-11) | Profile v1.2 kept as the baseline; the change applies through this log (decision: 2026-12-04); code not started |
| CR-04 | 2026-12-02 | Library Manager (simulated), Q-07, Q-08 | Planned and emergency maintenance follow the same rule: each affected booking moves to a free place of the same type (group rooms: same or larger capacity) for the same hours, otherwise it is cancelled | Settles OT-02 (no free place of the same type) | BR-12, BR-13 → REQ-C9 | Adds relocation logic that the proposal did not include (F-04); open questions SQ-11 … SQ-14 | Accepted by the client, 2026-12-02 (Q-07, Q-08) | Profile v1.2 kept as the baseline; the change applies through this log (decision: 2026-12-04); code not started |
| CR-05 | 2026-12-02 | Library Manager (simulated), Q-15, Q-16 | Usage report reduced to the number of bookings per day and per place type, without no-shows; it is the feature that can wait | Client decision in the interview; no further reason stated | BR-16, profile 1.11 and 1.12 → REQ-C15 (Could) | Smaller report; lowest priority (F-06) | Accepted by the client, 2026-12-02 (Q-15, Q-16) | Profile v1.2 kept as the baseline; the change applies through this log (decision: 2026-12-04); code not started |
| CR-06 | 2026-12-03 | Team (found in the KAN-15 review) | Priorities of warn and block and of closed days: profile 1.11 lists "Staff warn and block members (BR-15)" under Should have, but REQ-C11 (Section 2.6) is Must; closed days (REQ-C13, Q-13) are not listed in profile 1.11 | The client set the priorities in the interview: asked which features can wait, the client named only the usage report (Q-16). All other features, including warn and block and closed days, stay Must; the client decides the MVP scope (profile 1.2) | BR-15, profile 1.11 → REQ-C11, REQ-C13 | Warn, block and unblock are in the MVP and a booking request must reject a blocked member (S-01 E6); staff enter closed days and no booking is possible on them. No code or tests yet | Accepted by the client, 2026-12-02 (Q-16: only the usage report can wait) | Profile v1.2 kept as the baseline; the change applies through this log (decision: 2026-12-04); code not started |
| CR-07 | 2026-12-05 | Library Manager (simulated), scenario review SQ-12 | Maintenance relocation of a group room booking: only to a free room with the same capacity (before: the same or a larger capacity); otherwise the booking is cancelled | Resolves the conflict between REQ-C9 and REQ-C12 (SF-04): in a larger room "people = capacity" would not hold. Team proposal, accepted by the client | Q-07, BR-13, CR-04 → REQ-C9; REQ-C12 unchanged | Simpler relocation (one capacity); S-05 updated (X → G-06, Y cancelled). No code or tests yet | Accepted by the client, 2026-12-05 (SQ-12) | Code not started |
| CR-08 | 2026-12-05 | Library Manager (simulated), SQ-07, SQ-11, SQ-13 | Exceptions to "cancelled hours count toward the daily limit" (Q-04): hours lost through maintenance (no free place, or closure of a booking in use) never count; for other cancellations by staff (for example a no-show), staff decide in each case whether the hours count | Hours lost through maintenance are not the member's fault; staff judge the other cases | Q-04, BR-05, BR-14 → REQ-C6, REQ-C9, REQ-C10 | The daily-limit calculation must know why a booking was cancelled; the staff cancel function needs a "counts toward the limit" choice. No code or tests yet | Accepted by the client, 2026-12-05 (SQ-07, SQ-11, SQ-13) | Code not started |
| CR-09 | 2026-12-14 | Library Manager (simulated), client review of the wireframes (UQ-04) | Any member listed in a group booking may cancel it, and the group booking appears in the booking list of every listed member (before: only the booker or staff may cancel, and the list shows only the member's own bookings) | Group hours count toward the daily limit of every group member (KAN-22 session, 2026-12-05); a member of the group who learns that the group cannot come should be able to free the room | BR-11, REQ-C3 → REQ-U-04, REQ-U-05, REQ-S-15, REQ-S-24, REQ-S-26 | The cancel check and the booking list also look at the group members; the booker and the other group members get a message (REQ-S-26) and the hours count for all of them (Q-04). Screen 04 shows the group booking with Cancel. Cancellation is not implemented yet, so no code or tests change | Accepted by the client, 2026-12-14 (UQ-04) | SRS v1.10, wireframes v1.0 (KAN-33); code not started |
| CR-10 | 2026-12-14 | Library Manager (simulated), client review of the wireframes (UQ-05); marking as read: team decision | New messages are marked, and the menu shows the number of new messages (client request). Opening the message box marks all messages as read (team decision, 2026-12-14; the client did not say when a message counts as read, see `docs/04-client-reviews.md`, Section 5) | Members should notice at once that one of their bookings was changed | REQ-U-12 → REQ-S-26; SRS 8.2 | A message gets a read state; new endpoint `GET /api/messages/mine/unread-count`; `GET /api/messages/mine` marks the messages as read. The message box is not implemented yet, so no code or tests change | Marking and count accepted by the client, 2026-12-14 (UQ-05); marking as read on opening decided by the team, 2026-12-14 | SRS v1.10, wireframes v1.0 (KAN-33); code not started |
| CR-11 | 2026-12-18 | Library Manager (simulated, role-played by Serhat), meeting of the client with the team on 2026-12-18: change challenge (1) of the proposal (Section 14) | A member may hold at most 2 counted bookings per day of use, across all place types, in addition to the 3-hour limit; a third booking is rejected with the new reason code `DAILY_BOOKING_COUNT`. Before: only the 3-hour limit (REQ-S-11), so for example 09:00–10:00, 12:00–13:00 and 15:00–16:00 could be booked on one day | Client decision in the meeting. The client rejected challenge (2) (no staff approval of bookings) and chose (1); the counting details are team proposals that the client accepted in the same meeting (Section 1.5) | REQ-S-11 (version 3), REQ-S-12 (version 2), REQ-S-22 (version 4), FS-01, DT-01 (C11a, R11a) | Rule already in the code: the daily limit of KAN-36 (`BookingServiceImpl.ensureWithinDailyLimit`, extended to group members in KAN-40) counts only hours. Old and new criteria, tests and code: Section 1.5 | Accepted by the client, 2026-12-18 (meeting) | Implemented: SRS v1.24 (KAN-42), code and tests in KAN-46 (Red / Green / Refactor `99a440d` / `778ed54`, `e06561c` / `b527795` / `33c5ad9`, `2afef8b` / `9c217ba`; web client `0364762`), SRS v1.30; regression results in Section 1.5 |

### 1.4 Notes

- CR-01 … CR-10 happened before the affected rules were implemented (CR-09 and CR-10 change
  cancellation and the message box, which are later items). CR-11 is the change that
  affects an existing implemented rule, as the course guide asks: the daily limit of KAN-36
  counts only hours, and CR-11 adds a limit on the number of bookings.
- The proposal (Section 14) plans two change challenges: (1) at most two reservations per
  member per day, (2) an approval step (state Requested) for one room category. In the
  meeting of 2026-12-18 the client rejected (2) and chose (1) (CR-11). An earlier version of
  this log (KAN-42, 2026-12-16) said that the client had chosen (2) in a session on
  2026-12-16; that session did not take place, and the text was corrected after the review of
  pull request #34.
- Client profile 1.14 (rule 5) and interview finding F-08 said that the profile would get
  a new version after the interview. On 2026-12-04 the team decided to keep profile v1.2
  as the baseline: Section 1 of `docs/04-client-reviews.md` is not changed, and the rules
  that changed in the interview and in the scenario review apply through this log
  (CR-01 … CR-08). Where the profile and this log differ, this log and the client answers
  (Sections 2 and 3.8) apply. New facts that do not change a profile rule are listed in
  profile Section 1.15.
- Assumption A-04 (group members do not need their own accounts) was replaced on 2026-12-05
  by the client's answer to SQ-16: every group member must be a registered library member
  (OT-05 decided; `docs/04-client-reviews.md`, Section 1.15; SRS REQ-S-14). A-04 was not
  part of the baseline (Section 1.1), so this is not a CR.
- The independent review of SRS v1.0 (KAN-20, `docs/04-client-reviews.md`, Section 4)
  found 14 gaps (IR-01 … IR-14). The client accepted all resolutions on 2026-12-07. They
  complete or clarify requirements and change no fact or rule of the baseline, so they are
  not CRs; they are applied in SRS v1.2.

---

### 1.5 CR-11 impact analysis: at most 2 bookings per day

**Choice, date and how it was given.** On 2026-12-18 the team met the client (Library
Manager, simulated, role-played by Serhat). The client said that bookings need no staff
approval, so challenge (2) is not introduced, and chose challenge (1) of the proposal
(Section 14): a member may make at most 2 bookings per day. The team proposed how the
bookings are counted (CD-01 … CD-08 below); the client accepted all proposals in the same
meeting. The answers are recorded in Section 5 of `docs/04-client-reviews.md`. The
implementation follows in KAN-46.

**Details decided in the meeting** (team proposals, accepted by the client on 2026-12-18):

| ID | Question | Decision | Follows |
|----|----------|----------|---------|
| CD-01 | Does the 3-hour limit stay? | Yes. Both limits apply: at most 3 hours and at most 2 bookings per day | REQ-S-11 |
| CD-02 | Does a booking the member cancelled count? | Yes, as its hours do; otherwise a member could book and cancel again and again | Q-04 |
| CD-03 | Does a booking cancelled by staff count? | Staff choose each time, with the same choice as for the hours. A booking cancelled or ended through maintenance never counts; a booking trimmed through maintenance counts once | SQ-07, SQ-11, CR-08 |
| CD-04 | How does a group booking count? | As one booking for every group member | SQ-15 |
| CD-05 | On which day does a booking count? | On the day the place is used, not the day the booking is made | SQ-02 |
| CD-06 | Does a relocated booking count again? | No. It stays the same booking and counts once | REQ-S-19 |
| CD-07 | Which place types? | All: seats, individual rooms and group rooms together, at most 2 bookings a day | Q-02 |
| CD-08 | What does the member see? | The reason only, for example "You can make at most 2 bookings for this day"; no other place or time is suggested | SQ-04 |

Team decision (not asked, because it changes no outcome for the member): when a request
breaks both limits, the hour limit is checked first and the reason is `DAILY_LIMIT`.

**Old and new acceptance criteria.**

| Requirement | Before (SRS v1.23) | After (SRS v1.24, requirement version raised by one) |
|-------------|--------------------|------------------------------------------|
| REQ-S-11 Daily limit | Counted hours above 3 on the day of use are rejected with `DAILY_LIMIT`; there is no limit on the number of bookings | As before, and a third counted booking on the day of use is rejected with `DAILY_BOOKING_COUNT` (counting as in CD-02 … CD-07). Example: with 09:00–10:00 and 12:00–13:00 booked, 15:00–16:00 is rejected |
| REQ-S-12 Simultaneous requests of one member | Two concurrent 1-hour requests of a member with 2 hours booked: at most one succeeds | Also: two concurrent requests of a member with 1 booking: at most one succeeds, the other is rejected with `DAILY_BOOKING_COUNT` |
| REQ-S-22 Rejection reason | Step 8 gives `DAILY_LIMIT` | Step 8 gives `DAILY_LIMIT`, then `DAILY_BOOKING_COUNT` |

**Affected requirements.** Revised in SRS v1.24: REQ-S-11, REQ-S-12 and REQ-S-22 (version
raised by one, source CR-11), FS-01 (post-condition, side effects, error outcomes) and DT-01
(new condition C11a and column R11a; the other columns keep their numbers). Not changed:
REQ-S-15, REQ-S-18 (staff already choose whether a cancelled booking counts; the choice now
covers the booking as well as its hours), REQ-S-19, REQ-S-20, REQ-S-24 and REQ-S-25 (the usage
report already counts bookings). The state diagram (`docs/03-uml.md`, Section 4) does not
change, because no new booking state is needed.

**Affected tests** (all in `lms-back/src/test/java/net/softwareengineering/lms_back`). No
existing test gives a member a third booking on one day, so all of them stay valid:

| Test | Effect |
|------|--------|
| `service/MemberBookingRulesIntegrationTest` | Stays: every test gives the member at most 2 bookings on one day. New tests (KAN-46): third booking rejected with `DAILY_BOOKING_COUNT`; cancelled booking counts; staff cancellation counts or not as staff chose; maintenance never counts; booking counts on the day of use; `DAILY_LIMIT` comes before `DAILY_BOOKING_COUNT` |
| `service/GroupBookingIntegrationTest` | Stays: a group member has at most one group booking and one other booking on a day. New test: a group booking is rejected with `DAILY_BOOKING_COUNT` if one group member already has 2 bookings |
| `service/MemberDailyLimitConcurrencyIntegrationTest` | Stays: the member has 1 booking (2 hours) and sends two 1-hour requests; the second one still breaks the hour limit first (`DAILY_LIMIT`). New test: two concurrent requests of a member with 1 booking and enough hours, exactly one succeeds |
| `service/BookingServiceIntegrationTest`, `service/BookingConcurrencyIntegrationTest`, `controller/BookingControllerIntegrationTest`, `controller/FreePlaceSearchIntegrationTest` | Not affected: each member has at most 2 bookings on a day |
| `service/BookingCancellationIntegrationTest` (KAN-41, KAN-47), `controller/BookingCancellationApiIntegrationTest` (KAN-41) | Not affected: through the booking service each member gets at most 2 bookings on one day; the other bookings are stored directly |
| `controller/MyBookingsApiIntegrationTest` (KAN-41) | Not affected: its bookings are stored directly in the repository, so the booking checks do not run |
| `controller/StaffBookingsApiIntegrationTest` (KAN-47), `controller/ClosedDaysApiIntegrationTest` (KAN-57), `controller/FreePlaceSearchIntegrationTest#noPlaceIsListedOnAClosedDay` (KAN-57) | Not affected: their bookings are stored directly in the repository, or no booking is made |
| `service/ClosedDayBookingRulesIntegrationTest` (KAN-57) | Not affected: through the booking service a member gets at most 2 bookings on one day; `dailyLimitComesBeforeClosedDay` still expects `DAILY_LIMIT` (hours first) |
| `nfr/PerformanceNfrIntegrationTest` | Not affected: every booked member holds one booking a day, and every measured request is sent by a different member |
| `rules/BookingTimeRulesTest`, `rules/GroupMemberRulesTest` | Not affected (no stored bookings) |

**Affected code** (`lms-back/src/main/java/net/softwareengineering/lms_back` and `lms-front`):

| File | Effect |
|------|--------|
| `service/impl/BookingServiceImpl.java` | `ensureWithinDailyLimit` also counts the bookings of every participant on the day of use, after the hours; above 2 the request is rejected with `DAILY_BOOKING_COUNT` |
| `entity/Booking.java` | `countsTowardLimit` already decides whether a cancelled booking counts; the same value decides whether it counts as a booking. A booking trimmed through maintenance stays Confirmed, so it counts once without a new field (CD-03, SQ-11) |
| `exception/DailyLimitException.java` or a new exception | Carries the reason `DAILY_BOOKING_COUNT` |
| `repository/BookingRepository.java` | `findByMemberStartingBetween` already returns the bookings of a member on a day; no new query is needed |
| `exception/BookingRejectionReason.java` | New code `DAILY_BOOKING_COUNT` |
| `lms-front/src/api/rejectionMessages.js` | Text for `DAILY_BOOKING_COUNT`: "You can make at most 2 bookings for this day" |
| `lms-front/src/pages/SearchPage.jsx`, `lms-front/src/utils/format.js` | Since KAN-41 the search page shows "Your booked hours on <day>: n of 3" (UQ-01, `countedHoursOnDay`, `DAILY_LIMIT_HOURS`). It also shows the counted bookings of the day, for example "1 of 2 bookings", so that a member who still has hours left sees why a third booking is rejected; the count follows the same rules as REQ-S-11 |

**Regression plan (KAN-46).** Before the change, all tests pass. The new tests for the
booking limit are written first and fail (Red), then the code is changed (Green). At the end,
all old tests pass without change, which shows that the hour limit, the group rules and the
other booking rules behave as before.

**Regression results (KAN-46, 2026-12-19, local runs).** Cycles and commits:
`docs/06-tdd-defect-log.md`, section KAN-46.

| Run | Tests run | Failed | Meaning |
|-----|-----------|--------|---------|
| `main` before the change (`f90c8b2`) | 264 | 0 | Starting point |
| First new tests, old code (`99a440d`) | 281 | 20 | Only the 20 new tests fail; all old tests pass |
| End of the code change (`9c217ba`) | 291 | 0 | All old and new tests pass |
| End of the item, with the 3 NFR tests | 294 | 0 | 264 old and 30 new tests; coverage check met |
| After merging `main` (`2427b49`: KAN-49, KAN-50, KAN-58), with the 3 NFR tests | 321 | 0 | The 27 tests that came with `main` pass too |

The second and third run leave out the 3 tests of `PerformanceNfrIntegrationTest` (261 old
tests), see the finding in `docs/06-tdd-defect-log.md`.

- **Changed or replaced tests:** none. No line of an existing test was changed or removed,
  because no old behaviour is dropped: the 3-hour limit stays, and no old test gave a member a
  third booking on one day (table above).
- **New tests:** 17 test methods (30 runs with parameters and repetitions) in
  `MemberBookingRulesIntegrationTest` (9), `GroupBookingIntegrationTest` (3),
  `MaintenanceClosureIntegrationTest` (3), `MemberDailyLimitConcurrencyIntegrationTest` (1) and
  `BookingControllerIntegrationTest` (1).
- **Difference from the affected code above:** `ensureWithinDailyLimit` now checks all
  participants together, first the hours and then the number of bookings. With one check per
  person, a group request that broke both limits for different people got
  `DAILY_BOOKING_COUNT` instead of `DAILY_LIMIT` (Cycle 3).
- **Existing database:** no new table or column; bookings stored before the change are
  counted by the same rules, so no reset is needed.

---
## 2. Risk Register

Likelihood and impact use the scale of the proposal: Low, Medium, High.

**Status values:** Open · Closed (reason and date) · Occurred (see the related item)

| ID | Risk | Likelihood | Impact | Owner | Mitigation | Status | Identified | Related | Last reviewed |
|----|------|------------|--------|-------|------------|--------|------------|---------|---------------|
| R-01 | Two simultaneous requests create a double booking | Medium | High | Hasan | Overlap check and insert run in one transaction; every transaction starts as `IMMEDIATE` and waits up to 10 s for the SQLite write lock, so competing requests run one after another and the later ones are rejected with `OVERLAP` (decision AD-07 in `docs/03-uml.md`, KAN-31; without it the later requests failed with `SQLITE_BUSY`, defect D-10); the multi-threaded integration test `BookingConcurrencyIntegrationTest` (5 simultaneous requests, repeated 10 times) verifies that exactly one booking is created. The two settings in both `application.properties` files must not be removed. D-18: under load a lock timeout could leave a booking stored although the member got an error, and the next requests on that connection ran without a transaction. Fixed in KAN-73 (2026-12-23): one pooled connection, so requests wait in order; a connection that got `SQLITE_BUSY` is closed and replaced (`SqliteBusyConnectionEviction`); `BookingAfterLockTimeoutIntegrationTest` checks that no booking is stored with an error answer (`docs/06-tdd-defect-log.md`, KAN-73) | Open | Proposal v1.1 | REQ-C1, REQ-C17, REQ-C18, S-02 E7, S-02 E8, S-05 E4, SQ-05, D-18 | 2026-12-23 |
| R-02 | Team is new to Spring Boot, TDD or Docker; early work is slow | Low | Medium | Taşkın | Backend and frontend skeletons and CI are done (KAN-10, KAN-11, KAN-13); small first TDD cycles (KAN-28 … KAN-31), at most one TDD item per member; knowledge-sharing in weekly meetings. By week 4 every member had finished at least one TDD item; CI, Docker Compose and the release images run (KAN-43, KAN-45, KAN-55) | Closed (the team works with Spring Boot, TDD and Docker, 2026-12-20) | Proposal v1.1 | – | 2026-12-20 |
| R-03 | Scope grows beyond the MVP | High | High | Ömer | Deferred feature list; scope changes only through backlog and change log; requirements are prioritized as Must, Could and Won't (meeting 2026-12-04, decision 6), and the usage report is the feature that can wait (CR-05, CR-06). The client did not accept the deferral of the floor plans (2026-12-20, Section 3). Requirement change CR-11 was decided on 2026-12-18 and implemented in week 4 (KAN-46). The usage report (KAN-50) and the message box (KAN-52) are done | Open | Proposal v1.1 | CR-01 … CR-08, IR-05, CR-09 … CR-11 | 2026-12-20 |
| R-04 | Requirements are ambiguous because the client is simulated | Low | Medium | Ömer | Two elicitation techniques; Given–When–Then criteria; independent review of SRS v1.0 done (KAN-20, 2026-12-07: 14 findings, all accepted by the client, applied in SRS v1.2). The open points of CR-11 were settled with the client in the meeting of 2026-12-18 (CD-01 … CD-08, `docs/04-client-reviews.md`, Section 5); the acceptance scenarios run as automated tests (KAN-59) | Closed (no open question to the client, 2026-12-20) | Proposal v1.1 | SQ-01 … SQ-16, R-07, IR-01 … IR-14, CR-11 | 2026-12-20 |
| R-05 | Members' schedules conflict; reviews and merges wait too long | Medium | Medium | Fevzi | WIP limits; check Review before pulling new work; blocked policy; pull request template with a self-review list (meeting 2026-12-04, decision 2); any member may review any pull request (decision 9); weekly flow metrics in `docs/05-process-metrics.md`. Average cycle time: 1.42 days in week 1 (9 items done), 0.90 days in week 2 (8 items), 1.39 days in week 3 (22 items, KAN-70); in week 3 most pull requests were merged on the day of their last commit. The last two weeks include the holidays, so the risk stays open | Open | Proposal v1.1 | `docs/05-process-metrics.md` week 1, weeks 2 and 3 | 2026-12-20 |
| R-06 | Simulated client answers are inconsistent or change without a record, because the role-player is also a developer | Low | Medium | Serhat | Fixed client brief kept in the repository; every client answer recorded in `docs/04-client-reviews.md`; changes to agreed rules only through the change log; profile v1.2 is kept as the baseline and changed rules apply through this log (Section 1.4). Every client decision is recorded in `docs/04-client-reviews.md`, Section 5, and, when it changes a rule, as a CR in this log (CR-09 … CR-11; meeting of 2026-12-18; floor plan answer of 2026-12-20) | Open | Proposal v1.1 | CR-01 … CR-08, CR-09 … CR-11 | 2026-12-20 |
| R-07 | Rules are implemented before the open client questions are answered (SQ-01 … SQ-16, OT-03, OT-05, OT-09), so code and tests follow guesses. Known conflict: moving a group to a larger room (REQ-C9) breaks "people = capacity" (REQ-C12) (SF-04) | Medium | Medium | Taşkın | SQ-01 … SQ-16 were answered in the client session on 2026-12-05 (`docs/04-client-reviews.md`, Section 3.8); SF-04 was resolved by SQ-12 (CR-07) | Closed (all questions answered and SF-04 resolved in the client session, 2026-12-05) | 2026-12-03, KAN-19 review | CR-03, CR-04, CR-07, CR-08, SF-04 | 2026-12-05 |

### 2.1 Risk reviews at checkpoints

The highest risks are reviewed in each weekly meeting (proposal, Section 9). At each
checkpoint the owners update likelihood, impact, mitigation and status in the register,
set "Last reviewed", and the review is recorded below with the meeting note.

| Checkpoint | Week | Review date | Meeting note | Risks reviewed | Changes to the register |
|------------|------|-------------|--------------|----------------|-------------------------|
| Project launch and initial requirements | 1 | 2026-12-05 (one day after week 1 ended) | None; agreed by all members in the KAN-22 pull request | R-01 … R-07; highest: R-03, R-05, R-01 | R-02 likelihood High → Medium (skeletons and CI done); R-03 likelihood Medium → High, reviewed with its owner (scope grew from 6 rooms to 324 places and 10 Must requirements); R-05 mitigation adds the pull request template and review by any member (week 1: 6 of 9 items returned from Review); R-06 mitigation adds the profile baseline decision; R-07 closed after the client session (SQ-01 … SQ-16 answered, SF-04 resolved by SQ-12, CR-07); "Last reviewed" set for all risks |
| First tested increment and requirements baseline | 2 | Not held | None | None | None. Only R-04 (2026-12-07, KAN-20) was updated, in its own item |
| Integrated progress review | 3 | Not held | None. The meeting with the client on 2026-12-18 was about CR-11, not about risks | None | None. Only R-01 (2026-12-14, KAN-31) was updated, in its own item |
| Second increment and change review | 4 | Not held separately | See Release preparation | – | – |
| Release preparation | 5 | 2026-12-20 (held early, in week 4) | None; values confirmed by the owners in the KAN-63 pull request | R-01 … R-06; highest: R-01, R-03 | R-01: D-18 added, values unchanged; R-02 likelihood Medium → Low, closed; R-03: floor plans and CR-11 added, values unchanged; R-04 likelihood Medium → Low, closed; R-05 likelihood High → Medium; R-06 likelihood Medium → Low; "Last reviewed" set for R-01 … R-06 |
| Final delivery | 6 | Not held separately | None | – | None. The review of 2026-12-20 (Release preparation) is the last one; R-01 was updated on 2026-12-23 in KAN-73 |

---

## 3. Deferred Features

Features that are not in the first version. "Not now" is the client's word in the client profile (`docs/04-client-reviews.md`, Section 1.11). The client is simulated.

| Feature | Reason | Effect for the users | Client's answer |
|---------|--------|----------------------|-----------------|
| Integration with external calendars | Deferred from the start (`docs/01-proposal.md`, Section 6) | Members enter a booking in their own calendar themselves | Not now (profile 1.11) |
| Recurring bookings | Deferred from the start (proposal, Section 6); the daily limits and the 14-day window would need new rules | A weekly booking is made one by one | Not now (profile 1.11) |
| Email or SMS notifications and reminders | Deferred from the start (proposal, Section 6); the message box (REQ-U-12) covers changes made by someone else | Members learn about a change only when they open the web client; there are no reminders | Not now (profile 1.11) |
| Automatic no-show detection | Not in the first version (profile 1.11) | Staff cancel the booking of a member who does not come and choose whether its hours count (REQ-S-18) | Not now (profile 1.11) |
| Ending a closure early, removing a closed day (UQ-07) | Team proposal in the review of the wireframes | A place or day stays closed until the end that was entered; staff must check the date and the hours before they confirm | Accepted: not in this version (2026-12-14, `docs/04-client-reviews.md`, Section 5) |

**Floor plans (screens 02, 02b, 02c): not deferred.** The client did not accept the deferral
(2026-12-20) and asked to choose a place directly on the plans of the two floors. This agrees with the
answer to UQ-10 (2026-12-14: "the floor view stays one click away"), so it is no requirement change.
State on 2026-12-20: not built yet; the button "Floor plan" was shown but not active.
State on 2026-12-23: built in KAN-72. Members switch from the list to the floor view (02), open
the plan of a floor (02b, 02c) and book a free place from it; closed places are shown like booked
places, because the member API does not tell them apart (`docs/10-ui-design.md` Section 9).

**KAN-50 (usage report) and KAN-52 (message box): not deferred.** Both are Done.

The defects deferred on 2026-12-20 (D-17, D-18, D-20) are fixed in KAN-73 (`docs/06-tdd-defect-log.md`, sections KAN-63 and KAN-73); no defect is deferred.

---

## 4. Document History

| Date | Change | Jira |
|------|--------|------|
| 2026-12-03 | Initial log: baseline, CR-01 … CR-06, risks R-01 … R-07, checkpoint review table | KAN-15 |
| 2026-12-05 | CR-01 … CR-05 implementation status (profile v1.2 kept as the baseline); CR-06 accepted (Q-16) and extended to REQ-C13; note in Section 1.4 | KAN-22 |
| 2026-12-05 | CR-07 (SQ-12) and CR-08 (SQ-07, SQ-11, SQ-13); R-07 closed after the client session | KAN-22 |
| 2026-12-05 | Week 1 risk review: R-02 and R-03 likelihood changed; mitigations of R-02, R-03, R-05, R-06 and R-07 updated; "Last reviewed" set; Section 2.1 week 1 row | KAN-22 |
| 2026-12-05 | Note in Section 1.4: assumption A-04 replaced by SQ-16 | KAN-32 |
| 2026-12-07 | R-04 mitigation and "Last reviewed" after the independent review; IR-05 added to R-03 "Related"; note in Section 1.4 | KAN-20 |
| 2026-12-14 | R-01 mitigation implemented and verified: `IMMEDIATE` transactions (AD-07) and a multi-threaded integration test; "Last reviewed" set | KAN-31 |
| 2026-12-14 | CR-09 (group members may cancel a group booking, UQ-04) and CR-10 (new messages marked, UQ-05) from the client review of the wireframes; note in Section 1.4 | KAN-33 |
| 2026-12-16 | CR-11 (approval step for individual room bookings, change challenge 2) with impact analysis in the new Section 1.5; notes in Section 1.4 updated | KAN-42 |
| 2026-12-18 | CR-11 rewritten after the meeting with the client on 2026-12-18: the client rejected challenge (2) and chose (1), at most 2 bookings per day; details CD-01 … CD-08 accepted; Sections 1.3, 1.4 and 1.5 corrected (no client session took place on 2026-12-16) | KAN-42 |
| 2026-12-18 | CR-11 refers to SRS v1.24 (v1.20 is KAN-41, v1.21 is KAN-47, v1.22 is KAN-57, v1.23 is KAN-56); tests of KAN-41 added to the affected tests of Section 1.5 | KAN-42 |
| 2026-12-18 | CD-03 corrected to the client's answer in the meeting of 2026-12-18: a booking trimmed through maintenance counts once, only a booking cancelled or ended through maintenance does not count (SQ-11); `entity/Booking.java` needs no mark for trimmed bookings, so KAN-46 does not depend on KAN-48; search page (`SearchPage.jsx`, `format.js`) added to the affected code | KAN-42 |
| 2026-12-19 | Main merged (KAN-47 is SRS v1.21, KAN-57 v1.22, KAN-56 v1.23): CR-11 is now SRS v1.24 (CR-11 row, Section 1.5 table header and affected requirements; before the change: v1.23); tests of KAN-47 and KAN-57 added to the affected tests of Section 1.5, none affected | KAN-42 |
| 2026-12-19 | CR-11 implemented: implementation status with the commits; regression results in Section 1.5 | KAN-46 |
| 2026-12-20 | Risk review of the release preparation (R-01 … R-06; R-02 and R-04 closed); Section 2.1: weeks 2 and 3 marked as not held; new Section 3 with the deferred features and the answer of the client on the floor plans (Document History is now Section 4) | KAN-63 |
| 2026-12-23 | Section 3: state of the floor plans (built) | KAN-72 |
| 2026-12-23 | R-01: D-18 fixed (mitigation and "Last reviewed"; likelihood and impact unchanged); Section 3: no defect deferred any more | KAN-73 |
