export default function AppBar({
  user,
  page,
  darkMode,
  onToggleTheme,
  onNavigateSearch,
  onNavigateMyBookings,
  onNavigateClosures,
  onNavigateMembers,
  onNavigateUsageReport,
  onNavigateMessages,
  unreadCount = 0,
  onLogout,
}) {
  const isMember = user?.role === 'MEMBER'
  const isStaff = user?.role === 'STAFF'
  const roleLabel = user?.role ? user.role.toLowerCase() : ''

  return (
    <header className="appbar">
      <div className="appbar-brand">
        <span className="logo" aria-hidden="true" />
        <span className="name">
          {!user ? 'Kuzeypark Library · Study Places' : isStaff ? 'Study Places · Staff' : 'Study Places'}
        </span>
      </div>

      {isStaff && (
        // KAN-47, screen 06: the staff menu is shown only to staff, with Closures (close a place,
        // KAN-58, and closed days, KAN-57), Members (KAN-49) and the usage report (KAN-50).
        <nav className="appbar-nav" aria-label="Staff navigation">
          <button
            type="button"
            className={`nav-link${!['closures', 'members', 'report'].includes(page) ? ' active' : ''}`}
            onClick={onNavigateSearch}
          >
            All bookings
          </button>
          <button
            type="button"
            className={`nav-link${page === 'closures' ? ' active' : ''}`}
            onClick={onNavigateClosures}
          >
            Closures
          </button>
          <button
            type="button"
            className={`nav-link${page === 'members' ? ' active' : ''}`}
            onClick={onNavigateMembers}
          >
            Members
          </button>
          <button
            type="button"
            className={`nav-link${page === 'report' ? ' active' : ''}`}
            onClick={onNavigateUsageReport}
          >
            Usage report
          </button>
        </nav>
      )}

      {isMember && (
        <nav className="appbar-nav" aria-label="Primary navigation">
          <button
            type="button"
            className={`nav-link${page !== 'myBookings' && page !== 'messages' ? ' active' : ''}`}
            onClick={onNavigateSearch}
          >
            Find a place
          </button>
          <button
            type="button"
            className={`nav-link${page === 'myBookings' ? ' active' : ''}`}
            onClick={onNavigateMyBookings}
          >
            My bookings
          </button>
          {/* KAN-52, CR-10: the number of new messages is shown on every member page. */}
          <button
            type="button"
            className={`nav-link${page === 'messages' ? ' active' : ''}`}
            onClick={onNavigateMessages}
            aria-label={unreadCount > 0 ? `Messages, ${unreadCount} new` : 'Messages'}
          >
            Messages
            {unreadCount > 0 && <span className="count-badge">{unreadCount}</span>}
          </button>
        </nav>
      )}

      <div className="appbar-right">
        {user && (
          <span className="user-pill">
            {user.firstName} {user.lastName} ({roleLabel})
          </span>
        )}
        <button
          type="button"
          className="mode-toggle"
          onClick={onToggleTheme}
          aria-label={darkMode ? 'Switch to light mode' : 'Switch to dark mode'}
        >
          {darkMode ? '☀ Light mode' : '☾ Dark mode'}
        </button>
        {user && (
          <button type="button" className="logout-link" onClick={onLogout}>
            Log out
          </button>
        )}
      </div>
    </header>
  )
}
