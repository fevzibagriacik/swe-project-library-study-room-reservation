# Team Working Agreement

Version: 1.0 · Agreed on: YYYY-MM-DD · Agreed by: all 5 members

## 1. Work Item
A work item is one Jira issue (KAN-x) that delivers one testable behavior
or one documentation/process deliverable. An item should be small enough
to finish in 1–3 working days. Larger items are split before entering Ready.

## 2. Workflow and Column Policies

| Column      | WIP | Entry criteria                                              | Exit criteria                                  |
|-------------|-----|-------------------------------------------------------------|------------------------------------------------|
| Backlog     | –   | Item has a clear title and a requirement ID (REQ-x) if any  | Acceptance criteria written (Given–When–Then)  |
| Ready       | 5   | Acceptance criteria agreed; dependencies known; size ≤ 3 days | A member assigns it to themselves            |
| In Progress | 4   | Assignee set; branch `KAN-x-short-name` created             | Tests pass locally; PR opened                  |
| In Review   | 2   | PR open with KAN-x in title; CI triggered                   | ≥1 approving review from another member; CI green |
| Done        | –   | Definition of Done met                                      | –                                              |

- Workflow starts when an item enters **Ready** and ends when it enters **Done**.
- **Cycle time** starts when an item enters **In Progress** and ends when it enters **Done**.
- Pull work, do not push it: a member takes a new item only if the WIP limit allows.
- Before starting new work, help finish items in **In Review** first.
- A WIP limit breach is recorded as a comment on the board and discussed in the next weekly meeting.

## 3. Definition of Done
An item is Done only when **all** of the following are true:

1. All acceptance criteria are met.
2. Core business rules were developed test-first (Red–Green–Refactor);
   the Red, Green and Refactor commits are kept in the branch history.
3. All unit and integration tests pass locally and in CI.
4. The PR was reviewed and approved by at least one other member
   (for paired work: by a third member).
5. The PR is merged into `main` with a merge commit (no squash).
6. The CI pipeline on `main` is green after the merge.
7. Related documents are updated (SRS, UML, traceability matrix, defect log if relevant).
8. No unresolved critical defect blocks the intended use.
9. The Jira issue links the PR and is moved to Done.

**Code complete ≠ release ready.** A release additionally requires:
a version tag (e.g. `v1.0.0`) on a green CI run, a successful test deployment
with Docker Compose, a passing `/actuator/health` check and updated setup guide.

Unfinished work is never moved to Done because a deadline arrived.
If an item is split, the original goal and the undelivered part are recorded.

## 4. Blocked Policy
An item is **blocked** when work cannot continue because of something outside
the assignee's control (waiting for a decision, a dependency, client answer,
broken environment, etc.).

1. The assignee adds a **Jira Flag** to the item immediately.
2. The assignee writes a comment: *what blocks it, since when, who can unblock it*.
3. The item stays in its current column; it still counts toward the WIP limit.
4. The blocker is announced in the team channel the same day.
5. Unblocking has priority over starting new work. The assignee does not pull
   a new item until the block is resolved or the team agrees otherwise.
6. If an item stays blocked for more than 2 working days, the team discusses it
   and decides: escalate, split the item, or return it to Ready.
7. When resolved, the Flag is removed and a comment records the resolution.
8. Blocked time and causes are reviewed in the weekly meeting and, if repeated,
   lead to a process change recorded in `docs/05-process-metrics.md`.

## 5. Change History
| Version | Date | Change | Reason |
|---------|------|--------|--------|
| 1.0     | YYYY-MM-DD | Initial agreement | Project start |

Jira'da yapılacaklar

1. Bu metni ekipteki herkes okusun ve onaylasın. Onayın kendisi de kanıt sayılır; Jira'da açtığınız bir karta (ör. KAN-2 Define working agreement) her üye "agreed" diye yorum yazsın.
2. Dosyayı PR ile main'e birleştirin. PR'ın başlığında kart numarası (KAN-2) olsun.
3. Jira'da pano ayarlarından sütunları ve WIP limitlerini girin. Proje veya pano açıklamasına bu dosyanın GitHub 

**Code complete ≠ release ready.** A release additionally requires:
a version tag (e.g. `v1.0.0`) on a green CI run, a successful test deployment
with Docker Compose, a passing `/actuator/health` check and updated setup guide.

Unfinished work is never moved to Done because a deadline arrived.
If an item is split, the original goal and the undelivered part are recorded.

## 4. Blocked Policy
An item is **blocked** when work cannot continue because of something outside
the assignee's control (waiting for a decision, a dependency, client answer,
broken environment, etc.).

1. The assignee adds a **Jira Flag** to the item immediately.
2. The assignee writes a comment: *what blocks it, since when, who can unblock it*.
3. The item stays in its current column; it still counts toward the WIP limit.
4. The blocker is announced in the team channel the same day.
5. Unblocking has priority over starting new work. The assignee does not pull
   a new item until the block is resolved or the team agrees otherwise.
6. If an item stays blocked for more than 2 working days, the team discusses it
   and decides: escalate, split the item, or return it to Ready.
7. When resolved, the Flag is removed and a comment records the resolution.
8. Blocked time and causes are reviewed in the weekly meeting and, if repeated,
   lead to a process change recorded in `docs/05-process-metrics.md`.

## 5. Change History
| Version | Date | Change | Reason |
|---------|------|--------|--------|
| 1.0     | YYYY-MM-DD | Initial agreement | Project start |
