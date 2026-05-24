import { api } from '../api/api'

export default function CertificateModal({ cert, onClose }) {
  if (!cert) return null

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h2>Certificate Issued</h2>
          <button className="modal-close" onClick={onClose}>✕</button>
        </div>
        <div className="modal-body">
          <div className="cert-number">
            <span className="cert-number-label">Certificate Number</span>
            <span className="cert-number-value">{cert.certificateNumber}</span>
          </div>
          <div className="cert-details">
            <div className="cert-row">
              <span className="cert-label">Verification Code</span>
              <span className="cert-value cert-hash">{cert.verificationCode}</span>
            </div>
            <div className="cert-row">
              <span className="cert-label">Product</span>
              <span className="cert-value">{cert.productName}</span>
            </div>
            <div className="cert-row">
              <span className="cert-label">Origin Country</span>
              <span className="cert-value">{cert.originCountry}</span>
            </div>
            <div className="cert-row">
              <span className="cert-label">Issued At</span>
              <span className="cert-value">{new Date(cert.issuedAt).toLocaleString()}</span>
            </div>
            {cert.expiresAt && (
              <div className="cert-row">
                <span className="cert-label">Expires At</span>
                <span className="cert-value">{new Date(cert.expiresAt).toLocaleString()}</span>
              </div>
            )}
            <div className="cert-row">
              <span className="cert-label">SHA-256 Hash</span>
              <span className="cert-value cert-hash">{cert.hash}</span>
            </div>
          </div>
          <div className="cert-qr">
            <p className="qr-label">QR Code (scan to verify)</p>
            <img
              src={api.qrCodeUrl(cert.certificateNumber)}
              alt="QR Code"
              className="qr-image"
            />
          </div>
        </div>
      </div>
    </div>
  )
}
