import { create } from 'zustand'

const AUTH_COOKIE_NAME = 'auth-token'

interface AuthState {
  token:        string | null
  refreshToken: string | null
  user:         { userId: string; email: string; fullName: string } | null
  isAuth:       boolean
  login:        (accessToken: string, refreshToken: string | null, user?: AuthState['user']) => void
  logout:       () => void
}

function readAuthTokenCookie(): string | null {
  if (typeof document === 'undefined') {
    return null
  }

  const cookie = document.cookie
    .split('; ')
    .find((part) => part.startsWith(`${AUTH_COOKIE_NAME}=`))

  if (!cookie) {
    return null
  }

  const value = cookie.slice(AUTH_COOKIE_NAME.length + 1)
  return value ? decodeURIComponent(value) : null
}

function writeAuthTokenCookie(accessToken: string) {
  if (typeof document !== 'undefined') {
    document.cookie = `${AUTH_COOKIE_NAME}=${encodeURIComponent(accessToken)}; path=/; max-age=3600; SameSite=Lax`
  }
}

function clearAuthTokenCookie() {
  if (typeof document !== 'undefined') {
    document.cookie = `${AUTH_COOKIE_NAME}=; path=/; max-age=0`
  }
}

const initialAccessToken = readAuthTokenCookie()

export const useAuthStore = create<AuthState>((set) => ({
  token:        initialAccessToken,
  refreshToken: null,
  user:         null,
  isAuth:       Boolean(initialAccessToken),

  login: (accessToken, refreshToken, user = null) => {
    writeAuthTokenCookie(accessToken)
    set({ token: accessToken, refreshToken, user, isAuth: true })
  },

  logout: () => {
    clearAuthTokenCookie()
    set({ token: null, refreshToken: null, user: null, isAuth: false })
  },
}))
