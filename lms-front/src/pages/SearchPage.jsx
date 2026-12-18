import { useEffect, useState } from 'react'
import { ApiError, fetchClosedDays, fetchFreePlaces, fetchMyBookings } from '../api/client'
import { formatRejectionReason } from '../api/rejectionMessages'
import {
  countedHoursOnDay,
  DAILY_LIMIT_HOURS,
  formatFloor,
  formatHour,
  formatPlaceType,
  formatReadableDate,
  getEndHoursForDate,
  getMaxBookingIsoDate,
  getStartHoursForDate,
  getTodayIsoDate,
  isEndedFullHourOnToday,
} from '../utils/format'

const PAGE_SIZE = 20

function formatSearchError(err, query) {
  if (err instanceof ApiError) {
    if (err.status === 400 && err.reason) {
      return formatRejectionReason(err.reason, {
        date: formatReadableDate(query.date),
        hours: `${query.start}–${query.end}`,
      })
    }
    return 'Could not load free places. Please check the search inputs.'
  }
  return 'Could not connect to the library server. Please try again.'
}

export default function SearchPage({
  user,
  filters,
  onFiltersChange,
  confirmationMessage,
  onClearConfirmation,
  onSelectPlace,
  onUnauthorized,
}) {
  const [places, setPlaces] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [searchedQuery, setSearchedQuery] = useState(null)
  const [page, setPage] = useState(1)
  // UQ-01 (KAN-41): the member's bookings, for "Your booked hours on <day>: 1 of 3".
  const [myBookings, setMyBookings] = useState(null)
  const isMember = user?.role === 'MEMBER'
  // REQ-S-03, REQ-S-20 (KAN-57): the closed days, so an empty list on a closed day says why.
  const [closedDays, setClosedDays] = useState([])

  useEffect(() => {
    let cancelled = false
    fetchClosedDays()
      .then((result) => {
        if (!cancelled) setClosedDays(result.map((day) => day.date))
      })
      .catch(() => {
        // Only the text of an empty list depends on it.
      })
    return () => {
      cancelled = true
    }
  }, [])

  useEffect(() => {
    if (!isMember) return undefined
    let cancelled = false
    fetchMyBookings()
      .then((result) => {
        if (!cancelled) setMyBookings(result)
      })
      .catch(() => {
        // The line is only a hint; the search works without it.
      })
    return () => {
      cancelled = true
    }
  }, [isMember])

  useEffect(() => {
    let cancelled = false
    const initialQuery = { ...filters }

    async function loadInitial() {
      try {
        const result = await fetchFreePlaces(initialQuery)
        if (cancelled) {
          return
        }
        setPlaces(result)
        setSearchedQuery(initialQuery)
        setPage(1)
      } catch (err) {
        if (cancelled) {
          return
        }
        if (err instanceof ApiError && err.status === 401) {
          onUnauthorized()
          return
        }
        setError(formatSearchError(err, initialQuery))
        setPlaces([])
        setSearchedQuery(null)
      } finally {
        if (!cancelled) {
          setLoading(false)
        }
      }
    }

    loadInitial()
    return () => {
      cancelled = true
    }
    // Run initial search once when entering SearchPage with current filters.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  function handleFieldChange(field, value) {
    if (confirmationMessage) {
      onClearConfirmation()
    }
    if (field === 'date' && value === getTodayIsoDate()) {
      const next = { ...filters, date: value }
      if (isEndedFullHourOnToday(value, filters.start)) {
        const currentHour = Math.max(8, new Date().getHours())
        if (currentHour <= 21) {
          next.start = formatHour(currentHour)
          next.end = formatHour(Math.min(currentHour + 2, 22))
        }
      }
      onFiltersChange(next)
      return
    }
    onFiltersChange({ ...filters, [field]: value })
  }

  async function handleSubmit(event) {
    event.preventDefault()
    if (confirmationMessage) {
      onClearConfirmation()
    }
    const query = { ...filters }
    if (isEndedFullHourOnToday(query.date, query.start)) {
      setError(formatRejectionReason('ENDED'))
      setPlaces([])
      setSearchedQuery(null)
      return
    }
    setLoading(true)
    setError('')
    try {
      const result = await fetchFreePlaces(query)
      setPlaces(result)
      setSearchedQuery(query)
      setPage(1)
    } catch (err) {
      if (err instanceof ApiError && err.status === 401) {
        onUnauthorized()
        return
      }
      setError(formatSearchError(err, query))
      setPlaces([])
      setSearchedQuery(null)
    } finally {
      setLoading(false)
    }
  }

  const totalPages = Math.max(1, Math.ceil(places.length / PAGE_SIZE))
  const safePage = Math.min(page, totalPages)
  const startIndex = (safePage - 1) * PAGE_SIZE
  const visiblePlaces = places.slice(startIndex, startIndex + PAGE_SIZE)
  const showingFrom = places.length === 0 ? 0 : startIndex + 1
  const showingTo = Math.min(startIndex + PAGE_SIZE, places.length)
  const todayIso = getTodayIsoDate()
  const maxDateIso = getMaxBookingIsoDate()
  const startHours = getStartHoursForDate(filters.date)
  const endHours = getEndHoursForDate(filters.date)

  return (
    <main className="page-content">
      <div className="page-header">
        <h1>Find a free place</h1>
        <div className="view-switch small" aria-label="View mode">
          <span className="view-pill active">List</span>
          <span className="view-pill disabled" title="Floor plan view planned in a later item">
            Floor plan
          </span>
        </div>
      </div>

      {confirmationMessage && (
        <div className="ok" role="status" style={{ marginBottom: 12 }}>
          <span>{confirmationMessage}</span>
        </div>
      )}

      {error && (
        <div className="alert" role="alert" style={{ marginBottom: 12 }}>
          <span>
            <b>Search not possible.</b> {error}
          </span>
        </div>
      )}

      <form className="box search-form" onSubmit={handleSubmit} noValidate>
        <div className="row">
          <div className="field">
            <label htmlFor="search-date">Date</label>
            <input
              id="search-date"
              type="date"
              min={todayIso}
              max={maxDateIso}
              className="input"
              value={filters.date}
              onChange={(e) => handleFieldChange('date', e.target.value)}
            />
          </div>

          <div className="field">
            <label htmlFor="search-start">From</label>
            <input
              id="search-start"
              type="time"
              min={startHours[0] || '08:00'}
              max="21:00"
              list="search-start-hours-list"
              className="input input-time"
              value={filters.start}
              onChange={(e) => handleFieldChange('start', e.target.value)}
            />
          </div>

          <div className="field">
            <label htmlFor="search-end">To</label>
            <input
              id="search-end"
              type="time"
              min={endHours[0] || '09:00'}
              max="22:00"
              list="search-end-hours-list"
              className="input input-time"
              value={filters.end}
              onChange={(e) => handleFieldChange('end', e.target.value)}
            />
          </div>

          <div className="field">
            <label htmlFor="search-type">Place type</label>
            <select
              id="search-type"
              className="input"
              value={filters.type}
              onChange={(e) => handleFieldChange('type', e.target.value)}
            >
              <option value="">All types</option>
              <option value="SEAT">Seat</option>
              <option value="INDIVIDUAL_ROOM">Individual room</option>
              <option value="GROUP_ROOM">Group room</option>
            </select>
          </div>

          <div className="field">
            <label htmlFor="search-floor">Floor</label>
            <select
              id="search-floor"
              className="input"
              value={filters.floor}
              onChange={(e) => handleFieldChange('floor', e.target.value)}
            >
              <option value="">All floors</option>
              <option value="GROUND">Ground</option>
              <option value="FIRST">First</option>
            </select>
          </div>

          <button type="submit" className="btn primary" disabled={loading}>
            {loading ? 'Searching…' : 'Search'}
          </button>
        </div>

        <datalist id="search-start-hours-list">
          {startHours.map((hour) => (
            <option key={hour} value={hour} />
          ))}
        </datalist>

        <datalist id="search-end-hours-list">
          {endHours.map((hour) => (
            <option key={hour} value={hour} />
          ))}
        </datalist>

        <p className="muted small" style={{ margin: '8px 0 0' }}>
          Bookings: 1 to 3 full hours, 08:00–22:00, today and the next 13 days.
        </p>
        {isMember && myBookings && filters.date && (
          <p className="small" style={{ margin: '4px 0 0' }}>
            Your booked hours on {formatReadableDate(filters.date)}:{' '}
            <b>
              {countedHoursOnDay(myBookings, filters.date)} of {DAILY_LIMIT_HOURS}
            </b>
          </p>
        )}
      </form>

      {searchedQuery && (
        <section aria-live="polite">
          <h2>
            {places.length} {places.length === 1 ? 'place' : 'places'} free on{' '}
            {formatReadableDate(searchedQuery.date)}, {searchedQuery.start}–{searchedQuery.end}
          </h2>

          {places.length === 0 && closedDays.includes(searchedQuery.date) ? (
            <div className="empty">
              The library is closed on {formatReadableDate(searchedQuery.date)}. Choose another
              day.
            </div>
          ) : places.length === 0 ? (
            <div className="empty">
              No place is free for this time. Change the date, the hours or the filters.
            </div>
          ) : (
            <>
              <div className="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th>Place</th>
                      <th>Type</th>
                      <th>Floor</th>
                      <th>People</th>
                      <th>Note</th>
                      <th aria-label="Action" />
                    </tr>
                  </thead>
                  <tbody>
                    {visiblePlaces.map((place) => (
                      <tr key={place.id}>
                        <td data-label="Place">
                          <strong>{place.code}</strong>
                        </td>
                        <td data-label="Type">{formatPlaceType(place.type)}</td>
                        <td data-label="Floor">{formatFloor(place.floor)}</td>
                        <td data-label="People">{place.capacity}</td>
                        <td data-label="Note">
                          {place.accessible && (
                            <span className="tag">♿ Accessibility seat</span>
                          )}
                          {place.type === 'GROUP_ROOM' && (
                            <span className="muted small">
                              Group rooms cannot be booked online yet.
                            </span>
                          )}
                        </td>
                        <td className="action-cell">
                          <button
                            type="button"
                            className="btn small"
                            disabled={place.type === 'GROUP_ROOM'}
                            title={
                              place.type === 'GROUP_ROOM'
                                ? 'Group rooms cannot be booked online yet.'
                                : undefined
                            }
                            onClick={() => onSelectPlace(place, searchedQuery)}
                          >
                            Book
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>

              <div className="pagination small muted">
                <span>
                  Showing {showingFrom}–{showingTo} of {places.length}
                </span>
                {totalPages > 1 && (
                  <span className="pagination-controls">
                    <button
                      type="button"
                      className="link-btn"
                      disabled={safePage <= 1}
                      onClick={() => setPage((p) => Math.max(1, p - 1))}
                    >
                      Previous page
                    </button>
                    <span>
                      Page {safePage} / {totalPages}
                    </span>
                    <button
                      type="button"
                      className="link-btn"
                      disabled={safePage >= totalPages}
                      onClick={() => setPage((p) => Math.min(totalPages, p + 1))}
                    >
                      Next page
                    </button>
                  </span>
                )}
              </div>
            </>
          )}
        </section>
      )}
    </main>
  )
}
