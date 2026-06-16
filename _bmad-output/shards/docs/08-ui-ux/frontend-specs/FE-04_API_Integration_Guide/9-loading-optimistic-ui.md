# 9. Loading & Optimistic UI

## 9.1 Optimistic Balance Update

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

## 9.2 Amount Arithmetic (No Float)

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
