import { screen } from '@testing-library/react'
import { HttpResponse, http } from 'msw'
import { describe, expect, it } from 'vitest'
import { server } from '@/test/mswServer'
import { renderWithProviders } from '@/test/renderWithProviders'
import { FilesPage } from './FilesPage'

describe('FilesPage', () => {
  it('prompts to reconnect when Box access was revoked', async () => {
    server.use(
      http.get('/api/files', () =>
        HttpResponse.json(
          { code: 'BOX_RECONNECT_REQUIRED', message: 'revoked' },
          { status: 409 },
        ),
      ),
    )

    renderWithProviders(<FilesPage />)

    expect(await screen.findByText(/reconnect your box account/i)).toBeInTheDocument()
    expect(screen.getByRole('link', { name: /go to connection/i })).toBeInTheDocument()
  })

  it('lists files returned by the Box API', async () => {
    server.use(
      http.get('/api/files', () =>
        HttpResponse.json({
          totalCount: 1,
          entries: [{ id: '123', type: 'file', name: 'report.pdf', size: 2048 }],
        }),
      ),
    )

    renderWithProviders(<FilesPage />)

    expect(await screen.findByText('report.pdf')).toBeInTheDocument()
  })
})
