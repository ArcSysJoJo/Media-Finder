import type { Media } from '../api/media'
import MediaCard from './MediaCard'

export default function MediaRow({
  title,
  media,
  favoriteIds,
  emptyText = 'Nothing here yet.',
}: {
  title: string
  media: Media[]
  favoriteIds: Set<number>
  emptyText?: string
}) {
  return (
    <section className="space-y-2">
      <h2 className="text-xl font-semibold">{title}</h2>
      {media.length === 0 ? (
        <p className="text-sm text-gray-500">{emptyText}</p>
      ) : (
        <div className="flex snap-x gap-4 overflow-x-auto pb-3">
          {media.map((m) => (
            <div key={m.mediaId} className="snap-start">
              <MediaCard media={m} favorited={favoriteIds.has(m.mediaId)} />
            </div>
          ))}
        </div>
      )}
    </section>
  )
}
