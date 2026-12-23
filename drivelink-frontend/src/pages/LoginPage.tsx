import { useMutation, useQueryClient } from '@tanstack/react-query'
import { type ChangeEvent, type FormEvent, useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import { login, register } from '@/api/auth'
import { ApiError } from '@/api/client'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { useCurrentUser } from '@/hooks/useCurrentUser'

export function LoginPage() {
  const { data: user } = useCurrentUser()
  const [mode, setMode] = useState<'login' | 'register'>('login')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const navigate = useNavigate()
  const queryClient = useQueryClient()

  const loginMutation = useMutation({
    mutationFn: login,
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ['currentUser'] })
      navigate('/connections')
    },
  })

  const registerMutation = useMutation({
    mutationFn: register,
    onSuccess: () => loginMutation.mutate({ email, password }),
  })

  if (user) {
    return <Navigate to="/connections" replace />
  }

  const activeMutation = mode === 'login' ? loginMutation : registerMutation
  const error = activeMutation.error

  function handleSubmit(event: FormEvent) {
    event.preventDefault()
    if (mode === 'login') {
      loginMutation.mutate({ email, password })
    } else {
      registerMutation.mutate({ email, password })
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-background">
      <Card className="w-full max-w-sm">
        <CardHeader>
          <CardTitle>{mode === 'login' ? 'Log in to DriveLink' : 'Create an account'}</CardTitle>
          <CardDescription>Connect your Box account once signed in.</CardDescription>
        </CardHeader>
        <CardContent>
          <form className="flex flex-col gap-4" onSubmit={handleSubmit}>
            <div className="flex flex-col gap-2">
              <Label htmlFor="email">Email</Label>
              <Input
                id="email"
                type="email"
                required
                value={email}
                onChange={(event: ChangeEvent<HTMLInputElement>) => setEmail(event.target.value)}
              />
            </div>
            <div className="flex flex-col gap-2">
              <Label htmlFor="password">Password</Label>
              <Input
                id="password"
                type="password"
                required
                minLength={8}
                value={password}
                onChange={(event: ChangeEvent<HTMLInputElement>) => setPassword(event.target.value)}
              />
            </div>
            {error && (
              <p className="text-sm text-destructive">
                {error instanceof ApiError ? error.message : 'Something went wrong'}
              </p>
            )}
            <Button type="submit" disabled={activeMutation.isPending}>
              {mode === 'login' ? 'Log in' : 'Register'}
            </Button>
            <button
              type="button"
              className="text-sm text-muted-foreground underline"
              onClick={() => setMode(mode === 'login' ? 'register' : 'login')}
            >
              {mode === 'login' ? 'Need an account? Register' : 'Have an account? Log in'}
            </button>
          </form>
        </CardContent>
      </Card>
    </div>
  )
}
