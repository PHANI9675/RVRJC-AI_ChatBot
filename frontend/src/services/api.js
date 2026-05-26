// Vite dev server proxies /api → http://localhost:8080
const API_BASE = '/api/chat'

export async function sendMessage(sessionId, message) {
  const res = await fetch(API_BASE, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ sessionId, message }),
  })
  if (!res.ok) throw new Error(`HTTP ${res.status}`)
  return res.json()
}

export async function loadHistory(sessionId) {
  const res = await fetch(`${API_BASE}/history/${sessionId}`)
  if (!res.ok) throw new Error(`HTTP ${res.status}`)
  return res.json()
}

export async function clearSession(sessionId) {
  await fetch(`${API_BASE}/session/${sessionId}`, { method: 'DELETE' })
}
