export type MediaType = 'movie' | 'TV' | 'music'

export interface Media {
  mediaId: number
  mediaType: MediaType
  title: string
  releaseYear: string
}

export async function getMedia(limit = 50): Promise<Media[]> {
  const res = await fetch(`/api/media?limit=${limit}`)
  if (!res.ok) throw new Error(`GET /api/media failed: ${res.status}`)
  return res.json()
}
