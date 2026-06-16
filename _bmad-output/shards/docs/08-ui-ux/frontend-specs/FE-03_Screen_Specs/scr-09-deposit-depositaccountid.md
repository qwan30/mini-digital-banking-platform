# SCR-09 — Deposit (`/deposit/[accountId]`)

## Layout

```
← Back    Deposit to ACC-9A2C

  Current balance
  1,500,000 VND    ← text-3xl font-mono bold

Amount (VND)
[<Input> right-aligned font-mono inputMode="numeric"]

Quick: [100K]  [500K]  [1M]  [5M]

[<Button lg w-full> Deposit]
```

## Zod Schema

```typescript
const depositSchema = z.object({
  amount: z.string()
    .regex(/^\d+(,\d{3})*$/, 'Enter a valid amount')
    .refine(v => parseInt(v.replace(/,/g, '')) > 0, 'Amount must be > 0'),
})
```

## On Success (inline, no redirect)

```typescript
// 1. Mutation succeeds
// 2. React Query invalidates ['accounts'] + ['transactions', accountId]
// 3. Balance refetches and updates with AnimatedBalance count-up
// 4. toast.success(`${formatted} deposited`)
// 5. Form resets — ready for next deposit
```

---
