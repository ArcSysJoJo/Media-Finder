import { useState } from 'react'
import { Link } from 'react-router-dom'
import type { Media } from '../api/media'
import { useAuth } from '../auth/AuthContext'
import { apiFetch } from '../api/client'

function Star({ filled }: { filled: boolean }) {
  return (
    <svg viewBox="0 0 24 24" className="h-5 w-5" aria-hidden="true">
      <path
        d="M12 2.5l2.9 6.1 6.6.8-4.9 4.5 1.3 6.6L12 17.2l-5.9 3.3 1.3-6.6-4.9-4.5 6.6-.8z"
        fill={filled ? '#facc15' : 'none'}
        stroke={filled ? '#facc15' : '#ffffff'}
        strokeWidth="1.5"
        strokeLinejoin="round"
      />
    </svg>
  )
}

export default function MediaCard({
  media,
  favorited,
}: {
  media: Media
  favorited: boolean
}) {
  const { user } = useAuth()

  const [isFavorited, setIsFavorited] = useState(favorited)
  const [loading, setLoading] = useState(false)

  const aspect =
    media.mediaType === 'music' ? 'aspect-square' : 'aspect-[2/3]'

  async function handleFavorite() {
    if (loading || !user) return

    setLoading(true)

    try {
      const response = await apiFetch(
        `/api/favorites/${media.mediaId}`,
        {
          method: isFavorited ? 'DELETE' : 'POST',
        }
      )

      if (!response.ok) {
        throw new Error('Unable to update favorite')
      }

      setIsFavorited(!isFavorited)
    } catch (error) {
      console.error('Error updating favorite:', error)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="relative w-40 shrink-0">
      <Link to={`/${media.mediaType}/${media.mediaId}`}>
        <div className={`${aspect} overflow-hidden rounded bg-gray-200`}>
          {media.imageURL ? (
            <img
              src={media.imageURL}
              alt=""
              loading="lazy"
              className="h-full w-full object-cover"
            />
          ) : (
            <div className="flex h-full items-center justify-center p-2 text-center text-sm text-gray-500">
              No image
            </div>
          )}
        </div>
        <p className="mt-1 truncate text-sm font-medium" title={media.title}>
          {media.title}
        </p>
        <p className="text-xs text-gray-500">{media.releaseYear}</p>
      </Link>

      {/* Outside the Link so clicking the star doesn't open the details page */}
      <button
        type="button"
        onClick={handleFavorite}
        disabled={loading || !user}
        className="absolute top-1 right-1 rounded bg-black/60 p-1 hover:bg-black/80 disabled:cursor-not-allowed disabled:opacity-50"
        title={isFavorited ? 'Remove from favorites' : 'Add to favorites'}
        aria-label={isFavorited ? 'Remove from favorites' : 'Add to favorites'}
        aria-pressed={isFavorited}
      >
        <Star filled={isFavorited} />
      </button>
    </div>
  )
}
