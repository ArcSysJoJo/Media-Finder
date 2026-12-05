import { useEffect, useState, type ReactNode } from 'react'
import { getMe, type User } from '../api/auth'
import { UNAUTHORIZED_EVENT } from '../api/client'
import { AuthContext } from './AuthContext'

/**
 * Holds the logged-in user in memory. The Spring session is the source of truth:
 * on load we ask /api/me, and any later 401 from the API clears the user.
 */
export default function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    getMe()
      .then(setUser)
      .catch(() => setUser(null))
      .finally(() => setLoading(false))
  }, [])

  useEffect(() => {
    const onUnauthorized = () => setUser(null)
    window.addEventListener(UNAUTHORIZED_EVENT, onUnauthorized)
    return () => window.removeEventListener(UNAUTHORIZED_EVENT, onUnauthorized)
  }, [])

  // Wait for /api/me so a refresh doesn't flash the login page.
  if (loading) return null

  return (
    <AuthContext.Provider value={{ user, setUser }}>
      {children}
    </AuthContext.Provider>
  )
}
