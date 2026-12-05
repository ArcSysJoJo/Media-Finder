import { apiFetch } from './client'
import type { Media, MediaType } from './media'

/** Thrown when the backend has no /api/recommendations endpoint yet (404). */
export class NotAvailableError extends Error {}

export async function getRecommendations(
  opts: { mediaType?: MediaType; limit?: number } = {},
): Promise<Media[]> {
  const params = new URLSearchParams({ limit: String(opts.limit ?? 30) })
  if (opts.mediaType) params.set('mediaType', opts.mediaType)
  const res = await apiFetch(`/api/recommendations?${params}`)
  if (res.status === 404)
    throw new NotAvailableError('Recommendations are not available yet.')
  if (!res.ok) throw new Error(`GET /api/recommendations failed: ${res.status}`)
  return res.json()
}
