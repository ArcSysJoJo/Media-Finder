import { apiFetch } from './client'
import type { Media } from './media'

export async function getFavorites(): Promise<Media[]> {
  const res = await apiFetch('/api/favorites')
  if (!res.ok) throw new Error(`GET /api/favorites failed: ${res.status}`)
  return res.json()
}
