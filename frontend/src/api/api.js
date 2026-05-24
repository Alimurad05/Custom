const BASE = ''

function getToken() {
  try {
    const raw = localStorage.getItem('auth')
    return raw ? JSON.parse(raw).token : null
  } catch {
    return null
  }
}

async function request(url, options = {}) {
  const token = getToken()
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) }
  if (token) headers['Authorization'] = `Bearer ${token}`

  const res = await fetch(BASE + url, { ...options, headers })

  if (res.status === 401) {
    localStorage.removeItem('auth')
    window.location.href = '/login'
    throw new Error('Session expired. Please log in again.')
  }

  if (res.status === 403) {
    throw new Error('You do not have permission to perform this action.')
  }

  if (!res.ok) {
    const err = await res.json().catch(() => ({ error: 'Request failed' }))
    throw new Error(err.error || JSON.stringify(err.errors) || 'Request failed')
  }

  if (res.status === 204) return null
  return res.json()
}

export const api = {
  // ── Auth ──────────────────────────────────────────────────────────────────
  register: (data) =>
    request('/auth/register', { method: 'POST', body: JSON.stringify(data) }),

  login: (data) =>
    request('/auth/login', { method: 'POST', body: JSON.stringify(data) }),

  // ── Certificate Requests ──────────────────────────────────────────────────
  createRequest: (data) =>
    request('/requests', { method: 'POST', body: JSON.stringify(data) }),

  getRequests: () =>
    request('/requests'),

  approveRequest: (id) =>
    request(`/requests/${id}/approve`, { method: 'POST' }),

  rejectRequest: (id, reason) =>
    request(`/requests/${id}/reject`, { method: 'POST', body: JSON.stringify({ reason }) }),

  deleteRequest: (id) =>
    request(`/requests/${id}`, { method: 'DELETE' }),

  deleteAllRequests: () =>
    request('/requests', { method: 'DELETE' }),

  // ── Admin ─────────────────────────────────────────────────────────────────
  listUsers: () =>
    request('/admin/users'),

  createAdminUser: (data) =>
    request('/admin/users', { method: 'POST', body: JSON.stringify(data) }),

  deleteAdminUser: (id) =>
    request(`/admin/users/${id}`, { method: 'DELETE' }),

  // ── Certificates ─────────────────────────────────────────────────────────
  verifyCertificate: (code) =>
    request(`/certificates/verify/${code}`),

  qrCodeUrl: (certificateNumber) =>
    `/certificates/${certificateNumber}/qr`,

  // ── Customs ──────────────────────────────────────────────────────────────
  listCustomsCertificates: () =>
    request('/customs/certificates'),

  getCustomsCertificate: (id) =>
    request(`/customs/certificates/${id}`),

  verifyCustomsCertificate: (id) =>
    request(`/customs/certificates/${id}/verify`, { method: 'POST' }),
}
