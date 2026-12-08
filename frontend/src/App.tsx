import { useState } from 'react'
import { Link, NavLink, Route, Routes } from 'react-router-dom'
import { logout } from './api/auth'
import { useAuth } from './auth/AuthContext'
import RequireAuth from './auth/RequireAuth'
import ProfileModal from './components/ProfileModal'
import FavoritesPage from './pages/FavoritesPage'
import HomePage from './pages/HomePage'
import LoginPage from './pages/LoginPage'
import NotFoundPage from './pages/NotFoundPage'
import RecommendationsPage from './pages/RecommendationsPage'
import DetailsPage from './pages/DetailsPage'

function tabClass({ isActive }: { isActive: boolean }) {
  return `border-b-2 py-4 ${
    isActive
      ? 'border-blue-600 text-blue-600'
      : 'border-transparent text-gray-600 hover:text-gray-900'
  }`
}

export default function App() {
  const { user, setUser } = useAuth()
  const [showProfile, setShowProfile] = useState(false)

  async function handleLogout() {
    await logout()
    setUser(null)
  }

  return (
    <>
      <nav className="flex items-center justify-between border-b border-gray-200 px-8">
        <div className="flex items-center gap-8">
          <Link to="/" className="py-4 font-semibold">
            Media Finder
          </Link>
          {user && (
            <div className="flex gap-6">
              <NavLink to="/" end className={tabClass}>
                Home
              </NavLink>
              <NavLink to="/favorites" className={tabClass}>
                Favorites
              </NavLink>
              <NavLink to="/recommendations" className={tabClass}>
                Recommendations
              </NavLink>
            </div>
          )}
        </div>
        {user ? (
          <div className="flex items-center gap-4">
            <span>
              {user.firstName} {user.lastName}
            </span>
            <button
              onClick={() => setShowProfile(true)}
              className="text-blue-600 hover:underline"
            >
              Profile
            </button>
            <button
              onClick={handleLogout}
              className="text-blue-600 hover:underline"
            >
              Log out
            </button>
          </div>
        ) : (
          <Link to="/login" className="py-4">
            Log in
          </Link>
        )}
      </nav>
      {user && showProfile && (
        <ProfileModal
          user={user}
          onSaved={setUser}
          onClose={() => setShowProfile(false)}
        />
      )}
      <main className="px-8 py-6">
        <Routes>
          <Route
            path="/"
            element={
              <RequireAuth>
                <HomePage />
              </RequireAuth>
            }
          />
          <Route
            path="/recommendations"
            element={
              <RequireAuth>
                <RecommendationsPage />
              </RequireAuth>
            }
          />
          <Route
            path="/favorites"
            element={
              <RequireAuth>
                <FavoritesPage />
              </RequireAuth>
            }
          />
          <Route path="/login" element={<LoginPage />} />
          <Route path="*" element={<NotFoundPage />} />
          <Route
            path="/:mediatype/:mediaId"
            element={
              <RequireAuth>
                <DetailsPage />
              </RequireAuth>
            }
          />
        </Routes>
      </main>
    </>
  )
}
