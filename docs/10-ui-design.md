# User Interface Design (Wireframes)

Jira: KAN-33, KAN-56, KAN-52, KAN-49, KAN-58, KAN-46, KAN-61, KAN-72, KAN-73 · Version: 1.8 · Date: 2026-12-23

The screens below are **wireframes** with real labels and example data. They use the blue
colour scheme that the client chose (blue for actions and free places, amber for closures,
red only for rejections) and have a light and a dark mode (UQ-12). They fix what each
screen shows and does before the frontend is implemented, and they are the prototype that
the simulated client evaluated on 2026-12-14 (second elicitation technique after the
interview; answers in Section 7, record in `docs/04-client-reviews.md`, Section 5). They
follow SRS v1.10 (`docs/02-srs.md`), including the check order of REQ-S-22 (IR-01, D-06),
the non-functional requirements NFR-03 and NFR-04, the specification FS-02 and the changes
CR-07 … CR-10 (`docs/08-change-and-risk-log.md`).

## 1. Files

| File | Content |
|------|---------|
| `docs/ui/01-login.png` … `docs/ui/11-mobile-search.png` | Exported wireframes in light mode, one per screen (02, 02b, 02c and 02d are the views of the place search) |
| `docs/ui/*-dark.png` | The same screens in dark mode (UQ-12) |
| `docs/ui/src/*.html`, `docs/ui/src/wireframe.css`, `docs/ui/src/theme.js` | Source of each wireframe (plain HTML and CSS); open in a browser to view or change; add `?dark` to the address for dark mode |
| `docs/ui/src/places.js` | Example data (324 places with an example availability) and the simplified floor plans used by 02, 02b, 02c and 02d; the plans and the areas are copied into the static layout file `lms-front/src/floorplan/layout.js` of the web client (UQ-09, KAN-72), the example availability is not |
| `docs/ui/kan-72/*.png` | Screenshots of the implemented floor view (02, 02b, 02c) with the seed data, laptop and phone width, light and dark (KAN-72, Section 9) |
| `docs/ui/src/render.sh` | Exports all sources to PNG (light and dark) with headless Chrome: `sh docs/ui/src/render.sh` |

Each PNG shows the screen and a short note with the main rules and the requirement IDs. Section 4 shows the light mode; every screen also has a dark PNG with the same content. The full description of each screen (requirements, data, actions, empty
state, rejections, API) is in Section 4.

Example data is synthetic: today is Mon 14 Dec 2026 (as in REQ-S-07); members Deniz Yılmaz,
Ali Demir, Can Kaya and Ece Şahin; staff member Ayşe Arslan. Place codes follow the seed
data: seats `S-001` … `S-288`, individual rooms `I-01` … `I-20`, group rooms `G-01` … `G-16`.

## 2. Screens and requirement coverage

| # | Screen | Role | User requirements | System requirements |
|---|--------|------|-------------------|---------------------|
| 01 | Login | All | REQ-U-11 | REQ-S-23 |
| 02 | Find a free place – floors (counters and floor overview, opened from 02d) | Member | REQ-U-01 | REQ-S-01 … REQ-S-03, REQ-S-19, REQ-S-20 |
| 02b | Floor plan: ground floor | Member | REQ-U-01 | REQ-S-01 … REQ-S-03 |
| 02c | Floor plan: first floor | Member | REQ-U-01, REQ-U-03 | REQ-S-01 … REQ-S-03, REQ-S-14 |
| 02d | Find a free place – list view (member start page) | Member | REQ-U-01 | REQ-S-01 … REQ-S-03, REQ-S-20 |
| 03 | Create booking (with group members) | Member | REQ-U-02, REQ-U-03 | REQ-S-04 … REQ-S-14, REQ-S-21, REQ-S-22 |
| 04 | My bookings (with cancel, also group bookings) | Member | REQ-U-04, REQ-U-05 | REQ-S-15 … REQ-S-17, REQ-S-24, REQ-S-26 |
| 05 | Message box | Member | REQ-U-12 | REQ-S-26 |
| 06 | Staff: all bookings (with cancel) | Staff | REQ-U-06 | REQ-S-17, REQ-S-18, REQ-S-24, REQ-S-26 |
| 07 | Staff: close a place for maintenance | Staff | REQ-U-07 | REQ-S-19, REQ-S-26 |
| 08 | Staff: closed days | Staff | REQ-U-08 | REQ-S-20, REQ-S-26 |
| 09 | Staff: members (warn, block, unblock) | Staff | REQ-U-09 | REQ-S-21 |
| 10 | Staff: usage report | Staff | REQ-U-10 | REQ-S-25 |
| 11 | Phone layout (list view 02d on a phone) | Member | REQ-U-01 | SRS 8.1 |

Every user requirement REQ-U-01 … REQ-U-12 has at least one screen. The six main screens
named in KAN-33 are 01, 02 (with 02b–02d), 03, 04, 06 and 07/08; screens 05, 09, 10 and 11
complete the SRS v1.10 scope. Screen 02e (quick booking) was removed after the client
review (UQ-11).

## 3. Screen flow

```mermaid
flowchart LR
    L["01 Login"] -->|member| LI["02d Find a place: list"]
    L -->|staff| SB["06 All bookings"]

    subgraph Member
        LI <-->|switch view| S["02 Floors"]
        S -->|open floor| FP["02b / 02c Floor plan"]
        FP -->|select place, Book| B["03 Create booking"]
        LI -->|Book| B
        B -->|rejected: reason shown| B
        B -->|confirmed| M["04 My bookings"]
        B -->|Back| FP
        M -->|Cancel + confirm| M
        MSG["05 Messages"] -->|See booking| M
    end

    subgraph Staff
        SB -->|Cancel + count choice| SB
        CP["07 Close a place"] --- CD["08 Closed days"]
        CP -->|closed: show affected bookings| SB
        MB["09 Members"]
        R["10 Usage report"]
    end

    LI -. menu .- M
    M -. menu .- MSG
    SB -. menu .- CP
    SB -. menu .- MB
    SB -. menu .- R
```

Navigation is a top menu that is always visible: members have *Find a place*, *My
bookings* and *Messages*; staff have *All bookings*, *Closures* (two tabs: 07 and 08),
*Members* and *Usage report*. *Messages* shows the number of new messages (UQ-05). Every
page has a light / dark mode switch in the menu bar (on a phone in the ☰ menu); the choice is
kept in the browser, so no API is needed (UQ-12). A page opened without login goes to 01 (HTTP 401); a member
who opens a staff page sees "This page is for library staff only." (HTTP 403).

## 4. Screens

### 4.1 Screen 01 – Login

![Screen 01 – Login](ui/01-login.png)

- **Purpose:** members and staff log in with a seeded synthetic account; the role comes from
  the account, there is no role selector.
- **Requirements:** REQ-U-11, REQ-S-23.
- **Data:** email, password.
- **Actions:** Log in → member to the list 02d (UQ-10), staff to 06.
- **Empty state:** Log in is disabled until both fields are filled.
- **Rejections:** "Email or password is not correct." (401; the text does not say which
  field was wrong).
- **API:** a login endpoint is not in SRS 8.2 yet (UQ-08).

### 4.2 Screen 02 – Find a free place: floors

![Screen 02 – Find a free place: floors](ui/02-search.png)

- **Purpose:** the floor view of the search, opened from the list (02d) with "Floor plan". It
  shows at a glance how many places are free for the chosen time and where they are, floor
  by floor.
- **Requirements:** REQ-U-01, REQ-S-01 … REQ-S-03, REQ-S-19, REQ-S-20.
- **Data:** search: date (today + 13 days only), From (08:00–21:00; for today from the
  current hour, because an hour that has started can still be booked, REQ-S-08), To
  (09:00–22:00, From + 1 … 3 hours), place type. Counters: free places of 324 in total, and per type (seats of 288,
  individual rooms of 20, group rooms of 16). Per floor: a small simplified plan and the areas
  of profile 1.5 with "free of all":

  | Floor | Area | Places |
  |-------|------|--------|
  | Ground | Individual study rooms | I-01 … I-20 (20) |
  | Ground | Reference reading hall (accessibility seats 95–100) | S-001 … S-100 (100) |
  | Ground | Internet access center: computer desks | S-101 … S-130 (30) |
  | Ground | Internet access center: study tables | S-131 … S-154 (24) |
  | First | Reading salon | S-155 … S-288 (134) |
  | First | Group rooms for 4 / 6 / 8 people | G-03 … G-14 (12) / G-02, G-15 (2) / G-01, G-16 (2) |

- **Actions:** Show (reload for a new time); open a floor plan (02b, 02c) with the button, an
  area or a place; switch back to the list view (02d) with the same filters. The line "Your
  booked hours on Tue 15 Dec: 1 of 3" is shown as on 02d (UQ-01).
- **Empty state:** no free place: counters show 0 and all places are grey, "No place is free
  for this time." Closed day: plans hidden, "The library is closed on this day."
- **Rejections:** invalid time → text of the reason code (Section 5).
- **API:** `GET /api/places` (KAN-27) for all places and
  `GET /api/places/free?date=&start=&end=&type=` (KAN-38) for the places that are free for the
  whole time; the browser counts per floor, area and type. No new endpoint is needed. Areas and
  plan positions come from the static layout file `lms-front/src/floorplan/layout.js` (UQ-09,
  KAN-72).

### 4.3 Screens 02b and 02c – Floor plans

![Screen 02b – Floor plan: ground floor](ui/02b-floor-ground.png)

![Screen 02c – Floor plan: first floor](ui/02c-floor-first.png)

- **Purpose:** choose a place on a simplified plan of the floor (not to scale). The plans
  follow the layout of the floor plans that the client profile (Section 1.5) is based on: on
  the ground floor the individual study rooms and the accessibility unit at the top left, the
  reference reading hall on the left, the loan and information desk, training hall and main
  entrance in the middle, and the internet access center with the cafeteria on the right; on
  the first floor the reading salon with its book shelves at the top and the group study
  rooms 1–8 (right) and 9–16 (left) along the corridor.
- **Requirements:** REQ-U-01, REQ-S-01 … REQ-S-03; on the first floor also REQ-S-14 (group
  room size).
- **Data:** every bookable place is one box: light blue = free for the whole chosen
  time, grey = booked, amber hatched = closed for maintenance; a dot marks accessibility seats 95–100
  (REQ-S-02; any member can book them, UQ-11). Rooms show their number and, for group rooms, the size. Areas that cannot be
  booked (loan and information desk, training hall, cafeteria, stairs) are grey and dashed. The
  side panel shows the selected place (code, type, area, floor, capacity) and the free places
  per area of the floor. In the web client a closed place is grey like a booked one, with the
  legend "booked or closed" (Section 9).
- **Actions:** click a free place → side panel → Book → 03 with place, date and hours. Booked
  and closed places cannot be selected. Tabs switch between the floors; "List" goes back to 02d, "All floors" and
  "Change" go back to 02.
- **Empty state:** "No place is free on this floor for this time."; before a click the panel
  says "Click a free place to see it."
- **Rejections:** none on this screen; the rules are checked in 03.
- **API:** as screen 02. The web client asks for the free places of both floors once and shows
  one floor, so the tabs need no new request.

### 4.4 Screen 02d – Find a free place: list view

![Screen 02d – Find a free place: list view](ui/02d-search-list.png)

- **Purpose:** the member's start page (UQ-10): the search for a free place as a list. The
  floor view (02) is one click away.
- **Requirements:** REQ-U-01, REQ-S-01 … REQ-S-03, REQ-S-20.
- **Data:** same filters as 02 plus floor. The member's booked hours on the chosen day:
  "Your booked hours on Tue 15 Dec: 1 of 3" (UQ-01; computed in the browser from
  `GET /api/bookings/mine`, no new endpoint), followed by the counted bookings of the day,
  "1 of 2 bookings" (CR-11, KAN-46; not in the wireframe image). Result per place: code, type, floor, capacity,
  accessibility mark for seats S-095 … S-100 (REQ-S-02; anyone can book them, UQ-11). 20 rows
  per page.
- **Actions:** Search; Book → 03 with place, date and hours filled in; switch to the floor
  view (02).
- **Empty state:** "No place is free for this time. Change the date, the hours or the
  filters." On a closed day: "The library is closed on this day."
- **Rejections:** the selection lists prevent invalid intervals; if the API still rejects one,
  the text of the code is shown (Section 5).
- **API:** `GET /api/places/free?date=&start=&end=&type=&floor=` (planned) and
  `GET /api/bookings/mine` (planned) for the booked hours.

### 4.5 Screen 02e – Quick booking (removed)

Removed after the client review on 2026-12-14: the client does not want a quick booking
(UQ-11). Members find a place in the list (02d) or on the floor plans (02b, 02c). The
usability task UT-11 was removed with it.

### 4.6 Screen 03 – Create booking

![Screen 03 – Create booking](ui/03-create-booking.png)

- **Purpose:** confirm a booking; for group rooms enter the group members.
- **Requirements:** REQ-U-02, REQ-U-03, REQ-S-04 … REQ-S-14, REQ-S-21, REQ-S-22.
- **Data:** place (code, type, floor, capacity), date, From, To, calculated duration. Group
  rooms only: exactly *capacity* rows (4, 6 or 8) with name and email; row 1 is the booker,
  taken from the account and not editable (IR-09).
- **Actions:** Book → Confirmed booking, then 04 with "Booking confirmed: G-03, Tue 15 Dec
  2026, 10:00–12:00."; Cancel → back to the search (02d or the plan), nothing saved.
- **Empty state:** group rows start empty except row 1; Book is disabled until every row has a
  name and an email.
- **Rejections:** one banner at the top with the text of the first failed check (check order
  of REQ-S-22, texts in Section 5). Only the reason is shown; no other place or time is
  suggested (SQ-04, REQ-S-22). Nothing is booked. A place that does not exist → HTTP 404
  (Section 5).
- **API:** `POST /api/bookings` with place, start, end and, for a group room, `groupMembers`
  (every person with name and email, the booker first; KAN-40, KAN-56).
- **On a phone (screen 11):** one card per person, with the name above the email.

### 4.7 Screen 04 – My bookings

![Screen 04 – My bookings](ui/04-my-bookings.png)

- **Purpose:** the member's own bookings and the group bookings in which the member is
  listed (UQ-04, CR-09), including changes by staff or by a closure.
- **Requirements:** REQ-U-04, REQ-U-05, REQ-S-15 … REQ-S-17, REQ-S-24, REQ-S-26.
- **Data:** tabs *Upcoming* (not ended, including "in use now") and *Past*; per booking:
  place, date, hours, state (Confirmed / Cancelled / Completed) and what changed ("Moved
  from G-05 (maintenance)"). A group booking of another member shows the group size and the
  booker ("Group of 4 · booked by Ali Demir", "You are in this group"). Who cancelled a
  booking is never shown (SQ-07).
- **Actions:** Cancel, only on Confirmed bookings that have not ended and that the member
  booked or is listed in as a group member (REQ-S-15, CR-09). When a group member cancels,
  the booker and the other group members get a message and the hours count for all of them
  (REQ-S-26, Q-04). The dialog states which hours become free (the started hour and all later hours,
  SQ-06) and that the booked hours still count toward the daily limit (REQ-S-11, Q-04).
- **Empty state:** "You have no upcoming bookings." / "You have no past bookings."
- **Rejections:** `NOT_CANCELLABLE`, `NOT_AUTHORIZED`, HTTP 404 for a booking that does not
  exist (Section 5); the list is reloaded.
- **API:** `GET /api/bookings/mine`, `POST /api/bookings/{id}/cancel` (planned).

### 4.8 Screen 05 – Message box

![Screen 05 – Message box](ui/05-messages.png)

- **Purpose:** tells the member when someone else changed or cancelled one of their bookings.
- **Requirements:** REQ-U-12, REQ-S-26.
- **Data:** received time and text. New messages are marked "New" and shown in bold; the menu
  shows their number on every member page (UQ-05, CR-10). Each text names the booking, what
  happened and whether the hours count (staff cancellation; cancellation by another member of
  the group, CR-09; moved, shortened or cancelled by a closure; cancelled by a closed day). It
  never says who cancelled. Every member of a group booking gets the message.
- **Actions:** See booking → 04. No reply, no delete. Opening the message box marks all
  messages as read; the number in the menu disappears (CR-10; when a message counts as read
  is a team decision, not the client's).
- **Empty state:** "You have no messages. You get a message here when library staff or a
  closure change one of your bookings."
- **Rejections:** none for the member: the box shows only their own messages and no request
  opens a single message; staff get 403 (team decision 2026-12-19, KAN-52).
- **API:** `GET /api/messages/mine` (marks the messages as read) and
  `GET /api/messages/mine/unread-count` for the number in the menu (SRS 8.2), KAN-52.

### 4.9 Screen 06 – Staff: all bookings

![Screen 06 – Staff: all bookings](ui/06-staff-bookings.png)

- **Purpose:** staff start page; see all bookings and cancel any of them (for example a
  no-show).
- **Requirements:** REQ-U-06, REQ-S-17, REQ-S-18, REQ-S-24, REQ-S-26.
- **Data:** filters date (default today), place, member, state; per booking: place, hours,
  booker, group size (opens the list of names and emails), state.
- **Actions:** Cancel any Confirmed booking that has not ended, also during the booked time.
  The dialog requires a choice — "Yes, they count" or "No, they do not count" — with no
  default (CR-08). For a group booking the one choice applies to all group members (UQ-06).
  The member gets a message.
- **Data after a closure:** the bookings affected by a closure (screen 07) are shown here
  with their new place, new hours or cancellation (FS-02); there is no separate result list.
- **Empty state:** "No bookings for this date and filter."
- **Rejections:** `NOT_CANCELLABLE`; HTTP 404 for a booking that does not exist (Section 5).
- **API:** `GET /api/bookings`, `POST /api/bookings/{id}/cancel` with the count choice
  (planned; filters and field name are proposals for the API).

### 4.10 Screen 07 – Staff: close a place for maintenance

![Screen 07 – Staff: close a place](ui/07-staff-close-place.png)

- **Purpose:** close one place for a period.
- **Requirements:** REQ-U-07, REQ-S-19 (CR-04, CR-07, CR-08, SQ-11 … SQ-14, IR-02, IR-03),
  REQ-S-26.
- **Data:** place; From and To as date and full hour (may cover several days); option
  "Close now" (a booking in use ends at once, is not moved and none of its hours count,
  SQ-13). After saving: a confirmation and a link to screen 06 for the day of the closure.
  The closure response contains only the stored closure; the affected bookings are not listed
  in it (FS-02). Staff see them in the list of all bookings (screen 06, `GET /api/bookings`,
  REQ-S-18) with their new place, new hours or cancellation. The example is scenario S-05: X
  moves to G-06, not to a larger room (CR-07); Y is cancelled; Z is shortened.
- **Actions:** Close place… → confirmation ("This cannot be undone") → confirmation
  message with a link to 06; list of current and planned closures.
- **Empty state:** "No current or planned closures."
- **Rejections:** `INVALID_CLOSURE`; HTTP 404 for a place that does not exist (Section 5).
- **API:** `GET /api/places` for the choice of the place; `POST /api/places/{id}/closures`
  (KAN-48; HTTP 201 with the stored closure, FS-02); `GET /api/closures` (KAN-48) for the list
  of current and planned closures; `GET /api/bookings` (KAN-47) for the affected bookings. The
  client confirmed that 06 is enough (UQ-02), so FS-02 stays.
  A closure cannot be ended early in this version (UQ-07).

### 4.11 Screen 08 – Staff: closed days

![Screen 08 – Staff: closed days](ui/08-staff-closed-days.png)

- **Purpose:** enter days on which the library is closed.
- **Requirements:** REQ-U-08, REQ-S-20 (CR-06, IR-07), REQ-S-26.
- **Data:** date (today or later); list of closed days with who entered them and when.
- **Actions:** Enter closed day… → confirmation (all bookings on the day are cancelled, their
  hours do not count, members get a message) → result with the number of cancelled bookings.
  If today is entered, ended bookings stay and a booking in use ends at once (IR-07).
- **Empty state:** "No closed days entered."
- **Rejections:** a past day → "A past day cannot be entered as closed." (no reason code in the
  SRS, UQ-08).
- **API:** `POST /api/closed-days` (planned); listing closed days has no endpoint yet (UQ-08).
  A closed day cannot be removed in this version (UQ-07).

### 4.12 Screen 09 – Staff: members

![Screen 09 – Staff: members](ui/09-staff-members.png)

- **Purpose:** warn, block and unblock members.
- **Requirements:** REQ-U-09, REQ-S-21 (CR-06, SQ-03, IR-04, IR-11).
- **Data:** member search; per member: name, email, state (Active / Blocked), number of
  warnings; warning list with date, reason and staff member (visible only to staff, IR-11).
- **Actions:** Add warning (reason required), Block, Remove block. Blocking does not cancel
  future bookings (SQ-03); a blocked member cannot book or be listed in a group booking
  (IR-04).
- **Empty state:** "No member found for this search."
- **Rejections:** empty reason → "Please enter a reason." (checked in the UI); HTTP 404 for a
  member that does not exist (Section 5).
- **API:** `GET /api/members?search=`, `POST /api/members/{id}/block`, `/unblock`,
  `POST` and `GET /api/members/{id}/warnings` (KAN-49, SRS Section 8.2). An empty reason sent
  to the server is rejected with `MISSING_REASON`; a staff account is answered with 404.

### 4.13 Screen 10 – Staff: usage report

![Screen 10 – Staff: usage report](ui/10-staff-usage-report.png)

- **Purpose:** number of bookings per day and place type (priority Could, CR-05).
- **Requirements:** REQ-U-10, REQ-S-25 (IR-08).
- **Data:** From, To; table day × place type; only Confirmed and Completed bookings; a group
  booking and a relocated booking count once.
- **Actions:** Show.
- **Empty state:** days without bookings show 0.
- **Rejections:** end before start → "The end date must not be before the start date." (no
  reason code in the SRS, UQ-08).
- **API:** `GET /api/reports/usage?from=&to=`.

### 4.14 Screen 11 – Phone layout

![Screen 11 – Phone layout](ui/11-mobile-search.png)

The application runs in the browser on phones and laptops (SRS 8.1). On a phone the menu
moves into ☰ with the light / dark switch (the number of new messages stays visible), tables become one card per row, fields
stack, and dialogs use the full width. Screen 02 shows the counters and the area lists
without the small plans; a floor plan opens full screen and can be zoomed. The list view
(shown here) is the start page, as on a laptop (UQ-10), with the booked hours of the day
(UQ-01). Staff screens are designed for the front-desk
computer and follow the same rules on a phone.

## 5. Rejection messages

REQ-S-22 asks the user interface to show a text for each reason code. The API returns only
the code (`{"reason": "OVERLAP"}`, SRS 8.2), so the texts use the data that the screen
already has: `{place}`, `{date}`, `{hours}`, `{capacity}`. Texts give the reason only and do
not suggest another place or time (SQ-04). The booking codes are listed in the check order of
REQ-S-22: the booking window (step 5) comes before `ENDED` (step 6, D-06).

| Code | Text shown | Screen |
|------|------------|--------|
| `MISSING_PLACE` | Choose a place. | – (the web client always sends the place; only a direct API call gets this code, D-17) |
| `MISSING_TIME` | Choose a start and an end time. | 02, 03 |
| `NOT_FULL_HOUR` | A booking starts and ends on a full hour, for example 10:00–12:00. | 02, 03 |
| `INVALID_DURATION` | A booking lasts 1, 2 or 3 hours. | 02, 03 |
| `OUTSIDE_OPENING_HOURS` | The library is open 08:00–22:00. The booking must be inside these hours on one day. | 02, 03 |
| `OUTSIDE_BOOKING_WINDOW` | You can book for today and the next 13 days. | 02, 03 |
| `ENDED` | This time has already passed. | 03 |
| `INVALID_GROUP_SIZE` | {place} is for {capacity} people. List exactly {capacity} people, you included. | 03 |
| `INVALID_GROUP_MEMBER` | Every group member needs a name and a valid email. | 03 |
| `DUPLICATE_GROUP_MEMBER` | Each email can be listed only once. | 03 |
| `NOT_A_MEMBER` | Every group member must be a registered library member. One of the emails is not. | 03 |
| `DAILY_LIMIT` | Seat or individual room: You can book at most 3 hours per day. With this booking you would have more than 3 hours on {date}. Group room: Each person can book at most 3 hours per day. With this booking you or a group member would have more than 3 hours on {date}. | 03 |
| `DAILY_BOOKING_COUNT` | Seat or individual room: You can make at most 2 bookings for this day. Group room: Each person can make at most 2 bookings for this day. You or a group member already has 2 bookings. | 03 |
| `MEMBER_BLOCKED` | Your account is blocked, or the account of a group member is blocked. Please ask at the front desk. | 03 |
| `CLOSED_DAY` | The library is closed on {date}. | 02, 03 |
| `PLACE_CLOSED` | {place} is closed for maintenance at this time. | 03 |
| `OVERLAP` | {place} is already booked for part of {hours}. | 03 |
| `MEMBER_OVERLAP` | You or a group member already have a booking at this time. A person can use only one place at a time. | 03 |
| `NOT_AUTHORIZED` | You can cancel only your own bookings and the group bookings you are listed in. | 04 |
| `NOT_CANCELLABLE` | This booking can no longer be cancelled. It has ended or was already cancelled. | 04, 06 |
| `INVALID_CLOSURE` | A closure must start and end on full hours, end after it starts and not start in the past. | 07 |
| HTTP 404 | 03: "This place does not exist." · 04 and 06: "This booking does not exist. The list is reloaded." · 07: "This place does not exist." · 09: "This member does not exist." The request is answered before any rule check (SRS 8.2). | 03, 04, 06, 07, 09 |
| HTTP 401 | Login page: "Email or password is not correct."; other pages go to the login page. | 01 |
| HTTP 403 | This page is for library staff only. | all staff pages |

Rejections are shown as one banner at the top of the form (see screen 03). The form keeps the
entered values, so the member can change them and try again.

## 6. Usability tasks

UT-07 measures NFR-03 and UT-12 measures NFR-04 (SRS Section 7, accepted by the client on
2026-12-11). The other tasks are used in the UI review (Section 9) and follow the same
method. UT-11 (quick booking) was removed with screen 02e (UQ-11); the IDs are not reused.

**Participants (NFR-03, NFR-04):** 3 people who are not members of the team and have not
seen the screens, per role: 3 in the member role and 3 in the staff role. Nobody gets an
introduction or help (SRS 8.1).

**Setup:** seeded synthetic data; one member account with 2 booked hours on the next day, one
relocated booking with a message, and one blocked member.

| ID | Role | Task (read to the participant) | Screens | Success |
|----|------|--------------------------------|---------|---------|
| UT-01 | Member | Book a free seat on the ground floor for tomorrow, 10:00–12:00. | 02d (or 02, 02b), 03 | Confirmed booking for the right seat and hours |
| UT-02 | Member | Book a 4-person group room for tomorrow, 14:00–16:00, for you and the three people on this card. | 02d (or 02, 02c), 03 | Confirmed group booking with 4 people |
| UT-03 | Member | Cancel your booking for tomorrow. | 04 | Booking state is Cancelled |
| UT-04 | Member | Try to book 2 more hours tomorrow. Tell us why it does not work. | 03 | Participant names the daily limit of 3 hours |
| UT-05 | Member | One of your bookings was changed. Find out where you will study now. | 05, 04 | Participant names the new place |
| UT-06 | Staff | Member Can Kaya did not come to seat S-012 today at 10:00. Cancel the booking so that the hours count. | 06 | Booking cancelled with "Yes, they count" |
| UT-07 | Staff | Close group room G-05 tomorrow from 10:00 to 14:00 for maintenance. | 06 → 07 | Closure saved; at most 2 minutes from the staff start page to the confirmation (NFR-03) |
| UT-08 | Staff | The library is closed on 31 December. Enter this in the system. | 08 | Closed day saved |
| UT-09 | Staff | Ali Demir broke the rules again. Record a warning for this member and block the account. | 09 | Warning saved and member blocked |
| UT-10 | Member | How many group rooms are free tomorrow at 10:00–12:00, and on which floor? | 02d, 02 | Participant gives the number and the floor |
| UT-12 | Member, own phone | Book a 4-person group room for tomorrow from 10:00 to 12:00 for yourself and the three members on this card. | 11 → 03 | Confirmed group booking with 4 people; at most 3 minutes from the start page to the confirmation (NFR-04) |

**Measures:** task completed without help (yes / no) and time from the start page to the
confirmation (NFR-03, NFR-04); for the UI review also the number of wrong clicks or wrong
pages. **Targets:** each task is completed without help by 3 of 3 participants; UT-07 takes
at most 2 minutes (NFR-03) and UT-12 at most 3 minutes (NFR-04). **Environment:** laptop
and desktop browser; UT-12 on the participant's own phone and its default browser (NFR-04).
The NFR checks were run on `v0.9.0` in KAN-61; procedure and results are in SRS Section 7
(NFR-03, NFR-04), problems seen in Section 9 below.

## 7. Open questions

**For the simulated client (prototype review, answered on 2026-12-14):** the record is in
`docs/04-client-reviews.md`, Section 5. All ten client questions are answered; none is open.

| ID | Screen | Question | Client answer | Result |
|----|--------|----------|---------------|--------|
| UQ-01 | 02 | Should a member see how many hours they have already booked on the chosen day ("1 of 3")? | Yes. | Line on 02d, 02 and 11; computed from `GET /api/bookings/mine`; no SRS change |
| UQ-02 | 07 | After a closure, staff see the affected bookings in the list of all bookings (06, FS-02). Is that enough, or should screen 07 list them right after the closure (this would change FS-02)? | Enough (team proposal accepted). | No change; FS-02 stays |
| UQ-03 | 03 | When a group booking is rejected because of one group member (daily limit, block, not a member, other booking), should the message name that person? | No, only the reason (team proposal accepted). | No change |
| UQ-04 | 04 | Should a group booking also appear in the lists of the other group members (without a Cancel button)? | Yes, and any person of the group can cancel it. | CR-09; SRS v1.10 (REQ-S-15, REQ-S-24, REQ-S-26); screen 04 with Cancel; `NOT_AUTHORIZED` text (Section 5) |
| UQ-05 | 05 | Should new messages be marked, with a number in the menu? | Yes. | CR-10; SRS v1.10 (REQ-S-26, Section 8.2); screen 05 and the menu; opening the message box marks the messages as read (team decision) |
| UQ-06 | 06 | When staff cancel a group booking, does the "hours count" choice apply to all group members? | Yes, one choice for the whole group (team proposal accepted). | No change; CR-08 stays |
| UQ-07 | 07, 08 | Can staff end a closure early or remove a closed day? | No, not in this version (team proposal accepted). | No change |
| UQ-10 | 02 | Is the floor view a good start page, or should the list (02d) come first? Are the areas and the simplified plans close enough to the library? | The list comes first. | 02d is the start page; flow (Section 3), 01, 02, 02d and 11 changed |
| UQ-11 | 02e | Should the quick booking leave out the accessibility seats S-095 … S-100, so that they stay free for members who need them? | There will be no quick booking; everyone can book the accessibility seats. | Screen 02e and UT-11 removed; REQ-S-02 unchanged |
| UQ-12 | all | Are the colours (turquoise, lavender, red for rejections) acceptable for the library? | No: blue (option B of the colour samples), and a dark mode. | Blue colour scheme on all screens; light / dark switch in the menu, choice kept in the browser (no API, not in the SRS); dark PNG of every screen |

**For the team (SRS 8.2 in a later item):**

These are not client questions; they stay open for the team and are settled in later items.

| ID | Topic |
|----|-------|
| UQ-08 | Endpoints and reason codes the screens need but the SRS does not list yet: login; list of closures; list of closed days; member search and warning list; reason codes for a past closed day, a day that is already closed, and a report range with the end before the start. Settled so far: login (KAN-34, KAN-53); closed days with `PAST_DAY` and `ALREADY_CLOSED` (KAN-57); list of closures, `GET /api/closures` (KAN-48); member search and warning list (KAN-49); report range, HTTP 400 without a reason code (KAN-50). |
| UQ-09 | Floor plans: the place model (KAN-27) has code, type, floor, capacity and accessibility, but no area and no position. Proposal: the frontend keeps a static layout file (place code → area and position on the plan), derived from profile 1.5; no change to the API. Alternative: add an `area` field to the place model. Settled in KAN-72: the static layout file `lms-front/src/floorplan/layout.js`, no change to the API. |

## 8. Reviews

- **Team review:** in the KAN-33 pull request #22 (screens against the SRS, the change log
  and the client answers).
- **Client review (prototype evaluation):** done on 2026-12-14 with wireframes v0.7; the
  client answered UQ-01 … UQ-07 and UQ-10 … UQ-12 (Section 7). Feedback, date and decisions
  are recorded in `docs/04-client-reviews.md`, Section 5; the changes are in version 1.0.
  Accepted changes are applied to the wireframes and listed in Section 10; a new requirement
  becomes a candidate, and a changed client fact gets a CR in the change log.
- **UI review (weeks 4–5):** each implemented screen is compared with its wireframe. The
  frontend pull requests add a screenshot; a difference is either fixed in the code or
  explained here and the wireframe is updated.

## 9. UI review (after implementation)

| Screen | Implemented in (Jira, PR) | Matches the wireframe? | Differences and decision | Date |
|--------|---------------------------|------------------------|--------------------------|------|
| 01 Login | KAN-39, PR #30; KAN-53, PR #38 | Yes | No difference in the layout or in the message for a wrong login. Checked on `main` at `957f364`, not yet on `v0.9.0`. | 2026-12-19 |
| 02d / 02 Find a place: list and floors (02b, 02c) | KAN-39, PR #30 (list); KAN-41, PR #39 (booked hours); KAN-72 (floor views 02, 02b, 02c) | Yes, with differences | (1) Closed places are shown like booked places (not available); the member API does not tell them apart, `GET /api/closures` is staff only (KAN-48). (2) The booked hours are a line inside the search box, without "(daily limit 3 hours)"; 02 shows the search box as 02d does, 02b and 02c do not (the tags and *Change* lead back to 02). (3) Below the list there are *Previous page*, the page number and *Next page*. (4) Date and hours are the browser's own fields and the day has the year, as on 03. (5) In the floor view the search button reads *Show* and the field *Floor* is hidden: the floor is chosen on 02 or with the tabs. (6) On 02b and 02c the panel of the selected place and the table *On this floor* are below the plan, not beside it; the plan has *Zoom* with the buttons − and + and the button *Full screen*. On a phone 02 shows no small plans. (7) With a place type in the search, places of the other types are pale ("other place type") and cannot be selected; the counters count only the chosen type. List checked on `main` at `957f364`; floor views checked on the KAN-72 branch with Docker Compose, the seed data and, for Thu 24 Dec 10:00–12:00, eight test bookings and a closure of G-05, at laptop and phone width (390 px), light and dark; *Book* opens 03 and *Back* returns to the plan; screenshots in `docs/ui/kan-72/`. | 2026-12-23 |
| 03 Create booking | KAN-39, PR #30 (seats, individual rooms); KAN-56, PR #44 (group members) | Yes, with differences | (1) The confirmation is shown on the search page (02d) instead of My bookings (04) as in wireframe 03: behaviour since KAN-39, kept in KAN-56; the team decides whether to move it. (2) Date, From and To are the browser's own date and time fields, so their format follows the browser language: kept. (3) On a phone the menu is shown in rows, not behind ☰: belongs to screen 11, not changed in KAN-56. | 2026-12-19 |
| 04 My bookings | KAN-41, PR #39 | Yes, with differences | (1) The column *Place* shows no floor. (2) The cancel dialog reads "All 1 booked hours still count": wrong grammar for one hour: defect D-20 (Low). Fixed in KAN-73 (`b67db64`): a 1-hour booking reads "The 1 booked hour still counts". (3) Dates have the year. Seen with one Confirmed and one Cancelled seat or room booking; group, in-use and moved rows were not looked at. Checked on `main` at `957f364`, not yet on `v0.9.0`. | 2026-12-19 |
| 05 Message box | KAN-52 | Yes, with differences | (1) The received time shows the year ("Sat, 19 Dec 2026, 12:52"), like the dates on 02d and 04; the wireframe shows "Mon 14 Dec, 09:05". (2) The message text is built on the server with the day as "2026-12-21" and is shorter than the examples (for example "Your booking I-05 on 2026-12-21, 10:00–12:00 was cancelled by the library. Its hours do not count toward your daily limit."). (3) "See booking" opens My bookings (04) without marking the booking. Kept for now; the team decides whether to change them | 2026-12-19 |
| 06 Staff: all bookings | KAN-47, PR #41 | Yes, with differences | (1) The cancel dialog is a panel below the table, not a box over the page. (2) Its texts differ a little ("the daily limit of the member", "The member does not see who cancelled"). Checked on `main` at `957f364`, not yet on `v0.9.0`. | 2026-12-19 |
| 07 Staff: close a place | KAN-58 | Yes, with differences | (1) The table "Screen 06 after the closure" is not on the page: in the wireframe it shows what the link to 06 opens (FS-02, UQ-02). (2) The place is an input with suggestions from the place catalogue; the type, floor and size of the chosen place are shown below it, so that staff see which place they close. (3) The dates are the browser's own date fields, so their format follows the browser language, as on 03; the hours are lists with 08:00–22:00. (4) "Closures" opens with the tab "Close a place"; the closed days of KAN-57 moved into the second tab, as in the wireframes 07 and 08. | 2026-12-19 |
| 08 Staff: closed days | KAN-57, PR #43 | Yes, with differences | (1) The closed days are the second tab of the page *Closures*, next to *Close a place* (KAN-58, PR #49), as in the wireframes 07 and 08. (2) The field is labelled *Date* and the date is the browser's own field, so its format follows the browser language, as on 03. (3) *Entered by* and *Entered on* are two columns. (4) Seen with an empty list and after entering one day (confirmation, the result "0 bookings were cancelled; their hours do not count", the list with the day): as in 4.11. Not looked at: a past day, a day with bookings on it. Checked on `main` at `b0d66ca`, not yet on `v0.9.0`. | 2026-12-21 |
| 09 Staff: members | KAN-49 | Yes, with differences | (1) The warnings of a member open in a panel below the table with the button *Warnings…* in each row, instead of a panel beside the table for the selected row. (2) The reason is a field in that panel with the button *Add warning*, not a separate dialog with *Save warning* and *Back*. (3) The state has no date ("Blocked since Fri 11 Dec"): the block is stored as a state only (KAN-49 decision). (4) The email is a column of its own instead of a line under the name. (5) The note that future bookings stay is shown in the message after blocking. Kept; the team decides whether to change them | 2026-12-19 |
| 10 Staff: usage report | KAN-50 | Yes, with differences | (1) From and To are the browser's own date fields, so their format follows the browser language (as on 03). (2) The default range is the last 7 days including today; the wireframe shows one week without a rule. (3) The day has the year ("Sat, 19 Dec 2026"), as on 02d and 04. (4) On a phone the table stays a table instead of one card per row, and the menu is shown in rows (screen 11). Kept; the team decides whether to change them | 2026-12-19 |

### 9.1 Usability checks on `v0.9.0` (KAN-61)

UT-07 (staff, laptop, NFR-03) and UT-12 (member, own phone, NFR-04) were run with 3
participants each who are not team members, recorded as P1 … P3; UT-12 was repeated on
own phones with P4 … P6 after the review of the KAN-61 pull request (SRS Section 7). The
table lists what the participants had difficulty with. A problem that turns out to be a
defect is also recorded in `docs/06-tdd-defect-log.md`; the decision column is filled in by
the team.

| Task | Participant | Screen | Problem seen | Decision |
|------|-------------|--------|--------------|----------|
| UT-07 | P1, P3 | 07 | Unsure whether to use the box "Close now" or the button to close; P1 also unsure about the second confirmation ("Yes, close G-05") | Open: the team decides |
| UT-07 | P1 | 06 → 07 | Looked for the word "Closures" in the menu before finding the page | Open: the team decides |
| UT-07 | P1 | 07 | The list of places in the place field is long and not filtered | Open: the team decides |
| UT-07 | P1 | 07 | No field for the reason of the closure | Not in the requirements (REQ-S-19 has no reason); no change |
| UT-07 | P2 | 07 | G-05 was already closed for the same hours (no reset after P1); a second, identical closure was saved without a warning | Not a defect: FS-02 and REQ-S-19 have no rule against overlapping closures, and `ClosureServiceImpl.close` checks only IR-03; a warning would be a change request |
| UT-07 | P1, P2 | 07 | A closure cannot be removed or changed | Deferred already (UQ-07, `docs/08-change-and-risk-log.md` Section 3) |
| UT-12 | P1, P2 | 02d | At 390 px the table is wider than the screen; the button *Book* is cut off | Open: the team decides |
| UT-12 | P2, P3 (second attempt) | 02d, 03 | A rejection (`DAILY_LIMIT`) is shown above the visible part of the page on a phone, so P2 did not see it; the confirmation after a booking is also above the visible part, and P3 had difficulty seeing it (also seen in a team check on an emulator) | Open: the team decides |
| UT-12 | P1 | 02d | No filter for the room size (people) | Open: the team decides |
| UT-12 | P4 | 02d, 03 | Booked an individual room for the member alone instead of a group room, and took the confirmation as the end of the task; the place type is not clear enough on the search and booking pages | Open: the team decides |
| UT-12 | P6 | 03 | Typing the same domain (`@library.test`) in every email field is tiring on a phone | Open: the team decides |
| UT-12 | P1, P3 | 03 | The three members are typed into six fields (name and email); P3 entered them wrongly and did not complete the task | Open: the team decides |
| UT-12 | P1 | 03 | The booking button stays inactive and does not say why | Open: the team decides |
| UT-12 | P1 | all | The interface is in English | Open: the team decides |

## 10. Change history

| Version | Date | Change | Jira |
|---------|------|--------|------|
| 0.1 | 2026-12-08 | Wireframes 01–11, screen flow, rejection messages, usability tasks, open questions UQ-01 … UQ-08 | KAN-33 |
| 0.2 | 2026-12-09 | Place search by floor: counters and floor overview (02), simplified floor plans (02b, 02c), former search as list view (02d); UQ-09, UQ-10, UT-10 | KAN-33 |
| 0.3 | 2026-12-11 | Short notes on the PNGs; icons for date, time and user | KAN-33 |
| 0.4 | 2026-12-11 | Floor plans 02, 02b and 02c redrawn after the layout of the real floor plans (areas, rooms, tables, shelves, stairs, entrance) | KAN-33 |
| 0.5 | 2026-12-11 | Light colour scheme (turquoise and lavender); quick booking on 02 and new screen 02e; UT-11, UQ-11, UQ-12 | KAN-33 |
| 0.6 | 2026-12-12 | Self-review: From list for today starts at the current hour (REQ-S-08); free-place count on 11 matches 02 | KAN-33 |
| 0.7 | 2026-12-13 | Pull request review: screen 07 aligned with FS-02 (affected bookings shown in 06); HTTP 404 texts; usability tasks linked to NFR-03 (UT-07) and NFR-04 (new UT-12); booking window before `ENDED` in Section 5 (REQ-S-22, D-06); SRS v1.5; REQ-S-26 for screen 06 | KAN-33 |
| 1.0 | 2026-12-14 | Client review of v0.7 (Section 7, `docs/04-client-reviews.md` Section 5): blue colour scheme and dark mode with a switch in the menu, dark PNG of every screen (UQ-12); list view 02d is the start page (UQ-10); booked hours "1 of 3" on 02d, 02 and 11 (UQ-01); quick booking, screen 02e and UT-11 removed (UQ-11); group bookings in every group member's list, any group member can cancel (UQ-04, CR-09); new messages marked and counted in the menu (UQ-05, CR-10); answers to UQ-02, UQ-03, UQ-06 and UQ-07 recorded; SRS v1.10 | KAN-33 |
| 1.1 | 2026-12-19 | Screen 03 with group members implemented: API and phone layout in Section 4.6, first row of the UI review (Section 9) | KAN-56 |
| 1.2 | 2026-12-19 | Screen 05 implemented: rejection for another member's message replaced (no request opens a single message; staff get 403), API no longer planned, row 05 of the UI review (Section 9) | KAN-52 |
| 1.3 | 2026-12-19 | Screen 09 implemented: API no longer planned (Section 4.12), row 09 of the UI review (Section 9) | KAN-49 |
| 1.4 | 2026-12-19 | Screen 07 implemented: API in Section 4.10, UQ-08 updated, row 07 of the UI review (Section 9) | KAN-58 |
| 1.5 | 2026-12-19 | CR-11: text for `DAILY_BOOKING_COUNT` (Section 5); counted bookings of the day, "1 of 2 bookings", on the list view 02d (Section 4.4) | KAN-46 |
| 1.6 | 2026-12-22 | Usability checks UT-07 and UT-12 on `v0.9.0`: Section 6 refers to the results in SRS Section 7; new Section 9.1 for the problems seen | KAN-61 |
| 1.7 | 2026-12-23 | Floor view 02, 02b, 02c implemented: static layout file (Section 1, UQ-09), API of 4.2 and 4.3 no longer planned, closed places shown as "booked or closed" (team decision, Section 9), row 02d / 02 of the UI review updated | KAN-72 |
| 1.8 | 2026-12-23 | Text for `MISSING_PLACE` (Section 5, D-17); row 04 of the UI review: D-20 fixed | KAN-73 |
