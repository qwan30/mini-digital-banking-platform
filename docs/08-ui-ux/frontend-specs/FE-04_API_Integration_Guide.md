# Frontend API Integration Guide
## Mini Digital Banking Platform — FE-DOC-04

---

| Field      | Value                                                              |
|------------|--------------------------------------------------------------------|
| Project    | Mini Digital Banking Platform                                      |
| Version    | 2.0                                                                |
| Audience   | Frontend Developer                                                 |
| Stack      | Next.js 16 · React 19 · TypeScript · React Hook Form · Zod · TanStack Query |
| Backend Ref| API Contract v1.0                                                  |
| Date       | 2026-05-01                                                         |

---

## Table of Contents

1. [Project Setup](#1-project-setup)
2. [Authentication](#2-authentication)
3. [API Client Architecture](#3-api-client-architecture)
4. [TypeScript Types](#4-typescript-types)
5. [React Query (TanStack Query) Setup](#5-react-query-tanstack-query-setup)
6. [Endpoint Integration Reference](#6-endpoint-integration-reference)
7. [React Hook Form + Zod Patterns](#7-react-hook-form--zod-patterns)
8. [Error Handling](#8-error-handling)
9. [Loading & Optimistic UI](#9-loading--optimistic-ui)
10. [State Management](#10-state-management)

---

## 1. Project Setup

### 1.1 Create Next.js 16 App

```bash
npx create-next-app@latest mini-bank-fe \
  --typescript \
  --tailwind \
  --eslint \
  --app \
  --src-dir \
  --import-alias "@/*"
cd mini-bank-fe
```

### 1.2 Install All Dependencies

```bash
# Core stack
npm install \
  @tanstack/react-query@latest \
  @tanstack/react-table@latest \
  react-hook-form \
  @hookform/resolvers \
  zod \
  axios \
  next-themes \
  motion \
  recharts \
  zustand \
  sonner \
  lucide-react

# shadcn/ui init
npx shadcn@latest init

# shadcn/ui components
npx shadcn@latest add \
  button card input label form \
  select sheet dialog alert badge \
  skeleton separator sonner \
  avatar dropdown-menu \
  table pagination \
  date-picker
```

### 1.3 Project Structure

```
src/
├── app/
│   ├── (public)/
│   │   ├── login/page.tsx
│   │   └── register/page.tsx
│   ├── (protected)/
│   │   ├── layout.tsx          ← sidebar + auth check
│   │   ├── dashboard/page.tsx
│   │   ├── accounts/
│   │   │   ├── page.tsx
│   │   │   ├── new/page.tsx
│   │   │   └── [accountId]/page.tsx
│   │   ├── transfer/page.tsx
│   │   ├── deposit/[accountId]/page.tsx
│   │   └── withdraw/[accountId]/page.tsx
│   ├── globals.css
│   ├── layout.tsx              ← Providers wrapper
│   └── middleware.ts           ← auth guard
│
├── api/
│   ├── client.ts               ← axios instance + interceptors
│   ├── auth.api.ts
│   ├── account.api.ts
│   └── transaction.api.ts
│
├── hooks/
│   ├── useAccounts.ts          ← React Query hooks
│   ├── useTransactions.ts
│   └── useTransfer.ts
│
├── lib/
│   ├── animations.ts           ← Motion tokens
│   ├── error-messages.ts       ← API errorCode → user message
│   ├── format.ts               ← amount, date formatters
│   └── schemas/                ← all Zod schemas
│       ├── auth.schema.ts
│       ├── transfer.schema.ts
│       ├── deposit.schema.ts
│       └── withdraw.schema.ts
│
├── store/
│   └── auth.store.ts           ← Zustand auth store
│
├── types/
│   ├── api.types.ts
│   ├── account.types.ts
│   └── transaction.types.ts
│
└── components/
    ├── ui/                     ← shadcn/ui (auto-generated)
    ├── account-card.tsx
    ├── transactions-table.tsx
    ├── balance-chart.tsx
    ├── animated-balance.tsx
    ├── transfer-form.tsx
    └── page-transition.tsx
```

### 1.4 Environment Variables

```bash
# .env.local
NEXT_PUBLIC_API_BASE_URL=http://localhost:8080/api/v1

# .env.sit
NEXT_PUBLIC_API_BASE_URL=http://sit.minibank.example.com/api/v1

# .env.production
NEXT_PUBLIC_API_BASE_URL=https://api.minibank.example.com/v1
```

---

## 2. Authentication

### 2.1 Token Strategy

JWT stored in an **httpOnly cookie** (set via Next.js Route Handler or direct client-side) — not `localStorage`.

```typescript
// For portfolio: store token in memory (Zustand) + httpOnly cookie
// Memory: fast access for API calls
// Cookie: survives page refresh, read by middleware

// On login success:
document.cookie = `auth-token=${token}; path=/; max-age=3600; SameSite=Lax`
tokenStore.set(token)
```

### 2.2 Token Store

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

### 2.3 Axios Interceptors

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

### 2.4 Next.js Middleware (Auth Guard)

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

## 3. API Client Architecture

```typescript
// api/auth.api.ts
export const authApi = {
  register: (body: RegisterRequest) =>
    apiClient.post<ApiResponse<RegisterResponse>>('/auth/register', body),
  login: (body: LoginRequest) =>
    apiClient.post<ApiResponse<LoginResponse>>('/auth/login', body),
}

// api/account.api.ts
export const accountApi = {
  create:   (currency: string) =>
    apiClient.post<ApiResponse<Account>>('/accounts', { currency }),
  list:     (status?: string) =>
    apiClient.get<ApiResponse<Account[]>>('/accounts', { params: { status } }),
  getById:  (id: string) =>
    apiClient.get<ApiResponse<Account>>(`/accounts/${id}`),
  deposit:  (id: string, amount: string, reference?: string) =>
    apiClient.post(`/accounts/${id}/deposit`, { amount, reference }),
  withdraw: (id: string, amount: string, reference?: string) =>
    apiClient.post(`/accounts/${id}/withdraw`, { amount, reference }),
}

// api/transaction.api.ts
export const transactionApi = {
  transfer: (body: TransferRequest, idempotencyKey: string) =>
    apiClient.post('/transactions/transfer', body, {
      headers: { 'X-Idempotency-Key': idempotencyKey },
    }),
  getHistory: (
    accountId: string,
    params: { page?: number; size?: number; type?: string }
  ) =>
    apiClient.get<PaginatedResponse<Transaction>>(
      `/accounts/${accountId}/transactions`,
      { params }
    ),
  getById: (id: string) =>
    apiClient.get<ApiResponse<Transaction>>(`/transactions/${id}`),
}
```

---

## 4. TypeScript Types

```typescript
// types/account.types.ts
export type AccountStatus = 'ACTIVE' | 'SUSPENDED' | 'CLOSED'

export interface Account {
  accountId:     string
  accountNumber: string
  userId:        string
  balance:       string   // ⚠️ Always string — never parseFloat for display
  currency:      string
  status:        AccountStatus
  createdAt:     string
}

// types/transaction.types.ts
export type TransactionType =
  | 'DEPOSIT'
  | 'WITHDRAW'
  | 'TRANSFER_DEBIT'
  | 'TRANSFER_CREDIT'

export interface Transaction {
  transactionId:        string
  type:                 TransactionType
  amount:               string  // ⚠️ Always string
  balanceBefore:        string
  balanceAfter:         string
  currency:             string
  counterpartAccountId?: string
  reference?:           string
  createdAt:            string
}

// types/api.types.ts
export interface ApiResponse<T> {
  data: T
  meta: { requestId: string; timestamp: string }
}

// Future contract only. Phase 1 transaction history uses ApiResponse<T[]> without pagination metadata.
export interface FuturePaginatedResponse<T> {
  data:       T[]
  pagination: { page: number; size: number; totalElements: number; totalPages: number }
  meta:       { requestId: string; timestamp: string }
}

export interface ApiError {
  error: {
    code:    string
    message: string
    details: Array<{ field: string; message: string }>
  }
  meta: { requestId: string; timestamp: string }
}
```

---

## 5. React Query (TanStack Query) Setup

### 5.1 Provider

```typescript
// app/layout.tsx
'use client'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { ReactQueryDevtools } from '@tanstack/react-query-devtools'
import { useState } from 'react'

function Providers({ children }: { children: React.ReactNode }) {
  const [queryClient] = useState(() => new QueryClient({
    defaultOptions: {
      queries: {
        staleTime:    30_000,   // 30s default
        retry:        1,
        refetchOnWindowFocus: false,
      },
    },
  }))

  return (
    <QueryClientProvider client={queryClient}>
      {children}
      <ReactQueryDevtools initialIsOpen={false} />
    </QueryClientProvider>
  )
}
```

### 5.2 Query Hooks

```typescript
// hooks/useAccounts.ts
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { accountApi } from '@/api/account.api'
import { toast } from 'sonner'

export const accountKeys = {
  all:    () => ['accounts']         as const,
  byId:   (id: string) => ['accounts', id]  as const,
}

export function useAccounts() {
  return useQuery({
    queryKey: accountKeys.all(),
    queryFn:  () => accountApi.list().then(r => r.data.data),
    staleTime: 30_000,
  })
}

export function useAccount(id: string) {
  return useQuery({
    queryKey: accountKeys.byId(id),
    queryFn:  () => accountApi.getById(id).then(r => r.data.data),
    enabled:  !!id,
  })
}

export function useDeposit() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: ({ accountId, amount, reference }:
      { accountId: string; amount: string; reference?: string }) =>
      accountApi.deposit(accountId, amount, reference),
    onSuccess: (_, { accountId }) => {
      qc.invalidateQueries({ queryKey: accountKeys.all() })
      qc.invalidateQueries({ queryKey: accountKeys.byId(accountId) })
      qc.invalidateQueries({ queryKey: transactionKeys.history(accountId) })
    },
    onError: (error) => {
      toast.error(getUserMessage(parseApiError(error).code))
    },
  })
}

export function useWithdraw() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: ({ accountId, amount, reference }:
      { accountId: string; amount: string; reference?: string }) =>
      accountApi.withdraw(accountId, amount, reference),
    onSuccess: (_, { accountId }) => {
      qc.invalidateQueries({ queryKey: accountKeys.all() })
      qc.invalidateQueries({ queryKey: accountKeys.byId(accountId) })
    },
  })
}
```

```typescript
// hooks/useTransactions.ts
export const transactionKeys = {
  history: (accountId: string, params?: object) =>
    ['transactions', 'history', accountId, params] as const,
}

export function useTransactionHistory(
  accountId: string,
  params: { page?: number; size?: number; type?: string }
) {
  return useQuery({
    queryKey: transactionKeys.history(accountId, params),
    queryFn:  () => transactionApi.getHistory(accountId, params)
      .then(r => r.data),
    enabled:  !!accountId,
    staleTime: 15_000,
    placeholderData: (prev) => prev,  // keeps old data while fetching new page
  })
}
```

```typescript
// hooks/useTransfer.ts
export function useTransfer() {
  const qc = useQueryClient()
  // Idempotency key: same key on error retry, new key on success
  const keyRef = useRef(crypto.randomUUID())

  const mutation = useMutation({
    mutationFn: (body: TransferRequest) =>
      transactionApi.transfer(body, keyRef.current),
    onSuccess: () => {
      // Generate new key for next transfer
      keyRef.current = crypto.randomUUID()
      // Invalidate all account balances
      qc.invalidateQueries({ queryKey: accountKeys.all() })
    },
    onError: () => {
      // Keep same key — user retry should be idempotent
    },
  })

  return mutation
}
```

---

## 6. Endpoint Integration Reference

| Action          | Hook / Mutation             | Query Key Invalidated On Success       |
|-----------------|-----------------------------|----------------------------------------|
| Register        | `authApi.register()`        | —                                      |
| Login           | `authApi.login()`           | —                                      |
| List accounts   | `useAccounts()`             | —                                      |
| Get account     | `useAccount(id)`            | —                                      |
| Create account  | `useMutation → accountApi.create` | `accountKeys.all()`             |
| Deposit         | `useDeposit()`              | `accountKeys.all()`, `byId`, `history` |
| Withdraw        | `useWithdraw()`             | `accountKeys.all()`, `byId`            |
| Transfer        | `useTransfer()`             | `accountKeys.all()`                    |
| Txn history     | `useTransactionHistory()`   | —                                      |
| Get transaction | `useQuery → transactionApi.getById` | —                            |

---

## 7. React Hook Form + Zod Patterns

### 7.1 Form Setup Pattern

```typescript
// Every form in this project follows this pattern:
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'

const schema = z.object({ /* ... */ })
type FormData = z.infer<typeof schema>

export function MyForm() {
  const form = useForm<FormData>({
    resolver:      zodResolver(schema),
    defaultValues: { /* ... */ },
    mode:          'onChange',   // validate on each keystroke
  })

  const onSubmit = form.handleSubmit(async (data) => {
    try {
      await mutation.mutateAsync(data)
      toast.success('Done!')
      form.reset()
    } catch (error) {
      const parsed = parseApiError(error)
      if (parsed.code === 'VALIDATION_ERROR') {
        // Map API field errors to form
        parsed.details.forEach(({ field, message }) => {
          form.setError(field as keyof FormData, { message })
        })
      } else {
        // Set root-level error for <Alert>
        form.setError('root', { message: getUserMessage(parsed.code) })
      }
    }
  })

  return (
    <Form {...form}>
      <form onSubmit={onSubmit} className="space-y-4">
        {/* Fields */}
        {form.formState.errors.root && (
          <Alert variant="destructive">
            <AlertDescription>
              {form.formState.errors.root.message}
            </AlertDescription>
          </Alert>
        )}
        <Button
          type="submit"
          disabled={form.formState.isSubmitting || !form.formState.isValid}
          className="w-full"
        >
          {form.formState.isSubmitting
            ? <Loader2 className="h-4 w-4 animate-spin" />
            : 'Submit'
          }
        </Button>
      </form>
    </Form>
  )
}
```

### 7.2 All Zod Schemas

```typescript
// lib/schemas/auth.schema.ts
export const loginSchema = z.object({
  email:    z.string().email('Enter a valid email'),
  password: z.string().min(1, 'Password is required'),
})

export const registerSchema = z.object({
  fullName:        z.string().min(2, 'Name must be at least 2 characters').max(100),
  email:           z.string().email('Enter a valid email'),
  password:        z.string()
    .min(8,        'At least 8 characters')
    .regex(/[A-Z]/, 'Include an uppercase letter')
    .regex(/[0-9]/, 'Include a number'),
  confirmPassword: z.string(),
}).refine(d => d.password === d.confirmPassword, {
  message: 'Passwords do not match',
  path:    ['confirmPassword'],
})

// lib/schemas/transfer.schema.ts
export const transferSchema = z.object({
  fromAccountId: z.string().uuid('Select an account'),
  toAccountId:   z.string().min(1, 'Recipient account is required'),
  amount:        z.string()
    .min(1,       'Amount is required')
    .refine(v => {
      const n = parseFloat(v.replace(/,/g, ''))
      return !isNaN(n) && n > 0
    }, 'Amount must be greater than 0'),
  reference:     z.string().max(255).optional(),
}).refine(d => d.fromAccountId !== d.toAccountId, {
  message: "Can't transfer to the same account",
  path:    ['toAccountId'],
})

// lib/schemas/deposit.schema.ts
export const depositSchema = z.object({
  amount: z.string().refine(v => {
    const n = parseFloat(v.replace(/,/g, ''))
    return !isNaN(n) && n > 0
  }, 'Enter a valid amount greater than 0'),
})

// lib/schemas/withdraw.schema.ts (takes available balance as context)
export const withdrawSchema = (availableBalance: string) => z.object({
  amount: z.string().refine(v => {
    const n    = parseFloat(v.replace(/,/g, ''))
    const avail = parseFloat(availableBalance)
    return !isNaN(n) && n > 0 && n <= avail
  }, `Cannot exceed available balance of ${formatAmount(availableBalance)}`),
})
```

---

## 8. Error Handling

### 8.1 Error Parser

```typescript
// lib/error-messages.ts
import axios from 'axios'
import type { ApiError } from '@/types/api.types'

export interface ParsedError {
  code:    string
  message: string
  details: Array<{ field: string; message: string }>
  status:  number
}

export function parseApiError(error: unknown): ParsedError {
  if (axios.isAxiosError(error) && error.response) {
    const data = error.response.data as ApiError
    return {
      code:    data.error?.code    ?? 'UNKNOWN_ERROR',
      message: data.error?.message ?? 'An unexpected error occurred.',
      details: data.error?.details ?? [],
      status:  error.response.status,
    }
  }
  return {
    code: 'NETWORK_ERROR',
    message: 'No connection. Please check your network.',
    details: [],
    status: 0,
  }
}

export const ERROR_MESSAGES: Record<string, string> = {
  INSUFFICIENT_BALANCE:      "You don't have enough balance for this transaction.",
  ACCOUNT_NOT_ACTIVE:        "This account is currently unavailable.",
  SELF_TRANSFER_NOT_ALLOWED: "You can't transfer to the same account.",
  NOT_FOUND:                 "Account not found. Please check the number.",
  DUPLICATE_EMAIL:           "This email is already registered.",
  INVALID_CREDENTIALS:       "Email or password is incorrect.",
  UNAUTHORIZED:              "Your session has expired. Please sign in again.",
  FORBIDDEN:                 "You don't have access to this resource.",
  VALIDATION_ERROR:          "Please check your input and try again.",
  NETWORK_ERROR:             "Connection failed. Please check your network.",
  INTERNAL_ERROR:            "Something went wrong. Please try again.",
}

export function getUserMessage(code: string): string {
  return ERROR_MESSAGES[code] ?? ERROR_MESSAGES['INTERNAL_ERROR']
}
```

### 8.2 API Field Error → Form Error

```typescript
// Map API validation details to React Hook Form field errors
function setApiFieldErrors<T extends FieldValues>(
  form:    UseFormReturn<T>,
  details: Array<{ field: string; message: string }>
) {
  details.forEach(({ field, message }) => {
    form.setError(field as Path<T>, { type: 'server', message })
  })
}

// Usage in form submit:
} catch (error) {
  const parsed = parseApiError(error)
  if (parsed.code === 'VALIDATION_ERROR' && parsed.details.length > 0) {
    setApiFieldErrors(form, parsed.details)
  } else if (parsed.code === 'DUPLICATE_EMAIL') {
    form.setError('email', { message: getUserMessage('DUPLICATE_EMAIL') })
  } else {
    form.setError('root', { message: getUserMessage(parsed.code) })
  }
}
```

---

## 9. Loading & Optimistic UI

### 9.1 Optimistic Balance Update

```typescript
// Deposit: update balance optimistically, confirm from server response
export function useDeposit() {
  const qc = useQueryClient()

  return useMutation({
    mutationFn: ({ accountId, amount }: { accountId: string; amount: string }) =>
      accountApi.deposit(accountId, amount),

    onMutate: async ({ accountId, amount }) => {
      // Cancel in-flight queries for this account
      await qc.cancelQueries({ queryKey: accountKeys.byId(accountId) })

      // Snapshot previous value for rollback
      const previous = qc.getQueryData<Account>(accountKeys.byId(accountId))

      // Optimistically update balance
      if (previous) {
        qc.setQueryData<Account>(accountKeys.byId(accountId), {
          ...previous,
          balance: addAmounts(previous.balance, amount),
        })
      }

      return { previous, accountId }
    },

    onError: (_, __, context) => {
      // Rollback optimistic update
      if (context?.previous) {
        qc.setQueryData(accountKeys.byId(context.accountId), context.previous)
      }
    },

    onSettled: (_, __, { accountId }) => {
      // Always refetch to get authoritative value
      qc.invalidateQueries({ queryKey: accountKeys.byId(accountId) })
    },
  })
}
```

### 9.2 Amount Arithmetic (No Float)

```typescript
// lib/format.ts
// ⚠️ NEVER use parseFloat for arithmetic on monetary values in display
// Use integer arithmetic at cent level

export function addAmounts(a: string, b: string): string {
  const aInt = Math.round(parseFloat(a) * 100)
  const bInt = Math.round(parseFloat(b) * 100)
  return ((aInt + bInt) / 100).toFixed(2)
}

export function subtractAmounts(a: string, b: string): string {
  const aInt = Math.round(parseFloat(a) * 100)
  const bInt = Math.round(parseFloat(b) * 100)
  return ((aInt - bInt) / 100).toFixed(2)
}

export function formatAmount(amount: string, currency = 'VND'): string {
  const num = parseFloat(amount)
  return new Intl.NumberFormat('vi-VN', {
    style:                 'decimal',
    minimumFractionDigits: 0,
    maximumFractionDigits: 0,
  }).format(num) + ` ${currency}`
}

export function formatDate(iso: string): string {
  return new Intl.DateTimeFormat('vi-VN', {
    day:    '2-digit',
    month:  'short',
    year:   'numeric',
    hour:   '2-digit',
    minute: '2-digit',
  }).format(new Date(iso))
}
```

---

## 10. State Management

### 10.1 Architecture Summary

| Concern             | Tool                     | Why                                        |
|---------------------|--------------------------|--------------------------------------------|
| Server data / cache | TanStack Query           | Auto-cache, background refetch, pagination |
| Auth state          | Zustand                  | Lightweight, no boilerplate                |
| Form state          | React Hook Form          | Performant, controlled re-renders          |
| Validation          | Zod                      | Type-safe, reusable, maps to TS types      |
| Toasts              | Sonner (shadcn/ui)       | Built-in, works with RSC                  |
| Animation           | Motion                   | React 19 compatible, small bundle          |
| Charts              | Recharts                 | Simple API, CSS variable theming           |
| Dark mode           | next-themes              | Works with shadcn/ui CSS variables         |

### 10.2 Do Not Use

| Anti-pattern                          | Reason                                               |
|---------------------------------------|------------------------------------------------------|
| `localStorage` for JWT                | XSS vulnerable — use httpOnly cookie                 |
| `useState` for server data            | Use React Query instead                              |
| `parseFloat` for amount display       | Binary float rounding — use string formatting        |
| Custom validation logic in components | Use Zod schemas — single source of truth             |
| `redux` or `context` for server state | React Query covers this; avoid double-caching        |
| Direct `fetch()` in components        | Always go through `apiClient` for interceptors       |

---

## Appendix — Quick Reference

### Package Versions

```json
{
  "next":                       "^16.0.0",
  "react":                      "^19.0.0",
  "typescript":                 "^5.0.0",
  "tailwindcss":                "^4.0.0",
  "@tanstack/react-query":      "^5.0.0",
  "@tanstack/react-table":      "^8.0.0",
  "react-hook-form":            "^7.0.0",
  "@hookform/resolvers":        "^3.0.0",
  "zod":                        "^3.0.0",
  "axios":                      "^1.0.0",
  "motion":                     "^11.0.0",
  "recharts":                   "^2.0.0",
  "zustand":                    "^5.0.0",
  "sonner":                     "^1.0.0",
  "next-themes":                "^0.4.0",
  "lucide-react":               "^0.400.0"
}
```

### API Quick Reference

| Action           | Method | Endpoint                         | Auth | Special Header        |
|------------------|--------|----------------------------------|------|-----------------------|
| Register         | POST   | `/auth/register`                 | ❌   | —                     |
| Login            | POST   | `/auth/login`                    | ❌   | —                     |
| Get profile      | GET    | `/users/me`                      | ✅   | —                     |
| Create account   | POST   | `/accounts`                      | ✅   | —                     |
| List accounts    | GET    | `/accounts`                      | ✅   | —                     |
| Get account      | GET    | `/accounts/:id`                  | ✅   | —                     |
| Deposit          | POST   | `/accounts/:id/deposit`          | ✅   | —                     |
| Withdraw         | POST   | `/accounts/:id/withdraw`         | ✅   | —                     |
| Transfer         | POST   | `/transactions/transfer`         | ✅   | `X-Idempotency-Key`   |
| Txn history      | GET    | `/accounts/:id/transactions`     | ✅   | —                     |
| Get transaction  | GET    | `/transactions/:id`              | ✅   | —                     |
| Health check     | GET    | `/actuator/health`               | ❌   | —                     |

---

*Frontend API Integration Guide v2.0 — Mini Digital Banking Platform*
