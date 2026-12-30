# Quick-Start Guide

Jira: KAN-67, KAN-74 · Version: 1.1 · Describes the release [`v1.0.0`](https://github.com/fevzibagriacik/swe-project-library-study-room-reservation/releases/tag/v1.0.0)

For library members and library staff who use the system for the first time.

## Start

1. Open the web client: http://localhost:3000. If it is not running yet, follow
   [Run with Docker Compose](../README.md#run-with-docker-compose-recommended-for-a-test-deployment).
2. Enter your email and password and choose **Log in**. Test accounts for both roles are in the
   [README](../README.md#login-and-test-accounts).
3. Members start on **Find a place**, staff on **All bookings**. **Log out** and the light or dark
   mode are at the top of every page.

## For members

**Booking rules**

- 1 to 3 full hours, between 08:00 and 22:00, for today or the next 13 days.
- At most 3 hours and 2 bookings per day. Bookings that you cancel still count.
- One place at a time.

**Book a seat or a room**

1. In **Find a place**, choose the date, **From** and **To**. Filter by **Place type** and
   **Floor** if you like, then choose **Search**.
2. Choose **Book** next to a place. On a phone you may have to scroll the list sideways.
3. Check the date and the hours and choose the **Book …** button below them. A confirmation appears at
   the top of the search page.

If a booking is not possible, the reason is shown at the top of the page. On a phone, scroll up to
see it. Your entries are kept, so you can change them and try again.

**Choose a place on the floor plan**

1. In **Find a place**, choose **Floor plan** at the top. Enter the date, the hours and the place
   type, then choose **Show**.
2. Choose **Open ground floor plan** or **Open first floor plan**. Gray places are booked or closed.
   On a phone, **Full screen** and **+** make the plan larger.
3. Choose a free place, then the **Book** button below the plan. Continue with step 3 above.

**Book a group room**

1. Search with the place type **Group room**. The column **People** shows the size of the room.
   Your group must have exactly this number of people, you included.
2. Choose **Book** and enter the name and the library email of every other person. You are already
   on the list.
3. Choose the **Book …** button below the list. It becomes active when all fields are filled.

The hours count toward the daily limit of every person in the group.

**See or cancel a booking**

1. Open **My bookings**. Group bookings that list you are shown too.
2. Choose **Cancel**, then **Yes, cancel booking**. Anyone in a group can cancel the group booking.

The place becomes free for others at once.

**Messages:** a number next to **Messages** means that someone else changed or cancelled one of your
bookings. Open it to see what happened.

## For staff

**See or cancel a booking**

1. In **All bookings**, choose the date. Filter by place, member or state if needed, then choose
   **Show**.
2. Choose **Cancel** next to the booking.
3. Decide whether the hours count toward the member's daily limit, for example **Yes** for a
   no-show. Then choose **Cancel booking**.

The member gets a message but does not see who cancelled.

**Close a place for maintenance**

1. Open **Closures**, tab **Close a place**.
2. Enter the place, for example `G-05`, and the start and the end. To start at once, tick **Close
   now** instead of entering a start.
3. Choose **Close place…**, check the summary and confirm with **Yes, close …**.

Bookings in this time are moved to a free place of the same type and size, shortened or cancelled.
The members get a message. **A closure cannot be undone.**

**Enter a closed day**

1. Open **Closures**, tab **Closed days**, and choose the date.
2. Choose **Enter closed day…** and confirm with **Close the library on this day**.

All bookings on this day are cancelled and their hours do not count. If you close today, bookings
that have already ended stay. **A closed day cannot be removed.**

**Warn or block a member**

1. Open **Members** and search by name or email.
2. **Warnings…** shows earlier warnings and lets you add one with a reason. Only staff see warnings,
   and they have no effect on bookings.
3. **Block** stops new bookings at once, without a second question. Existing bookings stay. **Remove
   block** ends it.

**See the usage report:** open **Usage report**, choose **From** and **To**, then **Show**. It counts
bookings per day and place type, without cancelled ones.

## If something goes wrong

| What you see | What to do |
|--------------|------------|
| "Your session has expired" | Log in again; this also happens after a restart of the system |
| An error after you chose **Book …** | Look in **My bookings** before you try again |
| "Your account is blocked, …" | Ask at the front desk |
| The page does not open | Staff or IT: see [Useful commands](../README.md#run-with-docker-compose-recommended-for-a-test-deployment) in the README |
