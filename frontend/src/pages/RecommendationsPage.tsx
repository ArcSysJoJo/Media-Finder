import { useCallback, useEffect, useState } from 'react'
import { getFavorites } from '../api/favorites'
import { type Media, type MediaType } from '../api/media'
import { getRecommendations } from '../api/recommendations'
import ChatPanel from '../components/ChatPanel'
import MediaRow from '../components/MediaRow'
import MediaTypeRows from '../components/MediaTypeRows'

const loadRecommendations = (mediaType: MediaType) =>
  getRecommendations({ mediaType, limit: 30 })

export default function RecommendationsPage() {
  // What the assistant suggested most recently, shown as the first row.
  const [picks, setPicks] = useState<Media[]>([])
  const [favoriteIds, setFavoriteIds] = useState<Set<number>>(new Set())

  useEffect(() => {
    getFavorites()
      .then((favorites) =>
        setFavoriteIds(new Set(favorites.map((f) => f.mediaId))),
      )
      .catch(() => {})
  }, [])

  // Stable so ChatPanel's load effect doesn't rerun on every render.
  const handlePicks = useCallback((media: Media[]) => setPicks(media), [])

  return (
    <section className="grid gap-8 lg:grid-cols-[minmax(0,1fr)_24rem]">
      <div className="space-y-8">
        {/* Only shown once the assistant has suggested something. */}
        {picks.length > 0 && (
          <MediaRow
            title="Picked by the assistant"
            media={picks}
            favoriteIds={favoriteIds}
          />
        )}
        <div className="space-y-6">
          <div>
            <h1 className="text-2xl font-semibold">Recommended for you</h1>
            <p className="text-gray-600">
              Based on the tags of your favorites and on what users with similar
              favorites liked.
            </p>
          </div>
          <MediaTypeRows
            load={loadRecommendations}
            emptyText="Favorite a few things to get recommendations here."
          />
        </div>
      </div>
      <div className="lg:sticky lg:top-6 lg:self-start">
        <ChatPanel onPicks={handlePicks} />
      </div>
    </section>
  )
}
