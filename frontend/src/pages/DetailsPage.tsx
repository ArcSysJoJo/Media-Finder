import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { getMediaById, type MediaDetails } from '../api/media'

/** 245 -> "4:05" */
function formatDuration(totalSeconds: number) {
  const minutes = Math.floor(totalSeconds / 60)
  const seconds = String(totalSeconds % 60).padStart(2, '0')
  return `${minutes}:${seconds}`
}

/** 115 -> "1h55min", 45 -> "45min" */
function formatRuntime(totalMinutes: number) {
  const hours = Math.floor(totalMinutes / 60)
  const minutes = totalMinutes % 60
  return hours > 0 ? `${hours}h${minutes}min` : `${minutes}min`
}

const TYPE_LABEL = { movie: 'Movie', TV: 'TV Series', music: 'Song' } as const

/** Year · runtime · type badge, separated by small dots */
function MetaRow({ items, badge }: { items: string[]; badge: string }) {
  return (
    <div className="flex flex-wrap items-center gap-2 text-sm text-white/70">
      {items.map((item) => (
        <span key={item} className="flex items-center gap-2">
          {item}
          <span aria-hidden>·</span>
        </span>
      ))}
      <span className="rounded border border-white/50 px-1.5 text-xs font-semibold text-white">
        {badge}
      </span>
    </div>
  )
}

/** Small uppercase label with a value under it, like "DIRECTED BY / Bob Clark" */
function Fact({ label, value }: { label: string; value: string | number }) {
  return (
    <div>
      <p className="text-xs tracking-wide text-white/50 uppercase">{label}</p>
      <p className="text-sm font-semibold">{value}</p>
    </div>
  )
}

function LinkPill({ href, children }: { href: string; children: string }) {
  return (
    <a
      href={href}
      target="_blank"
      rel="noreferrer"
      className="rounded-full border border-white/15 bg-white/5 px-3 py-1 text-sm hover:bg-white/15"
    >
      {children} ↗
    </a>
  )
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

  const isMusic = media.mediaType === 'music'
  const query = encodeURIComponent(
    isMusic ? `${media.title} ${media.artistName}` : media.title,
  )

  // "1983 · 1h33min" for movies, "2010 · 4:05" for music, "2018 · 6 seasons" for TV
  const meta = [media.releaseYear]
  if (media.mediaType === 'movie')
    meta.push(formatRuntime(media.runtimeMinutes))
  if (media.mediaType === 'music')
    meta.push(formatDuration(media.durationSeconds))
  if (media.mediaType === 'TV')
    meta.push(
      `${media.seasonCount} season${media.seasonCount === 1 ? '' : 's'}`,
    )

  // TMDB uses 0.0 for titles nobody has rated yet
  const rating =
    media.mediaType !== 'music' && Number(media.tmdbRating) > 0
      ? Number(media.tmdbRating).toFixed(1)
      : null

  return (
    <div className="relative overflow-hidden rounded-2xl bg-neutral-950 text-white">
      {/* Backdrop: the poster, blurred and darkened, fading out to the right */}
      {media.imageURL && (
        <img
          src={media.imageURL}
          alt=""
          aria-hidden
          className="absolute inset-0 h-full w-full scale-110 object-cover opacity-40 blur-2xl"
        />
      )}
      <div className="absolute inset-0 bg-gradient-to-r from-neutral-950 via-neutral-950/80 to-neutral-950/40" />

      <div className="relative flex gap-12 p-8">
        <div
          className={`w-72 shrink-0 self-start overflow-hidden rounded-xl bg-white/10 shadow-2xl ring-1 ring-white/10 ${
            isMusic ? 'aspect-square' : 'aspect-[2/3]'
          }`}
        >
          {media.imageURL ? (
            <img
              src={media.imageURL}
              alt={media.title}
              className="h-full w-full object-cover"
            />
          ) : (
            <div className="flex h-full items-center justify-center text-white/50">
              No image
            </div>
          )}
        </div>

        <div className="flex min-w-0 flex-1 flex-col gap-4">
          <div>
            <h1 className="text-5xl font-bold tracking-tight">{media.title}</h1>
            {media.mediaType === 'music' && (
              <p className="mt-2 text-lg text-white/80">
                {media.artistName} · {media.albumName}
              </p>
            )}
          </div>

          <MetaRow items={meta} badge={TYPE_LABEL[media.mediaType]} />

          {rating && (
            <div className="flex items-center gap-1.5 text-sm font-bold">
              <span className="rounded bg-sky-400 px-1 text-xs font-extrabold text-neutral-950">
                TMDB
              </span>
              {rating}
            </div>
          )}

          {media.tags.length > 0 && (
            <div className="flex flex-wrap items-center gap-2 text-sm font-semibold">
              {media.tags.map((tag, i) => (
                <span key={tag.tagId} className="flex items-center gap-2">
                  {i > 0 && (
                    <span
                      aria-hidden
                      className="size-1.5 rounded-full bg-blue-500"
                    />
                  )}
                  {tag.tagName}
                </span>
              ))}
            </div>
          )}

          <div className="mt-2">
            <button
              type="button"
              onClick={() => {
                // TODO: add to favorites
              }}
              className="flex items-center gap-2 rounded-full bg-white px-6 py-2.5 font-semibold text-neutral-950 transition hover:bg-white/85"
            >
              <svg
                viewBox="0 0 24 24"
                aria-hidden
                className="size-5 fill-none stroke-current stroke-2"
              >
                <path
                  strokeLinejoin="round"
                  d="M12 3l2.7 5.6 6.1.9-4.4 4.3 1 6.1L12 17l-5.4 2.9 1-6.1-4.4-4.3 6.1-.9z"
                />
              </svg>
              Add to favorites
            </button>
          </div>

          {media.mediaType !== 'music' && (
            <p className="mt-2 max-w-3xl text-lg leading-relaxed text-white/90">
              {media.overview}
            </p>
          )}

          <hr className="max-w-3xl border-white/10" />

          <div className="flex gap-12">
            {media.mediaType === 'music' ? (
              <>
                <Fact label="Artist" value={media.artistName} />
                <Fact label="Album" value={media.albumName} />
                <Fact
                  label="Length"
                  value={formatDuration(media.durationSeconds)}
                />
              </>
            ) : (
              <>
                <Fact label="Released" value={media.releaseYear} />
                {media.mediaType === 'movie' ? (
                  <Fact
                    label="Runtime"
                    value={`${media.runtimeMinutes} minutes`}
                  />
                ) : (
                  <Fact label="Seasons" value={media.seasonCount} />
                )}
              </>
            )}
          </div>

          <div className="flex flex-wrap gap-2">
            {isMusic ? (
              <>
                <LinkPill href={`https://open.spotify.com/search/${query}`}>
                  Spotify
                </LinkPill>
                <LinkPill
                  href={`https://www.youtube.com/results?search_query=${query}`}
                >
                  YouTube
                </LinkPill>
              </>
            ) : (
              <>
                <LinkPill
                  href={`https://www.themoviedb.org/search/${media.mediaType === 'TV' ? 'tv' : 'movie'}?query=${query}`}
                >
                  TMDB
                </LinkPill>
                <LinkPill href={`https://www.imdb.com/find/?q=${query}`}>
                  IMDb
                </LinkPill>
              </>
            )}
          </div>
        </div>
      </div>
    </div>
  )
}
