# 7. Component Contract Spec Template

Each component should have a documented contract before coding:

```markdown
## `MoneyInput`

**Props**:
- `value`: `MoneyAmount | null`
- `onChange`: `(amount: MoneyAmount) => void`
- `currency`: `'VND'` (fixed)
- `error`: `string | null`
- `disabled`: `boolean`
- `placeholder`: `string` (default: "0")

**Behaviours**:
- Accepts user input, validates via Zod moneySchema.
- Formats display: "1,000,000" (thousands separator).
- On blur, rounds down (no cents for VND).
- On invalid input (non-numeric), shows error text + red border.
- Disabled state: grey background, no cursor.

**Example**:
\`\`\`tsx
<MoneyInput
  value={amount}
  onChange={setAmount}
  error={errors.amount?.message}
  disabled={isSubmitting}
/>
\`\`\`

**Testing**:
- [ ] User types "1000" → displays "1,000", value = { minor: 1000, currency: 'VND' }.
- [ ] User types "1abc" → error shown.
- [ ] User types "-100" → error shown.
- [ ] Disabled state renders grey.
```

---
