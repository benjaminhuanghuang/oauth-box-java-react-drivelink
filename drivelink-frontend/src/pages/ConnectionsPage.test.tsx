import { screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { renderWithProviders } from '@/test/renderWithProviders'
import { ConnectionsPage } from './ConnectionsPage'

describe('ConnectionsPage', () => {
  it('shows a connect prompt when no Box connection exists', async () => {
    renderWithProviders(<ConnectionsPage />)

    expect(await screen.findByText(/connect your box account/i)).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /connect box account/i })).toBeInTheDocument()
  })
})
