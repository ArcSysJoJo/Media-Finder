export interface User {
  userId: number
  firstName: string
  lastName: string
}

export async function login(username: string, password: string): Promise<User> {
  const res = await fetch('/api/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, password }),
  })
  const data = await res.json().catch(() => ({}))
  if (!res.ok) throw new Error(data.error ?? `Login failed (${res.status})`)
  return data as User
}

/** Asks the server who is logged in. Returns null when there is no session (401). */
export async function getMe(): Promise<User | null> {
  const res = await fetch('/api/me')
  if (res.status === 401) return null
  if (!res.ok) throw new Error(`GET /api/me failed (${res.status})`)
  return res.json()
}

export async function logout(): Promise<void> {
  await fetch('/api/logout', { method: 'POST' })
}

export interface RegisterRequest {
  username: string
  password: string
  passwordRepeat: string
  firstName: string
  lastName: string
}

export async function register(req: RegisterRequest): Promise<void> {
  const res = await fetch('/api/register', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(req),
  })
  if (!res.ok) {
    const data = await res.json().catch(() => ({}))
    throw new Error(data.error ?? `Registration failed (${res.status})`)
  }
}

/** Updates the logged in user's name. Leave password empty to keep the current one. */
export async function updateProfile(
  firstName: string,
  lastName: string,
  currentPassword: string,
  password: string,
): Promise<User> {
  const res = await fetch('/api/profile', {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ firstName, lastName, currentPassword, password }),
  })
  const data = await res.json().catch(() => ({}))
  if (!res.ok) throw new Error(data.error ?? `Update failed (${res.status})`)
  return data as User
}
