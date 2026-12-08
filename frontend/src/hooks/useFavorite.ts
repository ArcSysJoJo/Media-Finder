import { useState, useEffect } from 'react'
import { useAuth } from '../auth/AuthContext'
import { removeFavorite, addFavorite } from '../api/favorites'

export function useFavorite(mediaId: number, initial: boolean) {
  const { user } = useAuth()
  const [isFavorited, setIsFavorited] = useState(initial)
  const [loading, setLoading] = useState(false)

  // initial can arrive late; also reset when the hook is reused for another
  // title (e.g. DetailsPage navigating between two pages)
  useEffect(() => setIsFavorited(initial), [initial, mediaId])

  async function toggle() {
    if (loading || !user) return
    setLoading(true)
    try {
      await (isFavorited ? removeFavorite(mediaId) : addFavorite(mediaId))
      setIsFavorited(!isFavorited)
    } catch (e) {
      console.error('Error updating favorite:', e)
    } finally {
      setLoading(false)
    }
  }

  return { isFavorited, loading, toggle }
}
