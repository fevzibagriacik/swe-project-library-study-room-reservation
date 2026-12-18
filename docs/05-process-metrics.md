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
| 2 | 2026-12-05 – 2026-12-11 | KAN-17, 20, 22, 25, 26, 27, 28, 32 | 8 | 0.78 / 0.90 | KAN-33 (5.19 days) | 1 (Ready, about 2 minutes) | 2 of 8 items returned from Review; no item done after 12-08 |
| 3 (partial) | 2026-12-12 – 2026-12-18, data until 12-15 20:26 | KAN-24, 29, 30, 31, 33, 34, 35, 37, 38, 43 | 10 so far | 1.50 / 2.08 | KAN-36 (1.20 days on 12-15) | 2 (In Progress, 25 minutes; Review, 40 minutes) | 4 of 10 items returned from Review; completed after the week ends |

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

## 4. Week 2 (2026-12-05 – 2026-12-11)

### 4.1 Items done

| Item | First In Progress | Done | Cycle time (days) | Returns from Review |
|------|-------------------|------|------------------:|--------------------:|
| KAN-17 | 12-05 12:04 | 12-06 02:01 | 0.58 | 0 |
| KAN-20 | 12-05 13:05 | 12-08 00:08 | 2.46 | 0 |
| KAN-22 | 12-04 19:51 | 12-05 22:59 | 1.13 | 1 |
| KAN-25 | 12-08 20:31 | 12-08 23:34 | 0.13 | 0 |
| KAN-26 | 12-08 00:09 | 12-08 23:34 | 0.98 | 0 |
| KAN-27 | 12-07 11:23 | 12-07 22:22 | 0.46 | 0 |
| KAN-28 | 12-06 13:20 | 12-06 19:35 | 0.26 | 0 |
| KAN-32 | 12-05 13:32 | 12-06 18:57 | 1.23 | 1 |

KAN-20 and KAN-22 were moved back to Ready once after their first start; their cycle time is
counted from the first start. KAN-26 was moved to Done at 12-08 20:01, back to Review at
20:05 and to Done again at 23:34; the last move is counted.

### 4.2 WIP

| Column | Limit | Highest count in week 2 | Notes |
|--------|------:|------------------------:|-------|
| Ready | 5 | 6 (12-05 13:30) | KAN-20 was moved back to a full Ready column; the breach ended at 13:32 |
| In Progress | 4 | 4 (12-11 19:12) | At the limit |
| Review | 2 | 2 (12-05 22:01) | At the limit |

Started but not done at the end of the week: KAN-33 (5.19 days), KAN-24 (3.16 days),
KAN-29 (0.32 days), KAN-30 (0.20 days).

### 4.3 Bottleneck

**Observation:** all 8 items were done by 12-08 23:34. No item reached Done in the last three
days of the week. From 12-08 23:34 to 12-11 16:26 the only started items were KAN-24 (NFRs,
forms and decision table) and KAN-33 (wireframes), both large document items, and no new
item was started.

**Result of the week 1 action:** 2 of 8 done items (KAN-22 and KAN-32) were returned from
Review, against 6 of 9 in week 1. The average cycle time fell from 1.42 to 0.90 days; the
median stayed almost the same (0.80 and 0.78 days). With 8 and 9 items the numbers are small,
so the share is measured again in week 3.

## 5. Week 3 (2026-12-12 – 2026-12-18), partial

Data until 2026-12-15 20:26. The section is completed after the week ends.

### 5.1 Items done

| Item | First In Progress | Done | Cycle time (days) | Returns from Review |
|------|-------------------|------|------------------:|--------------------:|
| KAN-24 | 12-08 20:07 | 12-13 01:06 | 4.21 | 2 |
| KAN-29 | 12-11 16:26 | 12-13 00:09 | 1.32 | 1 |
| KAN-30 | 12-11 19:12 | 12-13 18:44 | 1.98 | 0 |
| KAN-31 | 12-13 18:45 | 12-14 18:15 | 0.98 | 0 |
| KAN-33 | 12-06 19:33 | 12-14 22:52 | 8.14 | 1 |
| KAN-34 | 12-12 23:10 | 12-14 15:30 | 1.68 | 0 |
| KAN-35 | 12-13 01:10 | 12-14 23:43 | 1.94 | 0 |
| KAN-37 | 12-14 15:37 | 12-14 23:43 | 0.34 | 0 |
| KAN-38 | 12-14 23:44 | 12-15 00:31 | 0.03 | 0 |
| KAN-43 | 12-15 11:56 | 12-15 15:26 | 0.15 | 1 |

### 5.2 WIP

| Column | Limit | Highest count so far | Notes |
|--------|------:|---------------------:|-------|
| Ready | 5 | 5 (12-12 19:41) | At the limit |
| In Progress | 4 | 5 (12-14 15:37) | KAN-37 was started as the fifth item; the breach ended at 16:02, when KAN-31 moved to Review |
| Review | 2 | 3 (12-14 22:11) | KAN-33 entered a full Review column; the breach ended at 22:52, when it was done |

Started but not done on 12-15 20:26: KAN-36 (1.20 days) and KAN-40 (0.35 days), both moved
back to Ready at 19:54; KAN-39 (0.37 days), KAN-45 (0.21 days) and KAN-44 (0.03 days) in
In Progress.

### 5.3 Bottleneck so far

**Observation:** KAN-24 and KAN-33, the two large document items started in week 2, took 4.21
and 8.14 days. Without them the average cycle time is 1.05 days instead of 2.08.

**Action:** large items are split into smaller items before they start. Each part is a
behaviour that can be tested and merged alone, and the new item names the item it was split
from. On 2026-12-16 two items that had not started were split: KAN-47 held two behaviours
and KAN-48 was the largest open item. Closed days moved from KAN-47 to KAN-57, and the staff
page for closing a place moved from KAN-48 to KAN-58 (Jira, KAN-57 and KAN-58 created at
23:31 and 23:32). The working agreement already allows this (§2: "Large items may be
split"); no rule is changed. The team confirms the action as process improvement 2 in the
pull request of KAN-51 (working agreement §1).

**How it is checked:** compare the average cycle time and the number of items that take more
than 2 days for the items started after 2026-12-16 23:32 with the week 3 items done until
2026-12-15 20:26 (§5.1: 2.08 days; 2 of 10 items, KAN-24 and KAN-33).
KAN-51 itself stays in progress until this measurement is done, so it is reported separately
and not counted.

**Returns from Review:** 4 of 10 items, more than in week 2 (2 of 8) and fewer than in week 1
(6 of 9). Two of the four are KAN-24 and KAN-33.

## 6. Process improvements

| # | Problem (evidence) | Action | Start | Before | After | Result |
|---|--------------------|--------|-------|--------|-------|--------|
| 1 | Rework after review (§3.3) | PR template with self-review checklist | Merge of KAN-17 | Week 1: 6 of 9 items returned from Review; average cycle time 1.42 days | Week 2: 2 of 8 items returned from Review; average cycle time 0.90 days. Week 3 so far: 4 of 10 items; 2.08 days | Better than week 1 in both weeks for the share of returns; the cycle time improved only in week 2 |
| 2 | Long cycle times of large items (§5.3) | Large items split into smaller items before they start: KAN-47 → KAN-47 and KAN-57, KAN-48 → KAN-48 and KAN-58 | 2026-12-16 23:32 | Week 3 items done until 12-15 20:26: average cycle time 2.08 days (median 1.50); 2 of 10 items took more than 2 days (KAN-24 4.21, KAN-33 8.14) | Measured when the items started after 2026-12-16 23:32 are done, among them KAN-47, 48, 57 and 58 | Open |
