import { apiFetch } from './client'

export type MediaType = 'movie' | 'TV' | 'music'

export interface Tag {
  tagId: number
  tagName: string
}

export interface Media {
  mediaId: number
  mediaType: MediaType
  title: string
  releaseYear: string
  imageURL: string | null
  tags: Tag[]
}

// Detail models, mirroring the backend subclasses of Media.
export interface Movie extends Media {
  mediaType: 'movie'
  overview: string
  runtimeMinutes: number
  tmdbRating: string
}

export interface TvShow extends Media {
  mediaType: 'TV'
  overview: string
  seasonCount: number
  tmdbRating: string
}

export interface MusicTrack extends Media {
  mediaType: 'music'
  artistName: string
  albumName: string
  durationSeconds: number
}

export type MediaDetails = Movie | TvShow | MusicTrack

export async function getMedia(
  opts: { mediaType?: MediaType; limit?: number } = {},
): Promise<Media[]> {
  const params = new URLSearchParams({ limit: String(opts.limit ?? 50) })
  if (opts.mediaType) params.set('mediaType', opts.mediaType)
  const res = await apiFetch(`/api/media?${params}`)
  if (!res.ok) throw new Error(`GET /api/media failed: ${res.status}`)
  return res.json()
}

export async function getMediaById(
  type: string,
  id: string,
): Promise<MediaDetails> {
  const res = await apiFetch(`/api/media/${type}/${id}`)
  if (!res.ok)
    throw new Error(`GET /api/media/${type}/${id} failed: ${res.status}`)
  return res.json()
}

export async function getSimilarMedia(
  type: string,
  id: string,
): Promise<Media[]> {
  const res = await apiFetch(`/api/media/${type}/${id}/similar`)
  if (!res.ok)
    throw new Error(
      `GET /api/media/${type}/${id}/similar failed: ${res.status}`,
    )
  return res.json()
}
