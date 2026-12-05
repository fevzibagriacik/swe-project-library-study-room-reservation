# Process Metrics

Weekly flow metrics of the Kanban board. Fevzi records them after each project week
(`docs/00-working-agreement.md` §1).

## 1. Definitions

| Metric | Definition |
|--------|------------|
| WIP | Number of items in a column. Limits: Ready 5, In Progress 4, Review 2. A breach is any moment a column holds more items than its limit. |
| Throughput | Number of items that entered Done during the week. |
| Cycle time | Starts when an item first enters In Progress and ends when it enters Done (working agreement §2). Measured in days with two decimals. |
| Work item age | For an item that is started but not Done: time from its first entry into In Progress to the end of the week. |
| Return from Review | An item moved from Review back to In Progress (changes were needed after review). |

- **Data source:** Jira status history of each item (KAN project).
- **Week:** a project week runs from Saturday 00:00 to Friday 24:00, Europe/Istanbul time.
  Week 1 starts on 2026-11-28, the day of the first team meeting.
- **Not counted:** deleted items, and items that were Done before week 1 (KAN-1).

## 2. Weekly summary

| Week | Dates | Done items | Throughput | Cycle time median / average (days) | Oldest started item at week end | WIP breaches | Notes |
|------|-------|------------|-----------:|-----------------------------------:|---------------------------------|--------------|-------|
| 1 | 2026-11-28 – 2026-12-04 | KAN-2, 8, 9, 10, 11, 13, 15, 18, 19 | 9 | 0.80 / 1.42 | none (KAN-13 reached 2.46 during the week) | 1 (Review, under 1 minute) | 6 of 9 items returned from Review |

## 3. Week 1 (2026-11-28 – 2026-12-04)

### 3.1 Items done

| Item | First In Progress | Done | Cycle time (days) | Returns from Review |
|------|-------------------|------|------------------:|--------------------:|
| KAN-2  | 11-26 00:10 | 11-29 22:14 | 3.92 | 1 |
| KAN-8  | 11-29 16:03 | 12-02 14:03 | 2.92 | 2 |
| KAN-9  | 12-02 03:45 | 12-02 18:11 | 0.60 | 0 |
| KAN-10 | 11-30 20:29 | 12-02 00:44 | 1.18 | 1 |
| KAN-11 | 12-02 12:23 | 12-02 17:21 | 0.21 | 0 |
| KAN-13 | 12-02 12:23 | 12-04 23:31 | 2.46 | 1 |
| KAN-15 | 12-03 18:33 | 12-04 10:24 | 0.66 | 1 |
| KAN-18 | 12-02 19:10 | 12-02 20:48 | 0.07 | 0 |
| KAN-19 | 12-02 23:16 | 12-03 18:22 | 0.80 | 1 |

KAN-2 started before week 1 (setup work); its cycle time is counted in full.

### 3.2 WIP

| Column | Limit | Highest count in week 1 | Notes |
|--------|------:|------------------------:|-------|
| Ready | 5 | 5 (12-02) | At the limit |
| In Progress | 4 | 4 (12-02) | At the limit |
| Review | 2 | 3 (12-02 16:39) | KAN-13 entered a full Review column and was moved back to In Progress in the same minute. It entered Review again at 17:21, when KAN-11 left. |

Limitation: deleted items (KAN-14, KAN-16, KAN-23) have no history in Jira, so the
Ready counts above may be lower than they were.

### 3.3 Bottleneck and action

**Observation:** 6 of the 9 done items (KAN-2, 8, 10, 13, 15, 19) were moved back from
Review to In Progress at least once, 7 times in total. KAN-13's move at 12-02 16:39 is a
WIP limit correction and is not counted. Items with a return took 1.99 days on average;
items without a return took 0.29 days. Rework after review is the main cause of long
cycle times in week 1.

**Action:** a pull request template (`.github/pull_request_template.md`), agreed in the
team meeting on 2026-12-04 (`docs/meetings/2026-12-04.md`, decision 2). It shows the Jira
key and the Definition of Done checklist in every pull request. KAN-17 also added a
self-review checklist: the author checks every acceptance criterion, the IDs and CI before
asking for review.

**How it is checked:** compare the share of done items returned from Review and the average
cycle time in week 2 with week 1 (6 of 9 items; 1.42 days).

## 4. Process improvements

| # | Problem (evidence) | Action | Start | Before | After | Result |
|---|--------------------|--------|-------|--------|-------|--------|
| 1 | Rework after review (§3.3) | PR template with self-review checklist | Merge of KAN-17 | Week 1: 6 of 9 items returned from Review; average cycle time 1.42 days | Week 2: to be measured | Pending |
