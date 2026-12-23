import { Navigate, Route, Routes } from 'react-router-dom'
import { AppLayout } from '@/components/layout/AppLayout'
import { RequireAuth } from '@/components/layout/RequireAuth'
import { ConnectionsPage } from '@/pages/ConnectionsPage'
import { FilesPage } from '@/pages/FilesPage'
import { LoginPage } from '@/pages/LoginPage'

function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route
        element={
          <RequireAuth>
            <AppLayout />
          </RequireAuth>
        }
      >
        <Route path="/connections" element={<ConnectionsPage />} />
        <Route path="/files" element={<FilesPage />} />
        <Route path="/" element={<Navigate to="/connections" replace />} />
      </Route>
    </Routes>
  )
}

export default App
