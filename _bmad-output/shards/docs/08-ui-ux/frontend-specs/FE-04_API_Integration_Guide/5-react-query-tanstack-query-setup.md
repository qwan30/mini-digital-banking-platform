# 5. React Query (TanStack Query) Setup

## 5.1 Provider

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

## 5.2 Query Hooks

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
