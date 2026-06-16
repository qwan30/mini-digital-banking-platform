# SCR-10 — Withdraw (`/withdraw/[accountId]`)

## Layout

```
← Back    Withdraw from ACC-9A2C

  Available
  1,500,000 VND     ← text-3xl font-mono bold, prominent

Amount (VND)
[<Input> right-aligned font-mono]

  Remaining after: 1,300,000 VND   ← real-time, text-success-600
  ⚠ Exceeds available balance      ← shown when amount > balance, danger

[ Withdraw all ]   ← ghost button, fills amount = balance

[<Button lg w-full> Withdraw]
  ← disabled if amount > balance or form invalid
```

## Real-time Balance Check

```typescript
const amount = form.watch('amount')
const numericAmount = parseFloat(amount?.replace(/,/g, '') ?? '0')
const accountBalance = parseFloat(account?.balance ?? '0')
const remaining = accountBalance - numericAmount
const exceedsBalance = numericAmount > accountBalance
```

---
