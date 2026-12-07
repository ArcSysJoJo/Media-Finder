import { useEffect, useRef, useState, type FormEvent } from 'react'
import {
  clearChat,
  getChatHistory,
  sendChat,
  type ChatMessage,
} from '../api/chat'
import type { Media } from '../api/media'

const SUGGESTIONS = [
  'What should I watch next?',
  'Something like my favorites but scary',
  'Short movies from the 90s',
  'The opposite of my taste',
]

/** The picks from the newest assistant answer that had any. */
function latestPicks(messages: ChatMessage[]): Media[] {
  for (let i = messages.length - 1; i >= 0; i--) {
    if (messages[i].picks.length > 0) return messages[i].picks
  }
  return []
}

/** onPicks is called with the assistant's latest picks, for the row on the page. */
export default function ChatPanel({
  onPicks,
}: {
  onPicks: (picks: Media[]) => void
}) {
  const [messages, setMessages] = useState<ChatMessage[]>([])
  const [loaded, setLoaded] = useState(false)
  const [input, setInput] = useState('')
  const [sending, setSending] = useState(false)
  const bottomRef = useRef<HTMLDivElement>(null)

  // The server keeps the conversation until logout, so show it again when the panel opens.
  useEffect(() => {
    getChatHistory()
      .then((history) => {
        setMessages(history)
        onPicks(latestPicks(history))
      })
      .catch(() => setMessages([]))
      .finally(() => setLoaded(true))
  }, [onPicks])

  // Keep the newest message in view.
  useEffect(() => {
    bottomRef.current?.scrollIntoView({ block: 'nearest' })
  }, [messages, sending])

  async function send(text: string) {
    const message = text.trim()
    if (!message || sending) return

    setMessages((prev) => [
      ...prev,
      { role: 'user', text: message, sql: null, picks: [] },
    ])
    setInput('')
    setSending(true)
    try {
      const res = await sendChat(message)
      setMessages((prev) => [
        ...prev,
        { role: 'assistant', text: res.reply, sql: res.sql, picks: res.picks },
      ])
      if (res.picks.length > 0) onPicks(res.picks)
    } catch (err) {
      const text = err instanceof Error ? err.message : 'Something went wrong.'
      setMessages((prev) => [
        ...prev,
        { role: 'assistant', text, sql: null, picks: [] },
      ])
    } finally {
      setSending(false)
    }
  }

  function handleSubmit(e: FormEvent) {
    e.preventDefault()
    send(input)
  }

  async function handleNewChat() {
    await clearChat()
    setMessages([])
    onPicks([])
  }

  return (
    <section className="flex h-[36rem] flex-col rounded border border-gray-200">
      <div className="flex items-center justify-between border-b border-gray-200 px-4 py-2">
        <h2 className="font-semibold">Ask the assistant</h2>
        <button
          type="button"
          onClick={handleNewChat}
          disabled={sending || messages.length === 0}
          className="text-sm text-blue-600 hover:underline disabled:text-gray-400 disabled:no-underline"
        >
          New chat
        </button>
      </div>

      <div className="flex-1 space-y-3 overflow-y-auto p-4">
        {loaded && messages.length === 0 && (
          <div className="space-y-2">
            <p className="text-sm text-gray-600">
              Ask for something specific, or try one of these:
            </p>
            {SUGGESTIONS.map((s) => (
              <button
                key={s}
                type="button"
                onClick={() => send(s)}
                className="block w-full rounded border border-gray-200 px-3 py-2 text-left text-sm hover:bg-gray-50"
              >
                {s}
              </button>
            ))}
          </div>
        )}

        {messages.map((m, i) =>
          m.role === 'user' ? (
            <div key={i} className="flex justify-end">
              <p className="max-w-[85%] rounded bg-blue-600 px-3 py-2 text-sm whitespace-pre-wrap text-white">
                {m.text}
              </p>
            </div>
          ) : (
            <div key={i} className="max-w-[85%] space-y-1">
              <p className="rounded bg-gray-100 px-3 py-2 text-sm whitespace-pre-wrap">
                {m.text}
              </p>
              {m.sql && (
                <details className="text-xs text-gray-500">
                  <summary className="cursor-pointer">Queries used</summary>
                  <pre className="mt-1 overflow-x-auto rounded bg-gray-50 p-2 whitespace-pre-wrap">
                    {m.sql}
                  </pre>
                </details>
              )}
            </div>
          ),
        )}

        {sending && (
          <p className="text-sm text-gray-500">
            Searching... this can take up to a minute.
          </p>
        )}
        <div ref={bottomRef} />
      </div>

      <form
        onSubmit={handleSubmit}
        className="flex gap-2 border-t border-gray-200 p-3"
      >
        <input
          value={input}
          onChange={(e) => setInput(e.target.value)}
          placeholder="Ask about movies, shows, or music"
          disabled={sending}
          className="flex-1 rounded border border-gray-300 px-3 py-2 text-sm focus:border-blue-600 focus:outline-none disabled:bg-gray-50"
        />
        <button
          type="submit"
          disabled={sending || !input.trim()}
          className="rounded bg-blue-600 px-4 py-2 text-sm font-medium text-white hover:bg-blue-700 disabled:bg-gray-300"
        >
          Send
        </button>
      </form>
    </section>
  )
}
