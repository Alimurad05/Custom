import { useState, useEffect } from 'react'
import { api } from '../api/api'
import { useAuth } from '../context/AuthContext'
import StatusBadge from '../components/StatusBadge'
import CertificateModal from '../components/CertificateModal'

export default function RequestsPage() {
  const { auth } = useAuth()
  const isReviewer = auth?.role === 'REVIEWER'

  const [requests, setRequests]   = useState([])
  const [loading, setLoading]     = useState(true)
  const [error, setError]         = useState(null)
  const [approvingId, setApprovingId] = useState(null)
  const [rejectingId, setRejectingId] = useState(null)
  const [deletingId, setDeletingId]   = useState(null)
  const [deletingAll, setDeletingAll] = useState(false)
  const [issuedCert, setIssuedCert]   = useState(null)
  const [rejectModal, setRejectModal] = useState(null)  // { id }
  const [rejectReason, setRejectReason] = useState('')

  useEffect(() => { loadRequests() }, [])

  async function loadRequests() {
    try {
      setLoading(true)
      setError(null)
      setRequests(await api.getRequests())
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  async function handleApprove(id) {
    try {
      setApprovingId(id)
      const cert = await api.approveRequest(id)
      setIssuedCert(cert)
      await loadRequests()
    } catch (err) {
      alert(err.message)
    } finally {
      setApprovingId(null)
    }
  }

  function openRejectModal(id) {
    setRejectModal({ id })
    setRejectReason('')
  }

  async function handleRejectConfirm() {
    if (!rejectReason.trim()) { alert('Please enter a rejection reason.'); return }
    try {
      setRejectingId(rejectModal.id)
      await api.rejectRequest(rejectModal.id, rejectReason.trim())
      setRejectModal(null)
      await loadRequests()
    } catch (err) {
      alert(err.message)
    } finally {
      setRejectingId(null)
    }
  }

  async function handleDelete(id) {
    if (!window.confirm('Delete this request? This action cannot be undone.')) return
    try {
      setDeletingId(id)
      await api.deleteRequest(id)
      await loadRequests()
    } catch (err) {
      alert(err.message)
    } finally {
      setDeletingId(null)
    }
  }

  async function handleDeleteAll() {
    if (!window.confirm(`Delete ALL ${requests.length} requests and their certificates? This cannot be undone.`)) return
    try {
      setDeletingAll(true)
      await api.deleteAllRequests()
      await loadRequests()
    } catch (err) {
      alert(err.message)
    } finally {
      setDeletingAll(false)
    }
  }

  const isBusy = (id) => approvingId === id || rejectingId === id || deletingId === id

  if (loading) return <div className="page-center"><div className="spinner" /></div>
  if (error)   return <div className="page-center"><div className="alert alert-error">{error}</div></div>

  const pageTitle = isReviewer ? 'Pending Requests' : 'My Requests'

  return (
    <div className="page">
      <div className="page-header">
        <h1 className="page-title">{pageTitle}</h1>
        <span className="page-count">{requests.length} {isReviewer ? 'pending' : 'total'}</span>
        {isReviewer && requests.length > 0 && (
          <button
            className="btn btn-delete btn-sm btn-delete-all"
            onClick={handleDeleteAll}
            disabled={deletingAll}
          >
            {deletingAll ? 'Deleting…' : 'Delete All'}
          </button>
        )}
      </div>

      {requests.length === 0 ? (
        <div className="empty-state">
          <p>{isReviewer ? 'No pending requests.' : 'You have no requests yet.'}</p>
        </div>
      ) : (
        <div className="table-wrapper">
          <table className="table">
            <thead>
              <tr>
                <th>#</th>
                <th>Product</th>
                <th>HS Code</th>
                <th>Origin Country</th>
                <th>Manufacturer</th>
                {isReviewer && <th>Exporter</th>}
                <th>Status</th>
                {!isReviewer && <th>Rejection Reason</th>}
                <th>Created At</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {requests.map((req) => (
                <tr key={req.id}>
                  <td className="td-id">{req.id}</td>
                  <td className="td-bold">{req.productName}</td>
                  <td>{req.hsCode}</td>
                  <td>{req.originCountry}</td>
                  <td>{req.manufacturerName}</td>
                  {isReviewer && <td>{req.exporterUsername}</td>}
                  <td><StatusBadge status={req.status} /></td>
                  {!isReviewer && (
                    <td className="td-reason">
                      {req.rejectionReason ? (
                        <span className="rejection-reason">{req.rejectionReason}</span>
                      ) : '—'}
                    </td>
                  )}
                  <td className="td-date">{new Date(req.createdAt).toLocaleString()}</td>
                  <td className="td-actions">
                    {/* REVIEWER actions */}
                    {isReviewer && req.status === 'PENDING' && (
                      <>
                        <button
                          className="btn btn-approve btn-sm"
                          onClick={() => handleApprove(req.id)}
                          disabled={isBusy(req.id)}
                        >
                          {approvingId === req.id ? 'Approving…' : 'Approve'}
                        </button>
                        <button
                          className="btn btn-reject btn-sm"
                          onClick={() => openRejectModal(req.id)}
                          disabled={isBusy(req.id)}
                        >
                          Reject
                        </button>
                      </>
                    )}

                    {/* EXPORTER actions */}
                    {!isReviewer && (req.status === 'PENDING' || req.status === 'REJECTED') && (
                      <button
                        className="btn btn-delete btn-sm"
                        onClick={() => handleDelete(req.id)}
                        disabled={isBusy(req.id)}
                      >
                        {deletingId === req.id ? 'Deleting…' : 'Delete'}
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Reject reason modal */}
      {rejectModal && (
        <div className="modal-overlay" onClick={() => setRejectModal(null)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>Reject Request #{rejectModal.id}</h2>
              <button className="modal-close" onClick={() => setRejectModal(null)}>✕</button>
            </div>
            <div className="modal-body">
              <div className="form-group">
                <label className="form-label">Rejection Reason</label>
                <textarea
                  className="form-input form-textarea"
                  value={rejectReason}
                  onChange={(e) => setRejectReason(e.target.value)}
                  placeholder="Explain why this request is being rejected…"
                  rows={4}
                  autoFocus
                />
              </div>
              <div className="modal-actions">
                <button className="btn btn-ghost" onClick={() => setRejectModal(null)}>Cancel</button>
                <button
                  className="btn btn-reject"
                  onClick={handleRejectConfirm}
                  disabled={rejectingId === rejectModal.id}
                >
                  {rejectingId === rejectModal.id ? 'Rejecting…' : 'Confirm Reject'}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      <CertificateModal cert={issuedCert} onClose={() => setIssuedCert(null)} />
    </div>
  )
}
