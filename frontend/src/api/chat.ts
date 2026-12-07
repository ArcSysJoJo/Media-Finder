import { apiFetch } from './client'
import type { Media } from './media'

export type ChatResponse = {
  reply: string
  /** The SQL the assistant ran (several queries separated by blank lines), or null. */
  sql: string | null
  /** Media the assistant chose to show in the picks row (empty if none). */
  picks: Media[]
}

export async function sendChat(message: string): Promise<ChatResponse> {
  const res = await apiFetch('/api/chat', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ message }),
  })
  const data = await res.json().catch(() => null)
  // The backend sends a readable message in `reply` even for errors (400, 503).
  if (!res.ok) throw new Error(data?.reply ?? `Chat failed: ${res.status}`)
  return data
}

export type ChatMessage = {
  role: 'user' | 'assistant'
  text: string
  sql: string | null
  picks: Media[]
}

/** The conversation so far this login (the server keeps it until logout). */
export async function getChatHistory(): Promise<ChatMessage[]> {
  const res = await apiFetch('/api/chat')
  if (!res.ok) throw new Error(`GET /api/chat failed: ${res.status}`)
  return res.json()
}

/** Clears the conversation history the server keeps for this session. */
export async function clearChat(): Promise<void> {
  await apiFetch('/api/chat', { method: 'DELETE' })
}
