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
| CR-11 | 2026-12-16 | Library Manager (simulated), change challenge (2) of the proposal (Section 14), chosen in the weekly client session | Bookings of individual rooms need approval: a request creates a booking in state Requested; a staff member approves it (Confirmed) or rejects it (Cancelled, the hours do not count). Seats and group rooms are unchanged. Before: every accepted booking is Confirmed at once (REQ-U-02, FS-01) | Staff want to control who uses the individual rooms. The change is planned in the proposal from the start and chosen by the client; it was not made up for the report | REQ-U-02, REQ-S-03, REQ-S-09, REQ-S-11 (revised in SRS v1.17); REQ-S-10, REQ-S-13, REQ-S-15, REQ-S-24, REQ-S-26 and the staff overview REQ-U-06 (revised in KAN-46); FS-01, DT-01, Section 8.2 | Rule already in the code: `POST /api/bookings` stores every accepted booking as Confirmed (KAN-35) and the overlap check (KAN-30, KAN-31) and the free place search (KAN-38) look only at Confirmed. Old and new criteria, tests and code: Section 1.5 | Accepted by the client, 2026-12-16 (client session, change challenge 2); details marked as open points in Section 1.5 are team proposals for the next client session | SRS v1.17 (this item, KAN-42); code and regression tests planned in KAN-46 |

### 1.4 Notes

- CR-01 … CR-10 happened before the affected rules were implemented (CR-09 and CR-10 change
  cancellation and the message box, which are later items). CR-11 is the change that
  affects an existing implemented rule, as the course guide asks: the booking creation of
  KAN-35 stores every accepted booking as Confirmed, and CR-11 changes this for individual
  rooms.
- The proposal (Section 14) plans two change challenges: (1) at most two reservations per
  member per day, (2) an approval step (state Requested) for one room category. The client
  chose (2) on 2026-12-16 (CR-11). Challenge (1) is not introduced. It would have changed
  the daily limit (REQ-S-11), which is not in the code yet (KAN-36), so it would not have
  changed an implemented rule.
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

### 1.5 CR-11 impact analysis: approval of individual room bookings

**Choice, date and reason.** In the weekly client session of 2026-12-16 the Library Manager
(simulated) chose change challenge (2) of the proposal (Section 14) for the individual rooms
I-01 … I-20, because staff want to control who uses them. The change was planned in the
proposal from the start; it is not made up for the report. The implementation follows in
KAN-46.

**Details decided with the change and details still open.** The client decided that an
individual room booking is a request until staff approve it. The following details are team
proposals; they are put to the client in the next session and written down in Section 5 of
`docs/04-client-reviews.md`:

| ID | Question | Proposal | Status |
|----|----------|----------|--------|
| CQ-01 | Does a Requested booking hold the room? | Yes. It blocks the room like a Confirmed booking (overlap check, free place search), otherwise two members can request the same hours and staff must choose | Proposal |
| CQ-02 | Do Requested hours count toward the daily limit? | Yes, for the booker, so that a member cannot request more than 3 hours a day. A rejected request does not count (like hours lost through maintenance) | Proposal |
| CQ-03 | What happens when a request is not decided before the start? | The request is rejected at the start of the booked hour and the member gets a message | Proposal |
| CQ-04 | May the member cancel a Requested booking? | Yes, with the rules of REQ-S-15. Whether the hours of a cancelled request count (REQ-S-11 counts the hours of every booking the member cancelled) is decided with the client; the answer makes CQ-04 and REQ-S-11 consistent | Open |
| CQ-05 | What happens to a Requested booking when staff cancel it (REQ-S-18)? | Staff may cancel it like a Confirmed booking, with the same "hours count" choice; the member gets a message (REQ-S-26) | Proposal |
| CQ-06 | What happens to a Requested booking when a maintenance closure covers it (REQ-S-19)? | It is not relocated (it is not approved yet): it is rejected, the hours do not count, and the member gets a message and may request another room | Proposal |
| CQ-07 | What happens to a Requested booking on a day that is entered as closed (REQ-S-20)? | It is cancelled with the Confirmed bookings of that day; the hours do not count; the member gets a message | Proposal |

**Old and new acceptance criteria.**

| Requirement | Before (SRS v1.16) | After (SRS v1.17, requirement version raised by one) |
|-------------|--------------------|------------------------------------------|
| REQ-U-02 Book a free place | Given a free place and a valid 1–3 h full-hour slot, a Confirmed booking is created | Seat and group room: a Confirmed booking is created. Individual room: a Requested booking is created, and it becomes Confirmed only when staff approve it |
| REQ-S-09 No overlapping bookings | An overlap with a Confirmed booking is rejected with `OVERLAP` | An overlap with a Confirmed or Requested booking is rejected with `OVERLAP`; Cancelled bookings (also rejected requests) do not block the place |
| REQ-S-03 Free place search | A place is free when no Confirmed booking overlaps the interval | A place is free when no Confirmed or Requested booking overlaps the interval |
| REQ-S-11 Daily limit | Counted hours: Confirmed and Completed bookings, cancelled hours, group hours | Requested bookings count as well; a rejected request does not count |

**Affected requirements.** Revised in SRS v1.17: REQ-U-02, REQ-S-03, REQ-S-09, REQ-S-11
(version raised by one, source CR-11). To be revised in KAN-46 together with the code: REQ-S-10
(concurrent requests also look at Requested), REQ-S-13 (a Requested booking holds the member),
REQ-S-15 (cancelling a Requested booking), REQ-S-18 (staff cancellation), REQ-S-19 (maintenance
closure), REQ-S-20 (closed days), REQ-S-24 (booking list shows the state), REQ-S-26 (messages for
approval, rejection and automatic rejection), REQ-U-06 (staff overview shows the requests),
FS-01 and DT-01 (state of the created booking), Section 8.2 (staff endpoints for approve and
reject), the state diagram (`docs/03-uml.md`, Section 4) and wireframe 03.

**What happens to a Requested booking in the other rules.** The decisions below are team
proposals (CQ-04 … CQ-07); they are written into the requirements after the client's answer:

| Requirement | Rule today (for a Confirmed booking) | Requested booking (proposal) |
|-------------|--------------------------------------|------------------------------|
| REQ-S-15 Member cancellation | The member may cancel a Confirmed booking | The member may cancel a Requested booking; state Cancelled (CQ-04) |
| REQ-S-18 Staff cancellation | Staff cancel any Confirmed booking and choose whether the hours count | Staff may cancel a Requested booking with the same choice; message to the member (CQ-05) |
| REQ-S-19 Maintenance closure | A Confirmed booking is relocated, trimmed, ended or cancelled | A Requested booking is not relocated: it is rejected, the hours do not count, message to the member (CQ-06) |
| REQ-S-20 Closed days | Every Confirmed booking of the day is cancelled, hours do not count | Every Requested booking of the day is cancelled in the same way (CQ-07) |

**Affected tests** (all in `lms-back/src/test/java/net/softwareengineering/lms_back`):

| Test | Effect |
|------|--------|
| `controller/BookingControllerIntegrationTest#memberBooksPlaceAndGets201WithTheBooking` | Books the group room G-03 and expects `CONFIRMED`: still valid. A new test books an individual room and expects `REQUESTED` |
| `service/BookingServiceIntegrationTest` (REQ-S-09 tests) | Still valid for Confirmed. New tests: a Requested booking blocks the room (`OVERLAP`); a rejected request does not |
| `service/BookingConcurrencyIntegrationTest#simultaneousRequestsCreateExactlyOneBooking` | Stays. New variant for an individual room: exactly one Requested booking exists |
| `controller/FreePlaceSearchIntegrationTest` (`placeWithOverlappingConfirmedBookingIsNotListed`, `cancelledBookingDoesNotHideThePlace`) | Stay. New test: a Requested booking hides the room, a rejected one does not |
| `rules/BookingTimeRulesTest` | Not affected (time rules) |
| `nfr/PerformanceNfrIntegrationTest` | Its data set inserts Confirmed bookings by SQL for 95 % of all 324 places, which include the 20 individual rooms, and its probe requests may pick an individual room. The inserted rows stay Confirmed; in KAN-46 the probe must book a seat or a group room (or expect `REQUESTED`), so that NFR-01 and NFR-02 are measured with the same data and the p95 values stay comparable |

The unit and integration tests of KAN-30, KAN-31, KAN-35 and KAN-38 book group rooms (for example
G-03) and stay valid. `nfr/PerformanceNfrIntegrationTest` also touches individual rooms (see its
row), so it is checked and, where needed, adapted in KAN-46; this is the only existing test that
may change. The behaviour for individual rooms is new and is tested first (KAN-46, TDD).

**Affected code** (`lms-back/src/main/java/net/softwareengineering/lms_back` and `lms-front`):

| File | Effect |
|------|--------|
| `entity/BookingState.java` | New state `REQUESTED` |
| `service/impl/BookingServiceImpl.java` | `create` stores `REQUESTED` for an individual room; the overlap check looks at `CONFIRMED` and `REQUESTED` |
| `repository/BookingRepository.java` | Overlap query takes a list of states |
| `service/impl/PlaceServiceImpl.java` | Free place search looks at `CONFIRMED` and `REQUESTED` |
| `controller/BookingController.java`, `dto/BookingDto.java` | Response carries the state `REQUESTED`; new staff endpoints for approve and reject |
| `rules` (daily limit, KAN-36) | Counts Requested hours; the rule does not exist yet, so KAN-36 and KAN-46 must agree |
| `lms-front` `BookingPage.jsx`, `SearchPage.jsx` | The confirmation banner says "Booking requested" for an individual room |

**Regression plan (KAN-46).** Before the change, all tests pass. The new tests for the
individual room are written first and fail (Red), then the code is changed (Green). At the
end, all old tests pass (the performance test with the adaptation named above), which shows that
seats and group rooms behave as before.
The results are linked here when KAN-46 is done.

---
## 2. Risk Register

Likelihood and impact use the scale of the proposal: Low, Medium, High.

**Status values:** Open · Closed (reason and date) · Occurred (see the related item)

| ID | Risk | Likelihood | Impact | Owner | Mitigation | Status | Identified | Related | Last reviewed |
|----|------|------------|--------|-------|------------|--------|------------|---------|---------------|
| R-01 | Two simultaneous requests create a double booking | Medium | High | Hasan | Overlap check and insert run in one transaction; every transaction starts as `IMMEDIATE` and waits up to 10 s for the SQLite write lock, so competing requests run one after another and the later ones are rejected with `OVERLAP` (decision AD-07 in `docs/03-uml.md`, KAN-31; without it the later requests failed with `SQLITE_BUSY`, defect D-10); the multi-threaded integration test `BookingConcurrencyIntegrationTest` (5 simultaneous requests, repeated 10 times) verifies that exactly one booking is created. The two settings in both `application.properties` files must not be removed | Open | Proposal v1.1 | REQ-C1, REQ-C17, REQ-C18, S-02 E7, S-02 E8, S-05 E4, SQ-05 | 2026-12-14 |
| R-02 | Team is new to Spring Boot, TDD or Docker; early work is slow | Medium | Medium | Taşkın | Backend and frontend skeletons and CI are done (KAN-10, KAN-11, KAN-13); small first TDD cycles (KAN-28 … KAN-31), at most one TDD item per member; knowledge-sharing in weekly meetings | Open | Proposal v1.1 | – | 2026-12-05 |
| R-03 | Scope grows beyond the MVP | High | High | Ömer | Deferred feature list; scope changes only through backlog and change log; requirements are prioritized as Must, Could and Won't (meeting 2026-12-04, decision 6), and the usage report is the feature that can wait (CR-05, CR-06) | Open | Proposal v1.1 | CR-01 … CR-08, IR-05 | 2026-12-05 |
| R-04 | Requirements are ambiguous because the client is simulated | Medium | Medium | Ömer | Two elicitation techniques; Given–When–Then criteria; independent review of SRS v1.0 done (KAN-20, 2026-12-07: 14 findings, all accepted by the client, applied in SRS v1.2) | Open | Proposal v1.1 | SQ-01 … SQ-16, R-07, IR-01 … IR-14 | 2026-12-07 |
| R-05 | Members' schedules conflict; reviews and merges wait too long | High | Medium | Fevzi | WIP limits; check Review before pulling new work; blocked policy; pull request template with a self-review list (meeting 2026-12-04, decision 2); any member may review any pull request (decision 9); weekly flow metrics in `docs/05-process-metrics.md` | Open | Proposal v1.1 | `docs/05-process-metrics.md` week 1 | 2026-12-05 |
| R-06 | Simulated client answers are inconsistent or change without a record, because the role-player is also a developer | Medium | Medium | Serhat | Fixed client brief kept in the repository; every client answer recorded in `docs/04-client-reviews.md`; changes to agreed rules only through the change log; profile v1.2 is kept as the baseline and changed rules apply through this log (Section 1.4) | Open | Proposal v1.1 | CR-01 … CR-08 | 2026-12-05 |
| R-07 | Rules are implemented before the open client questions are answered (SQ-01 … SQ-16, OT-03, OT-05, OT-09), so code and tests follow guesses. Known conflict: moving a group to a larger room (REQ-C9) breaks "people = capacity" (REQ-C12) (SF-04) | Medium | Medium | Taşkın | SQ-01 … SQ-16 were answered in the client session on 2026-12-05 (`docs/04-client-reviews.md`, Section 3.8); SF-04 was resolved by SQ-12 (CR-07) | Closed (all questions answered and SF-04 resolved in the client session, 2026-12-05) | 2026-12-03, KAN-19 review | CR-03, CR-04, CR-07, CR-08, SF-04 | 2026-12-05 |

### 2.1 Risk reviews at checkpoints

The highest risks are reviewed in each weekly meeting (proposal, Section 9). At each
checkpoint the owners update likelihood, impact, mitigation and status in the register,
set "Last reviewed", and the review is recorded below with the meeting note.

| Checkpoint | Week | Review date | Meeting note | Risks reviewed | Changes to the register |
|------------|------|-------------|--------------|----------------|-------------------------|
| Project launch and initial requirements | 1 | 2026-12-05 (one day after week 1 ended) | None; agreed by all members in the KAN-22 pull request | R-01 … R-07; highest: R-03, R-05, R-01 | R-02 likelihood High → Medium (skeletons and CI done); R-03 likelihood Medium → High, reviewed with its owner (scope grew from 6 rooms to 324 places and 10 Must requirements); R-05 mitigation adds the pull request template and review by any member (week 1: 6 of 9 items returned from Review); R-06 mitigation adds the profile baseline decision; R-07 closed after the client session (SQ-01 … SQ-16 answered, SF-04 resolved by SQ-12, CR-07); "Last reviewed" set for all risks |
| First tested increment and requirements baseline | 2 | | | | |
| Integrated progress review | 3 | | | | |
| Second increment and change review | 4 | | | | |
| Release preparation | 5 | | | | |
| Final delivery and defense | 6 | | | | |

---

## 3. Document History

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
