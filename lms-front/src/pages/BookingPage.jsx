import { useState } from 'react'
import { ApiError, createBooking } from '../api/client'
import { formatRejectionReason } from '../api/rejectionMessages'
import {
  FULL_HOURS,
  calculateDurationLabel,
  formatCapacity,
  formatFloor,
  formatPlaceType,
  formatReadableDate,
} from '../utils/format'

export default function BookingPage({
  authHeader,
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
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const durationLabel = calculateDurationLabel(start, end)
  const hoursLabel = start && end ? `${start}–${end}` : ''

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setSubmitting(true)

    try {
      await createBooking(authHeader, {
        placeId: place.id,
        date,
        start,
        end,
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

      <form onSubmit={handleSubmit} noValidate>
        <div className="box">
          <div className="row">
            <div className="field">
              <label htmlFor="booking-date">Date</label>
              <input
                id="booking-date"
                type="date"
                className={`input${error ? ' err' : ''}`}
                value={date}
                onChange={(e) => setDate(e.target.value)}
              />
            </div>

            <div className="field">
              <label htmlFor="booking-start">From</label>
              <input
                id="booking-start"
                type="time"
                list="booking-hours-list"
                className={`input input-time${error ? ' err' : ''}`}
                value={start}
                onChange={(e) => setStart(e.target.value)}
              />
            </div>

            <div className="field">
              <label htmlFor="booking-end">To</label>
              <input
                id="booking-end"
                type="time"
                list="booking-hours-list"
                className={`input input-time${error ? ' err' : ''}`}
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

          <datalist id="booking-hours-list">
            {FULL_HOURS.map((hour) => (
              <option key={hour} value={hour} />
            ))}
          </datalist>

          {place.type === 'GROUP_ROOM' && (
            <p className="muted small" style={{ margin: '12px 0 0' }}>
              Group member list entry (REQ-S-14) will be connected in a later work item.
            </p>
          )}
        </div>

        <div className="row" style={{ marginTop: 14 }}>
          <button type="submit" className="btn primary" disabled={submitting}>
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
