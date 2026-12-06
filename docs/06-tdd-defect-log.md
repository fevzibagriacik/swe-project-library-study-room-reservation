# TDD Cycles and Defect Log

Each member records their TDD item in their own section. The commits listed are kept
in the item branch (Definition of Done, item 2).

## KAN-28 Booking duration and opening hours (Serhat)

**Rule:** REQ-C5 (BR-02, BR-03): a booking starts and ends on full hours within
08:00–22:00 and lasts 1, 2 or 3 hours. Added: start and end on the same day, both times required.
**Code:** `rules/BookingTimeRules.java` · **Tests:** `rules/BookingTimeRulesTest.java` (16 tests)

### Cycles

| # | Behaviour | Red: failing test and reason | Green: change | Commit |
|---|-----------|------------------------------|---------------|--------|
| 1 | Reject more than 3 hours | `rejectsInvalidDuration` (10:00–14:00): did not compile, `BookingTimeRules` did not exist | `validate` with a "more than 3 hours" check | `b8a78e0` |
| – | Tests: check which rule rejects | – | Rejecting tests check the exception message; midnight test changed to 21:00–00:00 (D-01) | `3eb3d11` |
| 2 | Reject less than 1 hour | `rejectsInvalidDuration` (10:00–10:00, 12:00–10:00): nothing was thrown | Duration check changed to 1–3 hours | `6a925c2` |
| 3 | Full hours only | `rejectsTimesNotOnFullHours` (10:30–12:00, 10:00–11:30): nothing was thrown | `isFullHour` check; failing assertions now print the actual message | `2b189c8` |
| 4 | Opening hours 08:00–22:00 | `rejectsBookingsOutsideOpeningHours` (07:00–09:00, 21:00–23:00, 22:00–23:00): nothing was thrown | Opening/closing check | `f61b0ee` |
| 5 | Missing times | `rejectsMissingTimes`: `NullPointerException` instead of the rule exception | Null check (first placed at the end, see D-03) | `f89ea72` |
| 6 | Same day | `rejectsBookingOverMidnight` (21:00–00:00): nothing was thrown | Same-day check | `7365cc2` |
| 7 | Fix defects D-02 … D-04 | 3 tests still red after cycle 6 | Old check removed, null check moved first, test row fixed | `a1493f5` |

**Note:** `b8a78e0` added all tests and the cycle 1 code in one commit, so there is no separate
Red commit for cycle 1; with that code 9 of the 17 tests failed (local run, 2026-12-06 15:09).
Cycles 2–6 then made them pass one rule at a time. The commit message of `b8a78e0` lacks the
`[KAN-28]` prefix; it was already pushed, so it was not rewritten.

### Defects found

| ID | Found in | Problem | Fix | Commit |
|----|----------|---------|-----|--------|
| D-01 | Review of tests | `rejectsBookingOverMidnight` used 21:00–01:00 (4 hours), so the duration rule rejected it and hid the missing same-day check. A 21:00–00:00 booking would have been accepted. | Test changed to 21:00–00:00 (3 hours on full hours); same-day check added in cycle 6 | `3eb3d11`, `7365cc2` |
| D-02 | Cycle 2 | The cycle 1 check ("at most 3 hours") was left in place above the new 1–3 hours check, so 10:00–14:00 was rejected with the wrong message. Found by the message check. | Old check removed | `a1493f5` |
| D-03 | Cycle 5 | The null check was added at the end of `validate`; `Duration.between(null, …)` threw a `NullPointerException` before it was reached, so `rejectsMissingTimes` stayed red. | Null check moved to the start of `validate` | `a1493f5` |
| D-04 | Cycle 3 | Test row 10:00:30–11:00 lasted 59.5 minutes and broke two rules (duration and full hours), so the result depended on the order of the checks. | Row changed to 10:00:30–11:00:30 (exactly 1 hour, breaks only the full-hours rule) | `a1493f5` |