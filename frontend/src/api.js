const BASE = (import.meta.env?.VITE_API_URL || '').trim().replace(/\/+$/, '');

export function getSession() {
  try { return JSON.parse(localStorage.getItem('session')); } catch { return null; }
}

export async function api(path, { method = 'GET', body, auth = true } = {}) {
  const session = getSession();
  const res = await fetch(`${BASE}/api/v1${path}`, {
    method,
    headers: {
      'Content-Type': 'application/json',
      ...(auth && session ? { Authorization: `Bearer ${session.token}` } : {}),
    },
    body: body ? JSON.stringify(body) : undefined,
  });
  if (res.status === 204) return null;
  const data = await res.json().catch(() => null);
  if (!res.ok) {
    if (res.status === 401 && auth && session) {
      localStorage.removeItem('session'); // token expired or invalid
      window.location.href = '/login';
    }
    throw new Error(data?.detail || data?.title || `Request failed (${res.status})`);
  }
  return data;
}
