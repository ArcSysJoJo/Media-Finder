export const UNAUTHORIZED_EVENT = 'auth:unauthorized'

/** fetch wrapper: a 401 from any API call means the session is gone, so tell the app to log out. */
export async function apiFetch(
  input: string,
  init?: RequestInit,
): Promise<Response> {
  const res = await fetch(input, init)
  if (res.status === 401) window.dispatchEvent(new Event(UNAUTHORIZED_EVENT))
  return res
}
