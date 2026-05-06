import { create } from 'zustand'

interface AuthState {
  token:   string | null
  user:    { userId: string; email: string; fullName: string } | null
  isAuth:  boolean
  login:   (token: string, user: AuthState['user']) => void
  logout:  () => void
}

export const useAuthStore = create<AuthState>((set) => ({
  token:  null,
  user:   null,
  isAuth: false,

  login: (token, user) => {
    document.cookie = `auth-token=${token}; path=/; max-age=3600; SameSite=Lax`
    set({ token, user, isAuth: true })
  },

  logout: () => {
    document.cookie = 'auth-token=; path=/; max-age=0'
    set({ token: null, user: null, isAuth: false })
  },
}))
