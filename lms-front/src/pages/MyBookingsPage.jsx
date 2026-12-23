import { useEffect, useState } from 'react'
import { ApiError, cancelBooking, fetchMyBookings } from '../api/client'
import { formatRejectionReason } from '../api/rejectionMessages'
import {
  formatHour,
  formatPlaceType,
  formatReadableDate,
  getTodayIsoDate,
  isoDatePart,
  timePart,
} from '../utils/format'

// Screen 04 (docs/10-ui-design.md, Section 4.7), KAN-41: the member's own bookings and the group
// bookings in which the member is listed (CR-09), in the tabs Upcoming and Past. Who cancelled a
// booking is never shown (SQ-07).

const STATE_LABELS = {
  CONFIRMED: 'Confirmed',
  CANCELLED: 'Cancelled',
  COMPLETED: 'Completed',
}

function formatBookingDate(isoDate) {
  const readable = formatReadableDate(isoDate)
  return isoDate === getTodayIsoDate() ? `Today, ${readable}` : readable
}

function isInUse(booking) {
  const now = new Date()
  return booking.state === 'CONFIRMED' && new Date(booking.start) <= now && now < new Date(booking.end)
}

// REQ-S-16 (SQ-06): cancelling during the booking frees the hour that has started and all later
// hours; before the booking every hour is freed.
function freedFrom(booking) {
  return isInUse(booking) ? formatHour(new Date().getHours()) : timePart(booking.start)
}

function bookingLabel(booking) {
  const date = isoDatePart(booking.start)
  const day = date === getTodayIsoDate() ? 'today' : formatReadableDate(date)
  return `${booking.placeCode}, ${day} ${timePart(booking.start)}–${timePart(booking.end)}`
}

export default function MyBookingsPage({ onNavigateSearch, onUnauthorized }) {
  const [bookings, setBookings] = useState(null)
  const [tab, setTab] = useState('upcoming')
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [toCancel, setToCancel] = useState(null)
  const [cancelling, setCancelling] = useState(false)
  // Increased after every cancel request, so the list is loaded again (screen 04, rejections).
  const [reloadKey, setReloadKey] = useState(0)

  useEffect(() => {
    let cancelled = false
    fetchMyBookings()
      .then((result) => {
        if (!cancelled) setBookings(result)
      })
      .catch((err) => {
        if (cancelled) return
        if (err instanceof ApiError && err.status === 401) {
          onUnauthorized()
          return
        }
        setError('Could not load your bookings. Please try again.')
      })
    return () => {
      cancelled = true
    }
    // Load when the page opens and after a cancel request, as SearchPage does for its search.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [reloadKey])

  async function handleConfirmCancel() {
    const booking = toCancel
    setCancelling(true)
    setError('')
    try {
      await cancelBooking(booking.id)
      setMessage(`Booking cancelled: ${bookingLabel(booking)}.`)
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
      // Screen 04, rejections: the list is reloaded in every case.
      setReloadKey((key) => key + 1)
    }
  }

  const list = bookings ? bookings[tab] : []

  return (
    <main className="page-content">
      <div className="page-header">
        <h1>My bookings</h1>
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

      <div className="tabs" role="tablist" aria-label="Bookings">
        {['upcoming', 'past'].map((name) => (
          <button
            key={name}
            type="button"
            role="tab"
            aria-selected={tab === name}
            className={`tab${tab === name ? ' active' : ''}`}
            onClick={() => {
              setTab(name)
              setToCancel(null)
            }}
          >
            {name === 'upcoming' ? 'Upcoming' : 'Past'}
            {bookings ? ` (${bookings[name].length})` : ''}
          </button>
        ))}
      </div>

      {bookings && list.length === 0 && (
        <div className="empty">
          {tab === 'upcoming' ? (
            <>
              You have no upcoming bookings.{' '}
              <button type="button" className="link-btn" onClick={onNavigateSearch}>
                Find a place
              </button>
            </>
          ) : (
            'You have no past bookings.'
          )}
        </div>
      )}

      {list.length > 0 && (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Place</th>
                <th>Date</th>
                <th>Hours</th>
                <th>State</th>
                <th>Change</th>
                <th aria-label="Action" />
              </tr>
            </thead>
            <tbody>
              {list.map((booking) => {
                const isGroup = booking.placeType === 'GROUP_ROOM'
                const cancellable = tab === 'upcoming' && booking.state === 'CONFIRMED'
                return (
                  <tr key={booking.id} className={booking.state === 'CANCELLED' ? 'muted' : undefined}>
                    <td data-label="Place">
                      <strong>{booking.placeCode}</strong> · {formatPlaceType(booking.placeType)}
                      {isGroup && (
                        <div className="muted small">
                          Group of {booking.participants.length} · booked by{' '}
                          {booking.bookedByMe ? 'you' : booking.bookerName}
                        </div>
                      )}
                    </td>
                    <td data-label="Date">{formatBookingDate(isoDatePart(booking.start))}</td>
                    <td data-label="Hours">
                      {timePart(booking.start)}–{timePart(booking.end)}
                    </td>
                    <td data-label="State">
                      <span className={`tag state-${booking.state.toLowerCase()}`}>
                        {STATE_LABELS[booking.state] || booking.state}
                      </span>
                      {isInUse(booking) && <span className="muted small"> in use now</span>}
                    </td>
                    <td data-label="Change" className="small">
                      {!booking.bookedByMe && 'You are in this group'}
                    </td>
                    <td className="action-cell">
                      {cancellable ? (
                        <button
                          type="button"
                          className="btn small"
                          onClick={() => {
                            setMessage('')
                            setError('')
                            setToCancel(booking)
                          }}
                        >
                          Cancel
                        </button>
                      ) : (
                        '–'
                      )}
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      )}

      {tab === 'upcoming' && list.some((booking) => booking.placeType === 'GROUP_ROOM') && (
        <p className="muted small">
          A group booking appears in the list of every person in the group, and any of them can
          cancel it.
        </p>
      )}

      {toCancel && (
        <div className="box cancel-dialog" role="dialog" aria-labelledby="cancel-title">
          <h3 id="cancel-title">Cancel {bookingLabel(toCancel)}?</h3>
          <p>
            The place becomes free from {freedFrom(toCancel)}
            {isInUse(toCancel) ? ' (the hour that has started and all later hours)' : ''}.
            <br />
            {/* D-20 (KAN-73): singular text for a booking of one hour. */}
            {toCancel.countedHours === 1
              ? 'The 1 booked hour still counts'
              : `All ${toCancel.countedHours} booked hours still count`} toward the daily limit
            {toCancel.placeType === 'GROUP_ROOM' ? ' of every person in the group' : ''} for{' '}
            {formatReadableDate(isoDatePart(toCancel.start))}.
          </p>
          <div className="dialog-actions">
            <button type="button" className="btn primary" disabled={cancelling} onClick={handleConfirmCancel}>
              {cancelling ? 'Cancelling…' : 'Yes, cancel booking'}
            </button>
            <button type="button" className="btn" disabled={cancelling} onClick={() => setToCancel(null)}>
              Keep booking
            </button>
          </div>
        </div>
      )}
    </main>
  )
}
