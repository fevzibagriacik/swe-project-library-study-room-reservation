import { useState } from 'react'
import ClosePlacePage from './ClosePlacePage'
import ClosedDaysPage from './ClosedDaysPage'

// "Closures" in the staff menu (docs/10-ui-design.md, Section 3): two tabs, screen 07 "Close a
// place" (KAN-58) and screen 08 "Closed days" (KAN-57). App shows this page only to staff.

const TABS = [
  { name: 'place', label: 'Close a place' },
  { name: 'days', label: 'Closed days' },
]

export default function ClosuresPage({ onShowBookings, onUnauthorized }) {
  const [tab, setTab] = useState('place')

  return (
    <main className="page-content">
      <div className="page-header">
        <h1>Closures</h1>
      </div>

      <div className="tabs" role="tablist" aria-label="Closures">
        {TABS.map(({ name, label }) => (
          <button
            key={name}
            type="button"
            role="tab"
            aria-selected={tab === name}
            className={`tab${tab === name ? ' active' : ''}`}
            onClick={() => setTab(name)}
          >
            {label}
          </button>
        ))}
      </div>

      {tab === 'place' ? (
        <ClosePlacePage onShowBookings={onShowBookings} onUnauthorized={onUnauthorized} />
      ) : (
        <ClosedDaysPage onUnauthorized={onUnauthorized} />
      )}
    </main>
  )
}
