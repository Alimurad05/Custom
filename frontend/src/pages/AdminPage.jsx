import { useState, useEffect, useCallback } from 'react'
import { api } from '../api/api'

const ROLES = ['EXPORTER', 'REVIEWER', 'CUSTOMS']

const EMPTY_FORM = { email: '', username: '', password: '', role: '' }

export default function AdminPage() {
  const [users, setUsers] = useState([])
  const [form, setForm] = useState(EMPTY_FORM)
  const [loading, setLoading] = useState(false)
  const [formError, setFormError] = useState(null)
  const [formSuccess, setFormSuccess] = useState(null)

  const loadUsers = useCallback(async () => {
    try {
      const data = await api.listUsers()
      setUsers(data)
    } catch (err) {
      console.error('Failed to load users', err)
    }
  }, [])

  useEffect(() => { loadUsers() }, [loadUsers])

  function handleChange(e) {
    setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }))
  }

  async function handleCreate(e) {
    e.preventDefault()
    if (!form.role) { setFormError('Please select a role'); return }
    try {
      setLoading(true)
      setFormError(null)
      setFormSuccess(null)
      await api.createAdminUser(form)
      setForm(EMPTY_FORM)
      setFormSuccess('User created successfully.')
      await loadUsers()
    } catch (err) {
      setFormError(err.message)
    } finally {
      setLoading(false)
    }
  }

  async function handleDelete(id, username) {
    if (!window.confirm(`Delete user "${username}"?`)) return
    try {
      await api.deleteAdminUser(id)
      await loadUsers()
    } catch (err) {
      alert(err.message)
    }
  }

  return (
    <div className="page">
      <h1 className="page-title">Admin Panel</h1>

      {/* ── Create User Form ── */}
      <div className="card" style={{ marginBottom: '2rem' }}>
        <h2 className="section-title">Create User</h2>

        {formError   && <div className="alert alert-error">{formError}</div>}
        {formSuccess && <div className="alert alert-success">{formSuccess}</div>}

        <form onSubmit={handleCreate} className="form">
          <div className="form-row">
            <div className="form-group">
              <label className="form-label">Email</label>
              <input
                className="form-input"
                type="email"
                name="email"
                value={form.email}
                onChange={handleChange}
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Username</label>
              <input
                className="form-input"
                name="username"
                value={form.username}
                onChange={handleChange}
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Password</label>
              <input
                className="form-input"
                type="password"
                name="password"
                value={form.password}
                onChange={handleChange}
                minLength={6}
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Role</label>
              <select
                className="form-input"
                name="role"
                value={form.role}
                onChange={handleChange}
                required
              >
                <option value="">Select role…</option>
                {ROLES.map((r) => (
                  <option key={r} value={r}>{r}</option>
                ))}
              </select>
            </div>
          </div>

          <button type="submit" className="btn btn-primary" disabled={loading}>
            {loading ? 'Creating…' : 'Create User'}
          </button>
        </form>
      </div>

      {/* ── Users Table ── */}
      <div className="card">
        <h2 className="section-title">All Users ({users.length})</h2>
        <table className="table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Email</th>
              <th>Username</th>
              <th>Role</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {users.length === 0 && (
              <tr><td colSpan={5} style={{ textAlign: 'center', color: 'var(--muted)' }}>No users found</td></tr>
            )}
            {users.map((u) => (
              <tr key={u.id}>
                <td>{u.id}</td>
                <td>{u.email ?? '—'}</td>
                <td>{u.username}</td>
                <td><span className={`role-badge badge-${u.role.toLowerCase()}`}>{u.role}</span></td>
                <td>
                  <button
                    className="btn btn-danger btn-sm"
                    onClick={() => handleDelete(u.id, u.username)}
                  >
                    Delete
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
