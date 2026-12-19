// KAN-53 (D-12): the password is sent once, to POST /api/auth/login. The server keeps the login
// in its session; the browser stores only the HttpOnly session cookie, never the password.
// POST requests also carry the CSRF token from the XSRF-TOKEN cookie in the X-XSRF-TOKEN header.

export class ApiError extends Error {
  constructor(status, reason, message) {
    super(message || reason || `HTTP ${status}`)
    this.name = 'ApiError'
    this.status = status
    this.reason = reason
  }
}

async function parseError(response) {
  let reason = null
  try {
    const data = await response.json()
    if (data && typeof data.reason === 'string') {
      reason = data.reason
    }
  } catch {
    // Response body is empty or not JSON.
  }
  return new ApiError(response.status, reason)
}

function readCookie(name) {
  const prefix = `${name}=`
  const found = document.cookie.split('; ').find((part) => part.startsWith(prefix))
  return found ? decodeURIComponent(found.slice(prefix.length)) : null
}

// The server writes the CSRF token to the XSRF-TOKEN cookie when GET /api/auth/csrf is called.
async function csrfToken() {
  let token = readCookie('XSRF-TOKEN')
  if (!token) {
    const response = await fetch('/api/auth/csrf', { method: 'GET' })
    if (!response.ok) {
      throw await parseError(response)
    }
    token = readCookie('XSRF-TOKEN')
  }
  return token
}

async function getJson(path) {
  const response = await fetch(path, {
    method: 'GET',
    headers: { Accept: 'application/json' },
  })
  if (!response.ok) {
    throw await parseError(response)
  }
  return response.json()
}

async function post(path, body) {
  const headers = { Accept: 'application/json', 'X-XSRF-TOKEN': await csrfToken() }
  if (body !== undefined) {
    headers['Content-Type'] = 'application/json'
  }
  const response = await fetch(path, {
    method: 'POST',
    headers,
    body: body === undefined ? undefined : JSON.stringify(body),
  })
  if (!response.ok) {
    throw await parseError(response)
  }
  return response
}

export async function login(email, password) {
  const response = await post('/api/auth/login', { email: email.trim(), password })
  return response.json()
}

export async function logout() {
  await post('/api/auth/logout')
}

// Account of the current session, or null without a valid login (used after a page reload).
export async function fetchCurrentUser() {
  try {
    return await getJson('/api/auth/me')
  } catch (err) {
    if (err instanceof ApiError && err.status === 401) {
      return null
    }
    throw err
  }
}

export async function fetchFreePlaces({ date, start, end, type, floor }) {
  const params = new URLSearchParams()
  if (date) params.set('date', date)
  if (start) params.set('start', start)
  if (end) params.set('end', end)
  if (type) params.set('type', type)
  if (floor) params.set('floor', floor)

  return getJson(`/api/places/free?${params.toString()}`)
}

// REQ-S-14 (KAN-56): groupMembers lists every person of a group room booking, the booker included;
// for other places it is undefined and not sent.
export async function createBooking({ placeId, date, start, end, groupMembers }) {
  const startIso = date && start ? `${date}T${start}:00` : null
  const endIso = date && end ? `${date}T${end}:00` : null

  const response = await post('/api/bookings', {
    placeId,
    start: startIso,
    end: endIso,
    groupMembers,
  })
  return response.json()
}

// REQ-S-24 (KAN-41): the member's own bookings and the group bookings in which they are listed,
// as { upcoming: [...], past: [...] }.
export async function fetchMyBookings() {
  return getJson('/api/bookings/mine')
}

// REQ-S-15 ... REQ-S-17 (KAN-41): a member cancels without a body; the answer is the booking.
// KAN-52, screen 05: the member's messages, newest first; opening them marks them as read.
export async function fetchMyMessages() {
  return getJson('/api/messages/mine')
}

// KAN-52, CR-10: {"count": n}, the number of new messages for the menu.
export async function fetchUnreadCount() {
  return getJson('/api/messages/mine/unread-count')
}

export async function cancelBooking(bookingId) {
  const response = await post(`/api/bookings/${bookingId}/cancel`)
  return response.json()
}

// REQ-U-06 (KAN-47): all bookings of one day for staff, filtered by place code, member (name or
// email) and the shown state; empty filters are not sent.
export async function fetchAllBookings({ date, place, member, state }) {
  const params = new URLSearchParams()
  if (date) params.set('date', date)
  if (place && place.trim()) params.set('place', place.trim())
  if (member && member.trim()) params.set('member', member.trim())
  if (state) params.set('state', state)
  return getJson(`/api/bookings?${params.toString()}`)
}

// REQ-S-18 (KAN-47): staff cancel with their choice whether the hours count (no default, CR-08).
export async function staffCancelBooking(bookingId, countsTowardLimit) {
  const response = await post(`/api/bookings/${bookingId}/cancel`, { countsTowardLimit })
  return response.json()
}

// REQ-S-25 (KAN-50): the number of bookings per day and place type for staff.
export async function fetchUsageReport({ from, to }) {
  return getJson(`/api/reports/usage?${new URLSearchParams({ from, to })}`)
}

// REQ-U-08, REQ-S-20 (KAN-57): the closed days, sorted by date; every logged-in user may read
// them (the search page says that the library is closed).
export async function fetchClosedDays() {
  return getJson('/api/closed-days')
}

// REQ-U-08 (KAN-57): staff enter a closed day; the answer has the number of cancelled bookings.
export async function enterClosedDay(date) {
  const response = await post('/api/closed-days', { date })
  return response.json()
}

// REQ-S-01: every place of the catalogue, sorted by code (screen 07 chooses one of them).
export async function fetchPlaces() {
  return getJson('/api/places')
}

// REQ-U-07, REQ-S-19 (KAN-58): the current and planned closures, sorted by start; staff only.
export async function fetchClosures() {
  return getJson('/api/closures')
}

// REQ-U-07, REQ-S-19, FS-02 (KAN-58): staff close a place; start and end are local date and time
// ("2026-12-17T10:00"). The answer is the stored closure, without the affected bookings.
export async function closePlace(placeId, start, end) {
  const response = await post(`/api/places/${placeId}/closures`, { start, end })
  return response.json()
}

// Screen 09, REQ-S-21 (KAN-49): staff find members by a part of the name or the email; each
// member comes with the block state and the number of warnings.
export async function fetchMembers(search) {
  const params = new URLSearchParams()
  if (search && search.trim()) params.set('search', search.trim())
  return getJson(`/api/members?${params.toString()}`)
}

// REQ-S-21 (KAN-49): block or unblock a member; repeating it changes nothing.
export async function setMemberBlocked(memberId, blocked) {
  const response = await post(`/api/members/${memberId}/${blocked ? 'block' : 'unblock'}`, {})
  return response.json()
}

// REQ-S-21, IR-11 (KAN-49): the warnings of a member, newest first; only staff see them.
export async function fetchWarnings(memberId) {
  return getJson(`/api/members/${memberId}/warnings`)
}

// REQ-S-21 (KAN-49): staff record a warning with a reason; it has no effect on bookings.
export async function addWarning(memberId, reason) {
  const response = await post(`/api/members/${memberId}/warnings`, { reason })
  return response.json()
}
