import { NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

const ROLE_BADGE = {
  ADMIN:    { label: 'Admin',     cls: 'badge-admin'    },
  EXPORTER: { label: 'Exporter',  cls: 'badge-exporter' },
  REVIEWER: { label: 'Reviewer',  cls: 'badge-reviewer' },
  CUSTOMS:  { label: 'Customs',   cls: 'badge-customs'  },
}

export default function Navbar() {
  const { auth, logout } = useAuth()
  const navigate = useNavigate()

  function handleLogout() {
    logout()
    navigate('/login', { replace: true })
  }

  const badge = auth ? ROLE_BADGE[auth.role] : null

  return (
    <nav className="navbar">
      <div className="navbar-brand">
        <span className="navbar-logo">🏛</span>
        <span className="navbar-title">Certificate of Origin</span>
      </div>

      <div className="navbar-links">
        {/* ADMIN links */}
        {auth?.role === 'ADMIN' && (
          <NavLink to="/admin" className={navCls}>Admin Panel</NavLink>
        )}

        {/* EXPORTER links */}
        {auth?.role === 'EXPORTER' && (
          <>
            <NavLink to="/submit"   className={navCls}>New Request</NavLink>
            <NavLink to="/requests" className={navCls}>My Requests</NavLink>
          </>
        )}

        {/* REVIEWER links */}
        {auth?.role === 'REVIEWER' && (
          <NavLink to="/requests" className={navCls}>Pending Requests</NavLink>
        )}

        {/* CUSTOMS links */}
        {auth?.role === 'CUSTOMS' && (
          <>
            <NavLink to="/customs" className={navCls}>Certificates</NavLink>
            <NavLink to="/verify"  className={navCls}>Verify</NavLink>
          </>
        )}
      </div>

      {auth && (
        <div className="navbar-user">
          <span className="navbar-username">{auth.username}</span>
          {badge && <span className={`role-badge ${badge.cls}`}>{badge.label}</span>}
          <button className="btn btn-logout" onClick={handleLogout}>Logout</button>
        </div>
      )}
    </nav>
  )
}

function navCls({ isActive }) {
  return isActive ? 'nav-link active' : 'nav-link'
}
