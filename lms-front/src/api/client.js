export class ApiError extends Error {
  constructor(status, reason, message) {
    super(message || reason || `HTTP ${status}`)
    this.name = 'ApiError'
    this.status = status
    this.reason = reason
  }
}

export function encodeBasicAuth(email, password) {
  const bytes = new TextEncoder().encode(`${email}:${password}`)
  let binary = ''
  bytes.forEach((b) => {
    binary += String.fromCharCode(b)
  })
  return `Basic ${btoa(binary)}`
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

export async function loginWithBasicAuth(email, password) {
  const authHeader = encodeBasicAuth(email.trim(), password)
  const response = await fetch('/api/auth/me', {
    method: 'GET',
    headers: {
      Authorization: authHeader,
      Accept: 'application/json',
    },
  })

  if (!response.ok) {
    throw await parseError(response)
  }

  const user = await response.json()
  return { user, authHeader }
}

export async function fetchFreePlaces(authHeader, { date, start, end, type, floor }) {
  const params = new URLSearchParams()
  if (date) params.set('date', date)
  if (start) params.set('start', start)
  if (end) params.set('end', end)
  if (type) params.set('type', type)
  if (floor) params.set('floor', floor)

  const response = await fetch(`/api/places/free?${params.toString()}`, {
    method: 'GET',
    headers: {
      Authorization: authHeader,
      Accept: 'application/json',
    },
  })

  if (!response.ok) {
    throw await parseError(response)
  }

  return response.json()
}

export async function createBooking(authHeader, { placeId, date, start, end }) {
  const startIso = date && start ? `${date}T${start}:00` : null
  const endIso = date && end ? `${date}T${end}:00` : null

  const response = await fetch('/api/bookings', {
    method: 'POST',
    headers: {
      Authorization: authHeader,
      'Content-Type': 'application/json',
      Accept: 'application/json',
    },
    body: JSON.stringify({
      placeId,
      start: startIso,
      end: endIso,
    }),
  })

  if (!response.ok) {
    throw await parseError(response)
  }

  return response.json()
}
