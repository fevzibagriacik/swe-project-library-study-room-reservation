# Demonstration Plan

Jira: KAN-69 · Status: **draft** · Last updated: 2026-12-26

Plan for a team demonstration of about fifteen minutes (course guide Section 11): what is shown,
by whom, with which link and for how long. It also prepares the individual defense, in which the
instructor may pick a requirement and ask for its source, current statement, code change, tests
and release.

Cells marked **OPEN** are not done yet.

## 1. Scope of this item

**Source:** team decision in the team chat.

No team presentation takes place, so this item delivers the plan only. The acceptance criteria
change as follows:

| Acceptance criterion of KAN-69 | In this item |
|--------------------------------|--------------|
| The plan covers the nine required steps | Kept: Section 2 |
| One rehearsal with `v1.0.0` took about fifteen minutes; its findings are fixed | **Removed**: no presentation (source above) |
| Every member presents one part and can explain one own change from requirement to release | Changed: no part is presented; Section 4 lists one own change per member for the individual defense |
| The demo data can be reset; the demo works without an internet connection | Kept: Section 3 |
| Unfinished features shown in the demo are labelled as unfinished | Kept: Section 5 |

## 2. Steps

The speakers are a first proposal; the team may swap them. Every member has at least one step. Times add up to 15 minutes.

| # | Step | Speaker | Time | What is shown | Link |
|---|------|---------|-----:|---------------|------|
| 1 | Client problem and scope | Serhat | 1.5 min | The paper sheet at the desk and its problems; what the first version must do: search, book, overlap rejected, cancel (Q-17) | [Proposal](01-proposal.md), [current problems](04-client-reviews.md#18-current-problems), [interview Q-17](04-client-reviews.md#21-questions-and-answers) |
| 2 | Normal workflow | Ömer | 3 min | In the web client: log in as a member, search a date and time, choose a place on the floor plan, book it, see it in "My bookings", cancel it | http://localhost:3000; scenario [S-01](04-client-reviews.md#31-scenario-s-01-normal-booking); test `AcceptanceScenariosIntegrationTest#Q17_searchBookOverlapRejectedCancelPlaceFreeAgain` |
| 3 | Invalid or boundary case | Fevzi | 1.5 min | A second member requests the same place and hour: rejected with the reason `OVERLAP`; a back-to-back hour is accepted | Scenario [S-02](04-client-reviews.md#32-scenario-s-02-conflicting-and-simultaneous-requests); tests `AcceptanceScenariosIntegrationTest#S02_overlappingRequestIsRejectedWithTheReason`, `#S02_E1_backToBackRequestIsAccepted` |
| 4 | One TDD cycle | Taşkın | 2 min | Red, Green and Refactor commits of one rule, with the failing test output of Red | [Evidence index, Section 2](07-evidence-index.md#2-tdd-cycles-one-per-member) (one cycle per member), [TDD log](06-tdd-defect-log.md) |
| 5 | Requirement-to-test trace | Hasan | 2 min | One row from source to release, e.g. REQ-U-03 (group room booking): source BR-09 / Q-11 → criterion → tests → code → items → status | [SRS Section 12](02-srs.md#12-traceability) |
| 6 | CI run | Fevzi | 1 min | The three jobs (backend, frontend, docker) of a pull request; a failed run and its fix | [Failed run](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/actions/runs/50171335958), [fix `144404e`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/144404ed39142a0c5ebbd4b6d198228e6f403742), [green run](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/actions/runs/50172419537) |
| 7 | Delivered package | Hasan | 1.5 min | The release, its images and the start with `docker-compose.release.yml` | **OPEN**: release `v1.0.0` (KAN-68); [releases](12-deployment.md#4-releases), [start a published version](12-deployment.md#43-start-a-published-version) |
| 8 | One requirement change | Serhat | 1.5 min | CR-11 (at most 2 counted bookings per day): client decision, impact analysis, tests and code; in the web client a third booking of the day is rejected | [CR-11 in the change log](08-change-and-risk-log.md#13-changes), [impact analysis](08-change-and-risk-log.md#15-cr-11-impact-analysis-at-most-2-bookings-per-day); test `AcceptanceScenariosIntegrationTest#S01_CR11_thirdBookingOfTheDayIsRejected` |
| 9 | One process improvement | Taşkın | 1 min | Improvement 2 (large items split before they start), with the values before and after | [Process improvements](05-process-metrics.md#6-process-improvements) |
| | **Total** | | **15 min** | | |

## 3. Demo environment

- **Version:** the published images of `v1.0.0` (**OPEN**, KAN-68), started as in
  [Section 4.3 of the deployment document](12-deployment.md#43-start-a-published-version).
- **Without an internet connection:** pull the images before the demo
  (`docker compose -f docker-compose.release.yml pull`), then start them with `up -d`. Open the
  GitHub and Jira pages of Section 2 beforehand, or use the archive stored with the release
  ([evidence index, Section 5](07-evidence-index.md#5-archive-stored-with-the-release)).
- **Reset the demo data:** `docker compose -f docker-compose.release.yml down -v` deletes the
  database volume; on the next `up -d` the backend loads the synthetic places and test accounts
  again (README, "Resetting the synthetic seed data"). Bookings made in a demo are then gone.
- **Accounts:** the synthetic test accounts of the README; no real personal data.

## 4. One own change per member (individual defense)

Each member can explain one change from the requirement to the release. The changes are a first
proposal taken from the [evidence index](07-evidence-index.md#2-tdd-cycles-one-per-member) and the
[traceability table](02-srs.md#12-traceability); **each member checks their own row** and replaces
the change if another one fits better. "First release" is the first tag that contains the merge of
the pull request; every change is also in `v1.0.0`.

| Member | Change | Requirement | Tests | Code | First release |
|--------|--------|-------------|-------|------|---------------|
| Fevzi | KAN-31: simultaneous requests create exactly one booking | REQ-S-10 (REQ-C17, S-02 E7, R-01) | `BookingConcurrencyIntegrationTest` | [PR #26](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/pull/26) | `v0.1.0` |
| Hasan | KAN-48: maintenance closure and relocation | REQ-U-07, REQ-S-19 | [KAN-48 Red `255e751`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/255e75136631a50078f0043b9cda4dd3820c3efc) | [PR #45](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/pull/45) | `v0.9.0` |
| Serhat | KAN-36: daily limit and one place at a time | REQ-S-11, REQ-S-13 | [KAN-36 Red `ac99d03`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/ac99d03bda486a70ed66801192dd70f287f17c2f) | [PR #35](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/pull/35) | `v0.1.0` |
| Ömer | KAN-40: group bookings | REQ-U-03, REQ-S-14 | [KAN-40 Red `75becff`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/75becffc3714ac1137ca09559ef010709dc0685c) | [PR #37](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/pull/37) | `v0.1.0` |
| Taşkın | KAN-41: cancellation and own booking list | REQ-U-05, REQ-S-17 | [KAN-41 Red `cd508ee`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/cd508ee3142a0385ddf2f971d270754ea8d818af) | [PR #39](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/pull/39) | `v0.1.0` |

## 5. Limitations and unfinished features

No feature in the demo is unfinished. If one of the following comes up in the demo or the defense,
it is named as a limitation or as not in this version (state on 2026-12-24; check again for
`v1.0.0`):

| Topic | Practical effect | Source |
|-------|------------------|--------|
| Sessions are kept in memory | Every user logs in again after the API restarts | README "Known limitations", decision AD-06 |
| Closed places on the floor plan | Shown like booked places, because the member API does not tell them apart | `docs/10-ui-design.md` Section 9 |
| Not in this version: external calendars, recurring bookings, email or SMS notifications, automatic no-show detection, ending a closure early | See the effects in the table of deferred features | [Deferred features](08-change-and-risk-log.md#3-deferred-features) |

No defect is open: D-17, D-18 and D-20 are fixed in KAN-73.

## 6. Change history

| Version | Date | Change | Jira |
|---------|------|--------|------|
| 0.1 | 2026-12-24 | First draft: scope (no rehearsal, team decision), nine steps with proposed speakers, times and links, demo environment, one own change per member, limitations | KAN-69 |
| 0.2 | 2026-12-26 | Renamed to docs/15-demo-plan.md; no presentation date, because no team presentation takes place | KAN-69 |
