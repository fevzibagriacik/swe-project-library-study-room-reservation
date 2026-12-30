# Evidence Index

Jira: KAN-66, KAN-74 · Status: **draft** · Last updated: 2026-12-30

One page that leads to all evidence of the project (course guide Sections 6, 10 and 15).
The repository is public since 2026-12-30; the Jira board opens only for invited accounts
(Section 4).
Cells marked **OPEN** are not done yet.

**Release used for the final assessment:** [`v1.0.0`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/releases/tag/v1.0.0), tagged on `main` after the
merge of KAN-74. The release page names the commit and the release run, and holds the archive
(Section 5). Earlier tags: [`v0.9.0`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/tree/v0.9.0) (feature freeze, commit `7d0bfd3`,
[release run](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/actions/runs/50749823034)), [`v0.1.0`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/tree/v0.1.0)
(first release, [release run](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/actions/runs/50514765989)),
[`v0.1.0-rc.1`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/tree/v0.1.0-rc.1)
(release candidate) and [`v0.0.1-exercise.1`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/tree/v0.0.1-exercise.1)
(controlled failure exercise).

## 1. Where to find the evidence

| Topic | Evidence |
|-------|----------|
| Repository | [GitHub repository](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation), [README](../README.md) |
| Board | [Jira Kanban board](https://fevzibagriacik1905.atlassian.net/jira/software/projects/KAN/boards/2) |
| Working agreement | [00-working-agreement.md](00-working-agreement.md) |
| Proposal | [01-proposal.md](01-proposal.md) |
| Requirements (SRS) and traceability | [02-srs.md](02-srs.md), [Section 12 Traceability](02-srs.md#12-traceability) |
| Diagrams | [03-uml.md](03-uml.md) (use case, class, state, two sequence diagrams, architecture) |
| Screen designs and UI review | [10-ui-design.md](10-ui-design.md), [Section 9 UI review](10-ui-design.md#9-ui-review-after-implementation) |
| Decisions | [Architecture decisions](03-uml.md#72-decisions-and-trade-offs), meetings [11-28](meetings/2026-11-28.md), [12-01](meetings/2026-12-01.md), [12-04](meetings/2026-12-04.md), [12-18 with the client](meetings/2026-12-18.md) |
| Client interview, scenarios, independent review | [04-client-reviews.md](04-client-reviews.md) (the client is simulated) |
| Client feedback | [Weekly client feedback](04-client-reviews.md#5-weekly-client-feedback) |
| Requirement changes | [Change log](08-change-and-risk-log.md#1-requirement-change-log), [CR-11 impact analysis](08-change-and-risk-log.md#15-cr-11-impact-analysis-at-most-2-bookings-per-day) |
| Risks | [Risk register](08-change-and-risk-log.md#2-risk-register) |
| TDD cycles | [06-tdd-defect-log.md](06-tdd-defect-log.md), Section 2 below |
| Defects and root cause analysis | [06-tdd-defect-log.md](06-tdd-defect-log.md) (D-01 … D-20, per item), [root cause analysis of D-12](06-tdd-defect-log.md#root-cause-analysis-d-12) |
| Test reports | Artifacts `junit-reports`, `jacoco-report` and `nfr-results` of the [CI runs](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/actions/workflows/ci.yml); they expire (archive: Section 5) |
| CI history | [All workflow runs](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/actions) |
| A failed CI run and its fix | [Failed run](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/actions/runs/50171335958) (job `docker`, step "Health and NFR-06 restart check", commit [`bc244ac`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/bc244ac49cfd70bd7cd8211739b84f849a1f393f)), [fix `144404e`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/144404ed39142a0c5ebbd4b6d198228e6f403742) (the check logs in with the session), [green run](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/actions/runs/50172419537) |
| Deployment | [12-deployment.md](12-deployment.md), [deployment records](12-deployment.md#2-deployment-records) |
| Releases and packages | [Release pipeline](12-deployment.md#4-releases), [release run of `v0.1.0-rc.1`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/actions/runs/50380391940), [failed check stops the packaging](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/actions/runs/50382463301), packages `library-study-room-api` and `library-study-room-web` in the [owner's packages](https://github.com/fevzibagriacik?tab=packages) |
| Process metrics and improvements | [05-process-metrics.md](05-process-metrics.md), [Section 6 Process improvements](05-process-metrics.md#6-process-improvements) (both improvements with before and after values) |
| Progress report | [11-progress-report.md](11-progress-report.md) |
| Contribution records | Section 3 below, [merged pull requests](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/pulls?q=is%3Apr+is%3Amerged), [contributors graph](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/graphs/contributors) |
| AI tool use | [Proposal Section 16](01-proposal.md#16-use-of-ai-tools) and [AI usage log](09-ai-usage-log.md) (KAN-65) |
| Acceptance tests (KAN-59) | [`AcceptanceScenariosIntegrationTest`](../lms-back/src/test/java/net/softwareengineering/lms_back/acceptance/AcceptanceScenariosIntegrationTest.java), described in [SRS Section 12](02-srs.md#12-traceability) |
| Deployment, recovery and rollback rehearsals (KAN-60) | [Backup and restore](12-deployment.md#61-rehearsal), [failed deployment exercise](12-deployment.md#8-failed-deployment-exercise-controlled), [upgrade and rollback](12-deployment.md#9-upgrade-and-rollback-rehearsal), [independent setup](12-deployment.md#10-independent-setup-of-v090) |
| Final NFR and usability checks (KAN-61) | [SRS Section 7](02-srs.md#7-non-functional-requirements) (results per NFR), [usability checks on `v0.9.0`](10-ui-design.md#91-usability-checks-on-v090-kan-61) |
| Client acceptance review (KAN-62) | [Plan and record of the session](meetings/acceptance-review-plan.md) (2026-12-23: accepted without corrections), [client feedback](04-client-reviews.md#5-weekly-client-feedback) |
| Defect analysis, risk reviews and deferrals (KAN-63) | [Defect summary and analysis](06-tdd-defect-log.md#kan-63-defect-summary-and-analysis-ömer), [risk reviews](08-change-and-risk-log.md#21-risk-reviews-at-checkpoints), [deferred features](08-change-and-risk-log.md#3-deferred-features) |
| SRS, UML and README aligned with the product (KAN-64) | [SRS Section 12](02-srs.md#12-traceability) (check of 2026-12-21 and the trace from source to release) |
| Final report and quick-start guide (KAN-67) | [13-final-report.md](13-final-report.md), [14-quick-start.md](14-quick-start.md) |
| Demonstration plan (KAN-69) | [15-demo-plan.md](15-demo-plan.md) |
| Effect of process improvement 2 (KAN-70) | [Process improvements](05-process-metrics.md#6-process-improvements), measurements in [§5.3](05-process-metrics.md#53-bottleneck), [§7.3](05-process-metrics.md#73-bottleneck) and [§8.3](05-process-metrics.md#83-bottleneck) |
| Jira export (KAN-74) | [Items](evidence/jira/KAN-issues-2026-12-30.csv) and [status history](evidence/jira/KAN-status-history-2026-12-30.csv) (Section 5) |

## 2. TDD cycles: one per member

Each cycle has its own Red, Green and Refactor commit on `main`. All cycles of the project are
in [06-tdd-defect-log.md](06-tdd-defect-log.md).

| Member | Item, cycle and rule | Red | Green | Refactor |
|--------|----------------------|-----|-------|----------|
| Serhat | KAN-36, cycle 1: daily limit boundary (REQ-S-11) | [`ac99d03`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/ac99d03bda486a70ed66801192dd70f287f17c2f) | [`69e2a18`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/69e2a186b9b32b3de900612e7a96367f48cd8b5d) | [`4fefcb8`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/4fefcb88ce7017411888798f975749c642e6abe3) |
| Ömer | KAN-40, cycle 1: group size equals the room capacity | [`75becff`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/75becffc3714ac1137ca09559ef010709dc0685c) | [`7bbca49`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/7bbca49332362bc30533905fd703c760f6c24164) | [`93f4c89`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/93f4c89fc6ebedb53c3b69922fe941cd773c6f03) |
| Taşkın | KAN-41, cycle 3: only a Confirmed, not ended booking can be cancelled | [`cd508ee`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/cd508ee3142a0385ddf2f971d270754ea8d818af) | [`d7ef0ac`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/d7ef0ac9d523859e1859ded5dcbab17dc8829907) | [`a376497`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/a376497ad8703998448bc9967bceb81d958604af) |
| Fevzi | KAN-30, cycle 1: no overlapping booking for a place | [`31cf288`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/31cf28813c483d1f4c4f1d9641115395645610e4) | [`d519911`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/d51991167778b93f8c5d40431c39f7631a60b1fd) | [`2d0ad3b`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/2d0ad3bf72c38f7e125487987e83ddceea547cd4) |
| Hasan | KAN-48, cycle 6: a booking in use ends when a closure starts (SQ-13) | [`255e751`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/255e75136631a50078f0043b9cda4dd3820c3efc) | [`6efffa2`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/6efffa22efc13a0cd8eb11d4b3052519103a5189) | [`9be21f9`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/9be21f98783bbf1b8c0c352b561a0fa7b17ec912) |

## 3. Contribution of each member

One link each. The links are a proposal of the draft: **each member checks their own row** and
replaces a link if another one shows their work better.

| Member (GitHub) | Requirements work | Tests | Code | Review | Row checked by the member |
|-----------------|-------------------|-------|------|--------|---------------------------|
| Fevzi (@fevzibagriacik) | [Independent requirement review, PR #17](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/pull/17) | [KAN-30 Red `31cf288`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/31cf28813c483d1f4c4f1d9641115395645610e4) | [Concurrent requests, PR #26](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/pull/26) | [Review of PR #30](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/pull/30#pullrequestreview-6353392302) | **OPEN** |
| Hasan (@Cehang17) | [Requirement change analysis, PR #34](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/pull/34) | [KAN-48 Red `255e751`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/255e75136631a50078f0043b9cda4dd3820c3efc) | [Maintenance closure, PR #45](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/pull/45) | [Review of PR #46](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/pull/46#pullrequestreview-6423172520) | **OPEN** |
| Serhat (@SlainST) | [Simulated client profile, PR #6](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/pull/6) | [KAN-36 Red `ac99d03`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/ac99d03bda486a70ed66801192dd70f287f17c2f) | [Group members screen, PR #44](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/pull/44) | [Review of PR #36](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/pull/36#pullrequestreview-6390371974) | **OPEN** |
| Ömer (@Omergezici) | [Client interview 1, PR #8](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/pull/8) | [KAN-40 Red `75becff`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/75becffc3714ac1137ca09559ef010709dc0685c) | [Group bookings, PR #37](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/pull/37) | [Review of PR #23](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/pull/23#pullrequestreview-6320191991) | **OPEN** |
| Taşkın (@taskinkus27) | [Initial SRS, PR #14](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/pull/14) | [KAN-41 Red `cd508ee`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/commit/cd508ee3142a0385ddf2f971d270754ea8d818af) | [Cancellation and booking list, PR #39](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/pull/39) | [Review of PR #40](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/pull/40#pullrequestreview-6416122057) | **OPEN** |

## 4. Access for the instructor

| Access | Given | Confirmed by the instructor |
|--------|-------|-----------------------------|
| GitHub repository and Actions (read) | Public since 2026-12-30; no account needed | **OPEN** |
| Packages (read) | Not public. The same images are built from the public source with [Run with Docker Compose](../README.md#run-with-docker-compose-recommended-for-a-test-deployment); the release run shows that the published images start | – |
| Jira board (read) | The instructor was invited with the role Viewer on 2026-12-30 (search, view and comment) | **OPEN** |

Jira runs on the free plan, which cannot open a project to visitors without an account. The
Jira export (Section 5) shows the items and their history without Jira access. The instructor
confirms that the links open, and the date is recorded here.

## 5. Archive stored with the release

The CI artifacts expire, so these files are attached to the [release `v1.0.0`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/releases/tag/v1.0.0). The
Jira export is also in the repository.

| File | Source | Where |
|------|--------|-------|
| Jira items (CSV) | Jira REST API, project KAN, 2026-12-30 17:35: 62 items with link, type, status, assignee, dates, description and comments | [`docs/evidence/jira/KAN-issues-2026-12-30.csv`](evidence/jira/KAN-issues-2026-12-30.csv); release |
| Jira status history (CSV) | Jira REST API, same time: every status change of the 62 items (450 rows) with time, member, from and to | [`docs/evidence/jira/KAN-status-history-2026-12-30.csv`](evidence/jira/KAN-status-history-2026-12-30.csv); release |
| CI run history | List of the workflow runs | Release |
| Test reports | `junit-reports`, `jacoco-report`, `nfr-results` of the CI run of the release commit | Release |

The keys run from KAN-1 to KAN-73. The 11 keys KAN-3 … KAN-7, KAN-12, KAN-14, KAN-16, KAN-21,
KAN-23 and KAN-71 are not in Jira: they are deleted items, which the process metrics do not count.

## 6. Still open for this item

- [ ] Every member has checked their row in Section 3 (in the review of KAN-74)
- [x] Repository public and instructor invited to Jira (Section 4)
- [ ] Instructor has confirmed that the links open (Section 4)
- [x] Links of the results of KAN-59 … KAN-65, KAN-67, KAN-69 and KAN-70 added (Section 1)
- [ ] Release `v1.0.0` tagged and the archive attached (Section 5)
