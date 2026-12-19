import { act, cleanup, renderHook } from '@testing-library/react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { useSearch } from './index'

describe('useSearch debounce', () => {
  afterEach(() => {
    cleanup()
    vi.useRealTimers()
  })

  it('cancels previous timers and cleans up on unmount', () => {
    vi.useFakeTimers()
    const { result, unmount } = renderHook(() => useSearch())

    act(() => result.current.handleChange('stale'))
    act(() => result.current.handleChange('latest'))
    act(() => vi.advanceTimersByTime(350))

    expect(result.current.debouncedValue).toBe('latest')

    act(() => result.current.handleChange('after unmount'))
    unmount()
    act(() => vi.advanceTimersByTime(350))

    expect(result.current.debouncedValue).toBe('latest')
  })
})
