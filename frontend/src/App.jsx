import { Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider } from './context/AuthContext'
import ProtectedRoute, { roleHome } from './components/ProtectedRoute'
import { useAuth } from './context/AuthContext'
import Navbar from './components/Navbar'
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'
import RequestsPage from './pages/RequestsPage'
import SubmitPage from './pages/SubmitPage'
import VerifyPage from './pages/VerifyPage'
import AdminPage from './pages/AdminPage'
import CustomsPage from './pages/CustomsPage'

function AppRoutes() {
  const { auth } = useAuth()

  return (
    <>
      {auth && <Navbar />}
      <main className={auth ? 'main-content' : ''}>
        <Routes>
          {/* Public auth routes */}
          <Route path="/login"    element={auth ? <Navigate to={roleHome(auth.role)} replace /> : <LoginPage />} />
          <Route path="/register" element={auth ? <Navigate to={roleHome(auth.role)} replace /> : <RegisterPage />} />

          {/* ADMIN routes */}
          <Route path="/admin" element={
            <ProtectedRoute roles={['ADMIN']}>
              <AdminPage />
            </ProtectedRoute>
          } />

          {/* EXPORTER routes */}
          <Route path="/submit" element={
            <ProtectedRoute roles={['EXPORTER']}>
              <SubmitPage />
            </ProtectedRoute>
          } />

          {/* EXPORTER + REVIEWER routes */}
          <Route path="/requests" element={
            <ProtectedRoute roles={['EXPORTER', 'REVIEWER']}>
              <RequestsPage />
            </ProtectedRoute>
          } />

          {/* CUSTOMS routes */}
          <Route path="/customs" element={
            <ProtectedRoute roles={['CUSTOMS']}>
              <CustomsPage />
            </ProtectedRoute>
          } />

          {/* CUSTOMS verify by code */}
          <Route path="/verify" element={
            <ProtectedRoute roles={['CUSTOMS']}>
              <VerifyPage />
            </ProtectedRoute>
          } />

          {/* Root redirect */}
          <Route path="/" element={
            auth
              ? <Navigate to={roleHome(auth.role)} replace />
              : <Navigate to="/login" replace />
          } />

          {/* Catch-all */}
          <Route path="*" element={
            auth
              ? <Navigate to={roleHome(auth.role)} replace />
              : <Navigate to="/login" replace />
          } />
        </Routes>
      </main>
    </>
  )
}

export default function App() {
  return (
    <AuthProvider>
      <div className="app">
        <AppRoutes />
      </div>
    </AuthProvider>
  )
}
