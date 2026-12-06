import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { getMediaById, type MediaDetails } from '../api/media'

/** 245 -> "4:05" */
function formatDuration(totalSeconds: number) {
  const minutes = Math.floor(totalSeconds / 60)
  const seconds = String(totalSeconds % 60).padStart(2, '0')
  return `${minutes}:${seconds}`
}

/** 115 -> 1h55min */
function formatRuntime(totalMinutes: number) {
  const hours = Math.floor(totalMinutes / 60)
  const minutes = String(totalMinutes % 60)
  return `${hours}h${minutes}min`
}

export default function DetailsPage() {
  // names must match the route path in App.tsx: "/:mediatype/:mediaId"
  const { mediatype, mediaId } = useParams<{
    mediatype: string
    mediaId: string
  }>()
  const [media, setMedia] = useState<MediaDetails | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    if (!mediatype || !mediaId) return
    setMedia(null)
    setError(null)
    getMediaById(mediatype, mediaId)
      .then(setMedia)
      .catch((e) => setError(String(e)))
  }, [mediatype, mediaId]) // re-fetch when the URL changes

  if (error) return <p>{error}</p>
  if (!media) return <p>Loading…</p>

  // "2010 • 148 min" for movies, "2010 • 4:05" for music, "2010" for TV
  const facts = [
    media.releaseYear,
    media.mediaType === 'movie' && formatRuntime(media.runtimeMinutes),
    media.mediaType === 'music' && formatDuration(media.durationSeconds),
  ]
    .filter(Boolean)
    .join(' • ')

  return (
    <div className="flex gap-12">
      <div
        className={`w-72 shrink-0 overflow-hidden rounded bg-gray-200 ${
          media.mediaType === 'music' ? 'aspect-square' : 'aspect-[2/3]'
        }`}
      >
        {media.imageURL ? (
          <img
            src={media.imageURL}
            alt={media.title}
            className="h-full w-full object-cover"
          />
        ) : (
          <div className="flex h-full items-center justify-center text-gray-500">
            No image
          </div>
        )}
      </div>

      <div className="flex w-full flex-col gap-5">
        <div>
          <h1 className="mb-5 text-7xl">{media.title}</h1>
          {media.mediaType === 'music' && (
            <>
              <p>{media.artistName}</p>
              <p className="mb-5">{media.albumName}</p>
            </>
          )}
          <p>{facts}</p>
          {media.mediaType !== 'music' && <p>TMDB: {media.tmdbRating}</p>}
        </div>

        {media.tags.length > 0 && (
          <p>{media.tags.map((tag) => tag.tagName).join(' • ')}</p>
        )}

        {media.mediaType !== 'music' && (
          <p className="max-w-3xl">{media.overview}</p>
        )}

        {media.mediaType === 'TV' && <p>Seasons: {media.seasonCount}</p>}
      </div>
    </div>
  )
}
