import { useState } from 'react'
import { api } from '../api/api'

const STATUS_CONFIG = {
  VALID:     { icon: '✓', cls: 'verify-valid',    title: 'Certificate is Valid' },
  INVALID:   { icon: '✗', cls: 'verify-invalid',  title: 'Certificate Not Found' },
  TAMPERED:  { icon: '⚠', cls: 'verify-tampered', title: 'Certificate Tampered' },
}

export default function VerifyPage() {
  const [code, setCode]       = useState('')
  const [result, setResult]   = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError]     = useState(null)

  async function handleVerify(e) {
    e.preventDefault()
    const trimmed = code.trim()
    if (!trimmed) return
    try {
      setLoading(true)
      setError(null)
      setResult(null)
      const data = await api.verifyCertificate(trimmed)
      setResult(data)
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  const cfg = result ? STATUS_CONFIG[result.status] : null

  return (
    <div className="page page-narrow">
      <div className="page-header">
        <h1 className="page-title">Verify Certificate</h1>
        <p className="page-subtitle">Enter a certificate number or verification code</p>
      </div>

      <div className="card">
        <form onSubmit={handleVerify} className="verify-form">
          <input
            className="form-input form-input-large"
            value={code}
            onChange={(e) => setCode(e.target.value)}
            placeholder="AZ-2026-XXXXX or verification code"
            required
          />
          <button type="submit" className="btn btn-primary" disabled={loading}>
            {loading ? 'Checking…' : 'Verify'}
          </button>
        </form>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      {result && cfg && (
        <div className={`verify-result ${cfg.cls}`}>
          <div className="verify-icon">{cfg.icon}</div>
          <div className="verify-info">
            <h2 className="verify-title">{cfg.title}</h2>

            {result.status === 'VALID' && (
              <>
                <div className="cert-details">
                  <div className="cert-row">
                    <span className="cert-label">Certificate #</span>
                    <span className="cert-value cert-mono">{result.certificateNumber}</span>
                  </div>
                  <div className="cert-row">
                    <span className="cert-label">Product</span>
                    <span className="cert-value">{result.productName}</span>
                  </div>
                  <div className="cert-row">
                    <span className="cert-label">HS Code</span>
                    <span className="cert-value">{result.hsCode}</span>
                  </div>
                  <div className="cert-row">
                    <span className="cert-label">Origin Country</span>
                    <span className="cert-value">{result.originCountry}</span>
                  </div>
                  <div className="cert-row">
                    <span className="cert-label">Manufacturer</span>
                    <span className="cert-value">{result.manufacturerName}</span>
                  </div>
                  <div className="cert-row">
                    <span className="cert-label">Exporter</span>
                    <span className="cert-value">{result.exporterUsername}</span>
                  </div>
                  <div className="cert-row">
                    <span className="cert-label">Issued By</span>
                    <span className="cert-value">{result.issuedByUsername}</span>
                  </div>
                  <div className="cert-row">
                    <span className="cert-label">Issued At</span>
                    <span className="cert-value">{new Date(result.issuedAt).toLocaleString()}</span>
                  </div>
                  {result.expiresAt && (
                    <div className="cert-row">
                      <span className="cert-label">Expires At</span>
                      <span className="cert-value">{new Date(result.expiresAt).toLocaleString()}</span>
                    </div>
                  )}
                </div>
                <div className="cert-qr">
                  <p className="qr-label">QR Code</p>
                  <img
                    src={api.qrCodeUrl(result.certificateNumber)}
                    alt="QR Code"
                    className="qr-image"
                  />
                </div>
              </>
            )}

            {result.status === 'INVALID' && (
              <p className="verify-desc">No certificate exists with this number or code.</p>
            )}

            {result.status === 'TAMPERED' && (
              <>
                <p className="verify-desc">
                  The certificate data does not match its stored fingerprint.
                  This certificate may have been altered.
                </p>
                {result.certificateNumber && (
                  <div className="cert-details">
                    <div className="cert-row">
                      <span className="cert-label">Certificate #</span>
                      <span className="cert-value cert-mono">{result.certificateNumber}</span>
                    </div>
                  </div>
                )}
              </>
            )}
          </div>
        </div>
      )}
    </div>
  )
}
