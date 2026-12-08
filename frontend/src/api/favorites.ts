import { apiFetch } from './client'
import type { Media } from './media'

export async function getFavorites(): Promise<Media[]> {
  const res = await apiFetch('/api/favorites')
  if (!res.ok) throw new Error(`GET /api/favorites failed: ${res.status}`)
  return res.json()
}

export async function addFavorite(mediaId: number): Promise<void> {
  const res = await apiFetch(`/api/favorites/${mediaId}`, { method: 'POST' })
  if (!res.ok)
    throw new Error(`POST /api/favorites/${mediaId} failed: ${res.status}`)
}

export async function removeFavorite(mediaId: number): Promise<void> {
  const res = await apiFetch(`/api/favorites/${mediaId}`, { method: 'DELETE' })
  if (!res.ok)
    throw new Error(`DELETE /api/favorites/${mediaId} failed: ${res.status}`)
}
