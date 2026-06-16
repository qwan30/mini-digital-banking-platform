# SCR-06/07/08 — Transfer Flow (`/transfer`)

## Step Architecture (single page, controlled state)

```typescript
type TransferStep = 'input' | 'review' | 'result'
type TransferResult = 'success' | 'error'

// One React Hook Form instance spans all steps
// form.getValues() provides data for review step
// No re-fetch, no prop-drilling — form state is source of truth
```

## SCR-06 — Input Step Layout

```
← Back          Send money          Step ● ○ ○

From account
[<Select> ACC-9A2C · 1,500,000 VND ▾]

To account number
[<Input> font-mono placeholder="ACC-XXXXXXXX"]
  Enter recipient's account number

Amount (VND)
[<Input> right-aligned font-mono inputMode="numeric"]
  Available: 1,500,000 VND
  ⚠ Exceeds balance (shown when amount > balance, text-danger-500)

Quick amounts: [100K] [500K] [1M] [5M]   ← pill buttons

Reference (optional)
[<Textarea> maxLength=255]  0/255

[<Button lg w-full> Review →]  ← disabled until form.formState.isValid
```

## SCR-07 — Review Step Layout

```
← Edit          Review transfer     Step ● ● ○

┌──────────────────────────────────────────┐
│  You're sending                          │
│  100,000 VND      ← text-4xl font-mono  │
│                   ← text-primary        │
│  From    ACC-9A2C (bal: 1.5M)           │
│  ─────────────────────────────          │
│  To      ACC-1B3E5F7A                   │
│  ─────────────────────────              │
│  Ref     Dinner split                   │
│  ─────────────────────────              │
│  Fee     Free ✓       ← text-success    │
│  ─────────────────────────              │
│  After   1,400,000 VND                  │
└──────────────────────────────────────────┘

[<Button lg w-full variant="destructive"> Confirm & Send]
 This action cannot be undone  ← text-xs muted centered

[<Button variant="ghost" w-full> ← Edit]
```

## SCR-08 — Result Step Layout

**Success:**
```
      ✅ (Motion path animation)

   Money Sent!        ← text-2xl font-display font-semibold
   100,000 VND sent   ← text-sm muted
   to ACC-1B3E5F7A

┌─────────────────────────────────┐
│ Transaction ID  tx_c3d4... 📋   │  ← copy to clipboard
│ Date            May 1 · 10:20   │
│ Amount          100,000 VND     │
│ Status          Completed  ✓    │
└─────────────────────────────────┘

[<Button variant="outline"> Send Again]
[<Button> Back to Home]
```

**Error:**
```
      ❌ (Motion fade in)

   Transfer Failed    ← text-2xl

<Alert variant="destructive">
  <AlertTitle>Not enough balance</AlertTitle>
  <AlertDescription>
    Available: 50,000 VND. You tried to send 100,000 VND.
  </AlertDescription>
</Alert>

[<Button variant="outline"> Try Again]   ← resets to step 'input', keeps form data
[<Button variant="ghost">  Back to Home]
```

## Full Transfer Form Schema (Zod)

```typescript
// lib/schemas/transfer.schema.ts
export const transferSchema = z.object({
  fromAccountId: z.string().uuid('Select a valid account'),
  toAccountId:   z.string()
    .min(1, 'Recipient account is required')
    .refine(v => v !== fromAccountId, 'Cannot transfer to the same account'),
  amount: z.string()
    .regex(/^\d+(,\d{3})*(\.\d{1,2})?$/, 'Enter a valid amount')
    .refine(v => {
      const num = parseFloat(v.replace(/,/g, ''))
      return num > 0
    }, 'Amount must be greater than 0'),
  reference: z.string().max(255).optional(),
})

export type TransferFormData = z.infer<typeof transferSchema>
```

---
