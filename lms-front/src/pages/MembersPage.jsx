import { useEffect, useState } from 'react'
import { addWarning, ApiError, fetchMembers, fetchWarnings, setMemberBlocked } from '../api/client'
import { formatRejectionReason } from '../api/rejectionMessages'
import { formatReadableDate, isoDatePart, timePart } from '../utils/format'

// Screen 09 (docs/10-ui-design.md, Section 4.12), KAN-49: staff find members, record warnings,
// block members and remove blocks (REQ-U-09, REQ-S-21). A block does not cancel future bookings
// (SQ-03); a warning has no effect on bookings and creates no message (IR-11).

export default function MembersPage({ onUnauthorized }) {
  const [searchText, setSearchText] = useState('')
  // The text of the last search; the list is loaded again with it after every change.
  const [query, setQuery] = useState('')
  const [members, setMembers] = useState(null)
  const [selected, setSelected] = useState(null)
  const [warnings, setWarnings] = useState(null)
  const [reason, setReason] = useState('')
  const [reasonError, setReasonError] = useState('')
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [reloadKey, setReloadKey] = useState(0)

  function handleError(err, fallback) {
    if (err instanceof ApiError && err.status === 401) {
      onUnauthorized()
      return
    }
    if (err instanceof ApiError && err.status === 400 && err.reason) {
      setError(formatRejectionReason(err.reason))
    } else if (err instanceof ApiError && err.status === 404) {
      setError('This member does not exist.')
    } else {
      setError(fallback)
    }
  }

  useEffect(() => {
    let cancelled = false
    fetchMembers(query)
      .then((result) => {
        if (!cancelled) setMembers(result)
      })
      .catch((err) => {
        if (cancelled) return
        handleError(err, 'Could not load the members.')
        setMembers([])
      })
    return () => {
      cancelled = true
    }
    // Load on entering the page, after a search and after every change.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [query, reloadKey])

  useEffect(() => {
    if (!selected) return undefined
    let cancelled = false
    fetchWarnings(selected.id)
      .then((result) => {
        if (!cancelled) setWarnings(result)
      })
      .catch((err) => {
        if (cancelled) return
        handleError(err, 'Could not load the warnings.')
        setWarnings([])
      })
    return () => {
      cancelled = true
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [selected?.id, reloadKey])

  function handleSearch(event) {
    event.preventDefault()
    setError('')
    setMessage('')
    setQuery(searchText)
  }

  function openWarnings(member) {
    setSelected(member)
    setWarnings(null)
    setReason('')
    setReasonError('')
    setError('')
    setMessage('')
  }

  async function handleBlock(member, blocked) {
    setSaving(true)
    setError('')
    setMessage('')
    try {
      const result = await setMemberBlocked(member.id, blocked)
      setMessage(
        blocked
          ? `${result.name} is blocked and cannot book until the block is removed. Their future bookings stay.`
          : `The block of ${result.name} is removed. They can book again.`,
      )
      if (selected?.id === result.id) setSelected(result)
    } catch (err) {
      handleError(err, 'The change could not be saved. Please try again.')
    } finally {
      setSaving(false)
      setReloadKey((key) => key + 1)
    }
  }

  async function handleAddWarning(event) {
    event.preventDefault()
    setError('')
    setMessage('')
    if (!reason.trim()) {
      setReasonError('Please enter a reason.')
      return
    }
    setReasonError('')
    setSaving(true)
    try {
      await addWarning(selected.id, reason.trim())
      setReason('')
      setMessage(`The warning for ${selected.name} is recorded. It has no effect on bookings.`)
    } catch (err) {
      handleError(err, 'The warning could not be saved. Please try again.')
    } finally {
      setSaving(false)
      setReloadKey((key) => key + 1)
    }
  }

  return (
    <main className="page-content">
      <div className="page-header">
        <h1>Members</h1>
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

      <form className="box search-form" onSubmit={handleSearch} noValidate>
        <div className="row">
          <div className="field">
            <label htmlFor="member-search">Name or email</label>
            <input
              id="member-search"
              type="search"
              className="input"
              placeholder="e.g. Demir"
              value={searchText}
              onChange={(e) => setSearchText(e.target.value)}
            />
          </div>
          <button type="submit" className="btn primary">
            Search
          </button>
        </div>
      </form>

      {members && (
        <section aria-live="polite">
          {members.length === 0 ? (
            <div className="empty">No member found for this search.</div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Name</th>
                    <th>Email</th>
                    <th>State</th>
                    <th>Warnings</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {members.map((member) => (
                    <tr key={member.id}>
                      <td data-label="Name">
                        <strong>{member.name}</strong>
                      </td>
                      <td data-label="Email">{member.email}</td>
                      {/* Wireframe 09: Blocked is a filled tag, Active is plain text. */}
                      <td data-label="State">
                        {member.blocked ? <span className="tag state-blocked">Blocked</span> : 'Active'}
                      </td>
                      <td data-label="Warnings">{member.warningCount}</td>
                      <td data-label="Actions">
                        <div className="dialog-actions">
                          <button type="button" className="btn small" onClick={() => openWarnings(member)}>
                            Warnings…
                          </button>
                          <button
                            type="button"
                            className="btn small"
                            disabled={saving}
                            onClick={() => handleBlock(member, !member.blocked)}
                          >
                            {member.blocked ? 'Remove block' : 'Block'}
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      )}

      {selected && (
        <section className="box" aria-labelledby="warnings-title" style={{ marginTop: 16 }}>
          <h2 id="warnings-title">Warnings for {selected.name}</h2>
          <p className="muted small">Only staff see warnings. A warning has no effect on bookings.</p>

          <form onSubmit={handleAddWarning} noValidate>
            <div className="row">
              <div className="field">
                <label htmlFor="warning-reason">Reason</label>
                <input
                  id="warning-reason"
                  type="text"
                  className={`input${reasonError ? ' err' : ''}`}
                  value={reason}
                  aria-invalid={reasonError ? 'true' : 'false'}
                  aria-describedby={reasonError ? 'warning-reason-error' : undefined}
                  onChange={(e) => setReason(e.target.value)}
                />
              </div>
              <button type="submit" className="btn primary" disabled={saving}>
                {saving ? 'Saving…' : 'Add warning'}
              </button>
              <button type="button" className="btn" onClick={() => setSelected(null)}>
                Close
              </button>
            </div>
            {reasonError && (
              <div id="warning-reason-error" className="alert small" role="alert" style={{ marginTop: 8 }}>
                <span>{reasonError}</span>
              </div>
            )}
          </form>

          {warnings &&
            (warnings.length === 0 ? (
              <div className="empty">No warnings recorded.</div>
            ) : (
              <div className="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th>Date</th>
                      <th>Reason</th>
                      <th>Staff member</th>
                    </tr>
                  </thead>
                  <tbody>
                    {warnings.map((warning) => (
                      <tr key={warning.id}>
                        <td data-label="Date">
                          {formatReadableDate(isoDatePart(warning.createdAt))} {timePart(warning.createdAt)}
                        </td>
                        <td data-label="Reason">{warning.reason}</td>
                        <td data-label="Staff member">{warning.staff}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            ))}
        </section>
      )}
    </main>
  )
}
