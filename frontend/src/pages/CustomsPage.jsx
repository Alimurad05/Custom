import { useState, useEffect } from 'react'
import { api } from '../api/api'

export default function CustomsPage() {
  const [certificates, setCertificates] = useState([])
  const [selected, setSelected]         = useState(null)
  const [loading, setLoading]           = useState(true)
  const [error, setError]               = useState(null)
  const [verifying, setVerifying]       = useState(false)

  useEffect(() => { loadCertificates() }, [])

  async function loadCertificates() {
    try {
      setLoading(true)
      setError(null)
      const data = await api.listCustomsCertificates()
      setCertificates(data)
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  async function openDetails(id) {
    try {
      setError(null)
      const data = await api.getCustomsCertificate(id)
      setSelected(data)
    } catch (err) {
      setError(err.message)
    }
  }

  async function handleVerify(id) {
    try {
      setVerifying(true)
      setError(null)
      const updated = await api.verifyCustomsCertificate(id)
      setSelected(updated)
      setCertificates(prev => prev.map(c => c.id === id ? updated : c))
    } catch (err) {
      setError(err.message)
    } finally {
      setVerifying(false)
    }
  }

  if (loading) {
    return <div className="page-center"><div className="spinner" /></div>
  }

  return (
    <div className="page">
      <div className="page-header">
        <h1 className="page-title">Certificates</h1>
        <span className="page-count">{certificates.length}</span>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      {certificates.length === 0 ? (
        <div className="empty-state">No certificates found.</div>
      ) : (
        <div className="table-wrapper">
          <table className="table">
            <thead>
              <tr>
                <th>Certificate #</th>
                <th>Exporter</th>
                <th>Product</th>
                <th>Issue Date</th>
                <th>Status</th>
                <th>Customs</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {certificates.map(cert => (
                <tr key={cert.id}>
                  <td className="cert-mono">{cert.certificateNumber}</td>
                  <td>{cert.exporterUsername}</td>
                  <td>{cert.products?.[0]?.productName || '—'}</td>
                  <td className="td-date">{new Date(cert.issueDate).toLocaleDateString()}</td>
                  <td><span className="badge badge-approved">{cert.status}</span></td>
                  <td>
                    {cert.verified
                      ? <span className="badge badge-verified">Verified</span>
                      : <span className="badge badge-pending">Pending</span>
                    }
                  </td>
                  <td>
                    <button className="btn btn-ghost btn-sm" onClick={() => openDetails(cert.id)}>
                      View Details
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Detail Modal */}
      {selected && (
        <div className="modal-overlay" onClick={() => setSelected(null)}>
          <div className="modal customs-modal" onClick={e => e.stopPropagation()}>
            <div className="modal-header">
              <h2>Certificate Details</h2>
              <button className="modal-close" onClick={() => setSelected(null)}>&times;</button>
            </div>
            <div className="modal-body">
              <div className="cert-number">
                <span className="cert-number-label">Certificate Number</span>
                <span className="cert-number-value">{selected.certificateNumber}</span>
              </div>

              <div className="cert-details">
                <div className="cert-row">
                  <span className="cert-label">Status</span>
                  <span className="cert-value">{selected.status}</span>
                </div>
                <div className="cert-row">
                  <span className="cert-label">Issue Date</span>
                  <span className="cert-value">{new Date(selected.issueDate).toLocaleString()}</span>
                </div>
                <div className="cert-row">
                  <span className="cert-label">Exporter</span>
                  <span className="cert-value">{selected.exporterUsername}</span>
                </div>
                <div className="cert-row">
                  <span className="cert-label">Issued By</span>
                  <span className="cert-value">{selected.issuedByUsername}</span>
                </div>
                <div className="cert-row">
                  <span className="cert-label">Customs Verified</span>
                  <span className="cert-value">
                    {selected.verified ? 'Yes' : 'No'}
                  </span>
                </div>
                {selected.verified && selected.verifiedByUsername && (
                  <>
                    <div className="cert-row">
                      <span className="cert-label">Verified By</span>
                      <span className="cert-value">{selected.verifiedByUsername}</span>
                    </div>
                    <div className="cert-row">
                      <span className="cert-label">Verified At</span>
                      <span className="cert-value">{new Date(selected.verifiedAt).toLocaleString()}</span>
                    </div>
                  </>
                )}
              </div>

              {/* Products */}
              {selected.products && selected.products.length > 0 && (
                <>
                  <h3 className="section-title">Products</h3>
                  {selected.products.map((p, i) => (
                    <div key={i} className="customs-product-card">
                      <div className="cert-row">
                        <span className="cert-label">Product Name</span>
                        <span className="cert-value">{p.productName}</span>
                      </div>
                      <div className="cert-row">
                        <span className="cert-label">HS Code</span>
                        <span className="cert-value">{p.hsCode}</span>
                      </div>
                      <div className="cert-row">
                        <span className="cert-label">Origin Country</span>
                        <span className="cert-value">{p.originCountry}</span>
                      </div>
                      <div className="cert-row">
                        <span className="cert-label">Manufacturer</span>
                        <span className="cert-value">{p.manufacturerName}</span>
                      </div>
                    </div>
                  ))}
                </>
              )}

              {/* QR Code */}
              <div className="cert-qr">
                <p className="qr-label">QR Code</p>
                <img
                  src={api.qrCodeUrl(selected.certificateNumber)}
                  alt="QR Code"
                  className="qr-image"
                />
              </div>

              {/* Verify Button */}
              {!selected.verified && (
                <button
                  className="btn btn-primary btn-full"
                  onClick={() => handleVerify(selected.id)}
                  disabled={verifying}
                >
                  {verifying ? 'Verifying...' : 'Verify Certificate'}
                </button>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
