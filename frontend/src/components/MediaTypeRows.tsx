import { useEffect, useState } from 'react'
import { getFavorites } from '../api/favorites'
import type { Media, MediaType } from '../api/media'
import MediaRow from './MediaRow'

const MEDIA_TYPE_ROWS: { type: MediaType; title: string }[] = [
  { type: 'movie', title: 'Movies' },
  { type: 'TV', title: 'TV Shows' },
  { type: 'music', title: 'Music' },
]

/**
 * One horizontally scrolling row per media type. `load` fetches the items for a type;
 * favorites are fetched once so each card can show its star.
 */
export default function MediaTypeRows({
  load,
  emptyText,
}: {
  load: (type: MediaType) => Promise<Media[]>
  emptyText?: string
}) {
  const [rows, setRows] = useState<Media[][]>([])
  const [favoriteIds, setFavoriteIds] = useState<Set<number>>(new Set())
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    Promise.all([
      Promise.all(MEDIA_TYPE_ROWS.map((r) => load(r.type))),
      getFavorites(),
    ])
      .then(([mediaRows, favorites]) => {
        setRows(mediaRows)
        setFavoriteIds(new Set(favorites.map((f) => f.mediaId)))
      })
      .catch((e: Error) => setError(e.message))
      .finally(() => setLoading(false))
  }, [load])

  if (loading) return <p>Loading...</p>
  if (error) return <p className="text-gray-600">{error}</p>

  return (
    <div className="space-y-8">
      {MEDIA_TYPE_ROWS.map((r, i) => (
        <MediaRow
          key={r.type}
          title={r.title}
          media={rows[i]}
          favoriteIds={favoriteIds}
          emptyText={emptyText}
        />
      ))}
    </div>
  )
}
