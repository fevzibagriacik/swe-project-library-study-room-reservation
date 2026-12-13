# User Interface Design (Wireframes)

Jira: KAN-33 · Version: 0.7 (before the client review) · Date: 2026-12-12

The screens below are **wireframes** with real labels and example data. They use a light
colour scheme (turquoise for actions and free places, lavender for the found or selected
place and for closures, red only for rejections) so that the client can judge the look
early; the colours are a proposal for the frontend, not a final visual design. They fix what each screen shows and does
before the frontend is implemented, and they are the prototype that the simulated client
evaluates (second elicitation technique after the interview). They follow SRS v1.5
(`docs/02-srs.md`), including the check order of REQ-S-22 (IR-01, D-06), the
non-functional requirements NFR-03 and NFR-04, the specification FS-02 and the changes CR-07 and CR-08
(`docs/08-change-and-risk-log.md`).

## 1. Files

| File | Content |
|------|---------|
| `docs/ui/01-login.png` … `docs/ui/11-mobile-search.png` | Exported wireframes, one per screen (02, 02b, 02c, 02d and 02e are the views of the place search) |
| `docs/ui/src/*.html`, `docs/ui/src/wireframe.css` | Source of each wireframe (plain HTML and CSS); open in a browser to view or change |
| `docs/ui/src/places.js` | Example data (324 places with an example availability) and the simplified floor plans used by 02, 02b, 02c, 02d and 02e |
| `docs/ui/src/render.sh` | Exports all sources to PNG with headless Chrome: `sh docs/ui/src/render.sh` |

Each PNG shows the screen and a short note with the main rules and the requirement IDs. The full description of each screen (requirements, data, actions, empty
state, rejections, API) is in Section 4.

Example data is synthetic: today is Mon 14 Dec 2026 (as in REQ-S-07); members Deniz Yılmaz,
Ali Demir, Can Kaya and Ece Şahin; staff member Ayşe Arslan. Place codes follow the seed
data: seats `S-001` … `S-288`, individual rooms `I-01` … `I-20`, group rooms `G-01` … `G-16`.

## 2. Screens and requirement coverage

| # | Screen | Role | User requirements | System requirements |
|---|--------|------|-------------------|---------------------|
| 01 | Login | All | REQ-U-11 | REQ-S-23 |
| 02 | Find a free place – floors (counters and floor overview) | Member | REQ-U-01 | REQ-S-01 … REQ-S-03, REQ-S-19, REQ-S-20 |
| 02b | Floor plan: ground floor | Member | REQ-U-01 | REQ-S-01 … REQ-S-03 |
| 02c | Floor plan: first floor | Member | REQ-U-01, REQ-U-03 | REQ-S-01 … REQ-S-03, REQ-S-14 |
| 02d | Find a free place – list view | Member | REQ-U-01 | REQ-S-01 … REQ-S-03, REQ-S-20 |
| 02e | Quick booking (the system finds a free place) | Member | REQ-U-01 … REQ-U-03 | REQ-S-01 … REQ-S-03, REQ-S-14 |
| 03 | Create booking (with group members) | Member | REQ-U-02, REQ-U-03 | REQ-S-04 … REQ-S-14, REQ-S-21, REQ-S-22 |
| 04 | My bookings (with cancel) | Member | REQ-U-04, REQ-U-05 | REQ-S-15 … REQ-S-17, REQ-S-24 |
| 05 | Message box | Member | REQ-U-12 | REQ-S-26 |
| 06 | Staff: all bookings (with cancel) | Staff | REQ-U-06 | REQ-S-17, REQ-S-18, REQ-S-24, REQ-S-26 |
| 07 | Staff: close a place for maintenance | Staff | REQ-U-07 | REQ-S-19, REQ-S-26 |
| 08 | Staff: closed days | Staff | REQ-U-08 | REQ-S-20, REQ-S-26 |
| 09 | Staff: members (warn, block, unblock) | Staff | REQ-U-09 | REQ-S-21 |
| 10 | Staff: usage report | Staff | REQ-U-10 | REQ-S-25 |
| 11 | Phone layout (list view 02d on a phone) | Member | REQ-U-01 | SRS 8.1 |

Every user requirement REQ-U-01 … REQ-U-12 has at least one screen. The six main screens
named in KAN-33 are 01, 02 (with 02b–02e), 03, 04, 06 and 07/08; screens 05, 09, 10 and 11
complete the SRS v1.5 scope.

## 3. Screen flow

```mermaid
flowchart LR
    L["01 Login"] -->|member| S["02 Find a place: floors"]
    L -->|staff| SB["06 All bookings"]

    subgraph Member
        S -->|open floor| FP["02b / 02c Floor plan"]
        S <-->|switch view| LI["02d List view"]
        FP -->|select place, Book| B["03 Create booking"]
        S -->|Quick booking| Q["02e Quick booking"]
        Q -->|Book| B
        Q -->|Show on the plan| FP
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

    S -. menu .- M
    M -. menu .- MSG
    SB -. menu .- CP
    SB -. menu .- MB
    SB -. menu .- R
```

Navigation is a top menu that is always visible: members have *Find a place*, *My
bookings* and *Messages*; staff have *All bookings*, *Closures* (two tabs: 07 and 08),
*Members* and *Usage report*. A page opened without login goes to 01 (HTTP 401); a member
who opens a staff page sees "This page is for library staff only." (HTTP 403).

## 4. Screens

### 4.1 Screen 01 – Login

![Screen 01 – Login](ui/01-login.png)

- **Purpose:** members and staff log in with a seeded synthetic account; the role comes from
  the account, there is no role selector.
- **Requirements:** REQ-U-11, REQ-S-23.
- **Data:** email, password.
- **Actions:** Log in → member to 02, staff to 06.
- **Empty state:** Log in is disabled until both fields are filled.
- **Rejections:** "Email or password is not correct." (401; the text does not say which
  field was wrong).
- **API:** a login endpoint is not in SRS 8.2 yet (UQ-08).

### 4.2 Screen 02 – Find a free place: floors

![Screen 02 – Find a free place: floors](ui/02-search.png)

- **Purpose:** the member's start page. It shows at a glance how many places are free for the
  chosen time and where they are, floor by floor.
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
  area or a place; switch to the list view (02d) with the same filters; Quick booking: "Find
  me a seat", "Find me an individual room" or "Find me a group room for 4 / 6 / 8 people" →
  02e for the chosen time.
- **Empty state:** no free place: counters show 0 and all places are grey, "No place is free
  for this time." Closed day: plans hidden, "The library is closed on this day."
- **Rejections:** invalid time → text of the reason code (Section 5).
- **API:** `GET /api/places` (implemented in KAN-27) for all places and
  `GET /api/places/free?date=&start=&end=&type=` (planned) for the free ones; the browser
  counts per floor, area and type. No new endpoint is needed. Areas and plan positions: UQ-09.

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
- **Data:** every bookable place is one box: light turquoise = free for the whole chosen
  time, grey = booked, lavender hatched = closed for maintenance; a dot marks accessibility seats 95–100
  (REQ-S-02). Rooms show their number and, for group rooms, the size. Areas that cannot be
  booked (loan and information desk, training hall, cafeteria, stairs) are grey and dashed. The
  side panel shows the selected place (code, type, area, floor, capacity) and the free places
  per area of the floor.
- **Actions:** click a free place → side panel → Book → 03 with place, date and hours. Booked
  and closed places cannot be selected. Tabs switch between the floors; "All floors" and
  "Change" go back to 02.
- **Empty state:** "No place is free on this floor for this time."; before a click the panel
  says "Click a free place to see it."
- **Rejections:** none on this screen; the rules are checked in 03.
- **API:** as screen 02, with `floor=GROUND` or `floor=FIRST`.

### 4.4 Screen 02d – Find a free place: list view

![Screen 02d – Find a free place: list view](ui/02d-search-list.png)

- **Purpose:** the same search as a list, for members who know what they want and for phones.
- **Requirements:** REQ-U-01, REQ-S-01 … REQ-S-03, REQ-S-20.
- **Data:** same filters as 02 plus floor. Result per place: code, type, floor, capacity,
  accessibility mark for seats S-095 … S-100 (REQ-S-02). 20 rows per page.
- **Actions:** Search; Book → 03 with place, date and hours filled in; switch to the floor
  view (02).
- **Empty state:** "No place is free for this time. Change the date, the hours or the
  filters." On a closed day: "The library is closed on this day."
- **Rejections:** the selection lists prevent invalid intervals; if the API still rejects one,
  the text of the code is shown (Section 5).
- **API:** `GET /api/places/free?date=&start=&end=&type=&floor=` (planned).
- **Proposal for the client:** show the member's booked hours for the chosen day ("1 of 3")
  (UQ-01). Not in the SRS; drawn with a hatched box.

### 4.5 Screen 02e – Quick booking

![Screen 02e – Quick booking](ui/02e-quick-booking.png)

- **Purpose:** book without looking for a place: the member chooses the time and the kind of
  place, and the system finds a free one.
- **Requirements:** REQ-U-01 … REQ-U-03, REQ-S-01 … REQ-S-03, REQ-S-14.
- **Data:** date, From, To (as 02); kind of place: seat, individual room or group room; for a
  group room the number of people: 4, 6 or 8. A group always fills the room (people =
  capacity, REQ-S-14), and the library has only 4-, 6- and 8-person rooms (profile 1.5), so no
  other number can be chosen. Result: place code, type, capacity, floor, the time, and the
  place marked on the floor plan.
- **Rule:** the system takes the free place with the **lowest place number** that is free for
  the whole chosen time (the same rule as for relocations, REQ-S-19). Seat search skips the
  accessibility seats S-095 … S-100 (UQ-11). Nothing is booked until the member presses Book.
- **Actions:** Book → 03 with place, date and hours filled in; Find another → the next free
  place by number (in the example G-07, then G-12); Show on the floor plan → 02c with the
  place selected; another kind of place or number of people → new search.
- **Empty state:** "No group room for 8 people is free for the whole time on Tue 15 Dec 2026,
  10:00–12:00." (similar texts for seats and individual rooms). On a closed day: "The library
  is closed on this day."
- **Rejections:** none on this screen; the rules are checked in 03. As in 03, a rejection there
  does not suggest another place (REQ-S-22); the member can start a new quick booking.
- **API:** `GET /api/places/free?date=&start=&end=&type=` (planned); the browser filters by
  capacity and takes the lowest number. No new endpoint is needed.

### 4.6 Screen 03 – Create booking

![Screen 03 – Create booking](ui/03-create-booking.png)

- **Purpose:** confirm a booking; for group rooms enter the group members.
- **Requirements:** REQ-U-02, REQ-U-03, REQ-S-04 … REQ-S-14, REQ-S-21, REQ-S-22.
- **Data:** place (code, type, floor, capacity), date, From, To, calculated duration. Group
  rooms only: exactly *capacity* rows (4, 6 or 8) with name and email; row 1 is the booker,
  taken from the account and not editable (IR-09).
- **Actions:** Book → Confirmed booking, then 04 with "Booking confirmed: G-03, Tue 15 Dec
  2026, 10:00–12:00."; Cancel → back to 02, nothing saved.
- **Empty state:** group rows start empty except row 1; Book is disabled until every row has a
  name and an email.
- **Rejections:** one banner at the top with the text of the first failed check (check order
  of REQ-S-22, texts in Section 5). Only the reason is shown; no other place or time is
  suggested (SQ-04, REQ-S-22). Nothing is booked. A place that does not exist → HTTP 404
  (Section 5).
- **API:** `POST /api/bookings` with place, date, start, end and group members (planned).

### 4.7 Screen 04 – My bookings

![Screen 04 – My bookings](ui/04-my-bookings.png)

- **Purpose:** the member's own bookings, including changes by staff or by a closure.
- **Requirements:** REQ-U-04, REQ-U-05, REQ-S-15 … REQ-S-17, REQ-S-24.
- **Data:** tabs *Upcoming* (not ended, including "in use now") and *Past*; per booking:
  place, date, hours, state (Confirmed / Cancelled / Completed) and what changed ("Moved
  from G-05 (maintenance)"). Who cancelled a booking is never shown (SQ-07).
- **Actions:** Cancel, only on Confirmed bookings that have not ended and that the member
  booked. The dialog states which hours become free (the started hour and all later hours,
  SQ-06) and that the booked hours still count toward the daily limit (REQ-S-11, Q-04).
- **Empty state:** "You have no upcoming bookings." / "You have no past bookings."
- **Rejections:** `NOT_CANCELLABLE`, `NOT_AUTHORIZED`, HTTP 404 for a booking that does not
  exist (Section 5); the list is reloaded.
- **API:** `GET /api/bookings/mine`, `POST /api/bookings/{id}/cancel` (planned).

### 4.8 Screen 05 – Message box

![Screen 05 – Message box](ui/05-messages.png)

- **Purpose:** tells the member when someone else changed or cancelled one of their bookings.
- **Requirements:** REQ-U-12, REQ-S-26.
- **Data:** received time and text. Each text names the booking, what happened and whether the
  hours count (staff cancellation; moved, shortened or cancelled by a closure; cancelled by a
  closed day). It never says who cancelled. Every member of a group booking gets the message.
- **Actions:** See booking → 04. No reply, no delete.
- **Empty state:** "You have no messages. You get a message here when library staff or a
  closure change one of your bookings."
- **Rejections:** another member's message → 403.
- **API:** `GET /api/messages/mine` (planned).

### 4.9 Screen 06 – Staff: all bookings

![Screen 06 – Staff: all bookings](ui/06-staff-bookings.png)

- **Purpose:** staff start page; see all bookings and cancel any of them (for example a
  no-show).
- **Requirements:** REQ-U-06, REQ-S-17, REQ-S-18, REQ-S-24, REQ-S-26.
- **Data:** filters date (default today), place, member, state; per booking: place, hours,
  booker, group size (opens the list of names and emails), state.
- **Actions:** Cancel any Confirmed booking that has not ended, also during the booked time.
  The dialog requires a choice — "Yes, they count" or "No, they do not count" — with no
  default (CR-08). The member gets a message.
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
- **API:** `POST /api/places/{id}/closures` (planned; HTTP 201 with the stored closure,
  FS-02); `GET /api/bookings` (planned) for the affected bookings. Listing closures has no
  endpoint yet (UQ-08). If the client wants the affected bookings in the closure response
  (UQ-02), FS-02 is changed first.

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
- **API:** `POST /api/members/{id}/warnings`, `/block`, `/unblock` (planned); member search
  and the warning list have no endpoint yet (UQ-08).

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
- **API:** `GET /api/reports/usage?from=&to=` (planned).

### 4.14 Screen 11 – Phone layout

![Screen 11 – Phone layout](ui/11-mobile-search.png)

The application runs in the browser on phones and laptops (SRS 8.1). On a phone the menu
moves into ☰ (the message badge stays visible), tables become one card per row, fields
stack, and dialogs use the full width. Screen 02 shows the counters and the area lists
without the small plans; a floor plan opens full screen and can be zoomed. The list view
(shown here) is the quicker way on a phone. Staff screens are designed for the front-desk
computer and follow the same rules on a phone.

## 5. Rejection messages

REQ-S-22 asks the user interface to show a text for each reason code. The API returns only
the code (`{"reason": "OVERLAP"}`, SRS 8.2), so the texts use the data that the screen
already has: `{place}`, `{date}`, `{hours}`, `{capacity}`. Texts give the reason only and do
not suggest another place or time (SQ-04). The booking codes are listed in the check order of
REQ-S-22: the booking window (step 5) comes before `ENDED` (step 6, D-06).

| Code | Text shown | Screen |
|------|------------|--------|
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
| `MEMBER_BLOCKED` | Your account is blocked, or the account of a group member is blocked. Please ask at the front desk. | 03 |
| `CLOSED_DAY` | The library is closed on {date}. | 02, 03 |
| `PLACE_CLOSED` | {place} is closed for maintenance at this time. | 03 |
| `OVERLAP` | {place} is already booked for part of {hours}. | 03 |
| `MEMBER_OVERLAP` | You or a group member already have a booking at this time. A person can use only one place at a time. | 03 |
| `NOT_AUTHORIZED` | You can cancel only your own bookings. | 04 |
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
method.

**Participants (NFR-03, NFR-04):** 3 people who are not members of the team and have not
seen the screens, per role: 3 in the member role and 3 in the staff role. Nobody gets an
introduction or help (SRS 8.1).

**Setup:** seeded synthetic data; one member account with 2 booked hours on the next day, one
relocated booking with a message, and one blocked member.

| ID | Role | Task (read to the participant) | Screens | Success |
|----|------|--------------------------------|---------|---------|
| UT-01 | Member | Book a free seat on the ground floor for tomorrow, 10:00–12:00. | 02, 02b, 03 | Confirmed booking for the right seat and hours |
| UT-02 | Member | Book a 4-person group room for tomorrow, 14:00–16:00, for you and the three people on this card. | 02, 02c, 03 | Confirmed group booking with 4 people |
| UT-03 | Member | Cancel your booking for tomorrow. | 04 | Booking state is Cancelled |
| UT-04 | Member | Try to book 2 more hours tomorrow. Tell us why it does not work. | 03 | Participant names the daily limit of 3 hours |
| UT-05 | Member | One of your bookings was changed. Find out where you will study now. | 05, 04 | Participant names the new place |
| UT-06 | Staff | Member Can Kaya did not come to seat S-012 today at 10:00. Cancel the booking so that the hours count. | 06 | Booking cancelled with "Yes, they count" |
| UT-07 | Staff | Close group room G-05 tomorrow from 10:00 to 14:00 for maintenance. | 06 → 07 | Closure saved; at most 2 minutes from the staff start page to the confirmation (NFR-03) |
| UT-08 | Staff | The library is closed on 31 December. Enter this in the system. | 08 | Closed day saved |
| UT-09 | Staff | Ali Demir broke the rules again. Record a warning for this member and block the account. | 09 | Warning saved and member blocked |
| UT-10 | Member | How many group rooms are free tomorrow at 10:00–12:00, and on which floor? | 02 | Participant gives the number and the floor |
| UT-11 | Member | Book any free individual room for tomorrow, 09:00–11:00, as fast as you can. | 02, 02e, 03 | Confirmed booking; time compared with UT-01 |
| UT-12 | Member, own phone | Book a 4-person group room for tomorrow from 10:00 to 12:00 for yourself and the three members on this card. | 11 → 03 | Confirmed group booking with 4 people; at most 3 minutes from the start page to the confirmation (NFR-04) |

**Measures:** task completed without help (yes / no) and time from the start page to the
confirmation (NFR-03, NFR-04); for the UI review also the number of wrong clicks or wrong
pages. **Targets:** each task is completed without help by 3 of 3 participants; UT-07 takes
at most 2 minutes (NFR-03) and UT-12 at most 3 minutes (NFR-04). **Environment:** laptop
and desktop browser; UT-12 on the participant's own phone and its default browser (NFR-04).
The NFR checks are planned for week 5 on the implemented pages.

## 7. Open questions

**For the simulated client (prototype review):**

| ID | Screen | Question |
|----|--------|----------|
| UQ-01 | 02 | Should a member see how many hours they have already booked on the chosen day ("1 of 3")? |
| UQ-02 | 07 | After a closure, staff see the affected bookings in the list of all bookings (06, FS-02). Is that enough, or should screen 07 list them right after the closure (this would change FS-02)? |
| UQ-03 | 03 | When a group booking is rejected because of one group member (daily limit, block, not a member, other booking), should the message name that person? |
| UQ-04 | 04 | Should a group booking also appear in the lists of the other group members (without a Cancel button)? |
| UQ-05 | 05 | Should new messages be marked, with a number in the menu? |
| UQ-06 | 06 | When staff cancel a group booking, does the "hours count" choice apply to all group members? |
| UQ-07 | 07, 08 | Can staff end a closure early or remove a closed day? |
| UQ-10 | 02 | Is the floor view a good start page, or should the list (02d) come first? Are the areas and the simplified plans close enough to the library? |
| UQ-11 | 02e | Should the quick booking leave out the accessibility seats S-095 … S-100, so that they stay free for members who need them? |
| UQ-12 | all | Are the colours (turquoise, lavender, red for rejections) acceptable for the library? |

**For the team (SRS 8.2 in a later item):**

| ID | Topic |
|----|-------|
| UQ-08 | Endpoints and reason codes the screens need but the SRS does not list yet: login; list of closures; list of closed days; member search and warning list; reason codes for a past closed day, a day that is already closed, and a report range with the end before the start. |
| UQ-09 | Floor plans: the place model (KAN-27) has code, type, floor, capacity and accessibility, but no area and no position. Proposal: the frontend keeps a static layout file (place code → area and position on the plan), derived from profile 1.5; no change to the API. Alternative: add an `area` field to the place model. |

## 8. Reviews

- **Team review:** in the KAN-33 pull request (screens against the SRS v1.5, the change log
  and the client answers).
- **Client review (prototype evaluation):** the wireframes are shown to the simulated client;
  feedback, date and decisions are recorded in `docs/04-client-reviews.md`, Section 5.
  Accepted changes are applied to the wireframes and listed in Section 10; a new requirement
  becomes a candidate, and a changed client fact gets a CR in the change log.
- **UI review (weeks 4–5):** each implemented screen is compared with its wireframe. The
  frontend pull requests add a screenshot; a difference is either fixed in the code or
  explained here and the wireframe is updated.

## 9. UI review (after implementation)

| Screen | Implemented in (Jira, PR) | Matches the wireframe? | Differences and decision | Date |
|--------|---------------------------|------------------------|--------------------------|------|
| 01 Login | | | | |
| 02 Find a place: floors (02b, 02c, 02d, 02e) | | | | |
| 03 Create booking | | | | |
| 04 My bookings | | | | |
| 05 Message box | | | | |
| 06 Staff: all bookings | | | | |
| 07 Staff: close a place | | | | |
| 08 Staff: closed days | | | | |
| 09 Staff: members | | | | |
| 10 Staff: usage report | | | | |

## 10. Change history

| Version | Date | Change | Jira |
|---------|------|--------|------|
| 0.1 | 2026-12-08 | Wireframes 01–11, screen flow, rejection messages, usability tasks, open questions UQ-01 … UQ-08 | KAN-33 |
| 0.2 | 2026-12-09 | Place search by floor: counters and floor overview (02), simplified floor plans (02b, 02c), former search as list view (02d); UQ-09, UQ-10, UT-10 | KAN-33 |
| 0.3 | 2026-12-11 | Short notes on the PNGs; icons for date, time and user | KAN-33 |
| 0.4 | 2026-12-11 | Floor plans 02, 02b and 02c redrawn after the layout of the real floor plans (areas, rooms, tables, shelves, stairs, entrance) | KAN-33 |
| 0.5 | 2026-12-11 | Light colour scheme (turquoise and lavender); quick booking on 02 and new screen 02e; UT-11, UQ-11, UQ-12 | KAN-33 |
| 0.6 | 2026-12-12 | Self-review: From list for today starts at the current hour (REQ-S-08); free-place count on 11 matches 02 | KAN-33 |
| 0.7 | 2026-12-12 | Pull request review: screen 07 aligned with FS-02 (affected bookings shown in 06); HTTP 404 texts; usability tasks linked to NFR-03 (UT-07) and NFR-04 (new UT-12); booking window before `ENDED` in Section 5 (REQ-S-22, D-06); SRS v1.5; REQ-S-26 for screen 06 | KAN-33 |
