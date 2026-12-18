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

## KAN-29 Booking window and started hour (Hasan)

**Rules:** REQ-C7 (REQ-S-07, BR-04, Q-05): a booking date must be today or one of the next 13 days (`OUTSIDE_BOOKING_WINDOW`); REQ-C8 (REQ-S-08, BR-08, Q-06): an hour that has already started can be booked and counts as a full hour, while intervals that have already ended are rejected (`ENDED`).
**Code:** `rules/BookingTimeRules.java`, `exception/BookingRejectionReason.java`, `exception/InvalidBookingTimeException.java` · **Tests:** `rules/BookingTimeRulesTest.java` (22 tests total; 6 new tests using fixed `Clock`)

### Cycles

| # | Behaviour | Red: failing test and reason | Green: change | Refactor | Commits (Red / Green / Refactor) |
|---|-----------|------------------------------|---------------|----------|----------------------------------|
| 1 | 14-day booking window (today .. today + 13) | `rejectsBookingsOutsideFourteenDayWindow` (`2026-12-13` yesterday and `2026-12-28` today + 14, with clock fixed at `2026-12-14 09:00`): compiled cleanly, failed because `validate` did not throw `OUTSIDE_BOOKING_WINDOW` (missing window rule). Boundary tests `acceptsBookingsWithinFourteenDayWindow` (`2026-12-14`, `2026-12-27`) added in the same Red commit. | Added `bookingDate.isBefore(today) \|\| bookingDate.isAfter(today.plusDays(13))` check throwing `InvalidBookingTimeException(BookingRejectionReason.OUTSIDE_BOOKING_WINDOW, ...)` | Extracted `BOOKING_WINDOW_DAYS = 13`, `libraryToday()` (assumption A-01), and `validateBookingWindow`; aligned steps 1–4 reason codes and check order per IR-01/IR-06 (`MISSING_TIME`, `NOT_FULL_HOUR`, `INVALID_DURATION`, `OUTSIDE_OPENING_HOURS`) | `f6c8165` / `a3a6338` / `f78d657` |
| 2 | Started hour allowed; ended intervals rejected | `acceptsBookingForHourThatHasAlreadyStarted` (`10:00–11:00` and `10:00–12:00` at clock `10:20`) was already accepted because prior rules did not reject past starts; per KAN-29 guidance, Red targeted ended intervals in `rejectsBookingThatHasAlreadyEnded` (`09:00–10:00` and `09:00–11:00` at `10:20`, plus `09:00–10:00` at exact `10:00`): compiled cleanly, failed because `validate` did not throw `ENDED` (missing past/ended check). | Added `!end.isAfter(now) \|\| start.isBefore(now.truncatedTo(ChronoUnit.HOURS))` check throwing `InvalidBookingTimeException(BookingRejectionReason.ENDED, ...)` | Extracted `currentHourStart(LocalDateTime now)` and `validateNotEnded(LocalDateTime start, LocalDateTime end)` | `c58bb7a` / `3ca7f1c` / `58117aa` |

### Defects and findings

| ID | Found in | Problem | Fix | Commit |
|----|----------|---------|-----|--------|
| D-05 | KAN-29 Cycle 1 preparation | Existing `BookingTimeRulesTest` hardcoded `DAY = 2026-12-15` using the system clock; once the 14-day window / ended checks exist, tests would break automatically after 2026-12-15. | Injected a fixed `Clock` (`2026-12-14 09:00`, `Europe/Istanbul`) into `BookingTimeRules` in `BookingTimeRulesTest` | `f6c8165` |
| D-06 | KAN-29 Cycle 2 design | SRS `REQ-S-22` listed `ENDED` (step 5) before `OUTSIDE_BOOKING_WINDOW` (step 6), which would reject yesterday (`2026-12-13`) with `ENDED` instead of `OUTSIDE_BOOKING_WINDOW` as required by `REQ-S-07` boundaries. | Checked booking window (`validateBookingWindow`) before ended check (`validateNotEnded`) so past dates return `OUTSIDE_BOOKING_WINDOW` (`REQ-S-07`) and today's ended hours return `ENDED` (`REQ-S-08`); updated `REQ-S-22` check order (step 5 window, step 6 `ENDED`) and `REQ-S-08` boundary (`09:00–11:00` at `10:20` → `ENDED`) in `docs/02-srs.md`; confirmed by the client on 2026-12-12 (PR #21, `docs/04-client-reviews.md` §5) | `3ca7f1c`, `58117aa` |

## KAN-30 Overlap check for a place (Fevzi)

**Rule:** REQ-C1 (REQ-S-09, BR-10, scenario S-02): a booking whose interval `[start, end)` overlaps a Confirmed booking of the same place is rejected with `OVERLAP`; back-to-back intervals, other places and Cancelled bookings do not block. Simultaneous requests (REQ-S-10) follow in KAN-31.
**Code:** `entity/Booking.java`, `entity/BookingState.java`, `repository/BookingRepository.java`, `service/BookingService.java`, `service/impl/BookingServiceImpl.java`, `exception/BookingOverlapException.java`, `exception/BookingRejectionReason.java` · **Tests:** `service/BookingServiceIntegrationTest.java` (9 tests, `@SpringBootTest` with its own SQLite file, seeded places G-03 and G-04)

### Cycles

| # | Behaviour | Red: failing test and reason | Green: change | Refactor | Commits (Red / Green / Refactor) |
|---|-----------|------------------------------|---------------|----------|----------------------------------|
| 1 | Reject an overlapping booking for the same place | With Confirmed G-03 `10:00–12:00`: `rejectsOverlappingBookingForSamePlace` (`10:00–12:00`, `10:00–11:00`, `09:00–12:00`, `11:00–13:00`) and `rejectedRequestKeepsExistingBookingAndCreatesNone`; adjacent (`09:00–10:00`, `12:00–13:00`) and other place (G-04) tests added in the same commit. Compiled cleanly (`create` stored every booking); 8 run, 5 failed: `Expected BookingOverlapException to be thrown, but nothing was thrown`. | Derived query `existsByPlaceIdAndStartBeforeAndEndAfter(placeId, end, start)` (overlap when `existing.start < end` and `existing.end > start`); `create` throws `BookingOverlapException` before saving | Extracted the check into `ensureNoOverlap(placeId, start, end)` | `31cf288` / `d519911` / `2d0ad3b` |
| 2 | A Cancelled booking does not block the place (S-02 E6) | `cancelledBookingDoesNotBlockThePlace` (existing `10:00–12:00` set to Cancelled, new `10:00–12:00`): 9 run, 1 failed: `Unexpected exception thrown: BookingOverlapException`. | Query changed to `existsByPlaceIdAndStateAndStartBeforeAndEndAfter` with `BookingState.CONFIRMED` | No useful refactoring: the change added one condition to the existing query and one argument to its call | `35b191d` / `716e3a4` / – |
| 3 | The rejection carries the reason `OVERLAP` (REQ-S-09, REQ-S-22) | `rejectsOverlappingBookingForSamePlace` also checks `ex.getReason()`; `OVERLAP` added to `BookingRejectionReason` and `getReason()` returned `null` so the test compiled: 9 run, 4 failed: `expected: <OVERLAP> but was: <null>`. | `BookingOverlapException.getReason()` returns `OVERLAP` | No useful refactoring: one return value; the exception is only thrown for an overlap, so it needs no stored reason | `bbb92dc` / `8dd401e` / – |

**Note:** `BookingService.create` runs only the overlap check (REQ-S-22 step 12). Connecting the time rules (steps 1–6) and the HTTP error `400 {"reason": "OVERLAP"}` is planned in KAN-35. The test date `2026-12-15` does not depend on the clock, because the service does not run the time rules yet.

### Defects and findings

None found in this item.

## KAN-35 Reason codes, check order and time rules in the booking service (Taşkın)

**Rule:** REQ-S-22 (IR-01, IR-06): a rejected request returns the reason of the first failing check; the time rules (steps 1–6) come before the overlap check (step 12). Example: `10:30–14:30` is rejected with `NOT_FULL_HOUR`, not `INVALID_DURATION`. FS-01 and SRS Section 8.2: an unknown place or member is reported (404) before any rule check.
**Code:** `config/TimeConfig.java` (new), `service/impl/BookingServiceImpl.java`, `rules/BookingTimeRules.java` · **Tests:** `rules/BookingTimeRulesTest.java` (25 tests), `service/BookingServiceIntegrationTest.java` (13 tests; fixed `Clock` `2026-12-14 09:00`, `Europe/Istanbul`), `config/TimeConfigTest.java` (1 test). Second pull request: `controller/BookingController.java`, `exception/BookingExceptionHandler.java`, `exception/BookingRejectedException.java`, `dto/BookingRequest.java`, `dto/BookingDto.java`, `mapper/BookingMapper.java` (all new) · **Tests:** `controller/BookingControllerIntegrationTest.java` (6 tests; MockMvc with the seeded accounts over HTTP Basic, same fixed `Clock`)
**Pull requests:** KAN-35 is split into two pull requests (review decision, 2026-12-13). The first one (this section) adds the time rules to the booking service; KAN-35 stays In Progress after it is merged. The second one follows after KAN-34: `POST /api/bookings` with the booker from the logged-in account (IR-09, REQ-S-23), 201 for a valid request and 400 `{"reason": "<CODE>"}` for a rejected one.

### Test-only change (not a TDD cycle)

The KAN-28 tests checked the rejecting rule through the exception message. They were changed to check the reason code (`MISSING_TIME`, `NOT_FULL_HOUR`, `INVALID_DURATION`, `OUTSIDE_OPENING_HOURS`), and three order tests were added, one per pair of neighbouring columns of DT-01 (R1/R2 with a missing start and `11:30`, R2/R3 with `10:30–14:30`, R3/R4 with `07:00–11:00`). The reason codes and the order had already been implemented in the KAN-29 refactor (`f78d657`), so all 25 tests passed on the first run (local run, 2026-12-13). Because there was no failing test, this change is recorded here and is not counted as a TDD cycle. Commit: `469b10c`.

### Cycles

| # | Behaviour | Red: failing test and reason | Green: change | Refactor | Commits (Red / Green / Refactor) |
|---|-----------|------------------------------|---------------|----------|----------------------------------|
| 1 | The booking service runs the time rules before it stores a booking and before the overlap check (REQ-S-22 steps 1–6 before step 12) | `rejectsTimeNotOnFullHoursAndCreatesNone` (G-04 `10:30–14:30` must be rejected with `NOT_FULL_HOUR`, only the existing booking stored) and `timeRulesComeBeforeOverlapCheck` (G-03 `10:30–11:30`, which also overlaps the existing `10:00–12:00`, must be rejected with `NOT_FULL_HOUR`). Compiled cleanly; 43 run, 2 failed (local run, 2026-12-13 19:22): `Expected InvalidBookingTimeException to be thrown, but nothing was thrown` and `Unexpected exception type thrown, expected: <InvalidBookingTimeException> but was: <BookingOverlapException>`. | `TimeConfig` provides a `Clock` bean (system clock) and a `BookingTimeRules` bean; `BookingServiceImpl.create` calls `bookingTimeRules.validate(start, end)` first. 43 run, 0 failed. | Removed the unused constructor `BookingTimeRules()` that read the system clock, so "now" comes only from the `Clock` bean. 43 run, 0 failed. | `5b3aefc` / `ebc4218` / `0c10fae` |
| 2 | An unknown place or member is reported before the time rules (FS-01, SRS Section 8.2; defect D-08) | `unknownPlaceIsReportedBeforeTimeRules` (place id `Long.MAX_VALUE`) and `unknownMemberIsReportedBeforeTimeRules` (member id `Long.MAX_VALUE`), both with `10:30–14:30`. Compiled cleanly; 45 run, 2 failed (local run, 2026-12-13 20:16): `Unexpected exception type thrown, expected: <ResourceNotFoundException> but was: <InvalidBookingTimeException>`. | `create` looks up the place and the member first and then calls `bookingTimeRules.validate`; code comments updated. 45 run, 0 failed. | No useful refactoring: the change only moved the existing call below the two look-ups | `8c148cb` / `df37779` / – |
| 3 | `POST /api/bookings` books a place for the logged-in member: 201 with the booking, 400 `{"reason": "<CODE>"}` for a rejected request, 403 for staff (FS-01, REQ-S-22, REQ-S-23, SRS Section 8.2; second pull request) | `memberBooksPlaceAndGets201WithTheBooking` (`G-03` `10:00–12:00` on 2026-12-15; the stored booker must be the logged-in member), `timeNotOnFullHoursIsRejectedWith400AndReason` (`10:30–14:30` → `NOT_FULL_HOUR`), `overlappingRequestIsRejectedWith400AndOverlap` (`11:00–13:00` after `10:00–12:00` → `OVERLAP`), `staffCannotBookAndGets403` (manager account). Compiled cleanly; 75 run, 4 failed (local run, 2026-12-14 21:07), all because the endpoint did not exist: `Status expected:<201> but was:<404>` (twice), `Status expected:<400> but was:<404>` and `Status expected:<403> but was:<404>`. Two new tests passed on this first run and are not counted as Red: `requestWithoutLoginIsRejectedWith401` (the KAN-34 security configuration already rejects every request without login) and `unknownPlaceIsRejectedWith404` (404 only because there was no endpoint; after Green it is the `ResourceNotFoundException` of the service). | `BookingController` (`@PreAuthorize("hasRole('MEMBER')")`) takes the booker from `@AuthenticationPrincipal LibraryUserPrincipal` (not from the request) and returns 201 with a `BookingDto`; `BookingExceptionHandler` (`@RestControllerAdvice`) turns `InvalidBookingTimeException` and `BookingOverlapException` into 400 `{"reason": "<CODE>"}`. 75 run, 0 failed (21:11). | The two exceptions get a common superclass `BookingRejectedException` that holds the reason code, so one handler method returns 400 for every rejection; later rules (`DAILY_LIMIT`, `MEMBER_BLOCKED`, …) only extend it. 75 run, 0 failed (21:12). | `7252aa4` / `0db20ef` / `37943f8` |

**Not done in the first pull request:** the HTTP response `400 {"reason": "<CODE>"}` (REQ-S-22, FS-01). It needed the booker from the logged-in account (KAN-34), so it was done in the second pull request (Cycle 3). **Not done in KAN-35:** group members and the participants in the response (REQ-S-14, KAN-40); the reason codes of rules that do not exist yet come with those rules. A request with invalid JSON or without `placeId` is not tested.

### Defects and findings

| ID | Found in | Problem | Fix | Commit |
|----|----------|---------|-----|--------|
| D-07 | KAN-35 Cycle 1 preparation | Once the service runs the time rules, `BookingServiceIntegrationTest` (fixed day `2026-12-15`, system clock) would depend on the real date: on 2026-12-15 its bookings would be rejected with `ENDED` once their hours have passed, and from 2026-12-16 all of them with `OUTSIDE_BOOKING_WINDOW` (same problem as D-05). | The test declares a `@Primary` fixed `Clock` (`2026-12-14 09:00`); the service gets it through `TimeConfig`. Checked by moving the fixed date to `2026-12-20`: all 11 service tests then failed with the booking-window message, so the tests use the fixed clock (change reverted). | `5b3aefc`, `ebc4218` |
| D-08 | Review of the first KAN-35 pull request (2026-12-13) | Cycle 1 put `bookingTimeRules.validate` at the start of `create`, before the place and member look-ups. FS-01 and SRS Section 8.2 require 404 for an unknown place or member before any rule check, but an unknown place with `10:30–14:30` was rejected with `NOT_FULL_HOUR`. | Cycle 2: tests first, then the look-ups moved before the time rules | `8c148cb`, `df37779` |
| D-09 | Review of the first KAN-35 pull request (2026-12-13) | `TimeConfig` used `Clock.systemDefaultZone()`, so "now" and "today" followed the server's time zone. A server in UTC (usual for a Docker container) is 3 hours behind the library (assumption A-01): at 10:20 an ended `09:00–10:00` booking would be accepted. Not found by the tests because the development machine runs in `Europe/Istanbul`. | `Clock.system(ZoneId.of("Europe/Istanbul"))` and `TimeConfigTest#clockUsesTheLibraryTimeZone`. Not a TDD cycle: on the development machine the test passed before the fix too. With the JVM in UTC (`./mvnw test -Dtest=TimeConfigTest -DargLine="-Duser.timezone=UTC"`) it failed before the fix (`expected: <Europe/Istanbul> but was: <UTC>`) and passed after it. | `1cb4e40` |
| D-11 | Review of the second KAN-35 pull request (2026-12-14) | `InvalidBookingTimeException(String message)` left the reason code `null`. If it were used, `Map.of("reason", null)` in `BookingExceptionHandler` would throw, and the client would get HTTP 500 instead of 400 (REQ-S-22). No code called the constructor. | Constructor removed; every rejection now has a reason code. Not a TDD cycle: nothing called the constructor, so no failing test could be written. 75 run, 0 failed (`./mvnw verify`, local run, 2026-12-14 23:36) | `e89500c` |

## KAN-31 Simultaneous requests for a place (Fevzi)

**Rule:** REQ-S-10 (REQ-C17, BR-10, scenario S-02 E7, risk R-01, SQ-05): when several overlapping requests for the same place arrive at the same time, exactly one booking is created and all others are rejected with `OVERLAP`.
**Code:** `lms-back/src/main/resources/application.properties`, `lms-back/src/test/resources/application.properties` (no Java change) · **Tests:** `service/BookingConcurrencyIntegrationTest.java` (1 test repeated 10 times with `@RepeatedTest(10)`; 5 threads started together with a `CountDownLatch`; 5 different seeded members request G-03 `2026-12-15 10:00–12:00`; connection pool of 5 as in production, own SQLite file, fixed `Clock`)

### Cycles

| # | Behaviour | Red: failing test and reason | Green: change | Refactor | Commits (Red / Green / Refactor) |
|---|-----------|------------------------------|---------------|----------|----------------------------------|
| 1 | Of 5 simultaneous requests for the same place and interval, exactly one creates a booking and the other 4 are rejected with `OVERLAP` | `simultaneousRequestsCreateExactlyOneBooking`: 10 run, 10 failed (local run, 2026-12-14): `expected: <[OVERLAP, OVERLAP, OVERLAP, OVERLAP]> but was: <[CannotAcquireLockException: could not execute statement [[SQLITE_BUSY] The database file is locked (database is locked)] ...`. The database held one booking in every repetition: SQLite allows one writer at a time, so no double booking was created, but the other requests failed with a database error instead of `OVERLAP` (D-10). The acceptance criterion of KAN-31 expected "two bookings created" as the Red output; that is what a database with parallel writers would show, not SQLite. `9d23cd7` then changed the test to 5 different members, one request each, so that member rules (daily limit, one place at a time, KAN-36) cannot change the result; still 10 of 10 failed with the same message. | Every transaction starts as `IMMEDIATE` (`transaction_mode=IMMEDIATE`) and waits up to 10 s for the write lock (`busy_timeout=10000`), set as Hikari data source properties in both `application.properties` files: the overlap check and the insert of one request run before the next request reads, and the later requests see the booking and get `OVERLAP` (decision AD-07). 69 run, 0 failed | No useful refactoring: the change is two configuration lines with a comment; no code was added | `92b10a3`, `9d23cd7` (test change, still Red) / `cf11b4a` / – |

**Note:** REQ-S-10 allows 2 to 50 simultaneous requests; the test uses 5, the size of the production connection pool, so all requests really run in parallel. The other integration tests use a pool of 1, where requests cannot run in parallel.

### Defects and findings

| ID | Found in | Problem | Fix | Commit |
|----|----------|---------|-----|--------|
| D-10 | KAN-31 Cycle 1 Red | With a pool of 5 connections, simultaneous requests for a free place all read "no overlap" in parallel. SQLite let one insert through and stopped the others with `SQLITE_BUSY` (`CannotAcquireLockException`), so those members would get a server error (HTTP 500) instead of `OVERLAP`. The production data source also had no `busy_timeout`, so a request never waited for the lock. | Transactions start as `IMMEDIATE` and wait up to 10 s for the write lock (AD-07) | `cf11b4a` |

## KAN-38 Free place search (Taşkın)

**Rule:** REQ-S-03 (REQ-U-01): list the places that are free for the whole requested interval on a date, filtered by floor and type. A place is free when no Confirmed booking overlaps `[start, end)` (REQ-S-09); a Cancelled booking does not block it. The search interval follows REQ-S-04, REQ-S-06 and REQ-S-07, and an invalid interval is rejected with their reason codes (HTTP 400 `{"reason": "<CODE>"}`). Maintenance closures (REQ-S-19) and closed days (REQ-S-20) are not implemented yet, so they are not part of this item.
**Code:** `controller/PlaceController.java` (`GET /api/places/free`), `service/impl/PlaceServiceImpl.java` (`getFreePlaces`), `repository/BookingRepository.java` (`findPlaceIdsWithOverlappingBooking`: one query for the busy places), `rules/BookingTimeRules.java` (`validateSearch`) · **Tests:** `controller/FreePlaceSearchIntegrationTest.java` (13 tests; fixed `Clock` `2026-12-14 09:00`, `Europe/Istanbul`; bookings stored directly so the test data does not depend on the booking rules)
**Decision (confirmed in review, 2026-12-15; stated in SRS REQ-S-03):** REQ-S-03 names only REQ-S-04, REQ-S-06 and REQ-S-07, so a search has no 1–3 hour limit (REQ-S-05) and no `ENDED` rule (REQ-S-08): `08:00–22:00` and an hour of today that has passed are answered. A search whose end is not after its start (`12:00–10:00`) would overlap no booking and list every place, so it is rejected with `INVALID_DURATION`, the code a booking gets for the same interval.

### Cycles

| # | Behaviour | Red: failing test and reason | Green: change | Refactor | Commits (Red / Green / Refactor) |
|---|-----------|------------------------------|---------------|----------|----------------------------------|
| 1 | A place with an overlapping Confirmed booking is not listed; touching intervals and Cancelled bookings do not hide it; type and floor filters (REQ-S-03, KAN-38 acceptance criteria 1 and 2) | `placeWithOverlappingConfirmedBookingIsNotListed` (G-03 booked `10:00–12:00`, search `11:00–12:00`: 15 group rooms, no G-03), `placeBookedUntilTheSearchStartIsListed` (search `12:00–13:00`: 16 with G-03), `cancelledBookingDoesNotHideThePlace`, `filtersByFloorAndType` (323 / 174 / 15). Compiled cleanly; 79 run, 4 failed (local run, 2026-12-14 23:47): `Status expected:<200> but was:<404>`, because the endpoint did not exist. | `GET /api/places/free` (`date` ISO, `start` and `end` as `HH:mm`, optional `type` and `floor`); `findPlaceIdsWithOverlappingBooking` returns the ids of the places with an overlapping Confirmed booking in one query; `getFreePlaces` removes them from the filtered list of `getPlaces`. 79 run, 0 failed (`./mvnw verify`, 23:49). | No useful refactoring: the search reuses the existing type and floor filter | `4a569bf` / `122de00` / – |
| 2 | An invalid search interval is rejected with the reason codes of REQ-S-04, REQ-S-06 and REQ-S-07 (KAN-38 acceptance criterion 3) | `invalidIntervalIsRejectedWithItsReason` (`11:30–12:00` `NOT_FULL_HOUR`; `07:00–09:00` and `21:00–23:00` `OUTSIDE_OPENING_HOURS`; `2026-12-13` and `2026-12-28` `OUTSIDE_BOOKING_WINDOW`), `missingStartIsRejectedWithMissingTime`, `endNotAfterStartIsRejectedWithInvalidDuration`. Compiled cleanly; 87 run, 7 failed (local run, 2026-12-14 23:50): six times `Status expected:<400> but was:<200>` (no interval check yet) and once `No value at JSON path "$.reason"` (a missing `start` gave Spring's 400 without a reason). `searchIsNotLimitedByBookingDurationOrEndedHours` (`08:00–22:00`, and today `08:00–09:00` at 09:00) passed on this run and is not counted as Red: it fails if the search is ever connected to the booking `validate`. | `BookingTimeRules.validateSearch`: `MISSING_TIME`, `NOT_FULL_HOUR`, end after start (`INVALID_DURATION`), `OUTSIDE_OPENING_HOURS`, `OUTSIDE_BOOKING_WINDOW`; `getFreePlaces` calls it before the query, and the handler of KAN-35 returns 400 with the reason. `date`, `start` and `end` became optional request parameters, so a missing value reaches the rules and gets `MISSING_TIME`. 87 run, 0 failed (23:51). | `validate` and `validateSearch` share the private checks `requireTimes`, `requireFullHours` and `requireOpeningHours`; order and messages unchanged. 87 run, 0 failed (23:54). | `d8916c7` / `adbd725` / `0ebd926` |

### Test-only change (not a TDD cycle)

KAN-38 acceptance criterion 4 (if no place is free, the list is empty): `listIsEmptyWhenNoPlaceIsFree` books all 16 group rooms on the first floor for `10:00–12:00` and expects `[]` for that search. The filter of Cycle 1 already returns an empty list, so the test passed on the first run (88 run, 0 failed, local run, 2026-12-14 23:55) and is not counted as a TDD cycle. Commit: `fa126f8`.

**Not done in this item:** maintenance closures and closed days in the search (KAN-38 acceptance criterion 5): they are tested when REQ-S-19 and REQ-S-20 are implemented and stay *planned* in SRS Section 12. A request with a date or time in another format (for example `start=11`) gets Spring's 400 without a reason code; it is not tested.

### Defects and findings

None found in this item.

## KAN-43 Automated NFR checks in CI (Taşkın)

**Checks:** NFR-01 (`POST /api/bookings`), NFR-02 (`GET /api/places/free`) and NFR-05 (stored passwords) in `lms-back/src/test/java/.../nfr/PerformanceNfrIntegrationTest.java`, run by `./mvnw -B verify` in CI. The test seeds the data set of SRS Section 7 (324 places, 6,000 synthetic members with one shared BCrypt hash, 25,872 Confirmed bookings over 14 days), starts the application on a real port with the production pool size (5), and sends HTTP requests from 20 client threads without pause until at least 1,000 are answered. It writes the measured values, the thresholds and the environment to the build log (`[NFR]` lines), the job summary and the `nfr-results` artifact before it checks the thresholds, so a missed threshold is still recorded. Team decision in the KAN-43 review (2026-12-15): until the login is fixed in KAN-53, a missed p95 of NFR-01 or NFR-02 is shown as a GitHub Actions warning and recorded as NOT MET, but does not fail the build. Unanswered requests, HTTP 5xx, unexpected status codes and NFR-05 still fail it.

**Not a TDD cycle:** the item measures existing behaviour and adds no production code.

### Defects and findings

| ID | Found in | Problem | Fix | Commit |
|----|----------|---------|-----|--------|
| D-12 | First CI run of the KAN-43 checks (2026-12-15, `c78db69`), repeated in `188c9a8` and `0098874` | NFR-01 and NFR-02 are not met on the CI runner: p95 1,154–1,405 ms against 500 ms, 0 HTTP 5xx. The CI job failed on both thresholds. On a 10-CPU laptop the same test gives p95 about 240 ms. | Fixed in KAN-53: the password is checked once at login and later requests use the server session. CI run of `144404e` (2026-12-18): NFR-01 p95 224 ms, NFR-02 p95 136 ms, both met; a missed p95 fails the build again from `3023438` | `88a920a`, `335a827`, `3023438` |

### Root cause analysis: D-12

1. **Problem.** With 20 concurrent clients, the p95 response time is about 1.3 s on the CI runner for both endpoints, more than twice the threshold.
2. **Evidence** (CI run of `0098874`, 2026-12-15; values printed by the test):
   - Both endpoints have the same throughput (17.2 and 18.0 requests/s) and the same p50 (about 1.1 s), although one writes a booking and the other reads about 26,000 bookings. The bottleneck is therefore in a step that both requests share, not in the database work of either endpoint.
   - The runner has 2 CPUs. One BCrypt verification (cost 10) takes 73 ms there, so BCrypt alone allows at most about 27 requests/s (2 × 1000 / 73). The measured 18 requests/s is about two thirds of that limit; the load client and the JaCoCo agent use the same 2 CPUs.
   - With 20 clients that never pause, the waiting time follows from the throughput: 20 / 18 requests/s ≈ 1.1 s, which matches the measured p50.
3. **Why chain.**
   - Why is p95 above 500 ms? Requests wait in a queue for the CPU.
   - Why do they queue? The server handles only about 18 requests/s on 2 CPUs.
   - Why so few? Each request spends about 73 ms of CPU on a BCrypt verification before the controller runs.
   - Why is there a BCrypt verification on every request? Login is HTTP Basic with a stateless session (`SecurityConfig`, KAN-34): the password is sent and checked with every request instead of once per login.
4. **Root cause.** The authentication design checks the password with a deliberately slow hash on every request; the NFR workload (20 clients without pause) and the 2-CPU CI runner turn that cost into queueing time.
5. **Decision** (KAN-43 review, 2026-12-15): the login is fixed in a separate item, KAN-53, after the progress report; KAN-43 only measures and records. Options considered for KAN-53 (they change the login design of KAN-34):
   - Check the password once at login and use a session or a token for later requests, so that BCrypt runs once per login.
   - Lower the BCrypt cost factor (for example 10 → 8, about four times less work per verification). NFR-05 stays met; the hashes become cheaper to attack.
   - Changing the threshold or the workload is not proposed: they were accepted by the client (2026-12-11) and would need a change request.
6. **Status.** Fixed in KAN-53 (see the KAN-53 section): with the session login both thresholds are met on the same CI runner, and a missed p95 fails the build again. Before KAN-53: The three failed CI runs (`c78db69`, `188c9a8`, `0098874`) are kept as evidence; from the review on, a missed p95 is a CI warning and the job stays green as long as there is no HTTP 5xx, no unexpected status code and NFR-05 is met.

## KAN-45 Docker Compose deployment (Taşkın)

**Rule:** proposal Section 10 and REQ-S-23: the Docker Compose health check calls `GET /actuator/health` without an account, so the health status must be open without login; all other actuator endpoints and API functions still need a login.
**Code:** `security/SecurityConfig.java` · **Tests:** `security/SecurityIntegrationTest.java` (`healthEndpointIsOpenWithoutLoginAndOtherActuatorEndpointsAreNot`)

### Cycles

| # | Behaviour | Red: failing test and reason | Green: change | Refactor | Commits (Red / Green / Refactor) |
|---|-----------|------------------------------|---------------|----------|----------------------------------|
| 1 | `GET /actuator/health` answers 200 with `{"status": "UP"}` without login; `GET /actuator` still answers 401 | `healthEndpointIsOpenWithoutLoginAndOtherActuatorEndpointsAreNot`. Compiled cleanly; `SecurityIntegrationTest` 8 run, 1 failed (local run, 2026-12-15 15:35): `Status expected:<200> but was:<401>`, because every request except `/error` needed a login. | `requestMatchers("/actuator/health").permitAll()` in `SecurityConfig`. 92 run, 0 failed (`./mvnw verify` with the JaCoCo check, 15:37). | No useful refactoring: one matcher line | `d065cf8` / `a6089b1` / – |

**Not a TDD cycle:** the Docker files, `docker-compose.yml`, the CI job `docker` and the NFR-06 restart check (`scripts/nfr06-restart-check.sh`) are setup and measurement, not business rules (`docs/12-deployment.md`).

### Defects and findings

None found in this item.

## KAN-36 Daily limit and one place at a time for a member (Serhat)

**Rules:** REQ-S-11 (REQ-C6, CR-01): a booking is rejected with `DAILY_LIMIT` if the member's counted hours on the day of use, with the new booking, would exceed 3 hours. Counted: Confirmed and Completed bookings, and Cancelled bookings with `countsTowardLimit` (member cancellation; staff cancellation if staff chose so); maintenance never counts. REQ-S-13 (REQ-C16): a booking that overlaps another Confirmed booking of the same member, also at another place, is rejected with `MEMBER_OVERLAP`. REQ-S-12: two simultaneous requests of one member keep the daily limit. Group members are done in KAN-40.
**Code:** `entity/Booking.java` (`cancelReason`, `countsTowardLimit`, `countedHours()`), `entity/CancelReason.java` (new), `repository/BookingRepository.java`, `service/impl/BookingServiceImpl.java`, `exception/DailyLimitException.java`, `exception/MemberOverlapException.java` (new), `exception/BookingRejectionReason.java` · **Tests:** `service/MemberBookingRulesIntegrationTest.java` (12 tests), `service/MemberDailyLimitConcurrencyIntegrationTest.java` (1 test, repeated 10 times); fixed `Clock` `2026-12-14 09:00`, `Europe/Istanbul`

### Test-only change before the cycles (not a TDD cycle)

`BookingServiceIntegrationTest` and `BookingControllerIntegrationTest` used one member for the existing booking and the overlapping request (`10:00–12:00` then `09:00–12:00` or `11:00–13:00`). With the daily limit (REQ-S-22 step 8, before the overlap check in step 12) these requests would be rejected with `DAILY_LIMIT` instead of `OVERLAP`. The existing booking (service test) and the second request (controller test) now belong to `ali.demir@library.test`. All tests passed before and after this change. Commit: `8f9dea1`.

### Cycles

| # | Behaviour | Red: failing test and reason | Green: change | Refactor | Commits (Red / Green / Refactor) |
|---|-----------|------------------------------|---------------|----------|----------------------------------|
| 1 | Daily limit boundary: with 2 h booked, 1 h accepted, 2 h rejected with `DAILY_LIMIT` | `withTwoHoursBookedTwoMoreHoursAreRejectedWithDailyLimit` (S-012 `10:00–12:00`, then I-05 `12:00–14:00`); `withTwoHoursBookedOneMoreHourIsAccepted` added in the same commit. `DAILY_LIMIT` and an empty `DailyLimitException` added so the test compiles. Compiled cleanly; 21 run, 1 failed (local run of `Member*IntegrationTest`, `BookingServiceIntegrationTest` and `BookingControllerIntegrationTest`): `Expected BookingRejectedException to be thrown, but nothing was thrown` | `ensureWithinDailyLimit`: sum of the hours of the member's Confirmed bookings starting on the day of `start`, plus the new hours, more than 3 → `DailyLimitException`. 21 run, 0 failed | `DAILY_LIMIT_HOURS = 3`; hour counting moved to `Booking.countedHours()`. 21 run, 0 failed | `ac99d03` / `69e2a18` / `4fefcb8` |
| 2 | Counted hours: member cancellation counts in full, staff cancellation only if chosen, maintenance never | `hoursOfBookingCancelledByMemberCountInFull`, `staffCancellationCountsWhenStaffChoseSo` (3 h Cancelled at S-012, then 1 h at I-05). `CancelReason` and the fields `cancelReason`, `countsTowardLimit` added so the tests compile. Compiled cleanly; 26 run, 2 failed (local run of `Member*IntegrationTest`, `BookingServiceIntegrationTest` and `BookingControllerIntegrationTest`): `Expected BookingRejectedException to be thrown, but nothing was thrown`. `staffCancellationDoesNotCountWhenStaffChoseSo`, `hoursLostThroughMaintenanceNeverCount` and `completedBookingCounts` passed already and are not counted as Red. | `countedHours()` counts a Cancelled booking when `countsTowardLimit` is true. 26 run, 0 failed | Comment only, no code change: the comment on `countedHours()` says which hours count (Confirmed, also Completed, which is not stored; Cancelled only with `countsTowardLimit`). 26 run, 0 failed | `a52f3bd` / `6fa3b05` / `966308b` |
| 3 | One place at a time: S-012 and I-05 both `10:00–11:00` → `MEMBER_OVERLAP`; I-05 `11:00–12:00` accepted | `sameHourAtAnotherPlaceIsRejectedWithMemberOverlap`; `nextHourAtAnotherPlaceIsAccepted`, `cancelledBookingDoesNotBlockTheMember`, `dailyLimitIsCheckedBeforeMemberOverlap` in the same commit. Compiled cleanly; 31 run, 1 failed (local run of `Member*IntegrationTest`, `BookingServiceIntegrationTest` and `BookingControllerIntegrationTest`): `Expected BookingRejectedException to be thrown, but nothing was thrown` | `existsByBookerIdAndStateAndStartBeforeAndEndAfter` with `CONFIRMED`; `ensureMemberHasNoOverlap` after the place overlap check (REQ-S-22 step 13). 31 run, 0 failed | No useful refactoring: the check is one repository call and follows the pattern of `ensureNoOverlap` | `efe0338` / `9a61071` / – |

### Tests that passed on the first run (not TDD cycles)

- `bookingMadeOnMondayForWednesdayCountsOnWednesday` (SQ-02): the check of Cycle 1 already uses the day of `start`. Commit: `934a717`.
- `twoSimultaneousRequestsKeepTheDailyLimit` (REQ-S-12, 10 repetitions, pool of 5): the `IMMEDIATE` transactions of KAN-31 (AD-07) already run the two requests one after the other. Commit: `d43eb63`.

### Defects and findings

| ID | Found in | Problem | Fix | Commit |
|----|----------|---------|-----|--------|
| D-13 | KAN-36 preparation | Existing overlap tests used the same member for both bookings, so the daily limit (step 8) would hide the `OVERLAP` check (step 12). | Second member in those tests (see the test-only change above) | `8f9dea1` |

## KAN-40 Group bookings (Ömer)

**Rules:** REQ-S-14 (REQ-C12, BR-09, scenario S-04): a group room booking lists the name and email of every person, the booker included; the number of people equals the room capacity (`INVALID_GROUP_SIZE`), every person has a name and a valid email (`INVALID_GROUP_MEMBER`), no email appears twice (`DUPLICATE_GROUP_MEMBER`) and every email belongs to a registered library member (`NOT_A_MEMBER`). The booker's entry is taken from the logged-in account (IR-09). REQ-S-11 and REQ-S-13 for groups: a group booking counts toward the daily limit of every person (`DAILY_LIMIT`), and every listed person holds it (`MEMBER_OVERLAP`). Examples: G-03 (capacity 4).
**Code:** `rules/GroupMemberRules.java` (new, plain Java, AD-03), `service/impl/BookingServiceImpl.java`, `entity/Booking.java` (`participants`), `repository/BookingRepository.java`, `repository/UserRepository.java`, `exception/InvalidGroupException.java`, `dto/GroupMemberRequest.java`, `dto/ParticipantDto.java` (new), `dto/BookingRequest.java`, `dto/BookingDto.java`, `mapper/BookingMapper.java` · **Tests:** `service/GroupBookingIntegrationTest.java` (35 tests), `rules/GroupMemberRulesTest.java` (4 tests), 4 tests added to `controller/BookingControllerIntegrationTest.java`; fixed `Clock` `2026-12-14 09:00`, `Europe/Istanbul`

### Preparation before the cycles (not a TDD cycle)

The booking request and `BookingService.create` got the group member list, without any rule. The existing tests that book G-03 or G-04 now send a full group of 4, so the new rule does not change their result. `BookingConcurrencyIntegrationTest` (KAN-31) now uses the seat S-001 instead of G-03, because it is about one place and simultaneous requests and needs no group list. All 92 tests passed before and after this change. Commit: `9b0984a`.

### Cycles

All runs are local runs of `./mvnw -B verify` (all backend tests); cycles 1–4 on 2026-12-16, cycles 5–8 on 2026-12-17 after `main` with KAN-36 was merged into the branch (`eaa494a`, 138 run, 0 failed). Every Red commit compiled cleanly.

| # | Behaviour | Red: failing test and reason | Green: change | Refactor | Commits (Red / Green / Refactor) |
|---|-----------|------------------------------|---------------|----------|----------------------------------|
| 1 | The number of people equals the room capacity: for G-03 the booker and 3 others are accepted; 0, 3 and 5 people are rejected with `INVALID_GROUP_SIZE` | `rejectsGroupOfWrongSize` (0, 3 and 5 people) and `groupRoomWithoutGroupMembersIsRejectedWith400AndInvalidGroupSize` (HTTP). 98 run, 4 failed: `Expected … BookingRejectedException to be thrown, but nothing was thrown` (three times) and `Status expected:<400> but was:<201>`. `acceptsBookerAndThreeOthersForCapacityFour` and `seatWithoutGroupMembersIsBookedWith201` passed already and are not counted as Red. | The service compares the size of the list with the capacity of a group room. 98 run, 0 failed | Check moved into `ensureValidGroup`. 98 run, 0 failed | `75becff` / `7bbca49` / `93f4c89` |
| 2 | A missing name or an invalid email is rejected with `INVALID_GROUP_MEMBER` | `rejectsMissingNameOrInvalidEmail` (9 rows) and `rejectsEmptyListEntry`. 109 run, 10 failed: `Expected … BookingRejectedException to be thrown, but nothing was thrown`. `groupSizeComesBeforeInvalidMember` passed already. | Every entry needs a name that is not blank and an email with one `@` and a dot in the domain. 109 run, 0 failed | Both list checks moved into the plain Java class `rules/GroupMemberRules` (AD-03). 109 run, 0 failed | `eefff3b` / `7aef1bc` / `595cbd8` |
| 3 | The same email twice is rejected with `DUPLICATE_GROUP_MEMBER` | `GroupMemberRulesTest`: 113 run, 2 failed: `Expected … InvalidGroupException to be thrown, but nothing was thrown`. `acceptsFourDifferentEmails` and `invalidMemberComesBeforeDuplicate` passed already. | `requireDifferentEmails` collects the emails in a set. 113 run, 0 failed | No useful refactoring: one more small method next to the other two checks | `6eab761` / `ff60ec2` / – |
| 4 | An email of no registered library member is rejected with `NOT_A_MEMBER`; a staff account is no library member (SQ-16) | `rejectsEmailOfNoRegisteredMember` (an unknown email and `staff@library.test`). 116 run, 2 failed: `Expected … BookingRejectedException to be thrown, but nothing was thrown`. `duplicateComesBeforeNotAMember` passed already. | The service counts the accounts with role `MEMBER` and one of the emails; it must find all of them. 116 run, 0 failed | No useful refactoring: one repository call | `b6d4d6a` / `d8c9fb2` / – |
| 5 | The booker's entry is taken from the logged-in account (IR-09): a list of the 3 others is complete for G-03, and 4 others are 5 people | `acceptsThreeOthersBecauseTheBookerComesFromTheAccount` (`The group must have 4 people.`) and `rejectsFourOthersBecauseTheBookerIsCounted` (`Expected … BookingRejectedException to be thrown, but nothing was thrown`: a member could book a group room without being in the group). 140 run, 2 failed | `withBooker` adds the booker's name and email from the account if the list does not contain them. 140 run, 0 failed | No useful refactoring | `fb08db9` / `f27ffe6` / – |
| 6 | The booking is stored with its participants, and the response lists them (FS-01 outputs): all people of a group room, the booker alone for a seat | `groupBookingIsAnsweredWithAllParticipants` and `seatBookingIsAnsweredWithTheBookerAsOnlyParticipant`. 142 run, 2 failed: `No value at JSON path "$.participants[*].email"` and `"$.participants[*].name"` | `Booking.participants` (table `booking_participants`, as in `docs/03-uml.md` Section 3), filled by `participantsOf`; `ParticipantDto` with name and email. 142 run, 0 failed | No useful refactoring | `c5f9f7a` / `d70af83` / – |
| 7 | A group booking counts toward the daily limit of every person, and it is rejected with `DAILY_LIMIT` if it brings any person over 3 hours | `groupHoursCountForEveryGroupMember` (failed for the 3 listed people; passed for the booker), `groupBookingIsRejectedIfOneMemberExceedsTheDailyLimit`, `hoursOfCancelledGroupBookingCountForEveryGroupMember` (SQ-15). 149 run, 5 failed: `Expected … BookingRejectedException to be thrown, but nothing was thrown`. `groupMemberMayBookOneMoreHourAfterTwoGroupHours` passed already. | `ensureWithinDailyLimit` (KAN-36) runs for every participant; `findByMemberStartingBetween` finds the bookings in which a member is the booker or a participant. 149 run, 0 failed | No useful refactoring | `b288736` / `212b907` / – |
| 8 | Every listed person holds the group booking: an overlapping booking at another place is rejected with `MEMBER_OVERLAP` | `listedGroupMemberCannotBookAnotherPlaceAtTheSameTime`, `secondGroupBookingWithTheSamePeopleAtTheSameTimeIsRejected`, `groupBookingIsRejectedIfOneMemberHasAnotherPlaceAtTheSameTime`. 153 run, 3 failed: `Expected … BookingRejectedException to be thrown, but nothing was thrown`. `listedGroupMemberMayBookTheNextHour` passed already. | `ensureMemberHasNoOverlap` (KAN-36) runs for every participant with `existsByMemberOverlapping`. 153 run, 0 failed | No useful refactoring: the check follows the pattern of Cycle 7 | `f9435df` / `f4e1e3a` / – |

### Tests that passed on the first run (not TDD cycles)

- Check order (REQ-S-22, DT-01): `timeRulesComeBeforeGroupRules` (R6 before R7), `notAMemberComesBeforeDailyLimit` (R10 before R11), `dailyLimitOfGroupComesBeforeOverlap` (R11 before R15) and `overlapComesBeforeMemberOverlap` (R15 before R16). The service already runs the checks in this order. 157 run, 0 failed. Commit: `5b0fbd6`.

**Not done in KAN-40:** the group form in the web UI (`lms-front` does not offer group rooms for booking yet); the block check of group members (`MEMBER_BLOCKED`, KAN-49).

### Defects and findings

| ID | Found in | Problem | Fix | Commit |
|----|----------|---------|-----|--------|
| D-14 | KAN-40 preparation | The first draft kept the old `create` method without a group list as a `default` method of the `BookingService` interface. It called the new method on `this`, so Spring did not start a transaction, and `BookingConcurrencyIntegrationTest` (KAN-31) sometimes stored 2 or 3 bookings for the same place and interval. | The old method was removed, and every caller passes the list. The draft was never committed. | `9b0984a` |
| D-15 | KAN-40 Cycle 6 | `PerformanceNfrIntegrationTest` (KAN-43) deletes the bookings with SQL. The rows of the new table `booking_participants` would stay and could belong to new bookings with the same id. | The test deletes these rows first | `d70af83` |

## KAN-54 Controlled fault injection on the overlap rule (Fevzi)

**This is a controlled exercise, not a defect.** The fault was introduced on purpose in a separate clone and was never committed or pushed (course guide Section 7, proposal Section 10).

**Rule:** REQ-S-09 (REQ-C1, BR-10): a booking that overlaps a Confirmed booking of the same place is rejected with `OVERLAP`; back-to-back bookings are accepted.
**Base commit:** `26b75e1` (`main`)
**Changed lines:** the overlap query in `repository/BookingRepository.java` and its call in `ensureNoOverlap` (`service/impl/BookingServiceImpl.java`)

| | Method name | Condition |
|---|-------------|-----------|
| Correct | `existsByPlaceIdAndStateAndStartBeforeAndEndAfter` | `start < :end and end > :start` |
| Faulty | `existsByPlaceIdAndStateAndStartLessThanEqualAndEndGreaterThanEqual` | `start <= :end and end >= :start` |

**Why this fault:** a wrong comparison at a boundary is a small and common mistake. The code still compiles and real overlaps are still rejected; only back-to-back bookings are wrongly rejected.

| Step | Command | Result (local run, 2026-12-17) |
|------|---------|--------------------------------|
| With the fault | `./mvnw test` | 114 run, 2 failed (14:15) |
| Correct code restored (`git restore .`) | `./mvnw test` | 114 run, 0 failed (14:21) |

**Detected by:** `BookingServiceIntegrationTest.acceptsAdjacentBooking`, both rows (`09:00–10:00` and `12:00–13:00` next to the existing `10:00–12:00` booking): `Unexpected exception thrown: net.softwareengineering.lms_back.exception.BookingOverlapException: The place is already booked in this interval.`

**Conclusion:** the tests detect this boundary fault. Only `acceptsAdjacentBooking` failed, so this test must be kept when the overlap rule changes.

**Scope:** this exercise covers the booking check only. The free place search (REQ-S-03) has its own query, `findPlaceIdsWithOverlappingBooking`; there, `FreePlaceSearchIntegrationTest.placeBookedUntilTheSearchStartIsListed` detects a wrong `>=` at the end of a booking.

### Defects and findings

None: the fault was introduced on purpose and was not committed.

## KAN-53 Check the password once per login (Taşkın)

**Rule:** D-12, NFR-01, NFR-02, REQ-S-23, REQ-U-11: the password is checked with BCrypt once, at `POST /api/auth/login`; the login is kept in the server session, and later requests carry only the session cookie (`JSESSIONID`, HttpOnly, SameSite Lax). `POST /api/auth/logout` ends the session, so its cookie no longer works. HTTP Basic is no longer accepted. Because the browser sends the cookie by itself, every POST also needs the CSRF token (`XSRF-TOKEN` cookie, `X-XSRF-TOKEN` header; `GET /api/auth/csrf` hands it out). Decision AD-06 in `docs/03-uml.md` (v1.4) replaces the HTTP Basic decision.
**Code:** `security/SecurityConfig.java`, `controller/AuthController.java`, `dto/LoginRequest.java` (new), `application.properties` (session cookie settings) · **Tests:** `security/SessionLoginIntegrationTest.java` (new, 6 tests); `SecurityIntegrationTest`, `BookingControllerIntegrationTest` and `PerformanceNfrIntegrationTest` log in through the new endpoint

### Cycles

All runs are local runs of `./mvnw test` (all backend tests) on 2026-12-18; every Red commit compiled cleanly. Before the cycles: 157 run, 0 failed (00:54).

| # | Behaviour | Red: failing test and reason | Green: change | Refactor | Commits (Red / Green / Refactor) |
|---|-----------|------------------------------|---------------|----------|----------------------------------|
| 1 | `POST /api/auth/login` with email and password answers 200 with the account; later requests with only the session (no `Authorization` header) are answered | `loginCreatesSessionThatLaterRequestsUseWithoutPassword`. 159 run, 1 failed (00:56): `Status expected:<200> but was:<401>`, because there was no login endpoint and every request needed HTTP Basic. `loginWithWrongPasswordIsRejectedWith401` passed already (every request was 401) and is not counted as Red. | `AuthController.login` checks the password with the `AuthenticationManager` and saves the security context in the HTTP session (`HttpSessionSecurityContextRepository`); an existing session gets a new id (session fixation); the stateless session policy is removed; the login endpoint is open. 159 run, 0 failed (00:59) | No useful refactoring | `cb5bb37` / `88a920a` / – |
| 2 | After `POST /api/auth/logout` (204) the old session is rejected with 401 | `afterLogoutTheOldSessionIsRejectedWith401`. 160 run, 1 failed (01:00): `Status expected:<204> but was:<404>`, because Spring's logout listened on `/logout` | Spring Security logout on `/api/auth/logout`: invalidates the session, deletes the cookie, answers 204 without a redirect. 160 run, 0 failed (01:03) | No useful refactoring: one configuration block | `98563ef` / `a1ff1b7` / – |
| 3 | An HTTP Basic header with the correct password is no longer accepted (401), so BCrypt does not run on ordinary requests | `basicHeaderWithCorrectPasswordIsNoLongerAccepted`. 161 run, 1 failed (01:05): `Status expected:<401> but was:<200>` | `httpBasic` removed. `SecurityIntegrationTest`, `BookingControllerIntegrationTest` (its `book` helper) and `PerformanceNfrIntegrationTest` log in once and send the session. The first run after the change had 9 failures (01:07): `BookingControllerIntegrationTest` also used HTTP Basic; its helper was changed before the commit. 161 run, 0 failed (01:08) | No useful refactoring | `9942700` / `335a827` / – |
| 4 | A POST with a session but without a CSRF token is rejected with 403; `GET /api/auth/csrf` hands out the token without login | `requestWithSessionButWithoutCsrfTokenIsRejectedWith403` (`POST /api/bookings` and `POST /api/auth/logout`) and `csrfTokenIsHandedOutWithoutLogin`. 163 run, 2 failed (01:11): `Status expected:<403> but was:<400>` (CSRF was off, the request reached the booking rules) and `Status expected:<204> but was:<401>` | `csrf.spa()` (Spring Security 7: token in the `XSRF-TOKEN` cookie, sent back in `X-XSRF-TOKEN`); `GET /api/auth/csrf` open and answers 204. The two tests that check 401 for a POST without login now send a valid CSRF token, so the 401 still comes from the missing login (first run: 2 failed with 403, 01:13). The NFR test sends the token. 163 run, 0 failed (01:14) | No useful refactoring | `1e19aef` / `bc244ac` / – |

**Not TDD cycles:** the web client (`lms-front`: login once, no password or `Authorization` header kept in the browser, CSRF header on POST, logout on the server, login restored after a page reload with `GET /api/auth/me`; `68b7f32`), the NFR-06 restart check (`scripts/nfr06-restart-check.sh` logs in with a cookie jar and logs staff in again after the restart; `144404e`) and the NFR threshold (`3023438`). Checked by `npm run lint` and `npm run build` (Node 24 in a container), by the CI jobs, and by hand through nginx in the Docker Compose setup (2026-12-18): CSRF token 204; login without token 403; login 200 with `Set-Cookie: JSESSIONID=…; HttpOnly; SameSite=Lax`; `GET /api/places` with the cookie only 200; HTTP Basic 401; booking without CSRF token 403; logout 204 and both cookies deleted; the old cookie 401.

**Measurement (D-12):** CI run of `144404e` (2026-12-18, GitHub Actions, image ubuntu26 20261214.36.1, 2 CPUs): NFR-02 p95 136 ms (284 requests/s), NFR-01 p95 224 ms (144 requests/s), 0 HTTP 5xx, both met; before KAN-53 on the same kind of runner 1,315 ms and 1,405 ms (SRS Section 7). The 1,040 logins of the load test members take 40.3 s before the measurement and are not measured. From `3023438` a p95 above 500 ms fails the build again (CI green on 2026-12-18).

### Defects and findings

| ID | Found in | Problem | Fix | Commit |
|----|----------|---------|-----|--------|
| D-16 | CI run of `bc244ac` (2026-12-18), job `docker` | The NFR-06 restart check still sent HTTP Basic (`curl -u`); after KAN-53 Cycle 3 the API answered 401, the script found no members and places and stopped (`not enough seeded members or places`, exit code 1). The backend and frontend jobs were green. | The script logs in once per account with a cookie jar and the CSRF token, and staff logs in again after the restart (sessions are kept in memory and end with it). Checked locally on a fresh volume (NFR-06 met) and in CI | `144404e` |
| D-17 | KAN-53 Cycle 4, first draft of the Red test | `POST /api/bookings` with an empty body `{}` (no `placeId`) answers 500 (`The given id must not be null`) instead of 400. The defect existed before KAN-53; the Red test uses a complete body instead. | Open: not part of KAN-53; reported to the team | – |

## KAN-41 Cancellation and own booking list (Taşkın)

**Rules:** REQ-S-15 (CR-09): the booker, a member listed in the group booking or staff may cancel; any other member is rejected with `NOT_AUTHORIZED` and the booking stays unchanged. REQ-S-16 (SQ-06): a cancelled booking becomes Cancelled and keeps its interval; the overlap check looks only at Confirmed bookings, so the place is free at once (at 11:20 during 10:00–13:00 the hours 11:00–13:00 can be booked again); a member's cancelled hours still count toward the daily limit of every participant (Q-04). REQ-S-17: only a Confirmed booking that has not ended can be cancelled (`NOT_CANCELLABLE`). REQ-S-18: staff choose whether the hours count; without the choice `MISSING_LIMIT_CHOICE` (new reason code). Order (team decision, 2026-12-18): 404 for an unknown booking or account, then `NOT_CANCELLABLE`, then `NOT_AUTHORIZED` / `MISSING_LIMIT_CHOICE`. REQ-S-24: `GET /api/bookings/mine` lists the member's own bookings and the group bookings in which they are listed, split into upcoming (end time not passed) and past; an ended Confirmed booking is shown as `COMPLETED`; the cancel reason is not part of the answer (SQ-07).
**Code:** `service/impl/BookingServiceImpl.java` (`cancel`, `ensureCancellable`, `ensureMayCancel`, `myBookings`), `service/BookingService.java`, `entity/Booking.java` (`involves`), `controller/BookingController.java`, `repository/BookingRepository.java` (`findByMember`), `exception/CancellationRejectedException.java` (new), `exception/BookingRejectionReason.java`, `dto/CancelRequest.java`, `dto/MyBookingDto.java`, `dto/MyBookingsDto.java` (new), `mapper/BookingMapper.java` · **Tests:** `service/BookingCancellationIntegrationTest.java` (11 tests, fixed `Clock` `2026-12-15 11:20`), `controller/BookingCancellationApiIntegrationTest.java` (6 tests, `2026-12-14 09:00`), `controller/MyBookingsApiIntegrationTest.java` (5 tests, `2026-12-15 11:20`); `Europe/Istanbul`

### Cycles

All runs are local runs of `./mvnw test` (all backend tests) on 2026-12-18; every Red commit compiled cleanly. Before the cycles: 163 run, 0 failed.

| # | Behaviour | Red: failing test and reason | Green: change | Refactor | Commits (Red / Green / Refactor) |
|---|-----------|------------------------------|---------------|----------|----------------------------------|
| 1 | The booker cancels; the booking becomes Cancelled with reason `MEMBER`, its 2 hours still count, and another member can book the same hours at once (REQ-S-16) | `bookerCancelsOwnBooking`, `cancelledHoursAreFreeForAnotherMember`. `BookingService.cancel` was added with a body that returned the booking unchanged, so the tests compiled. 165 run, 1 failed and 1 error (18:30): `expected: <CANCELLED> but was: <CONFIRMED>` and `BookingOverlapException` (the booking still held the place) | `cancel` finds the booking (404 otherwise) and sets state `CANCELLED`, reason `MEMBER`, `countsTowardLimit` true. 165 run, 0 failed (18:45) | No useful refactoring: one short method | `9849b05` / `d2b922a` / – |
| 2 | Only the booker, a listed group member or staff can cancel (`NOT_AUTHORIZED`, REQ-S-15, CR-09); staff cancel with reason `STAFF` and their choice, without a choice `MISSING_LIMIT_CHOICE` (REQ-S-18) | `memberWhoIsNotPartOfTheBookingIsRejectedWithNotAuthorized` (own booking and group booking), `staffCancelsAnyBookingAndChoosesWhetherHoursCount` (`true` → 2 h, `false` → 0 h), `staffWithoutLimitChoiceIsRejected`; `NOT_AUTHORIZED` and `MISSING_LIMIT_CHOICE` added to `BookingRejectionReason` so the tests compiled. 170 run, 4 failed (18:49): twice `nothing was thrown`, twice `expected: <STAFF> but was: <MEMBER>`. `listedGroupMemberCancelsGroupBooking` passed on this run (anybody could cancel) and is not counted as Red | `CancellationRejectedException` (a `BookingRejectedException`, so the KAN-35 handler answers 400 `{"reason"}`); `cancel` looks up the account; staff need the choice; a member must be the booker or a participant. 170 run, 0 failed (18:52) | `Booking.involves(memberId)` holds the rule "booker or listed participant" (also used for the list). 170 run, 0 failed (18:55) | `68406b7` / `093f090` / `f1933bb` |
| 3 | A Cancelled booking or a booking whose end time has passed is rejected with `NOT_CANCELLABLE`, by a member and by staff (REQ-S-17) | `cancelledBookingIsNotCancellable` (reason and counted hours unchanged), `endedBookingIsNotCancellable` (ended yesterday, today at 10:00, and at 11:00 when it is 11:20; stored directly because the booking rules reject past intervals); `NOT_CANCELLABLE` added to the enum. 173 run, 2 failed (18:58): `nothing was thrown`. `cancellingDuringTheBookedTimeFreesTheStartedHourAndLaterHours` (SQ-06: 10:00–13:00 cancelled at 11:20, 11:00–13:00 booked again, 3 hours still count) passed on this run and is not counted as Red: no separate "freed hours" field is needed (`docs/03-uml.md`, Section 4) | The service gets the `Clock` bean; `NOT_CANCELLABLE` if the state is not `CONFIRMED` or the end is not after now; checked before the authority. 173 run, 0 failed (18:59) | `cancel` calls `ensureCancellable` and `ensureMayCancel`, like `create` calls its `ensure…` checks. 173 run, 0 failed (19:03) | `cd508ee` / `d7ef0ac` / `a376497` |
| 4 | `POST /api/bookings/{id}/cancel`: 200 with the booking, 400 with the reason, staff send `{"countsTowardLimit"}` (SRS Section 8.2) | `bookerCancelsAndGets200WithTheCancelledBooking`, `otherMemberGets400NotAuthorized`, `staffCancelsWithTheirChoiceAndGets200`, `staffWithoutChoiceGets400MissingLimitChoice`. 180 run, 4 failed (19:08): `Status expected:<200> but was:<404>` or `<400> but was:<404>` (no endpoint). `unknownBookingGets404` and `cancelWithoutLoginGets401` passed on this run and are not counted as Red | `BookingController.cancelBooking` (`hasAnyRole('MEMBER', 'STAFF')`, the actor from the session, optional `CancelRequest` body). 180 run, 0 failed (19:11) | No useful refactoring: the method only calls the service | `2723167` / `4b0e7a2` / – |
| 5 | `GET /api/bookings/mine`: own and listed group bookings, upcoming (also in use) and past, `COMPLETED` for an ended booking, no cancel reason, `countedHours`; 403 for staff (REQ-S-24, CR-09, SQ-07) | `listsOwnAndListedGroupBookingsSplitIntoUpcomingAndPast`, `eachBookingShowsPlaceBookerAndCountedHours`, `cancelReasonIsNotShown` (a booking cancelled by staff), `staffGets403`. 185 run, 4 failed (19:13): `Status expected:<200> but was:<404>`, `<403> but was:<404>` and twice `No value at JSON path`. `listWithoutLoginGets401` passed on this run and is not counted as Red | `findByMember` (booker or participant, any state); `myBookings` splits by the end time and sorts (upcoming by start, past latest first); `MyBookingDto`, `MyBookingsDto`; `GET /mine` for members. 185 run, 0 failed (19:14) | `BookingMapper.mapToMyBookingDto` builds the list item and shares the participant mapping with `mapToBookingDto`; the service only decides `COMPLETED`. 185 run, 0 failed (19:17); `./mvnw verify` with the JaCoCo check passed | `1d8cd20` / `4baff55` / `9fafd00` |

**Not TDD cycles:** `notCancellableComesBeforeNotAuthorized` (`9a81f04`) fixes the order decided by the team; it passed when it was added. To check that it can fail, the two checks were swapped for one local run: the test failed with `expected: <NOT_CANCELLABLE> but was: <NOT_AUTHORIZED>`; the code was restored before the commit. The web client (screen 04 My bookings with the tabs Upcoming and Past, cancel dialog with the freed hours and the counted hours; "Your booked hours on <day>: n of 3" on the search page, UQ-01) is checked by `npm run lint` and `npm run build` (Node 24 in a container) and by hand in the browser through nginx in the Docker Compose setup (2026-12-18): cancel and list, the cancel dialog, the booked hours line, the menu for staff. The first lint run failed (`react-hooks/set-state-in-effect`: the list was loaded by calling a state-setting function in the effect); the page now loads in the effect itself, as `SearchPage` does. The API answers were also checked with curl through nginx: `NOT_AUTHORIZED`, `NOT_CANCELLABLE`, `MISSING_LIMIT_CHOICE`, 404, 403 for staff on `GET /api/bookings/mine`, no cancel reason in the list.

## KAN-47 Staff booking management (Taşkın)

**Rules:** REQ-U-06, REQ-S-24 (staff): staff see all bookings of one day (without a date: the library's today), in every state, sorted by start and place code; an ended Confirmed booking is shown as `COMPLETED`. Filters (team decisions, 2026-12-18): `place` is the full place code, case ignored; `member` is a part of the name or email of the booker or of a listed group member (CR-09), case ignored; `state` is the shown state (`CONFIRMED`, `CANCELLED`, `COMPLETED`), an unknown state is rejected with 400. Members get 403. REQ-S-18 (staff cancel with the count choice, `MISSING_LIMIT_CHOICE` without it) was implemented in KAN-41; UQ-06 (one choice for the whole group) follows from it, because the choice is stored once on the booking and the daily limit adds the counted hours of the booking for every participant.
**Code:** `service/impl/BookingServiceImpl.java` (`allBookings`, `matchesMember`, `displayState`), `service/BookingService.java`, `controller/BookingController.java`, `repository/BookingRepository.java`, `entity/User.java` (`fullName`), `dto/StaffBookingDto.java`, `dto/DisplayState.java` (new), `dto/MyBookingDto.java`, `mapper/BookingMapper.java` · **Tests:** `controller/StaffBookingsApiIntegrationTest.java` (12 tests, fixed `Clock` `2026-12-15 11:20`, `Europe/Istanbul`), 3 tests added to `service/BookingCancellationIntegrationTest.java`

**Not a TDD cycle:** `staffChoiceForAGroupBookingAppliesToEveryGroupMember` (UQ-06; with `true` a listed group member is rejected with `DAILY_LIMIT` for one more hour that day, with `false` the hour is accepted) and `staffCancelDuringTheBookedTime` (`e03cbed`). Both passed when they were added (188 run, 0 failed, 20:18): the staff cancellation of KAN-41 already covers the first two acceptance criteria of KAN-47.

### Cycles

All runs are local runs of `./mvnw test` (all backend tests) on 2026-12-18; every Red commit compiled cleanly. Before the cycles: 188 run, 0 failed.

| # | Behaviour | Red: failing test and reason | Green: change | Refactor | Commits (Red / Green / Refactor) |
|---|-----------|------------------------------|---------------|----------|----------------------------------|
| 1 | `GET /api/bookings` lists all bookings of the chosen day for staff, sorted by start and place code, `COMPLETED` for an ended booking; without a date, today; 403 for members | `staffSeeAllBookingsOfTheChosenDay`, `eachBookingShowsPlaceBookerAndGroup`, `withoutDateTheBookingsOfTodayAreListed`, `anotherDayListsOnlyItsBookings`, `memberGets403`. 194 run, 5 failed (20:21): `Status expected:<200> but was:<405>` (three times; `/api/bookings` had only `POST`) and twice `No value at JSON path`. `withoutLoginGets401` passed on this run and is not counted as Red | `findByStartGreaterThanEqualAndStartBefore`; `allBookings(date)` with the `Clock` for today; `StaffBookingDto` (with `bookerEmail`), `BookingMapper.mapToStaffBookingDto`; `GET /api/bookings` with `hasRole('STAFF')`. 194 run, 0 failed (20:25) | The rule "an ended Confirmed booking is COMPLETED" was in the member list and the staff list; both call `displayState`. 194 run, 0 failed (20:34) | `b531a5b` / `55dcb67` / `c85ae06` |
| 2 | Filters `place` (full code, case ignored) and `member` (part of the name or email of the booker or a listed group member), combined | `placeFilterMatchesTheCodeIgnoringCase` (`i-05`), `memberFilterMatchesTheBookerOrAListedGroupMember` (`ZEYNEP`: Ali's group booking and Zeynep's seat), `memberFilterMatchesAPartOfTheEmail`, `filtersAreCombined`. 198 run, 4 failed (20:36): for example `Expected: iterable containing [<3>] but: item 0: was <1>` (the filters were ignored) | `allBookings(date, place, member)` filters the bookings of the day: `equalsIgnoreCase` for the place, `matchesMember` for the booker and the participants (`Locale.ROOT`). 198 run, 0 failed (20:38) | `User.fullName()` replaces three copies of first name plus last name (mapper, member filter, `withBooker` of KAN-40). 198 run, 0 failed (20:42) | `96581cc` / `f417898` / `33a5ab8` |
| 3 | Filter `state` by the shown state; an unknown state is rejected with 400 | `stateFilterUsesTheShownState` (`CONFIRMED` returns only bookings that have not ended, `COMPLETED` the ended Confirmed booking), `unknownStateGets400` (`DONE`). 200 run, 2 failed (20:44): `Expected: iterable containing [<2>, <4>] but: item 0: was <1>` and `Status expected:<400> but was:<200>` | New enum `DisplayState` as request parameter (Spring rejects an unknown value with 400); the filter compares it with the shown state. 200 run, 0 failed (20:48) | `displayState` returns `DisplayState`, and `MyBookingDto` and `StaffBookingDto` use it instead of a string; the JSON answers stay the same (the KAN-41 list tests are unchanged). `./mvnw verify` with the JaCoCo check: 200 run, 0 failed (20:51) | `b70cf2d` / `2694c5b` / `6619e8b` |

**Not TDD:** the staff screens in `lms-front` (screen 06: All bookings as the staff start page with the filters date, place, member and state; group members shown on request; cancel dialog with "Yes, they count" and "No, they do not count" without a default, "Cancel booking" enabled only after a choice; staff menu shown only to staff; the old staff hint on the search page removed). Checked by `npm run lint` and `npm run build` (Node 24 in a container) and by hand in the browser through nginx in the Docker Compose setup (2026-12-18): staff start page and menu, date, member and state filters, the disabled "Cancel booking" before a choice, cancellation with "No, they do not count", and afterwards the member's list (Cancelled, no actor) and "0 of 3" booked hours. The API answers were also checked with curl through nginx (filters, 400 for an unknown state, 403 for a member).

**Not implemented:** the acceptance criterion "approves or rejects a Requested booking (CR-11)". The card was written for the first version of CR-11 (approval step, KAN-42, 2026-12-16); in the meeting of 2026-12-18 the client rejected the approval step and chose "at most 2 bookings per day" (CR-11 in `docs/08-change-and-risk-log.md`, KAN-42), so there is no Requested state. The team was asked to remove the criterion from the card.
