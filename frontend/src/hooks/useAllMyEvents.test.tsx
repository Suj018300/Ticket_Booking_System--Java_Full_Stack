import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { act, cleanup, renderHook, waitFor } from '@testing-library/react'
import type { ReactNode } from 'react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { useAllMyEvents } from './index'

const mocks = vi.hoisted(() => ({
  listEvents: vi.fn(),
}))

vi.mock('@/api/events.api', () => ({
  eventsApi: { list: mocks.listEvents },
}))

describe('useAllMyEvents', () => {
  afterEach(() => {
    cleanup()
    vi.clearAllMocks()
  })

  it('loads all pages instead of limiting event summaries to the first page', async () => {
    mocks.listEvents
      .mockResolvedValueOnce({
        content: [{ id: 'event-1', status: 'PUBLISHED' }],
        totalPages: 2,
      })
      .mockResolvedValueOnce({
        content: [{ id: 'event-2', status: 'DRAFT' }],
        totalPages: 2,
      })

    const queryClient = new QueryClient({
      defaultOptions: { queries: { retry: false } },
    })
    const wrapper = ({ children }: { children: ReactNode }) => (
      <QueryClientProvider client={queryClient}>{children}</QueryClientProvider>
    )
    const { result } = renderHook(() => useAllMyEvents(), { wrapper })

    await act(async () => {
      await waitFor(() => expect(result.current.isSuccess).toBe(true))
    })

    expect(result.current.data).toHaveLength(2)
    expect(mocks.listEvents.mock.calls.map(([params]) => params)).toEqual([
      { page: 0, size: 100 },
      { page: 1, size: 100 },
    ])
  })
})
