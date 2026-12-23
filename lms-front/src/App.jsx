import { useEffect, useState } from 'react'
import { fetchCurrentUser, fetchUnreadCount, logout } from './api/client'
import AppBar from './components/AppBar'
import BookingPage from './pages/BookingPage'
import LoginPage from './pages/LoginPage'
import MyBookingsPage from './pages/MyBookingsPage'
import SearchPage from './pages/SearchPage'
import StaffBookingsPage from './pages/StaffBookingsPage'
import ClosuresPage from './pages/ClosuresPage'
import MessagesPage from './pages/MessagesPage'
import MembersPage from './pages/MembersPage'
import UsageReportPage from './pages/UsageReportPage'
import { getTomorrowIsoDate } from './utils/format'

const THEME_KEY = 'lms_theme'

function loadDarkMode() {
  try {
    return localStorage.getItem(THEME_KEY) === 'dark'
  } catch {
    return false
  }
}

export default function App() {
  // KAN-53: the login lives in the server session (HttpOnly cookie); the app keeps only the
  // account it got back. No password or Authorization header is stored in the browser.
  const [user, setUser] = useState(null)
  const [checkingSession, setCheckingSession] = useState(true)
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
  // KAN-41: 'search' (screen 02d) or 'myBookings' (screen 04).
  const [page, setPage] = useState('search')
  // KAN-72: view of the search page, kept while a booking is made from a floor plan:
  // 'list' (02d, start page, UQ-10), 'floors' (02), 'GROUND' (02b) or 'FIRST' (02c).
  const [searchView, setSearchView] = useState('list')
  const [confirmationMessage, setConfirmationMessage] = useState('')
  // KAN-52, CR-10: the number of new messages in the member menu.
  const [unreadCount, setUnreadCount] = useState(0)
  // KAN-58: the day shown in All bookings after a closure; empty means today.
  const [staffBookingsDate, setStaffBookingsDate] = useState('')

  // After a page reload the session cookie may still be valid: ask the server who is logged in.
  useEffect(() => {
    let cancelled = false
    fetchCurrentUser()
      .then((current) => {
        if (!cancelled) setUser(current)
      })
      .catch(() => {
        // Server not reachable: show the login page; its own error message explains it.
      })
      .finally(() => {
        if (!cancelled) setCheckingSession(false)
      })
    return () => {
      cancelled = true
    }
  }, [])

  useEffect(() => {
    document.documentElement.classList.toggle('dark', darkMode)
    try {
      localStorage.setItem(THEME_KEY, darkMode ? 'dark' : 'light')
    } catch {
      // Ignore storage errors.
    }
  }, [darkMode])

  // CR-10: the number is loaded again whenever a member opens a page, so a message created
  // meanwhile (for example a staff cancellation) shows up on the next page.
  useEffect(() => {
    if (user?.role !== 'MEMBER' || page === 'messages') return
    let cancelled = false
    fetchUnreadCount()
      .then((result) => {
        if (!cancelled) setUnreadCount(result.count)
      })
      .catch(() => {
        // The number is a hint only; the pages show their own errors.
      })
    return () => {
      cancelled = true
    }
  }, [user, page, selectedBooking])

  function showMessages() {
    setSelectedBooking(null)
    setConfirmationMessage('')
    setPage('messages')
  }

  function showSearch() {
    setStaffBookingsDate('')
    setSelectedBooking(null)
    setPage('search')
  }

  function showClosures() {
    setPage('closures')
  }

  function showMembers() {
    setPage('members')
  }

  function showUsageReport() {
    setPage('report')
  }

  // KAN-58, FS-02: after a closure staff see the affected bookings in All bookings for that day.
  function showStaffBookingsOf(date) {
    setStaffBookingsDate(date)
    setPage('search')
  }

  function showMyBookings() {
    setSelectedBooking(null)
    setConfirmationMessage('')
    setPage('myBookings')
  }

  function handleLoginSuccess(loggedInUser) {
    setUser(loggedInUser)
    setSearchView('list')
    setStaffBookingsDate('')
    setPage('search')
    setLoginError('')
    setSelectedBooking(null)
    setConfirmationMessage('')
  }

  async function handleLogout() {
    try {
      await logout()
    } catch {
      // The session ends on the server anyway when it times out; the UI logs out in any case.
    }
    setUser(null)
    setSelectedBooking(null)
    setConfirmationMessage('')
    setLoginError('')
    setUnreadCount(0)
  }

  function handleUnauthorized() {
    setUser(null)
    setSelectedBooking(null)
    setConfirmationMessage('')
    setLoginError('Your session has expired. Please log in again.')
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
        user={user}
        darkMode={darkMode}
        onToggleTheme={() => setDarkMode((prev) => !prev)}
        page={page}
        onNavigateSearch={showSearch}
        onNavigateMyBookings={showMyBookings}
        onNavigateClosures={showClosures}
        onNavigateMembers={showMembers}
        onNavigateUsageReport={showUsageReport}
        onNavigateMessages={showMessages}
        unreadCount={unreadCount}
        onLogout={handleLogout}
      />

      {checkingSession ? null : !user ? (
        <LoginPage
          key={loginError || 'login'}
          initialError={loginError}
          onLoginSuccess={handleLoginSuccess}
        />
      ) : user.role === 'STAFF' && page === 'closures' ? (
        // KAN-58 and KAN-57, screens 07 and 08.
        <ClosuresPage onShowBookings={showStaffBookingsOf} onUnauthorized={handleUnauthorized} />
      ) : user.role === 'STAFF' && page === 'members' ? (
        // KAN-49, screen 09.
        <MembersPage onUnauthorized={handleUnauthorized} />
      ) : user.role === 'STAFF' && page === 'report' ? (
        // KAN-50, screen 10.
        <UsageReportPage onUnauthorized={handleUnauthorized} />
      ) : user.role === 'STAFF' ? (
        // KAN-47, screen 06: All bookings is the staff start page.
        <StaffBookingsPage
          key={staffBookingsDate}
          initialDate={staffBookingsDate}
          onUnauthorized={handleUnauthorized}
        />
      ) : page === 'messages' ? (
        // KAN-52, screen 05: opening the message box marks all messages as read (CR-10).
        <MessagesPage
          onOpened={() => setUnreadCount(0)}
          onNavigateMyBookings={showMyBookings}
          onUnauthorized={handleUnauthorized}
        />
      ) : page === 'myBookings' && user.role === 'MEMBER' ? (
        <MyBookingsPage onNavigateSearch={showSearch} onUnauthorized={handleUnauthorized} />
      ) : selectedBooking ? (
        <BookingPage
          user={user}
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
          user={user}
          filters={filters}
          onFiltersChange={setFilters}
          confirmationMessage={confirmationMessage}
          onClearConfirmation={() => setConfirmationMessage('')}
          onSelectPlace={handleSelectPlace}
          onUnauthorized={handleUnauthorized}
          view={searchView}
          onViewChange={setSearchView}
        />
      )}
    </div>
  )
}
