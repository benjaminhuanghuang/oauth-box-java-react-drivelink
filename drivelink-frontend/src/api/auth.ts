import { api } from './client'

export interface LoginRequest {
  email: string
  password: string
}

export interface RegisterRequest {
  email: string
  password: string
}

export function login(request: LoginRequest) {
  return api.post<void>('/auth/login', request)
}

export function register(request: RegisterRequest) {
  return api.post<void>('/auth/register', request)
}

export function logout() {
  return api.post<void>('/auth/logout')
}
