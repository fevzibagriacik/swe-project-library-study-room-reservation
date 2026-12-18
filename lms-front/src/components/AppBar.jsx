export default function AppBar({
  user,
  page,
  darkMode,
  onToggleTheme,
  onNavigateSearch,
  onNavigateMyBookings,
  onLogout,
}) {
  const isMember = user?.role === 'MEMBER'
  const roleLabel = user?.role ? user.role.toLowerCase() : ''

  return (
    <header className="appbar">
      <div className="appbar-brand">
        <span className="logo" aria-hidden="true" />
        <span className="name">
          {user ? 'Study Places' : 'Kuzeypark Library · Study Places'}
        </span>
      </div>

      {user && (
        <nav className="appbar-nav" aria-label="Primary navigation">
          <button
            type="button"
            className={`nav-link${page !== 'myBookings' ? ' active' : ''}`}
            onClick={onNavigateSearch}
          >
            Find a place
          </button>
          {isMember ? (
            <button
              type="button"
              className={`nav-link${page === 'myBookings' ? ' active' : ''}`}
              onClick={onNavigateMyBookings}
            >
              My bookings
            </button>
          ) : (
            <span className="nav-link disabled" title="Staff see all bookings in a later work item">
              My bookings
            </span>
          )}
          <span className="nav-link disabled" title="Planned in a later work item">
            Messages
          </span>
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
