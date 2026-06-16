import { beforeEach, describe, expect, it, vi } from 'vitest'

describe('useAuthStore', () => {
  beforeEach(() => {
    document.cookie = 'auth-token=; path=/; max-age=0'
    vi.resetModules()
  })

  it('hydrates the access token from the auth cookie after a full page navigation', async () => {
    document.cookie = 'auth-token=access-token-123; path=/'

    const { useAuthStore } = await import('./auth.store')

    expect(useAuthStore.getState().token).toBe('access-token-123')
    expect(useAuthStore.getState().isAuth).toBe(true)
  })

  it('clears the auth cookie on logout', async () => {
    const { useAuthStore } = await import('./auth.store')

    useAuthStore.getState().login('access-token-123', 'refresh-token-123')
    useAuthStore.getState().logout()

    expect(useAuthStore.getState().token).toBeNull()
    expect(useAuthStore.getState().isAuth).toBe(false)
    expect(document.cookie).not.toContain('auth-token=')
  })
})
