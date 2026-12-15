import { useEffect, useState } from 'react'
import AppBar from './components/AppBar'
import BookingPage from './pages/BookingPage'
import LoginPage from './pages/LoginPage'
import SearchPage from './pages/SearchPage'
import { getTomorrowIsoDate } from './utils/format'

const SESSION_KEY = 'lms_session'
const THEME_KEY = 'lms_theme'

function loadStoredSession() {
  try {
    const raw = sessionStorage.getItem(SESSION_KEY)
    if (!raw) return null
    const parsed = JSON.parse(raw)
    if (parsed && parsed.authHeader && parsed.user) {
      return parsed
    }
  } catch {
    // Ignore malformed sessionStorage values.
  }
  return null
}

function loadDarkMode() {
  try {
    return localStorage.getItem(THEME_KEY) === 'dark'
  } catch {
    return false
  }
}

export default function App() {
  const [session, setSession] = useState(loadStoredSession)
  const [darkMode, setDarkMode] = useState(loadDarkMode)
  const [loginError, setLoginError] = useState('')
  const [filters, setFilters] = useState(() => ({
    date: getTomorrowIsoDate(),
    start: '10:00',
    end: '12:00',
    type: '',
    floor: '',
  }))
  const [selectedBooking, setSelectedBooking] = useState(null)
  const [confirmationMessage, setConfirmationMessage] = useState('')

  useEffect(() => {
    document.documentElement.classList.toggle('dark', darkMode)
    try {
      localStorage.setItem(THEME_KEY, darkMode ? 'dark' : 'light')
    } catch {
      // Ignore storage errors.
    }
  }, [darkMode])

  function handleLoginSuccess(newSession) {
    setSession(newSession)
    setLoginError('')
    setSelectedBooking(null)
    setConfirmationMessage('')
    try {
      sessionStorage.setItem(SESSION_KEY, JSON.stringify(newSession))
    } catch {
      // Ignore storage errors.
    }
  }

  function handleLogout() {
    setSession(null)
    setSelectedBooking(null)
    setConfirmationMessage('')
    setLoginError('')
    try {
      sessionStorage.removeItem(SESSION_KEY)
    } catch {
      // Ignore storage errors.
    }
  }

  function handleUnauthorized() {
    setSession(null)
    setSelectedBooking(null)
    setConfirmationMessage('')
    setLoginError('Your session has expired. Please log in again.')
    try {
      sessionStorage.removeItem(SESSION_KEY)
    } catch {
      // Ignore storage errors.
    }
  }

  function handleSelectPlace(place, query) {
    setConfirmationMessage('')
    setSelectedBooking({
      place,
      date: query.date,
      start: query.start,
      end: query.end,
    })
  }

  function handleBookingConfirmed(message, bookedRange) {
    setFilters((prev) => ({
      ...prev,
      date: bookedRange.date,
      start: bookedRange.start,
      end: bookedRange.end,
    }))
    setSelectedBooking(null)
    setConfirmationMessage(message)
  }

  return (
    <div className="app-shell">
      <AppBar
        user={session?.user || null}
        darkMode={darkMode}
        onToggleTheme={() => setDarkMode((prev) => !prev)}
        onNavigateSearch={() => setSelectedBooking(null)}
        onLogout={handleLogout}
      />

      {!session ? (
        <LoginPage
          key={loginError || 'login'}
          initialError={loginError}
          onLoginSuccess={handleLoginSuccess}
        />
      ) : selectedBooking ? (
        <BookingPage
          authHeader={session.authHeader}
          place={selectedBooking.place}
          initialDate={selectedBooking.date}
          initialStart={selectedBooking.start}
          initialEnd={selectedBooking.end}
          onBack={() => setSelectedBooking(null)}
          onBookingConfirmed={handleBookingConfirmed}
          onUnauthorized={handleUnauthorized}
        />
      ) : (
        <SearchPage
          authHeader={session.authHeader}
          user={session.user}
          filters={filters}
          onFiltersChange={setFilters}
          confirmationMessage={confirmationMessage}
          onClearConfirmation={() => setConfirmationMessage('')}
          onSelectPlace={handleSelectPlace}
          onUnauthorized={handleUnauthorized}
        />
      )}
    </div>
  )
}
