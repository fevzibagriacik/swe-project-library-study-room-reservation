import { useEffect, useState } from 'react'
import { ApiError, enterClosedDay, fetchClosedDays } from '../api/client'
import { formatRejectionReason } from '../api/rejectionMessages'
import { formatReadableDate, getTodayIsoDate, isoDatePart, timePart } from '../utils/format'

// Screen 08 (docs/10-ui-design.md, Section 4.11), KAN-57: staff enter days on which the library
// is closed (REQ-U-08, REQ-S-20). After a confirmation every booking on the day is cancelled and
// its hours do not count; if today is entered, ended bookings stay and a booking in use ends at
// once (IR-07). A closed day cannot be removed in this version (UQ-07).

export default function ClosedDaysPage({ onUnauthorized }) {
  const [date, setDate] = useState(getTodayIsoDate)
  const [closedDays, setClosedDays] = useState(null)
  const [confirming, setConfirming] = useState(false)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  // Increased after every entry, so the list is loaded again.
  const [reloadKey, setReloadKey] = useState(0)

  useEffect(() => {
    let cancelled = false
    fetchClosedDays()
      .then((result) => {
        if (!cancelled) setClosedDays(result)
      })
      .catch((err) => {
        if (cancelled) return
        if (err instanceof ApiError && err.status === 401) {
          onUnauthorized()
          return
        }
        setError('Could not load the closed days.')
        setClosedDays([])
      })
    return () => {
      cancelled = true
    }
    // Load on entering the page and after every entry.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [reloadKey])

  function handleEnter(event) {
    event.preventDefault()
    setError('')
    setMessage('')
    if (!date) {
      setError('Choose a date.')
      return
    }
    setConfirming(true)
  }

  async function handleConfirm() {
    setSaving(true)
    setError('')
    try {
      const result = await enterClosedDay(date)
      const count = result.cancelledBookings
      setMessage(
        `${formatReadableDate(result.date)} is closed. ${count} ${count === 1 ? 'booking was' : 'bookings were'} cancelled; their hours do not count.`,
      )
    } catch (err) {
      if (err instanceof ApiError && err.status === 401) {
        onUnauthorized()
        return
      }
      if (err instanceof ApiError && err.status === 400 && err.reason) {
        setError(formatRejectionReason(err.reason))
      } else {
        setError('The closed day could not be entered. Please try again.')
      }
    } finally {
      setSaving(false)
      setConfirming(false)
      setReloadKey((key) => key + 1)
    }
  }

  const isToday = date === getTodayIsoDate()

  return (
    <main className="page-content">
      <div className="page-header">
        <h1>Closed days</h1>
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

      <form className="box search-form" onSubmit={handleEnter} noValidate>
        <div className="row">
          <div className="field">
            <label htmlFor="closed-date">Date</label>
            <input
              id="closed-date"
              type="date"
              className="input"
              min={getTodayIsoDate()}
              value={date}
              onChange={(e) => {
                setDate(e.target.value)
                setConfirming(false)
              }}
            />
          </div>
          <button type="submit" className="btn primary" disabled={confirming || saving}>
            Enter closed day…
          </button>
        </div>
        <p className="muted small" style={{ margin: '8px 0 0' }}>
          Today or a later day. A closed day cannot be removed.
        </p>
      </form>

      {confirming && (
        <div className="box cancel-dialog" role="dialog" aria-labelledby="closed-confirm-title">
          <h3 id="closed-confirm-title">Close the library on {formatReadableDate(date)}?</h3>
          <p>
            {isToday
              ? 'Bookings that have ended stay. A booking in use ends at once, and all later bookings of today are cancelled.'
              : 'All bookings on this day are cancelled.'}{' '}
            Their hours do not count toward the daily limit. Members see the cancellation in their
            booking list.
          </p>
          <div className="dialog-actions">
            <button type="button" className="btn primary" disabled={saving} onClick={handleConfirm}>
              {saving ? 'Saving…' : 'Close the library on this day'}
            </button>
            <button type="button" className="btn" disabled={saving} onClick={() => setConfirming(false)}>
              Back
            </button>
          </div>
        </div>
      )}

      {closedDays && (
        <section aria-live="polite">
          <h2>Closed days</h2>
          {closedDays.length === 0 ? (
            <div className="empty">No closed days entered.</div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Date</th>
                    <th>Entered by</th>
                    <th>Entered on</th>
                  </tr>
                </thead>
                <tbody>
                  {closedDays.map((day) => (
                    <tr key={day.date}>
                      <td data-label="Date">
                        <strong>{formatReadableDate(day.date)}</strong>
                      </td>
                      <td data-label="Entered by">{day.enteredBy}</td>
                      <td data-label="Entered on">
                        {formatReadableDate(isoDatePart(day.enteredAt))} {timePart(day.enteredAt)}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      )}
    </main>
  )
}
