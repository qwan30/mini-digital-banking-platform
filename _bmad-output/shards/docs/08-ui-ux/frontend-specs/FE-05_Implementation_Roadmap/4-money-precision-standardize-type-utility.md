# 4. Money Precision: Standardize Type & Utility

**Issue**: Docs mention "no parseFloat," but examples still use it.

**Decision**: Create a `MoneyAmount` type and utility module.

```typescript
// src/lib/money.ts

/**
 * Represents a money amount in the smallest unit (minor currency).
 * For VND (no decimal places), this is 1 VND = 1 unit.
 * For USD (2 decimal places), this would be 100 cents = 1 unit.
 */
export type MoneyAmount = { minor: number; currency: 'VND' }

/**
 * Parse a user-input string (e.g. "1,000,000") to MoneyAmount.
 * Handles comma separators, validates positive, rejects negative.
 */
export function parseMoneyInput(input: string, currency: 'VND' = 'VND'): MoneyAmount {
  const cleaned = input.replace(/,/g, '').trim()
  const num = parseInt(cleaned, 10)
  
  if (isNaN(num) || num <= 0) {
    throw new Error('Amount must be a positive number')
  }
  
  return { minor: num, currency }
}

/**
 * Format MoneyAmount to display string (e.g. "1,000,000 VND").
 */
export function formatMoney(amount: MoneyAmount): string {
  const formatted = amount.minor.toLocaleString('vi-VN')
  return `${formatted} ${amount.currency}`
}

/**
 * Zod schema for money input validation.
 */
export const moneySchema = z.object({
  minor: z.number().int().positive('Amount must be positive'),
  currency: z.literal('VND'),
})
```

**Use in forms**:
```typescript
const transferSchema = z.object({
  sourceAccountId: z.string().uuid(),
  destinationAccountId: z.string().uuid(),
  amount: moneySchema,
  idempotencyKey: z.string().uuid(),
})
```

---
