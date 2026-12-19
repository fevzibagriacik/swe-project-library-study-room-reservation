import { useEffect, useState } from 'react'
import { ApiError, fetchAllBookings, staffCancelBooking } from '../api/client'
import { formatRejectionReason } from '../api/rejectionMessages'
import {
  formatHour,
  formatReadableDate,
  getTodayIsoDate,
  isoDatePart,
  timePart,
} from '../utils/format'

// Screen 06 (docs/10-ui-design.md, Section 4.9), KAN-47: the staff start page. All bookings of
// one day with the filters date (default today), place, member and state; staff cancel any
// Confirmed booking that has not ended and must choose whether its hours count (no default,
// CR-08). For a group booking the one choice applies to every group member (UQ-06). The page also
// shows the bookings affected by a closure (FS-02); initialDate is the day of the closure (KAN-58).

const STATE_LABELS = {
  CONFIRMED: 'Confirmed',
  CANCELLED: 'Cancelled',
  COMPLETED: 'Completed',
}

function isInUse(booking) {
  const now = new Date()
  return booking.state === 'CONFIRMED' && new Date(booking.start) <= now && now < new Date(booking.end)
}

function bookingLabel(booking) {
  const date = isoDatePart(booking.start)
  const day = date === getTodayIsoDate() ? 'today' : formatReadableDate(date)
  return `${booking.placeCode}, ${day} ${timePart(booking.start)}–${timePart(booking.end)}`
}

export default function StaffBookingsPage({ initialDate, onUnauthorized }) {
  const [filters, setFilters] = useState(() => ({
    date: initialDate || getTodayIsoDate(),
    place: '',
    member: '',
    state: '',
  }))
  // The filters of the list on the screen; changed by "Show".
  const [shown, setShown] = useState(filters)
  const [bookings, setBookings] = useState(null)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [toCancel, setToCancel] = useState(null)
  const [countsTowardLimit, setCountsTowardLimit] = useState(null)
  const [cancelling, setCancelling] = useState(false)
  const [openGroup, setOpenGroup] = useState(null)
  // Increased after every cancel request, so the list is loaded again.
  const [reloadKey, setReloadKey] = useState(0)

  useEffect(() => {
    let cancelled = false
    fetchAllBookings(shown)
      .then((result) => {
        if (!cancelled) setBookings(result)
      })
      .catch((err) => {
        if (cancelled) return
        if (err instanceof ApiError && err.status === 401) {
          onUnauthorized()
          return
        }
        setError('Could not load the bookings. Please check the filters.')
        setBookings([])
      })
    return () => {
      cancelled = true
    }
    // Load when the filters are shown and after a cancel request.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [shown, reloadKey])

  function handleShow(event) {
    event.preventDefault()
    setError('')
    setMessage('')
    setToCancel(null)
    setShown({ ...filters })
  }

  function openCancel(booking) {
    setError('')
    setMessage('')
    setCountsTowardLimit(null)
    setToCancel(booking)
  }

  async function handleConfirmCancel() {
    const booking = toCancel
    setCancelling(true)
    setError('')
    try {
      await staffCancelBooking(booking.id, countsTowardLimit)
      setMessage(
        `Booking cancelled: ${bookingLabel(booking)}. The hours ${countsTowardLimit ? 'count' : 'do not count'} toward the daily limit.`,
      )
    } catch (err) {
      if (err instanceof ApiError && err.status === 401) {
        onUnauthorized()
        return
      }
      if (err instanceof ApiError && err.status === 404) {
        setError('This booking does not exist.')
      } else if (err instanceof ApiError && err.status === 400 && err.reason) {
        setError(formatRejectionReason(err.reason))
      } else {
        setError('The booking could not be cancelled. Please try again.')
      }
    } finally {
      setCancelling(false)
      setToCancel(null)
      setReloadKey((key) => key + 1)
    }
  }

  const list = bookings || []
  const isGroup = toCancel?.placeType === 'GROUP_ROOM'

  return (
    <main className="page-content">
      <div className="page-header">
        <h1>All bookings</h1>
      </div>

      {message && (
        <div className="ok" role="status" style={{ marginBottom: 12 }}>
          <span>{message}</span>
        </div>
      )}

      {error && (
        <div className="alert" role="alert" style={{ marginBottom: 12 }}>
          <span>
            <b>Not possible.</b> {error}
          </span>
        </div>
      )}

      <form className="box search-form" onSubmit={handleShow} noValidate>
        <div className="row">
          <div className="field">
            <label htmlFor="staff-date">Date</label>
            <input
              id="staff-date"
              type="date"
              className="input"
              value={filters.date}
              onChange={(e) => setFilters({ ...filters, date: e.target.value })}
            />
          </div>
          <div className="field">
            <label htmlFor="staff-place">Place</label>
            <input
              id="staff-place"
              className="input"
              placeholder="e.g. G-05"
              value={filters.place}
              onChange={(e) => setFilters({ ...filters, place: e.target.value })}
            />
          </div>
          <div className="field">
            <label htmlFor="staff-member">Member (name or email)</label>
            <input
              id="staff-member"
              className="input"
              placeholder="Search member"
              value={filters.member}
              onChange={(e) => setFilters({ ...filters, member: e.target.value })}
            />
          </div>
          <div className="field">
            <label htmlFor="staff-state">State</label>
            <select
              id="staff-state"
              className="input"
              value={filters.state}
              onChange={(e) => setFilters({ ...filters, state: e.target.value })}
            >
              <option value="">All states</option>
              <option value="CONFIRMED">Confirmed</option>
              <option value="CANCELLED">Cancelled</option>
              <option value="COMPLETED">Completed</option>
            </select>
          </div>
          <button type="submit" className="btn primary">
            Show
          </button>
        </div>
      </form>

      {bookings && (
        <section aria-live="polite">
          <h2>
            {list.length} {list.length === 1 ? 'booking' : 'bookings'} on {formatReadableDate(shown.date)}
          </h2>

          {list.length === 0 ? (
            <div className="empty">No bookings for this date and filter.</div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Place</th>
                    <th>Hours</th>
                    <th>Booked by</th>
                    <th>People</th>
                    <th>State</th>
                    <th aria-label="Action" />
                  </tr>
                </thead>
                <tbody>
                  {list.map((booking) => (
                    <tr key={booking.id} className={booking.state === 'CANCELLED' ? 'muted' : undefined}>
                      <td data-label="Place">
                        <strong>{booking.placeCode}</strong>
                      </td>
                      <td data-label="Hours">
                        {timePart(booking.start)}–{timePart(booking.end)}
                      </td>
                      <td data-label="Booked by">
                        {booking.bookerName}
                        <div className="muted small">{booking.bookerEmail}</div>
                      </td>
                      <td data-label="People">
                        {booking.placeType === 'GROUP_ROOM' ? (
                          <>
                            <button
                              type="button"
                              className="link-btn"
                              aria-expanded={openGroup === booking.id}
                              onClick={() => setOpenGroup(openGroup === booking.id ? null : booking.id)}
                            >
                              Group of {booking.participants.length}
                            </button>
                            {openGroup === booking.id && (
                              <ul className="small group-list">
                                {booking.participants.map((person) => (
                                  <li key={person.email}>
                                    {person.name} · {person.email}
                                  </li>
                                ))}
                              </ul>
                            )}
                          </>
                        ) : (
                          1
                        )}
                      </td>
                      <td data-label="State">
                        <span className={`tag state-${booking.state.toLowerCase()}`}>
                          {STATE_LABELS[booking.state] || booking.state}
                        </span>
                        {isInUse(booking) && <span className="muted small"> in use now</span>}
                      </td>
                      <td className="action-cell">
                        {booking.state === 'CONFIRMED' ? (
                          <button type="button" className="btn small" onClick={() => openCancel(booking)}>
                            Cancel
                          </button>
                        ) : (
                          '–'
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      )}

      {toCancel && (
        <div className="box cancel-dialog" role="dialog" aria-labelledby="staff-cancel-title">
          <h3 id="staff-cancel-title">Cancel {bookingLabel(toCancel)}?</h3>
          <p>
            Booked by {toCancel.bookerName}. The place becomes free from{' '}
            {isInUse(toCancel) ? `the current hour (${formatHour(new Date().getHours())})` : timePart(toCancel.start)}.
          </p>
          <fieldset className="choice">
            <legend>
              <b>
                Do the hours count toward the daily limit of{' '}
                {isGroup ? 'every person in the group' : 'the member'}?
              </b>
            </legend>
            <label>
              <input
                type="radio"
                name="counts"
                checked={countsTowardLimit === true}
                onChange={() => setCountsTowardLimit(true)}
              />{' '}
              Yes, they count (for example a no-show)
            </label>
            <label>
              <input
                type="radio"
                name="counts"
                checked={countsTowardLimit === false}
                onChange={() => setCountsTowardLimit(false)}
              />{' '}
              No, they do not count
            </label>
          </fieldset>
          <p className="muted small">The member does not see who cancelled.</p>
          <div className="dialog-actions">
            <button
              type="button"
              className="btn primary"
              disabled={countsTowardLimit === null || cancelling}
              onClick={handleConfirmCancel}
            >
              {cancelling ? 'Cancelling…' : 'Cancel booking'}
            </button>
            <button type="button" className="btn" disabled={cancelling} onClick={() => setToCancel(null)}>
              Back
            </button>
          </div>
          <p className="muted small">&quot;Cancel booking&quot; is enabled after a choice.</p>
        </div>
      )}
    </main>
  )
}
