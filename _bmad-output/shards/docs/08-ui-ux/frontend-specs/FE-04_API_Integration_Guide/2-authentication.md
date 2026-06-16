# 2. Authentication

## 2.1 Token Strategy

JWT stored in an **httpOnly cookie** (set via Next.js Route Handler or direct client-side) — not `localStorage`.

```typescript
// For portfolio: store token in memory (Zustand) + httpOnly cookie
// Memory: fast access for API calls
// Cookie: survives page refresh, read by middleware

// On login success:
document.cookie = `auth-token=${token}; path=/; max-age=3600; SameSite=Lax`
tokenStore.set(token)
```

## 2.2 Token Store

```typescript
// store/auth.store.ts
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
```

## 2.3 Axios Interceptors

```typescript
// api/client.ts
import axios from 'axios'
import { useAuthStore } from '@/store/auth.store'

export const apiClient = axios.create({
  baseURL:         process.env.NEXT_PUBLIC_API_BASE_URL,
  timeout:         15_000,
  withCredentials: true,
  headers: { 'Content-Type': 'application/json' },
})

// Request: attach JWT
apiClient.interceptors.request.use((config) => {
  const token = useAuthStore.getState().token
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  config.headers['X-Correlation-Id'] = crypto.randomUUID()
  return config
})

// Response: handle 401 globally
apiClient.interceptors.response.use(
  (res) => res,
  (error) => {
    if (error.response?.status === 401) {
      useAuthStore.getState().logout()
      window.location.href = '/login?reason=session_expired'
    }
    return Promise.reject(error)
  }
)
```

## 2.4 Next.js Middleware (Auth Guard)

```typescript
// src/middleware.ts
import { NextRequest, NextResponse } from 'next/server'

const PUBLIC  = ['/login', '/register']
const DEFAULT = '/dashboard'

export function middleware(req: NextRequest) {
  const token    = req.cookies.get('auth-token')?.value
  const path     = req.nextUrl.pathname
  const isPublic = PUBLIC.some(r => path.startsWith(r))

  if (!token && !isPublic) {
    const url = new URL('/login', req.url)
    url.searchParams.set('from', path)
    return NextResponse.redirect(url)
  }
  if (token && isPublic) {
    return NextResponse.redirect(new URL(DEFAULT, req.url))
  }
  return NextResponse.next()
}

export const config = {
  matcher: ['/((?!api|_next/static|_next/image|favicon.ico).*)'],
}
```

---
