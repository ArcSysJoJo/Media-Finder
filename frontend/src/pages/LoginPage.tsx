import { useState, type FormEvent } from 'react'
import { Navigate, useLocation, useNavigate } from 'react-router-dom'
import { login, register } from '../api/auth'
import { useAuth } from '../auth/AuthContext'

type Mode = 'login' | 'register'

const inputClass =
  'mt-1 w-full rounded border border-gray-300 px-3 py-2 focus:border-blue-500 focus:outline-none'

export default function LoginPage() {
  const navigate = useNavigate()
  const location = useLocation()
  const { user, setUser } = useAuth()
  const from = (location.state as { from?: string } | null)?.from ?? '/'

  const [mode, setMode] = useState<Mode>('login')
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [passwordRepeat, setPasswordRepeat] = useState('')
  const [firstName, setFirstName] = useState('')
  const [lastName, setLastName] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)

  const isRegister = mode === 'register'

  function switchMode() {
    setMode(isRegister ? 'login' : 'register')
    setError(null)
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault()
    setError(null)
    setLoading(true)
    try {
      if (isRegister) {
        await register({
          username,
          password,
          passwordRepeat,
          firstName,
          lastName,
        })
      }
      // After registering, log straight in with the same credentials.
      setUser(await login(username, password))
      navigate(from, { replace: true })
    } catch (err) {
      setError((err as Error).message)
    } finally {
      setLoading(false)
    }
  }

  if (user) return <Navigate to={from} replace />

  return (
    <div className="flex min-h-[70vh] items-center justify-center">
      <form
        onSubmit={handleSubmit}
        className="w-full max-w-sm space-y-4 rounded-lg border border-gray-200 p-6 shadow-sm"
      >
        <h1 className="text-2xl font-semibold">
          {isRegister ? 'Create account' : 'Log in'}
        </h1>

        {error && <p className="text-sm text-red-600">{error}</p>}

        {isRegister && (
          <div className="flex gap-3">
            <label className="block flex-1">
              <span className="text-sm font-medium">First name</span>
              <input
                type="text"
                value={firstName}
                onChange={(e) => setFirstName(e.target.value)}
                required
                autoComplete="given-name"
                className={inputClass}
              />
            </label>
            <label className="block flex-1">
              <span className="text-sm font-medium">Last name</span>
              <input
                type="text"
                value={lastName}
                onChange={(e) => setLastName(e.target.value)}
                required
                autoComplete="family-name"
                className={inputClass}
              />
            </label>
          </div>
        )}

        <label className="block">
          <span className="text-sm font-medium">Username</span>
          <input
            type="text"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            required
            autoFocus
            autoComplete="username"
            className={inputClass}
          />
        </label>

        <label className="block">
          <span className="text-sm font-medium">Password</span>
          <input
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
            autoComplete={isRegister ? 'new-password' : 'current-password'}
            className={inputClass}
          />
        </label>

        {isRegister && (
          <label className="block">
            <span className="text-sm font-medium">Repeat password</span>
            <input
              type="password"
              value={passwordRepeat}
              onChange={(e) => setPasswordRepeat(e.target.value)}
              required
              autoComplete="new-password"
              className={inputClass}
            />
          </label>
        )}

        <button
          type="submit"
          disabled={loading}
          className="w-full rounded bg-blue-600 py-2 font-medium text-white hover:bg-blue-700 disabled:opacity-50"
        >
          {loading ? 'Please wait…' : isRegister ? 'Create account' : 'Log in'}
        </button>

        <p className="text-center text-sm text-gray-600">
          {isRegister ? 'Already have an account?' : "Don't have an account?"}{' '}
          <button
            type="button"
            onClick={switchMode}
            className="text-blue-600 hover:underline"
          >
            {isRegister ? 'Log in' : 'Create one'}
          </button>
        </p>
      </form>
    </div>
  )
}
