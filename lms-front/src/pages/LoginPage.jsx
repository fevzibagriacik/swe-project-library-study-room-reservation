import { useState } from 'react'
import { ApiError, loginWithBasicAuth } from '../api/client'

export default function LoginPage({ initialError, onLoginSuccess }) {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState(initialError || '')
  const [submitting, setSubmitting] = useState(false)

  const canSubmit = email.trim().length > 0 && password.length > 0 && !submitting

  async function handleSubmit(event) {
    event.preventDefault()
    if (!canSubmit) return

    setError('')
    setSubmitting(true)
    try {
      const session = await loginWithBasicAuth(email, password)
      onLoginSuccess(session)
    } catch (err) {
      if (err instanceof ApiError && err.status === 401) {
        setError('Email or password is not correct.')
      } else {
        setError('Could not connect to the library server. Please try again.')
      }
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <main className="login-wrap">
      <section className="box login-card" aria-labelledby="login-heading">
        <h1 id="login-heading">Log in</h1>

        <form onSubmit={handleSubmit} noValidate>
          <div className="field login-field">
            <label htmlFor="login-email">Email</label>
            <input
              id="login-email"
              type="email"
              className={`input${error ? ' err' : ''}`}
              placeholder="ayse.yilmaz@library.test"
              autoComplete="username"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
            />
          </div>

          <div className="field login-field-last">
            <label htmlFor="login-password">Password</label>
            <input
              id="login-password"
              type="password"
              className={`input${error ? ' err' : ''}`}
              placeholder="••••••••"
              autoComplete="current-password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
            />
          </div>

          {error && (
            <div className="alert small" role="alert" style={{ marginBottom: 14 }}>
              <span>{error}</span>
            </div>
          )}

          <button
            type="submit"
            className="btn primary btn-full"
            disabled={!canSubmit}
          >
            {submitting ? 'Logging in…' : 'Log in'}
          </button>
        </form>

        <p className="muted small login-hint">
          Members go to <i>Find a place</i>, staff go to <i>All bookings</i> after login.
        </p>
      </section>
    </main>
  )
}
