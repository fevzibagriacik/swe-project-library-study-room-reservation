# Final Report

Jira: KAN-67, KAN-74 · Version: 1.1 · Data as of: 2026-12-30 (product as on `main` at `d6107da`; final release [`v1.0.0`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/releases/tag/v1.0.0)), process metrics until 2026-12-30 17:35

This report explains the result of the project and the decisions behind it (course guide
Section 10). Details and evidence stay in the linked documents; the
[evidence index](07-evidence-index.md) leads to all of them. How to use the product is in the
[quick-start guide](14-quick-start.md).

> **The client of this project is simulated.** The Library Manager is role-played by Serhat, a
> team member ([client profile](04-client-reviews.md#1-simulated-client-profile)). Client
> decisions named in this report are decisions of this role.

## 1. Summary

- **Product:** library members find and book study places; library staff manage bookings,
  closures, closed days and member blocks.
- **Requirements:** all 12 user requirements and all 26 system requirements are implemented
  ([traceability](02-srs.md#12-traceability)).
- **Quality:** 340 automated tests pass at the end of KAN-73
  ([log](06-tdd-defect-log.md#kan-73-deferred-defects-d-17-d-18-and-d-20-fixed-fevzi)). Five of six non-functional
  requirements are met. **NFR-04, group booking on a phone, is not met** (Section 5.3).
- **Requirement changes:** 11 accepted changes; CR-11 changed a rule that was already
  implemented (Section 4).
- **Client acceptance:** the simulated client accepted the product without corrections on
  2026-12-23, after all ten steps of the acceptance scenario
  ([record](meetings/acceptance-review-plan.md#record-of-the-session)).
- **Delivery:** versioned images, a rehearsed upgrade and a rehearsed rollback (Section 5.5).
- **Known defects:** none open. All 20 recorded defects are fixed (Section 5.4).
- **Final release:** [`v1.0.0`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/releases/tag/v1.0.0) contains the floor plans (KAN-72) and the last
  three defect fixes (KAN-73), which came after `v0.9.0`. The final checks were made on `v0.9.0`,
  before them (Section 6).
- **Evidence:** all links are in the [evidence index](07-evidence-index.md). The repository is
  public; the Jira items and their status history are also exported to
  [`docs/evidence/jira/`](evidence/jira/).

## 2. Product Scope

| Users | What they can do | Requirements |
|-------|------------------|--------------|
| Members | Search free places in a list or on a floor plan, book 1 to 3 hours, book a group room for a group, see and cancel bookings, read messages about changes | REQ-U-01 … REQ-U-05, REQ-U-12 |
| Staff | See and cancel all bookings, close a place for maintenance, enter closed days, warn and block members, see the usage report | REQ-U-06 … REQ-U-10 |
| Both | Log in; the role decides what a user sees and does | REQ-U-11 |

The catalogue holds 324 synthetic places: 288 seats, 20 individual rooms and 16 group rooms
([REQ-S-01](02-srs.md#req-s-01-place-catalogue)). The main workflow (search, book, reject an
overlapping request, cancel, place free again) runs as an automated acceptance test together with
scenarios S-01 to S-05 ([traceability](02-srs.md#12-traceability)).

**Not in this version.** The client agreed to each of these deferrals
([deferred features](08-change-and-risk-log.md#3-deferred-features)):

| Feature | Effect for the users |
|---------|----------------------|
| Integration with external calendars | Members enter a booking in their own calendar themselves |
| Recurring bookings | A weekly booking is made one by one |
| Email or SMS notifications | Members learn about a change only when they open the web client |
| Automatic no-show detection | Staff cancel the booking of a member who does not come |
| Ending a closure early, removing a closed day | The place or day stays closed until the end that was entered |

## 3. Important Decisions

The full list with alternatives is in the
[architecture decisions](03-uml.md#72-decisions-and-trade-offs).

| Decision | Reason | Price we paid |
|----------|--------|---------------|
| Kanban with XP practices ([proposal](01-proposal.md#1-team-and-method)) | Members have different course schedules; a continuous flow with WIP limits fits better than fixed Sprints | No Sprint Review as a fixed checkpoint; we use weekly flow metrics instead (Section 8.1) |
| One API, one web client, SQLite (AD-01, AD-02) | One system that is easy to build, test and deploy; no database server | One writer at a time; the system runs on one machine |
| Booking rules as plain Java classes (AD-03) | Rules can be developed test-first, with fast tests and a fixed clock | Services must load the data and pass it to the rules |
| Every transaction takes the write lock at its start (AD-07) | Simultaneous requests for one place run one after another, so exactly one is accepted | Under heavy load requests wait for the lock; this led to D-18, fixed in KAN-73 |
| Login once with a server session (AD-06) | HTTP Basic checked the password hash on every request and made NFR-01 and NFR-02 fail (D-12) | Sessions are in memory: everybody logs in again after a restart |

AD-06 replaced our own first decision. HTTP Basic was simple to build, and only the measurement
in CI showed its cost ([root cause analysis](06-tdd-defect-log.md#root-cause-analysis-d-12)).

## 4. Requirement Changes

CR-01 to CR-11 are recorded with reason, impact and client decision in the
[change log](08-change-and-risk-log.md#13-changes). CR-01 to CR-10 came before the affected rules
were implemented, so they changed documents only. CR-11 changed working code.

### CR-11: at most 2 bookings per day

The client chose this change in the meeting of 2026-12-18. All details are in the
[impact analysis](08-change-and-risk-log.md#15-cr-11-impact-analysis-at-most-2-bookings-per-day).

| | |
|---|---|
| **Old criterion** (REQ-S-11, version 2) | More than 3 counted hours on one day are rejected with `DAILY_LIMIT`. The number of bookings is not limited |
| **New criterion** (REQ-S-11, version 3) | As before, and a third counted booking on one day is rejected with `DAILY_BOOKING_COUNT`. Example: with 09:00–10:00 and 12:00–13:00 booked, 15:00–16:00 is rejected |
| **Also revised** | REQ-S-12 (simultaneous requests), REQ-S-22 (rejection reasons), FS-01 and DT-01 |
| **Implementation** | KAN-46, three TDD cycles ([log](06-tdd-defect-log.md#kan-46-at-most-2-bookings-per-day-requirement-change-cr-11-ömer)) |
| **Revised tests** | 17 new test methods (30 runs). No existing test was changed or removed, because the 3-hour limit stays |

| Regression run | Tests | Failed |
|----------------|------:|-------:|
| `main` before the change (`f90c8b2`) | 264 | 0 |
| New tests, old code (`99a440d`) | 281 | 20, all of them new tests |
| End of the code change (`9c217ba`) | 291 | 0 |
| End of the item, with the 3 NFR tests | 294 | 0 |
| After merging `main` (`2427b49`) | 321 | 0 |

The second and third run leave out the 3 NFR tests.

## 5. Testing Outcomes

### 5.1 Test-driven development

The [TDD log](06-tdd-defect-log.md) records 74 cycles in 20 work items, and every member has
their own cycles:

| Member | Cycles | Items |
|--------|-------:|-------|
| Taşkın | 31 | KAN-35, 38, 41, 45, 47, 49, 53, 57, 60 |
| Hasan | 12 | KAN-29, 48, 50 |
| Ömer | 11 | KAN-40, 46 |
| Fevzi | 10 | KAN-30, 31, 52, 73 |
| Serhat | 10 | KAN-28, 36 |

The numbers show where the rules were implemented, not how much each member contributed; the
[contribution table](07-evidence-index.md#3-contribution-of-each-member) covers the other work.
Tests that passed on their first run are marked in the log and not counted as Red. The first
cycle of KAN-28 has no separate Red commit.

### 5.2 Automated checks

- **Tests:** 338 run, 0 failed on `v0.9.0`, in CI and on a laptop on 2026-12-21
  ([SRS, NFR-01](02-srs.md#nfr-01-booking-response-time)). 340 run, 0 failed on a laptop on
  2026-12-23, after the two new tests of KAN-73
  ([log](06-tdd-defect-log.md#kan-73-deferred-defects-d-17-d-18-and-d-20-fixed-fevzi)).
- **Web client:** it has no automated tests of its own. CI checks its code style and its build;
  the screens, also the floor plans, were checked by hand
  ([UI review](10-ui-design.md#9-ui-review-after-implementation)).
- **Coverage:** the build fails below 80 % line coverage of the booking rules and services
  ([DEV-05](02-srs.md#12-traceability)).
- **Acceptance:** 11 automated tests for Q-17 and S-01 to S-05
  ([traceability](02-srs.md#12-traceability)).
- **Fault injection:** a wrong comparison in the overlap rule was found by 2 failing tests of 114
  ([KAN-54](06-tdd-defect-log.md#kan-54-controlled-fault-injection-on-the-overlap-rule-fevzi)).
- **A real CI failure and its fix:** the login change broke the restart check. Only the `docker`
  job noticed it (D-16, [analysis](06-tdd-defect-log.md#d-16-restart-check-used-the-old-login-configuration)).

### 5.3 Non-functional requirements

Final checks on `v0.9.0`; conditions and all runs are in
[SRS Section 7](02-srs.md#7-non-functional-requirements).

| Requirement | Threshold | First result | Result on `v0.9.0` | State |
|-------------|-----------|--------------|--------------------|-------|
| NFR-01 Booking response time | p95 ≤ 500 ms, 0 % HTTP 5xx | 1,405 ms (2026-12-15) | 361 ms, 0 HTTP 5xx (CI) | Met |
| NFR-02 Search response time | p95 ≤ 500 ms, 0 % HTTP 5xx | 1,315 ms (2026-12-15) | 201 ms, 0 HTTP 5xx (CI) | Met |
| NFR-03 Staff close a place without training | 3 of 3 participants, each ≤ 2 min | – | 3 of 3, longest 66.3 s | Met |
| NFR-04 Group booking on a phone | 3 of 3 participants, each ≤ 3 min | 1 of 3 | 2 of 3 in the repeat, longest 55 s | **Not met** |
| NFR-05 Stored passwords | 0 passwords without a BCrypt hash | 0 of 6,022 | 0 of 6,022 | Met |
| NFR-06 Data kept after a restart | 100 % | 100 of 100 bookings | 100 of 100 bookings, 324 places, 22 accounts | Met |

Limits of these results:

- **NFR-01 varies between runs.** One CI run of 2026-12-19 gave 691 ms and failed the build
  ([KAN-46 findings](06-tdd-defect-log.md#kan-46-at-most-2-bookings-per-day-requirement-change-cr-11-ömer)).
- **The database connection changed after these checks.** Since KAN-73 the application uses one
  connection instead of five. Four runs on a laptop gave a p95 of 164–204 ms for NFR-01 and
  89–104 ms for NFR-02, with 0 HTTP 5xx. The SRS does not count them as a check of a release.
- **NFR-01 and NFR-02 were not repeated with Docker Compose,** because no load client can send
  the workload to a running system from outside.
- **NFR-03:** the database was not reset before the second participant.
- **NFR-04:** two participants of the first run used a desktop browser in phone view, and one of
  them failed because the database was not reset. The repeat followed the procedure. There the one
  failure was a wrong booking, an individual room instead of a group room, not a slow one.

### 5.4 Defects

The [defect summary](06-tdd-defect-log.md#defect-summary) lists 20 defects: 5 High, 5 Medium and
10 Low. All are fixed. On 2026-12-20 the team deferred the last three (D-17, D-18, D-20); KAN-73
fixed them on 2026-12-23. The most serious was D-18: after a lock timeout a booking could be stored
although the member got an error. A test that failed before the fix now checks this in every build.

Three findings changed how we work:

| Defect | What we changed |
|--------|-----------------|
| D-10: simultaneous requests ended in a server error instead of `OVERLAP` | Every transaction takes the write lock first (AD-07); concurrency tests run on every pull request |
| D-05, D-07, D-09: tests and code depended on the date or time zone of the computer | Tests use a fixed clock; the application uses the library's time zone |
| D-12: the password hash was checked on every request | Login with a session (AD-06); a p95 above 500 ms fails the build |

### 5.5 Deployment and recovery

| Check | Result | Record |
|-------|--------|--------|
| Upgrade `v0.1.0` → `v0.9.0` with data | 38 s; 8 of 8 bookings unchanged | [Section 9](12-deployment.md#9-upgrade-and-rollback-rehearsal) |
| Rollback to `v0.1.0` | 75 s; the 8 bookings are back, the 1 booking made on `v0.9.0` is lost, as expected | [Section 9](12-deployment.md#9-upgrade-and-rollback-rehearsal) |
| Backup and restore after a deleted volume | 6 s and 7 s; 8 of 8 bookings unchanged | [Section 6.1](12-deployment.md#61-rehearsal) |
| Broken deployment (controlled exercise) | Detected after 7 s, repaired in 9 s, no data lost | [Section 8](12-deployment.md#8-failed-deployment-exercise-controlled) |
| Setup of `v0.9.0` by a member who did not build it | About 3 min from `git clone`, after about 21 min for Docker and WSL | [Section 10](12-deployment.md#10-independent-setup-of-v090) |

The last setup was planned with the README only. The member also had help from an AI assistant, so
it does not prove that the README alone is enough.

## 6. Unresolved Limitations

State of `v1.0.0`: the code of `main` on 2026-12-26, with KAN-72 and KAN-73. No defect is open
([defect log](06-tdd-defect-log.md#open-defects)).

| Limitation | Practical effect | Workaround |
|------------|------------------|------------|
| NFR-04 is not met | Some first-time users will not manage a group booking on a phone. On a narrow screen the *Book* button is cut off, and messages can be above the visible part ([problems seen](10-ui-design.md#91-usability-checks-on-v090-kan-61)) | Scroll sideways and up, or use a laptop |
| The final checks were made on `v0.9.0`, before KAN-72 and KAN-73 | No repeat of the usability tests, the upgrade and the rollback with the later changes is recorded | The automated tests and the restart check (NFR-06) run in CI on every pull request |
| Floor plans show closed places like booked ones | Members cannot see why a place is not available ([UI review](10-ui-design.md#9-ui-review-after-implementation)) | Choose another place or time |
| No automated tests of the web client | Mistakes on the screen are found only by hand, as D-20 was | Manual check before a release |
| SQLite on one machine | No second instance to take over; one writer at a time | Backup before every upgrade |
| Sessions in memory | Every restart logs all users out | Log in again |
| Images for `linux/amd64` only | Slower start on Apple Silicon, under emulation | [Setting in Section 4.3](12-deployment.md#43-start-a-published-version) |
| Simulated client, synthetic data | The rules were never checked by a real library | None in this project |

## 7. Deviations from the Plan

| Plan | What happened | Reason and effect |
|------|---------------|-------------------|
| 6 group study rooms ([proposal](01-proposal.md#2-client-profile)) | 324 places of three types, with relocation, closed days, warnings and a message box | The client interview showed a larger need. More staff functions than planned; scope growth (R-03) stayed one of the highest risks |
| Six weeks in the course guide | Five weeks, 2026-11-28 to 2027-01-01 ([schedule](01-proposal.md#15-schedule)) | The progress report was given in the middle of the project, in week 3 |
| A team meeting every week | Three team meetings have [notes](meetings/), all in week 1; the rule was removed on 2026-12-15 ([working agreement 1.3](00-working-agreement.md#8-changing-this-agreement)) | Metrics, improvements and changes to the agreement may be decided in a pull request instead |
| A risk review at every checkpoint | Weeks 2 and 3 not held; the review of week 5 was held early, on 2026-12-20 ([risk reviews](08-change-and-risk-log.md#21-risk-reviews-at-checkpoints)) | Between the reviews of 2026-12-05 and 2026-12-20 only R-01 and R-04 were updated, each in its own work item |
| Change challenge (1) or (2) of the proposal | The client chose (1), CR-11 | An early draft named (2) and a client session that did not take place. The review of pull request #34 found the error and the text was corrected |
| Floor plans as part of the search | Not in `v0.9.0`; built in KAN-72 on 2026-12-23; in `v1.0.0` | The team proposed to leave the plans out; the client did not accept this on 2026-12-20 ([feedback](04-client-reviews.md#5-weekly-client-feedback)). They were built after the usability tests, so they were not part of them |

## 8. Process Learning

### 8.1 Flow

| Week | Items done | Average cycle time (days) | Returned from Review |
|------|-----------:|--------------------------:|---------------------:|
| 1 | 9 | 1.42 | 6 of 9 |
| 2 | 8 | 0.90 | 2 of 8 |
| 3 | 22 | 1.39 | 7 of 22 |
| 4 | 18 | 1.13 | 7 of 18 |
| 5 (until 2026-12-30 17:35) | 4 | 2.88 | 2 of 4 |

Week 5 was recorded before its end, with the data until 2026-12-30 17:35. It has only four items,
three documents and the version change for the release, so it cannot be compared with the other
weeks. KAN-74 (this update, the tag and the release `v1.0.0`) started after that time.

Source: [process metrics](05-process-metrics.md#2-weekly-summary).

### 8.2 Process improvements

| Improvement | Before | After | What we can say |
|-------------|--------|-------|-----------------|
| 1. Pull request template with a self-review list | Week 1: 6 of 9 items returned from Review; average cycle time 1.42 days | Week 2: 2 of 8, 0.90 days. Week 3: 7 of 22, 1.39 days. Week 4: 7 of 18, 1.13 days. Week 5: 2 of 4, 2.88 days | In weeks 2 to 4 the share of returns stayed below week 1 (67 %), but it rose from week 2 on: 25 %, 32 %, 39 %. The cycle time was lower in weeks 2 and 4 and about the same in week 3. Week 5 has too few items to compare |
| 2. Large items are split before they start | 2 of 10 items took more than 2 days; average 2.08 days | First measurement (2026-12-19): 0 of 14 items, average 0.28 days. End of week 4: 4 of 24 items, average 0.94 days. 2026-12-26: 5 of 26 items, average 1.13 days. 2026-12-30: 6 of 28 items, average 1.22 days | The average is still lower, but the share of items over 2 days did not fall (20 % before, 21 % on 2026-12-30). The first measurement covered a short period and looked too good. Only 4 of the 28 items came from a split, so we cannot credit the splitting alone |

Source: [process improvements](05-process-metrics.md#6-process-improvements).

### 8.3 What each member learned

In the members' own words.

**Serhat:** "Tracking cycle times and review returns helped me understand how to identify
bottlenecks and evaluate process improvements using actual project data. Managing versioned
releases also taught me the importance of automated CI checks, reproducible deployments and clear
release records, especially when other team members depend on a stable version to continue their
work."

**Ömer:** "Working with small, reviewed pull requests showed me that documents need the same care
as code: two parallel items that both raised the SRS and UI design versions conflicted, and a file
committed with different line endings looked fully changed, so keeping the branch up to date with
main and checking the diff before review saves time."

**Hasan:** "Working with CI checks, test-first development with a fixed Clock and regular pull
request reviews helped us catch mismatches between the SRS and the code before integration, and the
reviews I received showed that a reviewer also finds problems in plans and documents, such as a test
step that would have blocked the later ones. Updating the traceability matrix with each card showed
me the practical value of keeping requirements, code and tests in sync, and that documents must be
checked against main again before merging because they go out of date quickly."

**Fevzi:** "Writing the failing test first (Red, Green, Refactor) made the business rules and their
edge cases clear before the code, and the concurrency test of KAN-31 found server errors for
simultaneous requests that manual checks would have missed. The usability tests of KAN-61 showed
that passing tests are not enough: real users booked the wrong room type and missed messages above
the visible part of the phone screen, so a requirement is only verified when real users try it."

**Taşkın:** "Measuring the response times in CI showed me that the slow part was not the booking
logic but the password check on every request, so I learned to look for the cause with data before
changing the code. Rehearsing the upgrade, the rollback and the restore showed me that a recovery
plan is reliable only after someone has tried it: only then did we see that the published images
need an extra setting on my Mac. A review also found a time zone error that my tests could not show,
because my laptop was already set to Istanbul time."

## 9. Change History

| Version | Date | Change | Jira |
|---------|------|--------|------|
| 0.1 | 2026-12-24 | First draft with the data of 2026-12-23 | KAN-67 |
| 0.2 | 2026-12-24 | Floor plans (KAN-72) and the fixes of D-17, D-18 and D-20 (KAN-73) included | KAN-67 |
| 0.3 | 2026-12-26 | Process metrics of week 4; both process improvements measured again (Section 8) | KAN-67 |
| 1.0 | 2026-12-26 | Process metrics of week 5 (until 2026-12-26 16:50); third measurement of process improvement 2; list of open points removed | KAN-67 |
| 1.1 | 2026-12-30 | Final release `v1.0.0`; week 5 with all items until 2026-12-30 17:35; fourth measurement of process improvement 2; Jira export, public repository and client acceptance of 2026-12-23 (Section 1) | KAN-74 |
