# Client acceptance review of `v0.9.0`: plan

Jira: KAN-62 · Status: **planned, the session has not been held**

This is the script for the session. It records nothing: the results are written into
`docs/04-client-reviews.md` Section 5 and `docs/10-ui-design.md` Section 9 only after the
session, with its real date. The client is simulated: the Library Manager is role-played by
Serhat.

## Before the session

- [ ] `v0.9.0` is tagged and published (`docs/12-deployment.md` Section 4). On 2026-12-19 the
      latest tag is `v0.1.0-rc.1`.
- [x] KAN-46 (`CR-11`, PR #53) and KAN-58 (page to close a place, PR #49) are merged (checked on 2026-12-21).
- [ ] `v0.9.0` is started from the published images with an empty database
      (`docs/12-deployment.md` Section 4.3).
- [ ] Two member accounts and the manager account are ready (the seeded synthetic accounts).

## Scenario

Use a day in the booking window for all steps.

| # | Who | Step | Expected | Seen | Client's comment |
|---|-----|------|----------|------|------------------|
| 1 | Member A | Log in, search a free place for 10:00–11:00 | The list of free places | | |
| 2 | Member A | Book seat `S-001` | Confirmed; in *My bookings* | | |
| 3 | Member B | Book `S-001` for the same hour | Rejected: the place is not free (`OVERLAP`) | | |
| 4 | Member A | Cancel the booking | Cancelled; the hour still counts | | |
| 5 | Member A | Book a group room for 12:00–13:00 with 4 group members | Confirmed for every group member | | |
| 6 | Member A | Make a third booking on the same day, 14:00–15:00 (`CR-11`) | Rejected: at most 2 bookings per day (`DAILY_BOOKING_COUNT`). The earlier bookings (steps 2 and 5) are 1 hour each, so the 3-hour limit is not reached | | |
| 7 | Staff | Close a place for maintenance that has a booking | The booking is moved; the member gets a message | | |
| 8 | Staff | Enter a closed day with a booking on it | The booking is cancelled; its hours do not count | | |
| 9 | Staff | Warn and block Member B (not Member A); Member B tries to book; then unblock Member B | Rejected: the member is blocked; after unblocking Member B can book again. Member A's steps are not affected | | |
| 10 | Staff | Show all bookings, cancel one (no-show), show the usage report | Staff choose whether the hours count | | |

`CR-11` is the limit of 2 bookings per day. There is no approval step: the client decided on
2026-12-18 that bookings need no staff approval.

## Deferred features

The client's answer is asked for each one.

| Feature | Source | Client's answer |
|---------|--------|-----------------|
| Integration with external calendars | `docs/01-proposal.md` Section 6 | |
| Recurring bookings | `docs/01-proposal.md` Section 6 | |
| Email or SMS notifications and reminders | `docs/01-proposal.md` Section 6 | |
| Floor plan view (screens 02, 02b, 02c): the button is shown but not active | Found on 2026-12-19, `docs/10-ui-design.md` Section 9 | |
| Ending a closure early, removing a closed day | `UQ-07` | |

## Findings and decision

| # | Finding | Decision | Jira `Bug` item |
|---|---------|----------|-----------------|
| 1 | Cancel dialog in *My bookings* reads "All 1 booked hours still count" (found on 2026-12-19 before the session) | | |

**Client's decision** (accepted, or accepted after corrections), date and reasons: **not taken
yet**.
