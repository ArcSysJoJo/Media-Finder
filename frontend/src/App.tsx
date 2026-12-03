import { Link, Route, Routes } from 'react-router-dom'
import { logout } from './api/auth'
import { useAuth } from './auth/AuthContext'
import RequireAuth from './auth/RequireAuth'
import HomePage from './pages/HomePage'
import LoginPage from './pages/LoginPage'
import MediaPage from './pages/MediaPage'
import NotFoundPage from './pages/NotFoundPage'

export default function App() {
  const { user, setUser } = useAuth()

  async function handleLogout() {
    await logout()
    setUser(null)
  }

  return (
    <>
      <nav className="top-bar flex justify-between">
        <Link to="/">Media Finder</Link>
        {user ? (
          <div className="flex items-center gap-4">
            <span>{user.firstName} {user.lastName}</span>
            <button onClick={handleLogout} className="text-blue-600 hover:underline">
              Log out
            </button>
          </div>
        ) : (
          <Link to="/login">Log in</Link>
        )}
      </nav>
      <main>
        <Routes>
          <Route path="/" element={<RequireAuth><HomePage /></RequireAuth>} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/media" element={<RequireAuth><MediaPage /></RequireAuth>} />
          <Route path="*" element={<NotFoundPage />} />
        </Routes>
      </main>
    </>
  )
}
