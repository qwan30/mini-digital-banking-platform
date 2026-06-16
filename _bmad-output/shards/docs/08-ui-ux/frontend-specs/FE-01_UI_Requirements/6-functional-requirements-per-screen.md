# 6. Functional Requirements per Screen

## SCR-01 — Login

| Req ID   | Requirement                                                                       |
|----------|-----------------------------------------------------------------------------------|
| SCR01-01 | React Hook Form with Zod schema: `email` (z.string().email()), `password` (z.string().min(1)) |
| SCR01-02 | shadcn/ui `<Button>` disabled when `!form.formState.isValid` or `isSubmitting`    |
| SCR01-03 | On 401: shadcn/ui `<Alert variant="destructive">` — "Email or password is incorrect" |
| SCR01-04 | Loading: shadcn/ui `<Button disabled>` with `<Loader2 className="animate-spin">` from lucide-react |
| SCR01-05 | On success: store JWT → `router.push('/dashboard')`                               |
| SCR01-06 | shadcn/ui `<Input type="password">` with show/hide toggle                         |

---

## SCR-03 — Dashboard

| Req ID   | Requirement                                                                              |
|----------|------------------------------------------------------------------------------------------|
| SCR03-01 | Greeting from user's `fullName` stored in Zustand auth store                            |
| SCR03-02 | Account cards: shadcn/ui `<Card>` per account, balance in monospace font                |
| SCR03-03 | Total balance: sum of ACTIVE accounts (computed client-side from React Query cache)      |
| SCR03-04 | Quick actions: shadcn/ui `<Button>` for Transfer / Deposit / Withdraw                   |
| SCR03-05 | Recent transactions: last 5 items (React Query, staleTime 30s)                          |
| SCR03-06 | Skeleton loaders: shadcn/ui `<Skeleton>` while `isLoading`                              |
| SCR03-07 | Motion `AnimatePresence` for account card entrance (staggered)                          |
| SCR03-08 | Empty state: shadcn/ui `<Card>` with "Create your first account" CTA                    |
| SCR03-09 | Recharts `<AreaChart>` showing 30-day balance trend (P1)                                |

---

## SCR-04 — Account Detail

| Req ID   | Requirement                                                                              |
|----------|------------------------------------------------------------------------------------------|
| SCR04-01 | Balance hero: large monospace number with Motion count-up animation on load              |
| SCR04-02 | shadcn/ui `<Badge>` for account status (ACTIVE/SUSPENDED/CLOSED)                         |
| SCR04-03 | Transaction history: immutable ledger table/list with column sorting and type filter     |
| SCR04-04 | TanStack Table columns: type, reference, amount, balanceAfter, date — all sortable       |
| SCR04-05 | shadcn/ui `<Select>` for type filter — updates TanStack Table `columnFilters`            |
| SCR04-06 | shadcn/ui `<DatePickerWithRange>` for date filter (P1)                                   |
| SCR04-07 | Phase 1 uses list-envelope transaction history; UI must not require server total counts  |
| SCR04-08 | Row click → shadcn/ui `<Sheet>` (bottom sheet) with transaction detail                  |
| SCR04-09 | SUSPENDED account: shadcn/ui `<Alert variant="warning">` banner; CTAs disabled           |

---

## SCR-06/07/08 — Transfer Flow

| Req ID   | Requirement                                                                              |
|----------|------------------------------------------------------------------------------------------|
| SCR06-01 | React Hook Form with `transferSchema` (Zod) controls entire 3-step flow                 |
| SCR06-02 | shadcn/ui `<Select>` for "From" account — options from React Query `useAccounts()`       |
| SCR06-03 | Amount: shadcn/ui `<Input>` with `onChange` formatting via `Intl.NumberFormat`           |
| SCR06-04 | Real-time balance check: computed from selected account's balance vs entered amount      |
| SCR06-05 | Step navigation: controlled by `currentStep` state, form data persists across steps     |
| SCR06-06 | Idempotency key: `useRef(crypto.randomUUID())` — same key kept on error, new on success  |
| SCR07-01 | Review: read-only fields using `form.getValues()` — no re-fetch needed                  |
| SCR07-02 | Confirm button: Motion `whileTap={{ scale: 0.97 }}` + loading spinner                   |
| SCR08-01 | Success: Motion `AnimatePresence` checkmark SVG path animation                          |
| SCR08-02 | Error: shadcn/ui `<Alert variant="destructive">` with mapped message from error catalog  |

---
