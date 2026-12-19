export const PLACE_TYPE_LABELS = {
  SEAT: 'Seat',
  INDIVIDUAL_ROOM: 'Individual room',
  GROUP_ROOM: 'Group room',
}

export const FLOOR_LABELS = {
  GROUND: 'Ground',
  FIRST: 'First',
}

export const FULL_HOURS = [
  '08:00', '09:00', '10:00', '11:00', '12:00', '13:00', '14:00', '15:00',
  '16:00', '17:00', '18:00', '19:00', '20:00', '21:00', '22:00',
]

export const BOOKING_WINDOW_DAYS = 13

export function toIsoDate(dateObj) {
  const year = dateObj.getFullYear()
  const month = String(dateObj.getMonth() + 1).padStart(2, '0')
  const day = String(dateObj.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

export function getTodayIsoDate() {
  return toIsoDate(new Date())
}

export function getTomorrowIsoDate() {
  const d = new Date()
  d.setDate(d.getDate() + 1)
  return toIsoDate(d)
}

export function getMaxBookingIsoDate() {
  const d = new Date()
  d.setDate(d.getDate() + BOOKING_WINDOW_DAYS)
  return toIsoDate(d)
}

export function formatHour(hour) {
  return `${String(hour).padStart(2, '0')}:00`
}

export function getStartHoursForDate(isoDate) {
  const now = new Date()
  const isToday = isoDate === toIsoDate(now)
  const minHour = isToday ? Math.max(8, now.getHours()) : 8
  const hours = []
  for (let h = minHour; h <= 21; h += 1) {
    hours.push(formatHour(h))
  }
  return hours
}

export function getEndHoursForDate(isoDate) {
  const now = new Date()
  const isToday = isoDate === toIsoDate(now)
  const minHour = isToday ? Math.max(9, now.getHours() + 1) : 9
  const hours = []
  for (let h = minHour; h <= 22; h += 1) {
    hours.push(formatHour(h))
  }
  return hours
}

export function isEndedFullHourOnToday(isoDate, startTime) {
  if (!isoDate || !startTime) return false
  const now = new Date()
  if (isoDate !== toIsoDate(now)) return false
  const parts = startTime.split(':').map(Number)
  if (parts.length < 2 || parts.some(Number.isNaN)) return false
  const [hour, minute] = parts
  if (minute !== 0) return false
  if (hour < 8 || hour > 21) return false
  return hour < now.getHours()
}

export function formatReadableDate(isoDate) {
  if (!isoDate) return ''
  const parts = isoDate.split('-').map(Number)
  if (parts.length !== 3 || parts.some(Number.isNaN)) return isoDate
  const [year, month, day] = parts
  const dateObj = new Date(year, month - 1, day)
  return dateObj.toLocaleDateString('en-GB', {
    weekday: 'short',
    day: 'numeric',
    month: 'short',
    year: 'numeric',
  })
}

export function formatPlaceType(type) {
  return PLACE_TYPE_LABELS[type] || type
}

export function formatFloor(floor) {
  return FLOOR_LABELS[floor] || floor
}

export function formatCapacity(capacity) {
  return capacity === 1 ? '1 person' : `${capacity} people`
}

export function calculateDurationLabel(start, end) {
  if (!start || !end) return '—'
  const [sh, sm] = start.split(':').map(Number)
  const [eh, em] = end.split(':').map(Number)
  if ([sh, sm, eh, em].some(Number.isNaN)) return '—'
  const diffMinutes = (eh * 60 + em) - (sh * 60 + sm)
  if (diffMinutes <= 0) return 'Invalid'
  if (diffMinutes % 60 === 0) {
    const hours = diffMinutes / 60
    return hours === 1 ? '1 hour' : `${hours} hours`
  }
  const hours = Math.floor(diffMinutes / 60)
  const minutes = diffMinutes % 60
  return hours > 0 ? `${hours} h ${minutes} min` : `${minutes} min`
}

// "2026-12-15T10:00:00" → "2026-12-15" and "10:00" (local library time, A-01).
export function isoDatePart(dateTime) {
  return dateTime ? dateTime.slice(0, 10) : ''
}

export function timePart(dateTime) {
  return dateTime ? dateTime.slice(11, 16) : ''
}

// REQ-S-11, UQ-01: hours that count toward the daily limit on one day, from GET /api/bookings/mine.
// countedHours already includes cancelled bookings whose hours still count (Q-04).
export const DAILY_LIMIT_HOURS = 3

export function countedHoursOnDay(myBookings, isoDate) {
  return countedOnDay(myBookings, isoDate).reduce((sum, booking) => sum + booking.countedHours, 0)
}

// REQ-S-11 (CR-11): at most 2 bookings count toward one day. A booking counts as a booking
// exactly when its hours count; a counted booking lasts at least 1 hour.
export const DAILY_BOOKING_LIMIT = 2

export function countedBookingsOnDay(myBookings, isoDate) {
  return countedOnDay(myBookings, isoDate).length
}

function countedOnDay(myBookings, isoDate) {
  if (!myBookings) return []
  return [...myBookings.upcoming, ...myBookings.past].filter(
    (booking) => isoDatePart(booking.start) === isoDate && booking.countedHours > 0,
  )
}
