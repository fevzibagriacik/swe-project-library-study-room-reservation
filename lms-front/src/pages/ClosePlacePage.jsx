import { useEffect, useState } from 'react'
import { ApiError, closePlace, fetchClosures, fetchPlaces } from '../api/client'
import { formatRejectionReason } from '../api/rejectionMessages'
import {
  FULL_HOURS,
  formatCapacity,
  formatFloor,
  formatHour,
  formatPlaceType,
  formatReadableDate,
  getTodayIsoDate,
  getTomorrowIsoDate,
  isoDatePart,
  timePart,
} from '../utils/format'

// Screen 07 (docs/10-ui-design.md, Section 4.10), KAN-58: staff close one place for maintenance
// (REQ-U-07, REQ-S-19). After a confirmation the server moves, shortens or cancels the affected
// bookings; staff see them in All bookings (screen 06, FS-02). A closure cannot be undone (UQ-07).

const PLACE_NOT_FOUND = 'This place does not exist.'

// REQ-S-19: "Close now" starts at the current full hour.
function currentHourStart() {
  return `${getTodayIsoDate()}T${formatHour(new Date().getHours())}`
}

function formatDateTime(dateTime) {
  return `${formatReadableDate(isoDatePart(dateTime))} ${timePart(dateTime)}`
}

// "Thu 17 Dec 2026, 10:00–14:00", or both dates for a closure of several days.
function formatPeriod(start, end) {
  return isoDatePart(start) === isoDatePart(end)
    ? `${formatReadableDate(isoDatePart(start))}, ${timePart(start)}–${timePart(end)}`
    : `${formatDateTime(start)} – ${formatDateTime(end)}`
}

function describePlace(place) {
  return `${formatPlaceType(place.type)}, ${formatFloor(place.floor).toLowerCase()} floor, ${formatCapacity(place.capacity)}`
}

export default function ClosePlacePage({ onShowBookings, onUnauthorized }) {
  const [places, setPlaces] = useState(null)
  const [closures, setClosures] = useState(null)
  const [form, setForm] = useState(() => ({
    placeCode: '',
    fromDate: getTomorrowIsoDate(),
    fromTime: '10:00',
    toDate: getTomorrowIsoDate(),
    toTime: '12:00',
    closeNow: false,
  }))
  // The closure the staff user is asked to confirm: { place, start, end, closeNow }.
  const [toConfirm, setToConfirm] = useState(null)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [saved, setSaved] = useState(null)
  // Increased after every closure, so the list is loaded again.
  const [reloadKey, setReloadKey] = useState(0)

  function handleLoadError(err, message) {
    if (err instanceof ApiError && err.status === 401) {
      onUnauthorized()
      return
    }
    setError(message)
  }

  useEffect(() => {
    let cancelled = false
    fetchPlaces()
      .then((result) => {
        if (!cancelled) setPlaces(result)
      })
      .catch((err) => {
        if (!cancelled) handleLoadError(err, 'Could not load the places. Please reload the page.')
      })
    return () => {
      cancelled = true
    }
    // Load once, on entering the page.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  useEffect(() => {
    let cancelled = false
    fetchClosures()
      .then((result) => {
        if (!cancelled) setClosures(result)
      })
      .catch((err) => {
        if (!cancelled) handleLoadError(err, 'Could not load the closures.')
      })
    return () => {
      cancelled = true
    }
    // Load on entering the page and after every closure.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [reloadKey])

  const placeCode = form.placeCode.trim().toUpperCase()
  const chosenPlace = (places || []).find((place) => place.code === placeCode)

  // A changed form must be confirmed again.
  function change(values) {
    setForm((prev) => ({ ...prev, ...values }))
    setToConfirm(null)
  }

  // The end follows the start: most closures are on one day.
  function changeFromDate(fromDate) {
    const follows = form.toDate === form.fromDate || form.toDate < fromDate
    change({ fromDate, toDate: follows ? fromDate : form.toDate })
  }

  function changeCloseNow(closeNow) {
    if (!closeNow) {
      change({ closeNow })
      return
    }
    const stillToday = form.toTime > formatHour(new Date().getHours())
    change({ closeNow, toDate: getTodayIsoDate(), toTime: stillToday ? form.toTime : '22:00' })
  }

  function handleClose(event) {
    event.preventDefault()
    setError('')
    setSaved(null)
    setToConfirm(null)
    if (!placeCode) {
      setError('Choose a place.')
      return
    }
    if (!chosenPlace) {
      setError(PLACE_NOT_FOUND)
      return
    }
    if ((!form.closeNow && !form.fromDate) || !form.toDate) {
      setError('Choose a start and an end date.')
      return
    }
    setToConfirm({
      place: chosenPlace,
      start: form.closeNow ? currentHourStart() : `${form.fromDate}T${form.fromTime}`,
      end: `${form.toDate}T${form.toTime}`,
      closeNow: form.closeNow,
    })
  }

  async function handleConfirm() {
    const { place, start, end, closeNow } = toConfirm
    setSaving(true)
    try {
      // The hour may have changed since the question was shown.
      setSaved(await closePlace(place.id, closeNow ? currentHourStart() : start, end))
    } catch (err) {
      if (err instanceof ApiError && err.status === 401) {
        onUnauthorized()
        return
      }
      if (err instanceof ApiError && err.status === 404) {
        setError(PLACE_NOT_FOUND)
      } else if (err instanceof ApiError && err.status === 403) {
        setError('This page is for library staff only.')
      } else if (err instanceof ApiError && err.status === 400 && err.reason) {
        setError(formatRejectionReason(err.reason))
      } else {
        setError('The place could not be closed. Please try again.')
      }
    } finally {
      setSaving(false)
      setToConfirm(null)
      setReloadKey((key) => key + 1)
    }
  }

  const savedDay = saved ? isoDatePart(saved.start) : ''

  return (
    <>
      {saved && (
        <div className="ok" role="status" style={{ marginBottom: 12 }}>
          <span>
            {saved.placeCode} is closed: {formatPeriod(saved.start, saved.end)}. Any affected bookings
            were moved, shortened or cancelled, and their members were informed.{' '}
            <button type="button" className="link-btn" onClick={() => onShowBookings(savedDay)}>
              Show bookings of {formatReadableDate(savedDay)}
            </button>
          </span>
        </div>
      )}

      {error && (
        <div className="alert" role="alert" style={{ marginBottom: 12 }}>
          <span>
            <b>Not possible.</b> {error}
          </span>
        </div>
      )}

      <form className="box search-form" onSubmit={handleClose} noValidate>
        <div className="row">
          <div className="field">
            <label htmlFor="closure-place">Place</label>
            <input
              id="closure-place"
              className="input"
              list="closure-places"
              placeholder="e.g. G-05"
              autoComplete="off"
              value={form.placeCode}
              onChange={(e) => change({ placeCode: e.target.value })}
            />
            <datalist id="closure-places">
              {(places || []).map((place) => (
                <option key={place.id} value={place.code}>
                  {describePlace(place)}
                </option>
              ))}
            </datalist>
          </div>
          <div className="field">
            <label htmlFor="closure-from-date">From</label>
            <input
              id="closure-from-date"
              type="date"
              className="input"
              min={getTodayIsoDate()}
              disabled={form.closeNow}
              value={form.closeNow ? getTodayIsoDate() : form.fromDate}
              onChange={(e) => changeFromDate(e.target.value)}
            />
          </div>
          <div className="field">
            <label htmlFor="closure-from-time">From, hour</label>
            <select
              id="closure-from-time"
              className="input input-time"
              disabled={form.closeNow}
              value={form.closeNow ? 'now' : form.fromTime}
              onChange={(e) => change({ fromTime: e.target.value })}
            >
              {form.closeNow && <option value="now">now</option>}
              {FULL_HOURS.map((hour) => (
                <option key={hour}>{hour}</option>
              ))}
            </select>
          </div>
          <div className="field">
            <label htmlFor="closure-to-date">To</label>
            <input
              id="closure-to-date"
              type="date"
              className="input"
              min={form.closeNow ? getTodayIsoDate() : form.fromDate}
              value={form.toDate}
              onChange={(e) => change({ toDate: e.target.value })}
            />
          </div>
          <div className="field">
            <label htmlFor="closure-to-time">To, hour</label>
            <select
              id="closure-to-time"
              className="input input-time"
              value={form.toTime}
              onChange={(e) => change({ toTime: e.target.value })}
            >
              {FULL_HOURS.map((hour) => (
                <option key={hour}>{hour}</option>
              ))}
            </select>
          </div>
        </div>
        <p className="muted small" style={{ margin: '8px 0 0' }}>
          {chosenPlace
            ? `${chosenPlace.code}: ${describePlace(chosenPlace)}.`
            : 'Type or choose a place code: S seats, I individual rooms, G group rooms.'}
        </p>
        <p style={{ margin: '10px 0' }}>
          <label>
            <input
              type="checkbox"
              checked={form.closeNow}
              onChange={(e) => changeCloseNow(e.target.checked)}
            />{' '}
            Close now (from the current hour). A booking in use ends at once.
          </label>
        </p>
        <button type="submit" className="btn primary" disabled={toConfirm !== null || saving}>
          Close place…
        </button>
      </form>

      {toConfirm && (
        <div className="box cancel-dialog" role="dialog" aria-labelledby="closure-confirm-title">
          <h3 id="closure-confirm-title">
            Close {toConfirm.place.code}, {formatPeriod(toConfirm.start, toConfirm.end)}?
          </h3>
          <p>
            Confirmed bookings of {toConfirm.place.code} in this period are moved to a free place of the
            same type and size, shortened, or cancelled.{' '}
            {toConfirm.closeNow && 'A booking in use ends at once and its hours do not count. '}
            <b>This cannot be undone.</b>
          </p>
          <div className="dialog-actions">
            <button type="button" className="btn primary" disabled={saving} onClick={handleConfirm}>
              {saving ? 'Saving…' : `Yes, close ${toConfirm.place.code}`}
            </button>
            <button type="button" className="btn" disabled={saving} onClick={() => setToConfirm(null)}>
              Back
            </button>
          </div>
        </div>
      )}

      {closures && (
        <section aria-live="polite">
          <h2>Current and planned closures</h2>
          {closures.length === 0 ? (
            <div className="empty">No current or planned closures.</div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Place</th>
                    <th>From</th>
                    <th>To</th>
                  </tr>
                </thead>
                <tbody>
                  {closures.map((closure) => (
                    <tr key={closure.id}>
                      <td data-label="Place" style={{ whiteSpace: 'nowrap' }}>
                        <strong>{closure.placeCode}</strong>
                      </td>
                      <td data-label="From">{formatDateTime(closure.start)}</td>
                      <td data-label="To">{formatDateTime(closure.end)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      )}
    </>
  )
}
