# AI usage log

KAN-65 · Library Study Room Reservation System · [Proposal §16](01-proposal.md#16-use-of-ai-tools) · [Working agreement §7](00-working-agreement.md#7-records)

The five members supplied their own accounts. Serhat compiled them with AI assistance.
The entries describe what each tool produced and how the team checked the resulting
work. Checks and corrections also draw on the linked tests, reviews and commit history.
A defect in AI-assisted work does not by itself establish who introduced it.
Model labels follow the members' wording.

## Serhat Tufan

Serhat used Claude to draft the client profile and generate application code and tests.
He used GPT for the release workflow and process measurements. He set up the backend
himself and answered the team's questions in his role as the simulated client.

| Work item and purpose | Tool | Output used | How it was checked |
|---|---|---|---|
| KAN-9 · Define the simulated client | Claude | Draft client profile used for the interview and scenario analysis. | All five members recorded their agreement in [client reviews §1.17](04-client-reviews.md). |
| KAN-10 · Set up the backend | None | Serhat set up the Spring Boot and SQLite skeleton himself using a YouTube tutorial. | No AI output to check. |
| KAN-18, KAN-22 and subsequent client exchanges · Answer questions as the client | None | Serhat wrote the client replies himself. Assistance with the profile and the team's documentation is recorded separately. | The [client record](04-client-reviews.md) preserves the answers. No AI output to check. |
| KAN-28, KAN-36 · Enforce booking rules | Claude | Duration, opening hours, daily limit and member overlap rules and tests. | The [TDD log](06-tdd-defect-log.md) records boundary and concurrent request tests. D-03 moved a null check before the first use. D-13 changed test data so the daily limit could not mask an overlap. |
| KAN-34 · Restrict access by role | Claude | Initial HTTP Basic login, seeded accounts and member/staff permissions. | [REQ-S-23](02-srs.md) links integration tests for HTTP 401 without authentication and 403 for a member using a staff endpoint. |
| KAN-56, KAN-58 · Complete the booking and closure forms | Claude | Group participant fields and the staff page for closing a place. | [UI reviews](10-ui-design.md) cover screens 03 and 07. The later usability checks found that only one of three participants completed the first group booking task unaided and two of three succeeded on their own phones. |
| KAN-55 · Publish versioned images from CI | GPT | Release workflow and records for v0.1.0 and the deliberate failure exercise. | [Deployment §§4.4–4.5](12-deployment.md) records the successful release and the failed backend check that skipped publishing and test deployment. |
| KAN-70 · Measure process improvement 2 | GPT | Week 3 metrics and comparison after splitting large items. | [Process metrics §5](05-process-metrics.md) gives the cutoffs and samples. Mean cycle time fell from 2.08 days (10 items) to 0.28 days (14 items). The later sample excluded unfinished work. |
| KAN-65 · Compile this log | GPT (OpenAI Codex) | English entries from member notes, Jira assignments and project records, plus links to this file. | Codex compared card numbers with the board and checked claims against the linked files. The links were checked against the repository. |

## Taşkın Kuş

Taşkın used Anthropic Claude through Claude Code. He made the scope decisions,
handled Jira and performed every commit, push, pull request and merge himself.

| Work item and purpose | Tool | Output used | How it was checked |
|---|---|---|---|
| KAN-15, KAN-19, KAN-24, KAN-32 · Define requirements and risks | Claude Code | Draft change and risk log, scenario analysis, non-functional requirements and initial SRS. | Taşkın compared drafts with the proposal, client profile and answers, then incorporated review and client feedback. He set the scope of the change log, kept the rejection codes and applied A-03 in S-05 to choose the lowest-numbered eligible place. |
| KAN-35, KAN-38, KAN-41, KAN-47, KAN-49, KAN-53, KAN-57 · Implement booking, search, cancellation, staff actions, authentication and closed days | Claude Code | Backend code, tests and applicable frontend screens. | Taşkın checked each Red, Green and Refactor result separately and tried the screens in a browser. He required HTTP 400 for a blank reason. For KAN-49 and KAN-53 he reviewed Claude's conflict resolutions before merging and pushing. |
| KAN-43, KAN-45, KAN-60 · Measure NFRs and rehearse deployment and recovery | Claude Code | NFR tests, Docker Compose configuration, log statements, backup and restore scripts and rehearsal commands. | Taşkın installed Docker. Claude ran the rehearsals on his computer. The [deployment record](12-deployment.md) preserves the observed results, including restore and rollback. |
| KAN-51, KAN-59, KAN-63 · Review work and communicate decisions | Claude Code | Draft PR descriptions, team messages and review comments on process improvement, API acceptance tests and risk R-02. | Taşkın reviewed and sent the texts himself. For KAN-59 Claude ran the tests locally. Taşkın checked the result (338 tests, zero failures) and gave approval himself. |

**Corrections.** In KAN-35 the booking clock used the server time zone. The fix
set it to `Europe/Istanbul`. Running the test with the JVM set to UTC reproduced
the failure before the fix and passed afterwards ([D-09](06-tdd-defect-log.md)).
The S-05 and rejection-code decisions above were Taşkın's own review decisions.

## Fevzi Bağrıaçık

Fevzi used Anthropic Claude in chat and as a coding assistant. He chose the
requirements, scenarios, test cases and acceptance criteria. He created and
assigned Jira cards himself and ran the Git commands.

| Work item and purpose | Tool | Output used | How it was checked |
|---|---|---|---|
| KAN-1, KAN-2, KAN-11, KAN-17 · Set up the repository, working agreement, frontend and process records | Claude | Draft descriptions, goals, deliverables and acceptance criteria for planning these items, plus English wording for project documents. | Fevzi reviewed the wording for consistency and decided how to split, order and assign the work. |
| KAN-20, KAN-44, KAN-51 and the 2026-12-18 client meeting · Review requirements and report progress | Claude | Translation and editing of review, progress and meeting texts, defect suggestions and planning options for v0.9.0 and v1.0.0. | Fevzi checked suggestions against the SRS and client decisions. He reviewed conflict-resolution suggestions covering SRS versions, change history, traceability and code. |
| KAN-25 · Describe system behaviour and structure | Claude | Draft [UML models](03-uml.md). | Fevzi compared the models with the selected requirements and client decisions and corrected omissions and errors. |
| KAN-30, KAN-31, KAN-52 · Prevent overlapping bookings and implement messages | Claude | Draft tests and implementation for overlap, concurrent requests and the message box. | Fevzi committed Red, Green and Refactor separately and ran tests locally and in CI. The [concurrency test](06-tdd-defect-log.md) went from ten failures in ten runs to ten passes. |
| KAN-54 · Check whether tests detect a faulty overlap rule | Claude | Claude proposed the fault and the steps, tried them once in a temporary copy and drafted the record in the TDD log. Fevzi ran the recorded experiment in a separate clone, ran the tests and restored the code. | The [fault-injection record](06-tdd-defect-log.md) shows that the adjacent-booking test detected the boundary error. The deliberate fault stayed in a separate clone. |
| KAN-59, KAN-61 · Check acceptance scenarios and document NFR results | Claude | Draft API acceptance tests and wording for measured NFR results. | Fevzi checked drafts against the SRS and client decisions. Taşkın independently reviewed KAN-59. The [SRS](02-srs.md) records the usability results, including the missed NFR-04 target. Fevzi ran the usability tests with real participants; the measured values come from actual runs, not from AI. |
| KAN-73 · Resolve deferred defects | Claude | Fixes for a missing place ID, bookings saved after lock timeouts and the singular cancellation message. | [D-17, D-18 and D-20](06-tdd-defect-log.md) record the fixes. The lock-timeout regression test found five stored bookings after five error responses before the fix and none afterwards. |
| KAN-74 · Final release evidence and final report 1.1 | Claude | Export of the Jira items and their status history through the Jira API; the record of the client acceptance of 2026-12-23, written from the members' account; the evidence index; the metrics of week 5; figures (charts from the Jira and CI data, screenshots of the running application with the seeded synthetic accounts); the extended final report and its PDF. Claude also sent the Jira invitation to the instructor and made the two packages public after Fevzi decided it. | The numbers were calculated again from the Jira export and compared with the [process metrics](05-process-metrics.md); all relative links were checked automatically; the screenshots come from the application built from `main`. Fevzi ran the Git commands. |

**Corrections.** Fevzi reported correcting incomplete and inaccurate drafts.
One documented implementation correction was KAN-52, where loading the inbox
twice in development cleared the new-message indication before it could be seen.
The team fixed it before the first commit ([D-19](06-tdd-defect-log.md)).

## Hasan Çelik

Hasan used Antigravity to generate the initial models, CI configuration, booking rules and member screens.
He used Claude for the change request, maintenance, reporting and delivery records.

| Work item and purpose | Tool | Output used | How it was checked |
|---|---|---|---|
| KAN-13, KAN-37 · Automate builds, tests and coverage checks | Antigravity | GitHub Actions workflow and an 80% JaCoCo line coverage threshold for core business logic. | The team temporarily disabled booking tests to exercise the coverage check, then reverted the change. |
| KAN-26, KAN-27 · Link requirements to tests and supply sample places | Antigravity | Traceability matrix, PR checklist, place model, synthetic data loader and listing endpoint. | Review corrected the REQ-S-04 to REQ-S-06 mappings. Seed and listing tests are linked from the [SRS](02-srs.md). |
| KAN-29 · Enforce the booking window and started-hour rules | Antigravity | Time validation code and boundary tests. | [D-05 and D-06](06-tdd-defect-log.md) record a fixed test clock and a check-order correction so yesterday returns `OUTSIDE_BOOKING_WINDOW` before the ended-hour check. |
| KAN-39 · Build the first member screens | Antigravity | Login, free-place search and booking pages. | [UI review](10-ui-design.md) and booking screenshots document the flow. Follow-up changes enforced date and hour bounds and disabled group booking until the form was ready. |
| KAN-42 · Analyse the requirement change | Claude | Change record and impact analysis for CR-11. | The [change log](08-change-and-risk-log.md) connects the client decision to the two-booking limit and the KAN-46 regression results. |
| KAN-48, KAN-50 · Close places, relocate bookings and report usage | Claude | Service logic, tests and the staff usage report. | [TDD records](06-tdd-defect-log.md) cover closures during use, concurrent requests and report counts. Tests exclude cancellations and count group and relocated bookings once. |
| KAN-62, KAN-66 · Prepare client acceptance and instructor evidence | Claude | [Acceptance review plan](meetings/acceptance-review-plan.md), UI review entries and [evidence index](07-evidence-index.md). | Review moved step 8 to a second day and corrected the release tag date. The plan records preparation only. The index lists the separate instructor access check. |

## Ömer Gezici

Ömer used Opus 5.5 to draft documents and generate code and tests. He also used Opus 5.6
on KAN-63 and KAN-64. The later KAN-72 entry specifies Claude without a model version.

| Work item and purpose | Tool | Output used | How it was checked |
|---|---|---|---|
| KAN-8 · Propose and plan the project | Claude Opus 5.5 | Draft proposal and project plan. | The team reviewed, edited and agreed on the content as recorded in [proposal §16](01-proposal.md#16-use-of-ai-tools). |
| KAN-18, KAN-22 · Prepare the interview and resolve open questions | Claude Opus 5.5 | Interview questions, session notes and updates to the change and risk log. | [Client answers](04-client-reviews.md) resolve the scenario questions, including SQ-14 on relocation. Serhat supplied the answers himself. |
| KAN-33 · Design the main screens | Claude Opus 5.5 | Wireframes, floor layouts and interaction descriptions. | The [design history](10-ui-design.md) records revisions against the floor plans and a correction identifying the mark-as-read rule as a team decision. |
| KAN-40, KAN-46 · Add group bookings and implement CR-11 | Claude Opus 5.5 | Group validation, daily booking-count logic and regression tests. | [TDD records](06-tdd-defect-log.md) cover room capacity and daily limits. After integration, all 321 tests passed for KAN-46 without changes to existing tests. |
| KAN-63, KAN-64 · Analyse defects and align documentation with the product | Claude Opus 5.5 and 5.6 | Defect analysis, risk and deferral records, revised SRS, UML and README. | Taşkın reviewed R-02. A script checked the files, classes and methods cited by the [traceability matrix](02-srs.md). Two REQ-S-18 tests were reassigned to the correct class. |
| KAN-72 · Add floor-based search and booking | Claude | Floor counters, interactive plans and booking from the plan. | Docker Compose screenshots covered laptop and phone widths in light and dark modes. The [UI review](10-ui-design.md) records why unavailable places share the label “booked or closed”. |

**Correction to the KAN-40 draft.** A call inside the booking service bypassed
the transaction. The existing concurrency test sometimes stored two or three bookings
for the same slot. The old method was removed and callers passed the group list
directly. The faulty draft was discarded before commit ([D-14](06-tdd-defect-log.md)).

## Items of the last week

These items were begun with Claude and merged after review. The table records the
intended output, the check named when the work started, and the result.

| Member and work item | Tool | Purpose and intended output | Check named at the start | Result |
|---|---|---|---|---|
| Taşkın Kuş · KAN-67 | Claude | Draft the final report and quick-start guide. | Check claims against the evidence index and follow the guide on a clean setup. | Merged after review in pull request #65 on 2026-12-28; the report was extended in KAN-74 |
| Hasan Çelik · KAN-68 | Claude | Prepare the v1.0.0 release and release notes. | Match the tag, images and release notes to the tested version. | Version 1.0.0 set in pull request #66, merged on 2026-12-30; the tag and the release are part of KAN-74 |
| Ömer Gezici · KAN-69 | Claude | Plan the demonstration and individual defense. | Rehearse the scenarios and check each explanation against the running product. | Demonstration plan merged after review in pull request #64 on 2026-12-26 |
