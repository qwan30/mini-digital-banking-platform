# Global Component Specs

## Error Code → User Message

```typescript
// lib/error-messages.ts
export const ERROR_MESSAGES: Record<string, string> = {
  INSUFFICIENT_BALANCE:      "You don't have enough balance for this transaction.",
  ACCOUNT_NOT_ACTIVE:        "This account is currently unavailable.",
  SELF_TRANSFER_NOT_ALLOWED: "You can't transfer money to the same account.",
  NOT_FOUND:                 "Account not found. Please check the number.",
  DUPLICATE_EMAIL:           "This email is already registered.",
  INVALID_CREDENTIALS:       "Email or password is incorrect.",
  UNAUTHORIZED:              "Your session has expired. Please sign in again.",
  FORBIDDEN:                 "You don't have access to this resource.",
  VALIDATION_ERROR:          "Please check your input and try again.",
  NETWORK_ERROR:             "Connection failed. Please check your network.",
  INTERNAL_ERROR:            "Something went wrong on our end. Please try again.",
}
```

## Sonner Toast Patterns

```typescript
import { toast } from 'sonner'

// Success operations
toast.success(`${formatAmount(amount)} deposited`)
toast.success('Account created successfully')

// Error fallback (when Alert not shown inline)
toast.error(getUserMessage(errorCode))

// Loading for long operations
const id = toast.loading('Sending money...')
// later:
toast.dismiss(id)
toast.success('Money sent!')
```

## Auth Guard (Next.js Middleware)

```typescript
// middleware.ts
import { NextRequest, NextResponse } from 'next/server'

const PUBLIC_ROUTES  = ['/login', '/register']
const PROTECTED_BASE = ['/dashboard', '/accounts', '/transfer', '/deposit', '/withdraw', '/profile']

export function middleware(req: NextRequest) {
  const token   = req.cookies.get('auth-token')?.value
  const path    = req.nextUrl.pathname
  const isPublic = PUBLIC_ROUTES.some(r => path.startsWith(r))

  if (!token && !isPublic) {
    return NextResponse.redirect(new URL('/login', req.url))
  }
  if (token && isPublic) {
    return NextResponse.redirect(new URL('/dashboard', req.url))
  }
  return NextResponse.next()
}

export const config = {
  matcher: ['/((?!api|_next|favicon.ico).*)'],
}
```

---
