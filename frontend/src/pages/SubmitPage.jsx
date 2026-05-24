import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api } from '../api/api'
import StatusBadge from '../components/StatusBadge'

const EMPTY_FORM = {
  name: '',
  hsCode: '',
  originCountry: '',
  manufacturerName: '',
}

export default function SubmitPage() {
  const [form, setForm] = useState(EMPTY_FORM)
  const [submitting, setSubmitting] = useState(false)
  const [success, setSuccess] = useState(null)
  const [error, setError] = useState(null)
  const navigate = useNavigate()

  function handleChange(e) {
    setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }))
  }

  async function handleSubmit(e) {
    e.preventDefault()
    try {
      setSubmitting(true)
      setError(null)
      const result = await api.createRequest(form)
      setSuccess(result)
      setForm(EMPTY_FORM)
    } catch (err) {
      setError(err.message)
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="page page-narrow">
      <div className="page-header">
        <h1 className="page-title">New Certificate Request</h1>
      </div>

      {success && (
        <div className="alert alert-success">
          <strong>Request submitted!</strong> ID: <strong>#{success.id}</strong> — Status: <StatusBadge status={success.status} />
          <div className="alert-actions">
            <button className="btn btn-sm" onClick={() => navigate('/requests')}>View My Requests</button>
            <button className="btn btn-sm btn-ghost" onClick={() => setSuccess(null)}>Submit Another</button>
          </div>
        </div>
      )}

      {error && <div className="alert alert-error">{error}</div>}

      <div className="card">
        <form onSubmit={handleSubmit} className="form">
          <div className="form-group">
            <label className="form-label">Product Name</label>
            <input
              className="form-input"
              name="name"
              value={form.name}
              onChange={handleChange}
              required
            />
          </div>

          <div className="form-group">
            <label className="form-label">HS Code</label>
            <input
              className="form-input"
              name="hsCode"
              value={form.hsCode}
              onChange={handleChange}
              required
            />
          </div>

          <div className="form-group">
            <label className="form-label">Origin Country</label>
            <input
              className="form-input"
              name="originCountry"
              value={form.originCountry}
              onChange={handleChange}
              required
            />
          </div>

          <div className="form-group">
            <label className="form-label">Manufacturer Name</label>
            <input
              className="form-input"
              name="manufacturerName"
              value={form.manufacturerName}
              onChange={handleChange}
              required
            />
          </div>

          <button
            type="submit"
            className="btn btn-primary btn-full"
            disabled={submitting}
          >
            {submitting ? 'Submitting…' : 'Submit Request'}
          </button>
        </form>
      </div>
    </div>
  )
}
