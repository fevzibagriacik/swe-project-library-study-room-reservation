# Client acceptance review: plan and record

Jira: KAN-62, KAN-74 · Status: **held on 2026-12-23**; the record was written on 2026-12-30
(Section "Record of the session")

This is the script for the session and, since 2026-12-30, also its record (Section "Record of the
session"). The client's decision is also in `docs/04-client-reviews.md` Section 5. The client is simulated: the Library Manager is role-played by
Serhat.

## Before the session

- [x] `v0.9.0` is tagged and published (`docs/12-deployment.md` Section 4). On 2026-12-19 the
      latest tag was `v0.1.0` (tag of 2026-12-19, on commit `c626a89` of 2026-12-18). The tag `v0.9.0` exists since 2026-12-21 (`7d0bfd3`); its release run published the images (all five jobs passed, `docs/12-deployment.md` Section 4.4).
- [x] KAN-46 (`CR-11`, PR #53) and KAN-58 (page to close a place, PR #49) are merged (checked on 2026-12-21).
- [x] Not used: the session showed the web client of the newest `main` of 2026-12-23 instead of
      the published images of `v0.9.0` (Section "Record of the session").
- [x] Two member accounts and the manager account are ready (the seeded synthetic accounts).

## Scenario

Use day 1 (a day in the booking window) for all steps except step 8. Step 8 uses day 2,
another day in the booking window with its own booking, so that closing it does not cancel the
bookings of the other steps.

| # | Who | Step | Expected | Seen | Client's comment |
|---|-----|------|----------|------|------------------|
| 1 | Member A | Log in, search a free place for 10:00–11:00 | The list of free places | Shown as expected | No finding, no correction |
| 2 | Member A | Book seat `S-001` | Confirmed; in *My bookings* | Shown as expected | No finding, no correction |
| 3 | Member B | Book `S-001` for the same hour | Rejected: the place is not free (`OVERLAP`) | Shown as expected | No finding, no correction |
| 4 | Member A | Cancel the booking | Cancelled; the hour still counts | Shown as expected | No finding, no correction |
| 5 | Member A | Book a group room for 12:00–13:00 with 4 group members | Confirmed for every group member | Shown as expected | No finding, no correction |
| 6 | Member A | Make a third booking on the same day, 14:00–15:00 (`CR-11`) | Rejected: at most 2 bookings per day (`DAILY_BOOKING_COUNT`). The earlier bookings (steps 2 and 5) are 1 hour each, so the 3-hour limit is not reached | Shown as expected | No finding, no correction |
| 7 | Staff | Close a place for maintenance that has a booking | The booking is moved; the member gets a message | Shown as expected | No finding, no correction |
| 8 | Member A, then Staff | Day 2: Member A books a seat for 10:00–11:00; then staff enter day 2 as a closed day | The booking on day 2 is cancelled; its hours do not count; day 1 is not affected | Shown as expected | No finding, no correction |
| 9 | Staff | Warn and block Member B (not Member A); Member B tries to book; then unblock Member B | Rejected: the member is blocked; after unblocking Member B can book again. Member A's steps are not affected | Shown as expected | No finding, no correction |
| 10 | Staff | Show all bookings, cancel one (no-show), show the usage report | Staff choose whether the hours count | Shown as expected | No finding, no correction |

`CR-11` is the limit of 2 bookings per day. There is no approval step: the client decided on
2026-12-18 that bookings need no staff approval.

## Deferred features

The client's answer is asked for each one.

| Feature | Source | Client's answer |
|---------|--------|-----------------|
| Integration with external calendars | `docs/01-proposal.md` Section 6 | Not discussed |
| Recurring bookings | `docs/01-proposal.md` Section 6 | Not discussed |
| Email or SMS notifications and reminders | `docs/01-proposal.md` Section 6 | Not discussed |
| Ending a closure early, removing a closed day | `UQ-07` | Not discussed |

The floor plan view is not in this table: the client answered on 2026-12-20 that it is **not**
deferred. The deferred features and that answer are in `docs/08-change-and-risk-log.md`
Section 3 (KAN-63, pull request #56), which also lists automatic no-show detection.

## Findings and decision

| # | Finding | Decision | Jira `Bug` item |
|---|---------|----------|-----------------|
| 1 | Defect D-20: the cancel dialog in *My bookings* reads "All 1 booked hours still count" (found on 2026-12-19 before the session; Low, deferred in `docs/06-tdd-defect-log.md`, KAN-63) | Deferred by the team (KAN-63); fixed in KAN-73 (`b67db64`), merged on 2026-12-24, after the session: a 1-hour booking reads "The 1 booked hour still counts" | KAN-73 |

**Client's decision** (accepted, or accepted after corrections), date and reasons: **accepted**,
without corrections, on 2026-12-23 (Section "Record of the session").

## Record of the session

This record was written on 2026-12-30 from the members' account. No notes were taken during the
session, so the steps are not recorded one by one: the columns *Seen* and *Client's comment* of
the scenario give the result that the members remember for all ten steps.

| Item | Record |
|------|--------|
| Date | 2026-12-23 |
| Channel | Microsoft Teams |
| Participants | Fevzi, Serhat (as the client: Library Manager, simulated), Ömer, Hasan, Taşkın |
| Version shown | The web client of the newest `main` of that day, not the published images of `v0.9.0`; the exact commit was not noted. It did not include the fixes of KAN-73 (see below) |
| Scenario | All ten steps of the scenario above were shown |
| Findings | None; the client asked for no correction |
| Deferred features | Not discussed |
| Client's decision | **Accepted**, without corrections. No further reasons were noted |

KAN-72 (floor plans) was merged on 2026-12-23 at 18:42 and KAN-73 (fixes of D-17, D-18 and D-20)
on 2026-12-24 at 12:27. The version shown on 2026-12-23 therefore did not include the fixes of
KAN-73; the time of the session was not noted, so it is not recorded whether it included the
floor plans.

KAN-62 was moved to Done in Jira on 2026-12-21, two days before the session; the session itself
and this record came later (KAN-74).
