import { api } from './client'

export interface ConnectionStatus {
  status: 'NOT_CONNECTED' | 'ACTIVE' | 'REVOKED'
  boxUserId: string | null
}

export function getConnectionStatus() {
  return api.get<ConnectionStatus>('/connections')
}

export function getAuthorizeUrl() {
  return api.get<{ url: string }>('/connections/authorize-url')
}

export function disconnect() {
  return api.delete<void>('/connections')
}
