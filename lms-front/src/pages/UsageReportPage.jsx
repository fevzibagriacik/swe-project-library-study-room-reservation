import { useEffect, useState } from 'react'
import { ApiError, fetchUsageReport } from '../api/client'
import { formatReadableDate, getTodayIsoDate, toIsoDate } from '../utils/format'

// Screen 10 (docs/10-ui-design.md, Section 4.13), KAN-50: staff see the number of bookings per day
// and place type (REQ-U-10, REQ-S-25). Only Confirmed and Completed bookings are counted (IR-08).

function sixDaysAgo() {
  const day = new Date()
  day.setDate(day.getDate() - 6)
  return toIsoDate(day)
}

const COLUMNS = [
  ['seats', 'Seats'],
  ['individualRooms', 'Individual rooms'],
  ['groupRooms', 'Group rooms'],
  ['total', 'All'],
]

export default function UsageReportPage({ onUnauthorized }) {
  const [from, setFrom] = useState(sixDaysAgo)
  const [to, setTo] = useState(getTodayIsoDate)
  // The range that is shown; "Show" replaces it, so editing the fields does not reload.
  const [range, setRange] = useState(() => ({ from: sixDaysAgo(), to: getTodayIsoDate() }))
  const [report, setReport] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    let cancelled = false
    fetchUsageReport(range)
      .then((result) => {
        if (!cancelled) setReport(result)
      })
      .catch((err) => {
        if (cancelled) return
        if (err instanceof ApiError && err.status === 401) {
          onUnauthorized()
          return
        }
        setError('Could not load the usage report.')
      })
    return () => {
      cancelled = true
    }
    // Load on entering the page and after every "Show".
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [range])

  function handleShow(event) {
    event.preventDefault()
    setError('')
    setReport(null)
    if (!from || !to) {
      setError('Choose both dates.')
      return
    }
    if (to < from) {
      setError('The end date must not be before the start date.')
      return
    }
    setRange({ from, to })
  }

  return (
    <main className="page-content">
      <div className="page-header">
        <h1>Usage report</h1>
      </div>

      {error && (
        <div className="alert" role="alert" style={{ marginBottom: 12 }}>
          <span>{error}</span>
        </div>
      )}

      <form className="box search-form" onSubmit={handleShow} noValidate>
        <div className="row">
          <div className="field">
            <label htmlFor="report-from">From</label>
            <input
              id="report-from"
              type="date"
              className="input"
              value={from}
              onChange={(e) => setFrom(e.target.value)}
            />
          </div>
          <div className="field">
            <label htmlFor="report-to">To</label>
            <input
              id="report-to"
              type="date"
              className="input"
              value={to}
              onChange={(e) => setTo(e.target.value)}
            />
          </div>
          <button type="submit" className="btn primary">
            Show
          </button>
        </div>
      </form>

      {report && (
        <section aria-live="polite">
          <h2>Bookings per day and place type</h2>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Day</th>
                  {COLUMNS.map(([key, label]) => (
                    <th key={key}>{label}</th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {report.days.map((day) => (
                  <tr key={day.date}>
                    <td>{formatReadableDate(day.date)}</td>
                    {COLUMNS.map(([key]) => (
                      <td key={key}>{day[key]}</td>
                    ))}
                  </tr>
                ))}
              </tbody>
              <tfoot>
                <tr>
                  <th>Total</th>
                  {COLUMNS.map(([key]) => (
                    <th key={key}>{report.totals[key]}</th>
                  ))}
                </tr>
              </tfoot>
            </table>
          </div>
          <p className="muted small">
            Counts Confirmed and Completed bookings. A group booking counts once. No-shows are not
            shown.
          </p>
        </section>
      )}
    </main>
  )
}
