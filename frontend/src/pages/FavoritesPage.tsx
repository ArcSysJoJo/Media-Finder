import { useEffect, useState } from 'react'
import { getFavorites } from '../api/favorites'
import type { Media } from '../api/media'
import MediaCard from '../components/MediaCard'

export default function FavoritesPage() {
  const [favorites, setFavorites] = useState<Media[]>([])
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    getFavorites()
      .then(setFavorites)
      .catch((e: Error) => setError(e.message))
      .finally(() => setLoading(false))
  }, [favorites])

  if (loading) return <p>Loading...</p>
  if (error) return <p className="text-red-600">{error}</p>

  return (
    <section className="space-y-4">
      <h1 className="text-2xl font-semibold">Favorites</h1>
      {favorites.length === 0 ? (
        <p className="text-gray-500">You haven't favorited anything yet.</p>
      ) : (
        <div className="flex flex-wrap gap-4">
          {favorites.map((m) => (
            <MediaCard key={m.mediaId} media={m} favorited />
          ))}
        </div>
      )}
    </section>
  )
}
