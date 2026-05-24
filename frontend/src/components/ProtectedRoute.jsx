import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

/**
 * Wraps a route element with authentication and optional role checks.
 * @param {string[]} roles  - allowed roles; if omitted any authenticated user may access
 */
export default function ProtectedRoute({ children, roles }) {
  const { auth } = useAuth()
  const location = useLocation()

  if (!auth) {
    return <Navigate to="/login" state={{ from: location }} replace />
  }

  if (roles && !roles.includes(auth.role)) {
    // Authenticated but wrong role — redirect to their home
    return <Navigate to={roleHome(auth.role)} replace />
  }

  return children
}

export function roleHome(role) {
  switch (role) {
    case 'ADMIN':    return '/admin'
    case 'EXPORTER': return '/submit'
    case 'REVIEWER': return '/requests'
    case 'CUSTOMS':  return '/customs'
    default:         return '/login'
  }
}
