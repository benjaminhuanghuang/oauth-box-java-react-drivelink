import { useQueryClient } from '@tanstack/react-query'
import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { logout } from '@/api/auth'
import { Button } from '@/components/ui/button'
import { useCurrentUser } from '@/hooks/useCurrentUser'

export function AppLayout() {
  const { data: user } = useCurrentUser()
  const queryClient = useQueryClient()
  const navigate = useNavigate()

  async function handleLogout() {
    await logout()
    queryClient.setQueryData(['currentUser'], null)
    navigate('/login')
  }

  return (
    <div className="min-h-screen bg-background">
      <header className="border-b">
        <div className="mx-auto flex max-w-4xl items-center justify-between px-6 py-4">
          <span className="text-lg font-semibold">DriveLink</span>
          <nav className="flex items-center gap-4 text-sm">
            <NavLink
              to="/connections"
              className={({ isActive }) => (isActive ? 'font-medium' : 'text-muted-foreground')}
            >
              Connection
            </NavLink>
            <NavLink
              to="/files"
              className={({ isActive }) => (isActive ? 'font-medium' : 'text-muted-foreground')}
            >
              Files
            </NavLink>
            <span className="text-muted-foreground">{user?.email}</span>
            <Button variant="outline" size="sm" onClick={handleLogout}>
              Log out
            </Button>
          </nav>
        </div>
      </header>
      <main className="mx-auto max-w-4xl px-6 py-8">
        <Outlet />
      </main>
    </div>
  )
}
