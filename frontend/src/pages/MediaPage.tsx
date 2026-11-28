import { useEffect, useState } from 'react'
import { getMedia, type Media } from '../api/media'

export default function MediaPage() {
  const [media, setMedia] = useState<Media[]>([])
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    getMedia()
      .then(setMedia)
      .catch((e: Error) => setError(e.message))
      .finally(() => setLoading(false))
  }, [])

  if (loading) return <p>Loading…</p>
  if (error) return <p className="error">{error}</p>

  return (
    <section>
      <h1>Media</h1>
      <ul>
        {media.map((m) => (
          <li key={m.mediaId}>
            {m.title} ({m.releaseYear}) — {m.mediaType}
          </li>
        ))}
      </ul>
    </section>
  )
}
