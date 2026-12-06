import { Link } from 'react-router-dom'
import type { Media } from '../api/media'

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
  // Album covers are square, posters are 2:3.
  const aspect = media.mediaType === 'music' ? 'aspect-square' : 'aspect-[2/3]'

  return (
    <Link to={`/${media.mediaType}/${media.mediaId}`}>
      <div className="w-40 shrink-0">
        <div
          className={`relative ${aspect} overflow-hidden rounded bg-gray-200`}
        >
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
          <span
            className="absolute top-1 right-1 rounded bg-black/60 p-1"
            title={favorited ? 'Favorited' : 'Not favorited'}
          >
            <Star filled={favorited} />
          </span>
        </div>
        <p className="mt-1 truncate text-sm font-medium" title={media.title}>
          {media.title}
        </p>
        <p className="text-xs text-gray-500">{media.releaseYear}</p>
      </div>
    </Link>
  )
}
