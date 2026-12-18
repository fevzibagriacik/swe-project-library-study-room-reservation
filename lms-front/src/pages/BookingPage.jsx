import { useState } from 'react'
import { ApiError, createBooking } from '../api/client'
import { formatRejectionReason } from '../api/rejectionMessages'
import {
  calculateDurationLabel,
  formatCapacity,
  formatFloor,
  formatPlaceType,
  formatReadableDate,
  getEndHoursForDate,
  getMaxBookingIsoDate,
  getStartHoursForDate,
  getTodayIsoDate,
} from '../utils/format'

// REQ-S-14: rows 2 ... capacity of the group list; row 1 is the logged-in member (IR-09).
function emptyGroupRows(place) {
  const others = place.type === 'GROUP_ROOM' ? place.capacity - 1 : 0
  return Array.from({ length: others }, () => ({ name: '', email: '' }))
}

export default function BookingPage({
  user,
  place,
  initialDate,
  initialStart,
  initialEnd,
  onBack,
  onBookingConfirmed,
  onUnauthorized,
}) {
  const [date, setDate] = useState(initialDate)
  const [start, setStart] = useState(initialStart)
  const [end, setEnd] = useState(initialEnd)
  const [groupRows, setGroupRows] = useState(() => emptyGroupRows(place))
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const durationLabel = calculateDurationLabel(start, end)
  const hoursLabel = start && end ? `${start}–${end}` : ''
  const isGroupRoom = place.type === 'GROUP_ROOM'
  const bookerName = `${user.firstName} ${user.lastName}`
  const groupComplete = groupRows.every((row) => row.name.trim() && row.email.trim())
  // Screen 03: for a group room the rejected value may be in the member list, so only the banner is shown.
  const timeFieldError = error && !isGroupRoom ? ' err' : ''
  const todayIso = getTodayIsoDate()
  const maxDateIso = getMaxBookingIsoDate()
  const startHours = getStartHoursForDate(date)
  const endHours = getEndHoursForDate(date)

  function handleGroupRowChange(index, field, value) {
    setGroupRows((rows) =>
      rows.map((row, i) => (i === index ? { ...row, [field]: value } : row)),
    )
  }

  async function handleSubmit(event) {
    event.preventDefault()
    if (!groupComplete) {
      return
    }
    setError('')
    setSubmitting(true)

    try {
      await createBooking({
        placeId: place.id,
        date,
        start,
        end,
        groupMembers: isGroupRoom
          ? [
              { name: bookerName, email: user.email },
              ...groupRows.map((row) => ({ name: row.name.trim(), email: row.email.trim() })),
            ]
          : undefined,
      })

      const message = `Booking confirmed: ${place.code}, ${formatReadableDate(date)}, ${start}–${end}.`
      onBookingConfirmed(message, { date, start, end })
    } catch (err) {
      if (err instanceof ApiError) {
        if (err.status === 401) {
          onUnauthorized()
          return
        }
        if (err.status === 403) {
          setError('Only library members can create bookings.')
        } else if (err.status === 404) {
          setError('This place does not exist.')
        } else if (err.status === 400 && err.reason) {
          setError(
            formatRejectionReason(err.reason, {
              place: place.code,
              placeType: place.type,
              capacity: place.capacity,
              date: formatReadableDate(date),
              hours: hoursLabel,
            }),
          )
        } else {
          setError('Booking could not be completed. Please check the date and hours.')
        }
      } else {
        setError('Could not connect to the library server. Please try again.')
      }
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <main className="page-content">
      <p className="small" style={{ margin: '0 0 8px' }}>
        <button type="button" className="link-btn" onClick={onBack}>
          ← Back to results
        </button>
      </p>

      <h1>
        Book {place.code} · {formatPlaceType(place.type)} · {formatFloor(place.floor)} floor ·{' '}
        {formatCapacity(place.capacity)}
      </h1>

      {place.accessible && (
        <p className="small" style={{ margin: '0 0 12px' }}>
          <span className="tag">♿ Accessibility seat</span>
        </p>
      )}

      {error && (
        <div className="alert" role="alert" style={{ marginBottom: 14 }}>
          <span>
            <b>Booking not possible.</b> {error}
          </span>
        </div>
      )}

      <form className="booking-form" onSubmit={handleSubmit} noValidate>
        <div className="box">
          <div className="row">
            <div className="field">
              <label htmlFor="booking-date">Date</label>
              <input
                id="booking-date"
                type="date"
                min={todayIso}
                max={maxDateIso}
                className={`input${timeFieldError}`}
                value={date}
                onChange={(e) => setDate(e.target.value)}
              />
            </div>

            <div className="field">
              <label htmlFor="booking-start">From</label>
              <input
                id="booking-start"
                type="time"
                min={startHours[0] || '08:00'}
                max="21:00"
                list="booking-start-hours-list"
                className={`input input-time${timeFieldError}`}
                value={start}
                onChange={(e) => setStart(e.target.value)}
              />
            </div>

            <div className="field">
              <label htmlFor="booking-end">To</label>
              <input
                id="booking-end"
                type="time"
                min={endHours[0] || '09:00'}
                max="22:00"
                list="booking-end-hours-list"
                className={`input input-time${timeFieldError}`}
                value={end}
                onChange={(e) => setEnd(e.target.value)}
              />
            </div>

            <div className="field">
              <label htmlFor="booking-duration">Duration</label>
              <input
                id="booking-duration"
                type="text"
                className="input ro input-duration"
                value={durationLabel}
                readOnly
              />
            </div>
          </div>

          <datalist id="booking-start-hours-list">
            {startHours.map((hour) => (
              <option key={hour} value={hour} />
            ))}
          </datalist>

          <datalist id="booking-end-hours-list">
            {endHours.map((hour) => (
              <option key={hour} value={hour} />
            ))}
          </datalist>

          {isGroupRoom && (
            <section aria-labelledby="group-heading">
              <h2 id="group-heading">Group members ({place.capacity} people, you included)</h2>
              <table className="group-table">
                <thead>
                  <tr>
                    <th>#</th>
                    <th>Name</th>
                    <th>Email (library account)</th>
                  </tr>
                </thead>
                <tbody>
                  <tr>
                    <td className="group-number">1</td>
                    <td>
                      <input
                        type="text"
                        className="input ro"
                        aria-label="Name of person 1 (you)"
                        value={`${bookerName} (you)`}
                        readOnly
                      />
                    </td>
                    <td>
                      <input
                        type="email"
                        className="input ro"
                        aria-label="Email of person 1 (you)"
                        value={user.email}
                        readOnly
                      />
                    </td>
                  </tr>
                  {groupRows.map((row, index) => (
                    <tr key={index}>
                      <td className="group-number">{index + 2}</td>
                      <td>
                        <input
                          type="text"
                          className="input"
                          aria-label={`Name of person ${index + 2}`}
                          placeholder="Name"
                          autoComplete="off"
                          value={row.name}
                          onChange={(e) => handleGroupRowChange(index, 'name', e.target.value)}
                        />
                      </td>
                      <td>
                        <input
                          type="email"
                          className="input"
                          aria-label={`Email of person ${index + 2}`}
                          placeholder="Email"
                          autoComplete="off"
                          autoCapitalize="none"
                          value={row.email}
                          onChange={(e) => handleGroupRowChange(index, 'email', e.target.value)}
                        />
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
              <p className="muted small" style={{ margin: '8px 0 0' }}>
                Every person must be a registered library member. Each email only once. The hours
                count toward the daily limit of every person.
              </p>
            </section>
          )}
        </div>

        <div className="row" style={{ marginTop: 14 }}>
          <button
            type="submit"
            className="btn primary"
            disabled={submitting || !groupComplete}
          >
            {submitting
              ? 'Booking…'
              : `Book ${place.code}${hoursLabel ? `, ${hoursLabel}` : ''}`}
          </button>
          <button type="button" className="btn" onClick={onBack} disabled={submitting}>
            Cancel
          </button>
        </div>
      </form>
    </main>
  )
}
