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
| 3 | 2026-12-12 – 2026-12-18 | KAN-24, 29, 30, 31, 33, 34, 35, 36, 37, 38, 39, 40, 41, 43, 44, 45, 47, 51, 53, 54, 55, 57 | 22 | 0.96 / 1.39 | KAN-42 (2.18 days) | 3 (In Progress, 25 minutes; Review, 40 minutes; Ready, 12 seconds) | 7 of 22 items returned from Review; 7 items done on 12-18 |
| 4 | 2026-12-19 – 2026-12-25 | KAN-42, 46, 48, 49, 50, 52, 56, 58, 59, 60, 61, 62, 63, 64, 66, 70, 72, 73 | 18 | 0.87 / 1.13 | KAN-65 (4.40 days) | 5 (In Progress, 32 seconds, 54 and 52 minutes; Ready, 6 seconds; Review, 28 minutes) | 7 of 18 items returned from Review; no item done after 12-24 12:29; KAN-55 (done in week 3) was reopened and done again |
| 5 | 2026-12-26 – 2027-01-01 | KAN-65, 67, 68, 69 | 4 | 2.75 / 2.88 | none at the data cutoff | 0 | Data until 2026-12-30 17:35 (§8); 2 of 4 items returned from Review; KAN-74 started after the data cutoff |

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

## 5. Week 3 (2026-12-12 – 2026-12-18)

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
| KAN-36 | 12-14 15:32 | 12-17 12:18 | 2.86 | 1 |
| KAN-37 | 12-14 15:37 | 12-14 23:43 | 0.34 | 0 |
| KAN-38 | 12-14 23:44 | 12-15 00:31 | 0.03 | 0 |
| KAN-39 | 12-15 11:28 | 12-16 19:13 | 1.32 | 2 |
| KAN-40 | 12-15 12:02 | 12-17 16:00 | 2.17 | 0 |
| KAN-41 | 12-18 18:24 | 12-18 20:15 | 0.08 | 0 |
| KAN-43 | 12-15 11:56 | 12-15 15:26 | 0.15 | 1 |
| KAN-44 | 12-15 19:44 | 12-16 22:24 | 1.11 | 0 |
| KAN-45 | 12-15 15:30 | 12-16 00:13 | 0.36 | 1 |
| KAN-47 | 12-18 20:16 | 12-18 21:57 | 0.07 | 0 |
| KAN-51 | 12-18 19:15 | 12-18 22:00 | 0.11 | 0 |
| KAN-53 | 12-18 00:49 | 12-18 14:40 | 0.58 | 0 |
| KAN-54 | 12-17 13:57 | 12-18 12:37 | 0.94 | 0 |
| KAN-55 | 12-18 21:57 | 12-18 23:43 | 0.07 | 0 |
| KAN-57 | 12-18 22:01 | 12-18 23:59 | 0.08 | 0 |

KAN-36 and KAN-40 were moved back to Ready on 12-15 from 19:54 to 22:22; their cycle time is
counted from the first start.

### 5.2 WIP

| Column | Limit | Highest count in week 3 | Notes |
|--------|------:|------------------------:|-------|
| Ready | 5 | 6 (12-18 23:54) | KAN-56 was moved back to a full Ready column; the breach ended after 12 seconds, when it was started again |
| In Progress | 4 | 5 (12-14 15:37) | KAN-37 was started as the fifth item; the breach ended at 16:02, when KAN-31 moved to Review |
| Review | 2 | 3 (12-14 22:11) | KAN-33 entered a full Review column; the breach ended at 22:52, when it was done |

Started but not done at the end of the week: KAN-42 (2.18 days), KAN-46 (0.08 days) and
KAN-56 (0.01 days).

### 5.3 Bottleneck

**Observation:** In Progress. The 22 done items spent 80% of their total cycle time in In
Progress, 19% in Review and 1% back in Ready. Four items took more than 2 days: KAN-24 (4.21),
KAN-33 (8.14), KAN-36 (2.86) and KAN-40 (2.17). KAN-24 and KAN-33, the two large document items
started in week 2, hold 40% of the total; without them the average cycle time is 0.91 days
instead of 1.39. In the data until 12-15 20:26, on which the action below is based, these two
were the only done items of the week above 2 days.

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

**Result (measured on 2026-12-19, data until 18:36):** 14 items were started after 2026-12-16
23:32 and are done: KAN-41, 47–58 and 66. Their average cycle time is 0.28 days (median 0.08);
none took more than 2 days. The longest is KAN-54 (0.94 days). The four parts of the split items
took 0.07 (KAN-47), 0.08 (KAN-57), 0.49 (KAN-48) and 0.74 days (KAN-58).

Limits of this result:

- The period is short. Only KAN-54 was started more than 2 days before the measurement, so the
  other items could not have reached 2 days yet.
- Items that were started but not done are not in the average: KAN-46 (0.86 days), KAN-70 (0.75),
  KAN-59 (0.16), KAN-60 (0.05) and KAN-62 (0.04).
- Only 4 of the 14 items come from a split, so the data cannot isolate the effect of
  splitting items.

**Returns from Review:** 7 of 22 items (KAN-24, 29, 33, 36, 39, 43 and 45), 9 returns in total.
The share is 32%, against 25% in week 2 (2 of 8) and 67% in week 1 (6 of 9). Items with a return
took 2.62 days on average, items without a return 0.81 days.

## 6. Process improvements

| # | Problem (evidence) | Action | Start | Before | After | Result |
|---|--------------------|--------|-------|--------|-------|--------|
| 1 | Rework after review (§3.3) | PR template with self-review checklist | Merge of KAN-17 | Week 1: 6 of 9 items returned from Review; average cycle time 1.42 days | Week 2: 2 of 8 items returned from Review; average cycle time 0.90 days. Week 3: 7 of 22 items; 1.39 days. Week 4: 7 of 18 items; 1.13 days. Week 5 (data until 12-30 17:35): 2 of 4 items; 2.88 days | The share of returns was lower than in week 1 (67%) in weeks 2 to 4, but it rose from week 2 on: 25%, 32%, 39%. The average cycle time was lower in weeks 2 and 4 (0.90 and 1.13 days); in week 3 it was about the same as in week 1 (1.39 against 1.42 days). Week 5 has only 4 items, too few to compare (§8.3) |
| 2 | Long cycle times of large items (§5.3) | Large items split into smaller items before they start: KAN-47 → KAN-47 and KAN-57, KAN-48 → KAN-48 and KAN-58 | 2026-12-16 23:32 | Week 3 items done until 12-15 20:26: average cycle time 2.08 days (median 1.50); 2 of 10 items took more than 2 days (KAN-24 4.21, KAN-33 8.14) | Measured on 2026-12-19 (data until 18:36), items started after 2026-12-16 23:32 and done: average cycle time 0.28 days (median 0.08); 0 of 14 items took more than 2 days. Items, and the open items that are not included: §5.3. Measured again at the end of week 4 (§7.3): average cycle time 0.94 days (median 0.67); 4 of 24 items took more than 2 days. Measured a third time on 2026-12-26 (data until 16:50, §8.3): average cycle time 1.13 days (median 0.77); 5 of 26 items took more than 2 days. Measured a fourth time at the data cutoff of week 5 (§8.3): average cycle time 1.22 days (median 0.86); 6 of 28 items took more than 2 days | The average cycle time is still lower than before (1.22 against 2.08 days). The share of items that took more than 2 days is now slightly higher than before (21% against 20%). The difference became smaller with each measurement, and the small number of split items (4 of 28) limits what we can attribute to splitting (§5.3, §7.3, §8.3). |

## 7. Week 4 (2026-12-19 – 2026-12-25)

### 7.1 Items done

| Item | First In Progress | Done | Cycle time (days) | Returns from Review |
|------|-------------------|------|------------------:|--------------------:|
| KAN-42 | 12-16 19:36 | 12-19 01:53 | 2.26 | 3 |
| KAN-46 | 12-18 22:01 | 12-19 20:45 | 0.95 | 0 |
| KAN-48 | 12-19 00:37 | 12-19 12:20 | 0.49 | 0 |
| KAN-49 | 12-19 03:04 | 12-19 17:20 | 0.60 | 0 |
| KAN-50 | 12-19 14:28 | 12-19 15:16 | 0.03 | 0 |
| KAN-52 | 12-19 12:20 | 12-19 14:18 | 0.08 | 0 |
| KAN-56 | 12-18 23:43 | 12-19 00:22 | 0.03 | 1 |
| KAN-58 | 12-19 00:37 | 12-19 18:22 | 0.74 | 1 |
| KAN-59 | 12-19 14:46 | 12-19 21:56 | 0.30 | 0 |
| KAN-60 | 12-19 17:30 | 12-23 14:20 | 3.87 | 0 |
| KAN-61 | 12-21 13:23 | 12-22 11:58 | 0.94 | 1 |
| KAN-62 | 12-19 17:42 | 12-21 13:28 | 1.82 | 3 |
| KAN-63 | 12-19 22:55 | 12-21 13:22 | 1.60 | 0 |
| KAN-64 | 12-21 13:22 | 12-22 22:02 | 1.36 | 0 |
| KAN-66 | 12-19 15:21 | 12-19 17:06 | 0.07 | 0 |
| KAN-70 | 12-19 00:37 | 12-21 10:24 | 2.41 | 1 |
| KAN-72 | 12-22 23:20 | 12-23 18:44 | 0.81 | 0 |
| KAN-73 | 12-22 11:59 | 12-24 12:29 | 2.02 | 1 |

KAN-70 was moved from Done back to Review three seconds after it was done (12-19 21:56) and was
done again on 12-21; the table uses the second Done. KAN-55 was done in week 3 (§5.1), moved from
Done back to Review on 12-21 05:05 and done again at 10:24; it is counted in week 3 only.
KAN-48, KAN-58 and KAN-70 were moved back to Ready on 12-19, for a few seconds up to about 12 hours; their cycle
time is counted from the first start.

### 7.2 WIP

| Column | Limit | Highest count in week 4 | Notes |
|--------|------:|------------------------:|-------|
| Ready | 5 | 6 (12-19 01:25) | KAN-48 was moved back to a full Ready column; the breach ended after 6 seconds, when KAN-58 was started again |
| In Progress | 4 | 5 (12-19 00:37, 17:42 and 19:10) | KAN-70 was started as the fifth item (32 seconds, until it moved to Review); KAN-62 was started as the fifth item at 17:42 (54 minutes, until it moved to Review) and came back from Review at 19:10 (52 minutes, until KAN-46 moved to Review) |
| Review | 2 | 3 (12-21 09:56) | KAN-70 entered Review while the reopened KAN-55 was there; the breach ended at 10:24, when KAN-55 was done |

Started but not done at the end of the week: KAN-65 (4.40 days), KAN-67 (1.27 days) and KAN-69
(1.02 days). KAN-65 was in Review from 12-25 02:50 and moved back to In Progress at 23:57.
KAN-68 is in Ready. No item was done after 12-24 12:29.

### 7.3 Bottleneck

**Observation:** In Progress. The 18 done items spent 74% of their total cycle time in In
Progress, 20% in Review and 6% back in Ready. Four items took more than 2 days: KAN-42 (2.26),
KAN-60 (3.87), KAN-70 (2.41) and KAN-73 (2.02). The median cycle time is 0.87 days, against
0.96 in week 3; the average is 1.13 days, against 1.39.

**Returns from Review:** 7 of 18 items (KAN-42, 56, 58, 61, 62, 70 and 73), 11 returns in total.
The share is 39%, against 32% in week 3 (7 of 22), 25% in week 2 (2 of 8) and 67% in week 1
(6 of 9). Items with a return took 1.46 days on average, items without a return 0.92 days.

**Process improvement 2, second measurement (data until the end of week 4):** 24 items were
started after 2026-12-16 23:32 and are done: KAN-41, 46–64, 66, 70, 72 and 73. Their average
cycle time is 0.94 days (median 0.67); 4 of 24 items took more than 2 days: KAN-55 (2.52),
KAN-60 (3.87), KAN-70 (2.41) and KAN-73 (2.02). The first measurement on 2026-12-19 found 0.28
days and 0 of 14 items (§5.3); the period was short, and the items done since then took longer.
KAN-55 counts with its second Done here, as KAN-70 does in §7.1; the week 3 table (§5.1) shows
its first Done (0.07 days). Items not done at the end of week 4 are not included: KAN-65 (4.40
days), KAN-67 (1.27) and KAN-69 (1.02).

## 8. Week 5 (2026-12-26 – 2027-01-01)

**Data until 2026-12-30 17:35** (Jira export in [`docs/evidence/jira/`](evidence/jira/)). Week 5
ends with the project, so it is recorded before its end; items that change after this time are
not counted here. KAN-74 (the last update of the documents, the tag and the release `v1.0.0`)
started after this time. A first version of this section used the data until 2026-12-26 16:50.

### 8.1 Items done

| Item | First In Progress | Done | Cycle time (days) | Returns from Review |
|------|-------------------|------|------------------:|--------------------:|
| KAN-65 | 12-21 14:20 | 12-26 16:45 | 5.10 | 1 |
| KAN-67 | 12-24 17:35 | 12-28 12:50 | 3.80 | 1 |
| KAN-68 | 12-29 15:32 | 12-30 13:32 | 0.92 | 0 |
| KAN-69 | 12-24 23:36 | 12-26 16:45 | 1.71 | 0 |

The return of KAN-65 happened in week 4 (12-25 23:57, §7.2). KAN-69 was moved back to Ready at
12-24 23:36 and started again at 23:39; its cycle time is counted from the first start. The
return of KAN-67 happened at 12-27 16:09. KAN-68 set the version 1.0.0 (PR #66); the tag and the
release were moved to KAN-74.

### 8.2 WIP

| Column | Limit | Highest count in week 5 | Notes |
|--------|------:|------------------------:|-------|
| Ready | 5 | 1 (start of the week) | KAN-68 |
| In Progress | 4 | 3 (start of the week) | KAN-65, KAN-67 and KAN-69 |
| Review | 2 | 2 (12-26 16:43) | At the limit: KAN-69 entered Review while KAN-65 was there; both were done at 16:45 |

No column was over its limit. No item was started but not done at the data cutoff.

### 8.3 Bottleneck

**Observation:** In Progress. The 4 done items spent 73% of their total cycle time in In
Progress, 27% in Review and less than 1% back in Ready. KAN-65 took 5.10 days, the second
longest cycle time of the project after KAN-33 (8.14, §5.1): 3.75 days in In Progress and 1.35
days in Review, in two periods (0.88 and 0.47 days) with one return between them. It is a
document item that was not split. KAN-67, the final report, took 3.80 days with one return. The
median cycle time is 2.75 days and the average 2.88 days; with 4 items, three documents and the
version change for the release, the week cannot be compared with weeks 1 to 4.

No new action is planned: the project ends on 2027-01-01.

**Returns from Review:** 2 of 4 items (KAN-65 and KAN-67), 2 returns in total. The measure sees only moves
in Jira: the review of the pull request of KAN-69 asked for changes twice while the item was in
In Progress, so these rounds are not counted as returns.

**Process improvement 2, third measurement (data until 2026-12-26 16:50):** 26 items were
started after 2026-12-16 23:32 and are done: KAN-41, 46–66, 69, 70, 72 and 73. Their average
cycle time is 1.13 days (median 0.77); 5 of 26 items took more than 2 days: KAN-55 (2.52),
KAN-60 (3.87), KAN-65 (5.10), KAN-70 (2.41) and KAN-73 (2.02). The second measurement at the end
of week 4 found 0.94 days and 4 of 24 items (§7.3). KAN-67, not done at the data cutoff, is not
included.

**Process improvement 2, fourth measurement (data until 2026-12-30 17:35):** 28 items were
started after 2026-12-16 23:32 and are done: KAN-41, 46–70, 72 and 73. Their average cycle time
is 1.22 days (median 0.86); 6 of 28 items took more than 2 days: KAN-55 (2.52), KAN-60 (3.87),
KAN-65 (5.10), KAN-67 (3.80), KAN-70 (2.41) and KAN-73 (2.02).
