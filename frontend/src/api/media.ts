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

export async function getMedia(
  opts: { mediaType?: MediaType; limit?: number } = {},
): Promise<Media[]> {
  const params = new URLSearchParams({ limit: String(opts.limit ?? 50) })
  if (opts.mediaType) params.set('mediaType', opts.mediaType)
  const res = await apiFetch(`/api/media?${params}`)
  if (!res.ok) throw new Error(`GET /api/media failed: ${res.status}`)
  return res.json()
}
