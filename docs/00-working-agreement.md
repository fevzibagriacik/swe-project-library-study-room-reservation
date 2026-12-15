# Team Working Agreement

Version: 1.3 · Agreed on: 2026-11-28 · Last changed: 2026-12-15 · Agreed by: all 5 members

## 1. Team and Communication
- Members: Fevzi (@fevzibagriacik), Hasan (@Cehang17), Serhat (@SlainST),
  Ömer (@Omergezici), Taşkın (@taskinkus27).
- There are no fixed roles. Each member pulls any item from Ready by themselves.
- The simulated client is the Library Manager, role-played by Serhat. Serhat also takes
  development work but does not ask the questions in client interviews.
- Fevzi records the meeting notes and the weekly metrics.
- The team channel is WhatsApp. Decisions made in the channel are recorded in the meeting
  notes or in the related Jira item. Chat messages are not evidence.
- There is no fixed weekly meeting. The team meets when a topic needs a discussion by all
  members. Meetings are held in person or on Microsoft Teams.
- The flow metrics and process improvements are discussed every project week, in a meeting
  or in the pull request that updates `docs/05-process-metrics.md`.
- Jira items, commits, pull requests and documents are written in English.

## 2. Work Item and Workflow
- A work item is one Jira item (KAN-x) that delivers one behavior or one document.
- Items do not get a planned duration. Large items may be split.
- The workflow starts when an item enters Ready and ends when it enters Done.
- Cycle time starts when an item enters In Progress and ends when it enters Done.

## 3. Column Rules
- **Backlog** (no limit): items are kept in priority order; the top item has the highest
  priority. Urgent items may be added to the top.
- **Ready** (limit 5): an item enters Ready when its goal and acceptance criteria are agreed
  and its dependencies are known.
- **In Progress** (limit 4): the member who starts an item assigns it to themselves and moves
  it here. There is no personal limit.
- **Review** (limit 2): when the code is written and the tests pass, a pull request is opened
  and the item moves here.
- **Done** (no limit): the item moves here after approval and merge.
- Before pulling new work from Ready, members first check pull requests waiting in Review.
- A WIP limit breach is written as a comment on the item and recorded in the weekly metrics.

## 4. Git and GitHub
- Every item gets its own branch. The branch name starts with the Jira key
  (for example `KAN-2-working-agreement`).
- Commit messages start with the Jira key (for example `[KAN-2] Update working agreement`).
  The pull request title is the one GitHub creates from the branch name.
- Every pull request uses the template in `.github/pull_request_template.md`. The author
  fills in the self-review list before asking for review.
- Nobody pushes directly to `main`. Every change comes through a pull request.
- One approval from another member is enough to merge. Nobody reviews their own pull request.
  There is no fixed time limit for reviews.
- If changes are requested, the reviewer does not fix them. The item moves back to
  In Progress and its owner updates the same pull request.
- After approval, the item owner merges with "Create a merge commit" and moves the item to Done.
- Changes to this agreement are reviewed by all members.
- `main` is never left broken. Whoever's pull request breaks CI fixes it.

## 5. Definition of Done
An item is Done only when all of the following are true:
1. The acceptance criteria are met.
2. Business rules were developed test-first (Red–Green–Refactor), and these commits are
   kept in the branch.
3. Tests pass locally and in CI.
4. The pull request was approved by another member and merged.
5. Related documents are updated.
6. No unresolved critical defect blocks the intended use.

Code complete is not the same as release ready. A release also needs a version tag,
a successful test deployment and an up-to-date setup guide. Unfinished work is never
moved to Done because a deadline has arrived.

## 6. Blocked Items
- If an item is stopped by something outside its owner's control, a Jira Flag is added to it.
- The reason is written as a comment and the team is told in the team channel.
- If an item stays blocked for more than 2 working days, the team decides to split it or
  move it back to Ready.
- When the blocker is resolved, the Flag is removed and the resolution is written as a comment.

## 7. Records
- Meeting notes are kept in `docs/meetings/`. They do not need a Jira item; they are added
  through a pull request.
- Weekly metrics are kept in `docs/05-process-metrics.md`.
- AI usage is compiled in `docs/09-ai-usage-log.md` at the end of the project. Each member
  may add their own usage.
- Requirement changes and risks are kept in `docs/08-change-and-risk-log.md`.
- Every member completes at least one TDD cycle and contributes to both code and documentation.
- Pair programming is not used.
- A Done item is never reopened. A defect found later gets a new Bug item.
- An abandoned item that nobody has worked on is deleted. If work has started on it, it is
  not deleted: the reason is written as a comment and the item is moved to Done with the
  `wont-do` label. Items with the `wont-do` label are excluded from the metrics.

## 8. Changing This Agreement
Any member may propose a change. The decision is made in a meeting or in the pull request.
The change is added through a pull request reviewed by all members, and the version number is
increased.

| Version | Date | Change |
|---------|------|--------|
| 1.0 | 2026-11-28 | Initial agreement |
| 1.1 | 2026-12-05 | AI usage is compiled at the end of the project; pull request template; at most one TDD item per member (meeting 2026-12-04). `wont-do` items excluded from the metrics (meeting 2026-11-28). Meetings may be held in person. |
| 1.2 | 2026-12-07 | Pull request titles: the title GitHub creates from the branch name is kept (independent review IR-12, KAN-20) |
| 1.3 | 2026-12-15 | No fixed weekly meeting; metrics and improvements are discussed every week in a meeting or in the metrics pull request; changes to this agreement may be decided in the pull request; a member may take more than one TDD item (KAN-44, no meeting) |
