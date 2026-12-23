import { http, HttpResponse } from 'msw'

export const handlers = [
  http.get('/api/auth/me', () => HttpResponse.json({ email: 'test@example.com' })),

  http.get('/api/connections', () => HttpResponse.json({ status: 'NOT_CONNECTED', boxUserId: null })),

  http.post('/api/auth/login', () => new HttpResponse(null, { status: 200 })),
]
