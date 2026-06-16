# SCR-03 — Dashboard (`/dashboard`)

## Layout (Mobile → Desktop)

```
Mobile                              Desktop
──────────────────────────────      ──────────────────────────────────────
Top bar: logo + 🔔 + Avatar         Sidebar (240px) + main content

Good morning, Alex 👋               Good morning, Alex 👋
May 1 2026                          Wednesday, May 1 2026

┌────────────────────────────────┐  ┌─────────────────────────────────────┐
│  Total balance card            │  │  Total balance + AreaChart (30-day) │
│  5,200,000 VND  (count-up)     │  │  5,200,000 VND   ▁▂▃▅▆▇▆▅▄▃▄▅▆▇  │
│  [Transfer][Deposit][Withdraw] │  └─────────────────────────────────────┘
└────────────────────────────────┘
                                    My accounts (2-col grid)
My accounts (1-col → 2-col)         ┌──────────┐  ┌──────────┐
┌──────────────────────────────┐    │ ACC-9A2C │  │ ACC-1B3E │
│ ACC-9A2C  [ACTIVE]           │    │ 1,500,000│  │ 3,700,000│
│ 1,500,000 VND (count-up)     │    └──────────┘  └──────────┘
└──────────────────────────────┘
┌──────────────────────────────┐    Recent activity
│ ACC-1B3E  [ACTIVE]           │    [Card with 5 transaction rows]
│ 3,700,000 VND                │
└──────────────────────────────┘

Recent activity
[5 transaction rows → <Sheet> on tap]
```

## shadcn/ui Components

| Zone               | Component                               | Notes                                      |
|--------------------|-----------------------------------------|--------------------------------------------|
| Balance total      | `<Card>` with `AnimatedBalance`         | Motion count-up on mount                   |
| Quick actions      | `<Button>` × 3                          | Transfer (primary), Deposit/Withdraw (outline) |
| Account cards      | `<Card>` × N, Motion stagger            | `border-l-4 border-l-primary`              |
| Account status     | `<Badge>`                               | variant based on status enum               |
| Balance trend      | `<BalanceChart>` (Recharts AreaChart)   | P1; only on desktop                        |
| Recent txns        | List of rows                            | Each tappable → `<Sheet>`                 |
| Transaction detail | `<Sheet side="bottom">`                 | Mobile; `<Dialog>` on desktop              |
| Skeleton           | `<DashboardSkeleton>`                   | While React Query `isLoading`              |
| Empty state        | `<Card>` with center content + CTA      | When `accounts.length === 0`               |

## React Query Setup

```typescript
// hooks/useAccounts.ts
export function useAccounts() {
  return useQuery({
    queryKey: ['accounts'],
    queryFn:  () => accountApi.list().then(r => r.data.data),
    staleTime: 30_000,
  })
}

// hooks/useRecentTransactions.ts
export function useRecentTransactions() {
  return useQuery({
    queryKey: ['transactions', 'recent'],
    queryFn:  () => transactionApi.getRecent().then(r => r.data.data),
    staleTime: 15_000,
  })
}
```

---
