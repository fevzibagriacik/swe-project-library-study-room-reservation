import { useEffect, useRef, useState } from 'react'
import { ApiError, fetchMyMessages } from '../api/client'
import { formatReadableDate, isoDatePart, timePart } from '../utils/format'

// Screen 05 (docs/10-ui-design.md, Section 4.8), KAN-52: the member's messages about bookings
// that someone else changed or cancelled (REQ-U-12, REQ-S-26). New messages are marked "New" and
// shown in bold; opening the page marks all of them as read (CR-10). No reply, no delete.

function formatReceived(createdAt) {
  return `${formatReadableDate(isoDatePart(createdAt))}, ${timePart(createdAt)}`
}

export default function MessagesPage({ onOpened, onNavigateMyBookings, onUnauthorized }) {
  const [messages, setMessages] = useState(null)
  const [error, setError] = useState('')
  // GET /api/messages/mine marks the messages as read, so it is sent once per visit: a second
  // request (React StrictMode runs effects twice in development) would get them as already read.
  const request = useRef(null)

  useEffect(() => {
    let cancelled = false
    if (!request.current) request.current = fetchMyMessages()
    request.current
      .then((result) => {
        if (cancelled) return
        setMessages(result)
        // The server has marked the messages as read: the number in the menu disappears.
        onOpened()
      })
      .catch((err) => {
        if (cancelled) return
        if (err instanceof ApiError && err.status === 401) {
          onUnauthorized()
          return
        }
        setError('Could not load your messages. Please try again.')
      })
    return () => {
      cancelled = true
    }
    // Load once when the page opens.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  return (
    <main className="page-content">
      <div className="page-header">
        <h1>Messages</h1>
      </div>

      {error && (
        <div className="alert" role="alert" style={{ marginBottom: 12 }}>
          <span>{error}</span>
        </div>
      )}

      {messages && messages.length === 0 && (
        <div className="empty">
          You have no messages. You get a message here when library staff or a closure change one
          of your bookings.
        </div>
      )}

      {messages && messages.length > 0 && (
        <>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Received</th>
                  <th>Message</th>
                  <th aria-label="Action" />
                </tr>
              </thead>
              <tbody>
                {messages.map((message) => (
                  <tr key={message.id} className={message.unread ? 'unread' : 'muted'}>
                    <td data-label="Received" style={{ whiteSpace: 'nowrap' }}>
                      {message.unread && <span className="new-badge">New</span>}
                      {formatReceived(message.createdAt)}
                    </td>
                    <td data-label="Message">{message.text}</td>
                    <td className="action-cell">
                      <button type="button" className="link-btn" onClick={onNavigateMyBookings}>
                        See booking
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <p className="muted small">
            New messages are marked &quot;New&quot; and in bold. Opening the message box marks them as
            read, so the number in the menu disappears after this visit.
          </p>
        </>
      )}
    </main>
  )
}
