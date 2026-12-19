import { act, cleanup, fireEvent, render, screen } from '@testing-library/react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { MemoryRouter } from 'react-router-dom'
import HomePage from './HomePage'

const mocks = vi.hoisted(() => ({
  usePublishedEvents: vi.fn(),
  goToPage: vi.fn(),
}))

vi.mock('@/hooks', () => ({
  usePublishedEvents: mocks.usePublishedEvents,
  usePagination: () => ({ page: 0, size: 12, goToPage: mocks.goToPage }),
}))

const emptyPage = {
  content: [],
  number: 0,
  totalPages: 0,
  totalElements: 0,
  size: 12,
}

function renderHomePage() {
  return render(
    <MemoryRouter>
      <HomePage />
    </MemoryRouter>
  )
}

describe('HomePage search and date filters', () => {
  beforeEach(() => {
    vi.useFakeTimers()
    mocks.usePublishedEvents.mockReturnValue({
      data: emptyPage,
      isLoading: false,
      isError: false,
      refetch: vi.fn(),
    })
  })

  afterEach(() => {
    cleanup()
    vi.useRealTimers()
    vi.clearAllMocks()
  })

  it('submits the current search immediately using the q filter', () => {
    renderHomePage()
    fireEvent.change(screen.getByPlaceholderText(/search events by name or venue/i), {
      target: { value: '  live music  ' },
    })

    fireEvent.click(screen.getByRole('button', { name: 'Search' }))

    expect(mocks.usePublishedEvents.mock.lastCall?.[0]).toMatchObject({ q: 'live music' })
  })

  it('debounces only the latest search value', () => {
    renderHomePage()
    const input = screen.getByPlaceholderText(/search events by name or venue/i)
    fireEvent.change(input, { target: { value: 'old query' } })
    fireEvent.change(input, { target: { value: 'latest query' } })

    act(() => vi.advanceTimersByTime(350))

    expect(mocks.usePublishedEvents.mock.lastCall?.[0]).toMatchObject({ q: 'latest query' })
  })

  it('keeps date filters ordered and sends date-only values', () => {
    renderHomePage()
    fireEvent.change(screen.getByLabelText('To'), {
      target: { value: '2026-06-20' },
    })
    fireEvent.change(screen.getByLabelText('From'), {
      target: { value: '2026-06-21' },
    })

    expect((screen.getByLabelText('From') as HTMLInputElement).value).toBe('2026-06-21')
    expect((screen.getByLabelText('To') as HTMLInputElement).value).toBe('2026-06-21')
    expect(mocks.usePublishedEvents.mock.lastCall?.[0]).toMatchObject({
      from: '2026-06-21',
      to: '2026-06-21',
    })

    fireEvent.change(screen.getByLabelText('To'), {
      target: { value: '2026-06-19' },
    })

    expect((screen.getByLabelText('From') as HTMLInputElement).value).toBe('2026-06-19')
    expect((screen.getByLabelText('To') as HTMLInputElement).value).toBe('2026-06-19')
    expect(mocks.usePublishedEvents.mock.lastCall?.[0]).toMatchObject({
      from: '2026-06-19',
      to: '2026-06-19',
    })
  })

  it('shows the backend date validation message instead of a generic fetch error', () => {
    mocks.usePublishedEvents.mockReturnValue({
      data: undefined,
      isLoading: false,
      isError: true,
      error: { response: { data: { error: "'from' date must be on or before 'to' date" } } },
      refetch: vi.fn(),
    })

    renderHomePage()

    expect(screen.getByText("'from' date must be on or before 'to' date")).toBeTruthy()
  })
})
