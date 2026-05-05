# Screen Specifications
## Mini Digital Banking Platform — FE-DOC-03

---

| Field      | Value                                                    |
|------------|----------------------------------------------------------|
| Project    | Mini Digital Banking Platform                            |
| Version    | 2.0                                                      |
| Audience   | UI/UX Designer, Frontend Developer                       |
| Stack      | Next.js 16 · React 19 · shadcn/ui · Tailwind v4 · Motion |
| Ref        | FE-DOC-01 (UI Req) · FE-DOC-02 (Design System)           |
| Date       | 2026-05-01                                               |

---

> **How to use this doc:**
> Each screen maps layout zones → shadcn/ui components → states → code skeleton.
> Designers use the layout section; developers use the component + code sections.

---

## SCR-01 — Login (`/login`)

### Layout (Mobile 390px)

```
┌──────────────────────────────────────┐
│  48px top padding                    │
│  🏦 MiniBank  (font-display, bold)   │
│  32px gap                            │
│  Welcome back          text-2xl bold │
│  Sign in to continue   text-sm muted │
│  32px gap                            │
│                                      │
│  [shadcn/ui <Input> email]           │
│  16px gap                            │
│  [shadcn/ui <Input> password + 👁]   │
│                                      │
│  [shadcn/ui <Alert variant="destructive">]  ← 401 only
│                                      │
│  [shadcn/ui <Button> full-width lg]  │
│   "Sign In" or <Loader2 spin>        │
│                                      │
│  Don't have an account? Register →   │
└──────────────────────────────────────┘
```

### shadcn/ui Components

| Zone           | Component                    | Props / Notes                              |
|----------------|------------------------------|--------------------------------------------|
| Email field    | `<Input type="email">`       | Inside `<FormField>`, `autoFocus`           |
| Password field | `<Input type="password">`    | With show/hide `<Button variant="ghost">`  |
| Error banner   | `<Alert variant="destructive">` | Hidden until 401; `<AlertDescription>`  |
| Submit         | `<Button size="lg" className="w-full">` | Disabled when `isSubmitting`   |
| Loading icon   | `<Loader2 className="animate-spin h-4 w-4">` | Inside button during submit |

### Zod Schema

```typescript
const loginSchema = z.object({
  email:    z.string().email('Enter a valid email'),
  password: z.string().min(1, 'Password is required'),
})
```

### States

| State     | UI Change                                                         |
|-----------|-------------------------------------------------------------------|
| Initial   | Email auto-focused; button disabled                               |
| Typing    | Button enabled when both fields non-empty (`form.formState.isValid`) |
| Submitting| Button `disabled` + spinner; form pointer-events-none             |
| 401 Error | `<Alert>` visible; `form.setError('root', ...)` pattern           |
| Success   | `router.push('/dashboard')` — no visual transition                |

---

## SCR-02 — Register (`/register`)

### Layout (Mobile)

```
┌──────────────────────────────────────┐
│  🏦 MiniBank                         │
│  Create your account   text-2xl bold │
│  Start banking in minutes  text-sm   │
│                                      │
│  [<Input> Full Name]                 │
│  [<Input> Email]    ← 409 inline err │
│  [<Input> Password]                  │
│   ▓▓▓▓▓▓░░ Strength bar (Motion)    │
│  [<Input> Confirm Password]          │
│   ✗ Passwords don't match (Zod)      │
│                                      │
│  [<Button> Create Account]           │
│  Already have an account? Sign in    │
└──────────────────────────────────────┘
```

### Zod Schema

```typescript
const registerSchema = z.object({
  fullName:        z.string().min(2, 'Name must be at least 2 characters'),
  email:           z.string().email('Enter a valid email'),
  password:        z.string()
    .min(8, 'At least 8 characters')
    .regex(/[A-Z]/, 'Include an uppercase letter')
    .regex(/[0-9]/, 'Include a number'),
  confirmPassword: z.string(),
}).refine(d => d.password === d.confirmPassword, {
  message: 'Passwords do not match',
  path: ['confirmPassword'],
})
```

### Password Strength Bar

```typescript
// Driven by React Hook Form watch('password')
// Motion animate width change
function PasswordStrength({ password }: { password: string }) {
  const strength = getStrength(password) // 0 | 1 | 2
  const widths  = ['33%', '66%', '100%']
  const colors  = ['bg-danger-500', 'bg-warning-500', 'bg-success-600']
  const labels  = ['Weak', 'Medium', 'Strong']

  return (
    <div className="space-y-1">
      <div className="h-1.5 bg-secondary rounded-full overflow-hidden">
        <motion.div
          className={cn('h-full rounded-full', colors[strength])}
          animate={{ width: widths[strength] }}
          transition={{ duration: 0.3 }}
        />
      </div>
      <p className="text-xs text-muted-foreground">{labels[strength]}</p>
    </div>
  )
}
```

---

## SCR-03 — Dashboard (`/dashboard`)

### Layout (Mobile → Desktop)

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

### shadcn/ui Components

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

### React Query Setup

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

## SCR-04 — Account Detail (`/accounts/[accountId]`)

### Layout

```
← Back   ACC-9A2C4D1E   [ACTIVE badge]

  1,500,000                    ← AnimatedBalance, font-mono text-4xl bold
  VND · Available balance

  [Deposit]  [Withdraw]  [Transfer]

──────────────────────────────────────
Filter bar:
  <Select> Type ▾   <DatePickerWithRange>  [Clear filters]

──────────────────────────────────────
TanStack Table:
  Type ↕  |  Reference  |  Amount ↕  |  Balance after  |  Date ↕

  ↙ Credit    Dinner split   +100,000    1,500,000    May 1 10:20
  ↗ Debit     ATM            −200,000    1,400,000    May 1 09:00
  ...

──────────────────────────────────────
Pagination: [← Prev]  Page 1 of 3  [Next →]
```

### shadcn/ui + TanStack Table Integration

```typescript
// Full table with shadcn/ui Table components as TanStack render layer
function TransactionsTable({ accountId }: { accountId: string }) {
  const [sorting,       setSorting]       = useState<SortingState>([])
  const [columnFilters, setColumnFilters] = useState<ColumnFiltersState>([])
  const [pagination,    setPagination]    = useState({ pageIndex: 0, pageSize: 20 })

  const { data, isLoading } = useTransactionHistory(accountId, {
    page: pagination.pageIndex,
    size: pagination.pageSize,
    type: columnFilters.find(f => f.id === 'type')?.value as string,
  })

  const table = useReactTable({
    data:            data?.data ?? [],
    columns,
    state:           { sorting, columnFilters, pagination },
    onSortingChange: setSorting,
    onColumnFiltersChange: setColumnFilters,
    onPaginationChange:    setPagination,
    getCoreRowModel:       getCoreRowModel(),
    getSortedRowModel:     getSortedRowModel(),
    getFilteredRowModel:   getFilteredRowModel(),
    manualPagination:      true,   // server-side pagination
    pageCount:             data?.pagination.totalPages ?? 0,
  })

  if (isLoading) return <TransactionTableSkeleton />

  return (
    <div>
      {/* Filter bar */}
      <div className="flex gap-2 mb-4">
        <Select onValueChange={v =>
          setColumnFilters(v === 'ALL' ? [] : [{ id: 'type', value: v }])
        }>
          <SelectTrigger className="w-40"><SelectValue placeholder="All types" /></SelectTrigger>
          <SelectContent>
            <SelectItem value="ALL">All</SelectItem>
            <SelectItem value="DEPOSIT">Deposit</SelectItem>
            <SelectItem value="WITHDRAW">Withdraw</SelectItem>
            <SelectItem value="TRANSFER_CREDIT">Transfer in</SelectItem>
            <SelectItem value="TRANSFER_DEBIT">Transfer out</SelectItem>
          </SelectContent>
        </Select>
      </div>

      {/* shadcn/ui Table wrapping TanStack */}
      <Table>
        <TableHeader>
          {table.getHeaderGroups().map(hg => (
            <TableRow key={hg.id}>
              {hg.headers.map(h => (
                <TableHead key={h.id}>
                  {flexRender(h.column.columnDef.header, h.getContext())}
                </TableHead>
              ))}
            </TableRow>
          ))}
        </TableHeader>
        <TableBody>
          {table.getRowModel().rows.map(row => (
            <TableRow
              key={row.id}
              className="cursor-pointer hover:bg-muted/50"
              onClick={() => setSelectedTx(row.original)}
            >
              {row.getVisibleCells().map(cell => (
                <TableCell key={cell.id}>
                  {flexRender(cell.column.columnDef.cell, cell.getContext())}
                </TableCell>
              ))}
            </TableRow>
          ))}
        </TableBody>
      </Table>

      {/* Pagination */}
      <div className="flex justify-between items-center mt-4">
        <p className="text-sm text-muted-foreground">
          Page {pagination.pageIndex + 1} of {data?.pagination.totalPages}
        </p>
        <div className="flex gap-2">
          <Button variant="outline" size="sm"
            disabled={!table.getCanPreviousPage()}
            onClick={() => table.previousPage()}>← Prev</Button>
          <Button variant="outline" size="sm"
            disabled={!table.getCanNextPage()}
            onClick={() => table.nextPage()}>Next →</Button>
        </div>
      </div>
    </div>
  )
}
```

### Transaction Detail Sheet

```typescript
<Sheet open={!!selectedTx} onOpenChange={() => setSelectedTx(null)}>
  <SheetContent side="bottom" className="rounded-t-xl">
    <SheetHeader>
      <SheetTitle>{txTypeLabel[selectedTx?.type]}</SheetTitle>
    </SheetHeader>
    <div className="space-y-3 mt-4">
      {[
        ['Amount',      formatAmountWithSign(selectedTx?.amount, selectedTx?.type)],
        ['Reference',   selectedTx?.reference ?? '—'],
        ['Date',        formatDate(selectedTx?.createdAt)],
        ['Balance after', formatAmount(selectedTx?.balanceAfter)],
        ['Transaction ID', selectedTx?.transactionId],
      ].map(([label, value]) => (
        <div key={label} className="flex justify-between border-b pb-2 last:border-0">
          <span className="text-sm text-muted-foreground">{label}</span>
          <span className={cn('text-sm font-medium',
            label === 'Transaction ID' && 'font-mono text-xs'
          )}>{value}</span>
        </div>
      ))}
    </div>
  </SheetContent>
</Sheet>
```

---

## SCR-06/07/08 — Transfer Flow (`/transfer`)

### Step Architecture (single page, controlled state)

```typescript
type TransferStep = 'input' | 'review' | 'result'
type TransferResult = 'success' | 'error'

// One React Hook Form instance spans all steps
// form.getValues() provides data for review step
// No re-fetch, no prop-drilling — form state is source of truth
```

### SCR-06 — Input Step Layout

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

### SCR-07 — Review Step Layout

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

### SCR-08 — Result Step Layout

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

### Full Transfer Form Schema (Zod)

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

## SCR-09 — Deposit (`/deposit/[accountId]`)

### Layout

```
← Back    Deposit to ACC-9A2C

  Current balance
  1,500,000 VND    ← text-3xl font-mono bold

Amount (VND)
[<Input> right-aligned font-mono inputMode="numeric"]

Quick: [100K]  [500K]  [1M]  [5M]

[<Button lg w-full> Deposit]
```

### Zod Schema

```typescript
const depositSchema = z.object({
  amount: z.string()
    .regex(/^\d+(,\d{3})*$/, 'Enter a valid amount')
    .refine(v => parseInt(v.replace(/,/g, '')) > 0, 'Amount must be > 0'),
})
```

### On Success (inline, no redirect)

```typescript
// 1. Mutation succeeds
// 2. React Query invalidates ['accounts'] + ['transactions', accountId]
// 3. Balance refetches and updates with AnimatedBalance count-up
// 4. toast.success(`${formatted} deposited`)
// 5. Form resets — ready for next deposit
```

---

## SCR-10 — Withdraw (`/withdraw/[accountId]`)

### Layout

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

### Real-time Balance Check

```typescript
const amount = form.watch('amount')
const numericAmount = parseFloat(amount?.replace(/,/g, '') ?? '0')
const accountBalance = parseFloat(account?.balance ?? '0')
const remaining = accountBalance - numericAmount
const exceedsBalance = numericAmount > accountBalance
```

---

## SCR-11 — Profile (`/profile`)

### Layout

```
← Back    Profile

  [Avatar — initials, 48px, bg-primary text-white]
  Alex Nguyen          ← text-xl font-semibold
  alex@example.com     ← text-sm muted

  ─────────────────────────────

  Accounts             3    →
  Member since         May 2026

  ─────────────────────────────

  App version          1.0.0
  Theme                [Light / Dark toggle]  ← next-themes

  ─────────────────────────────

  Sign Out             ← text-destructive, <Button variant="ghost">
```

---

## Global Component Specs

### Error Code → User Message

```typescript
// lib/error-messages.ts
export const ERROR_MESSAGES: Record<string, string> = {
  INSUFFICIENT_BALANCE:      "You don't have enough balance for this transaction.",
  ACCOUNT_NOT_ACTIVE:        "This account is currently unavailable.",
  SELF_TRANSFER_NOT_ALLOWED: "You can't transfer money to the same account.",
  NOT_FOUND:                 "Account not found. Please check the number.",
  DUPLICATE_EMAIL:           "This email is already registered.",
  INVALID_CREDENTIALS:       "Email or password is incorrect.",
  UNAUTHORIZED:              "Your session has expired. Please sign in again.",
  FORBIDDEN:                 "You don't have access to this resource.",
  VALIDATION_ERROR:          "Please check your input and try again.",
  NETWORK_ERROR:             "Connection failed. Please check your network.",
  INTERNAL_ERROR:            "Something went wrong on our end. Please try again.",
}
```

### Sonner Toast Patterns

```typescript
import { toast } from 'sonner'

// Success operations
toast.success(`${formatAmount(amount)} deposited`)
toast.success('Account created successfully')

// Error fallback (when Alert not shown inline)
toast.error(getUserMessage(errorCode))

// Loading for long operations
const id = toast.loading('Sending money...')
// later:
toast.dismiss(id)
toast.success('Money sent!')
```

### Auth Guard (Next.js Middleware)

```typescript
// middleware.ts
import { NextRequest, NextResponse } from 'next/server'

const PUBLIC_ROUTES  = ['/login', '/register']
const PROTECTED_BASE = ['/dashboard', '/accounts', '/transfer', '/deposit', '/withdraw', '/profile']

export function middleware(req: NextRequest) {
  const token   = req.cookies.get('auth-token')?.value
  const path    = req.nextUrl.pathname
  const isPublic = PUBLIC_ROUTES.some(r => path.startsWith(r))

  if (!token && !isPublic) {
    return NextResponse.redirect(new URL('/login', req.url))
  }
  if (token && isPublic) {
    return NextResponse.redirect(new URL('/dashboard', req.url))
  }
  return NextResponse.next()
}

export const config = {
  matcher: ['/((?!api|_next|favicon.ico).*)'],
}
```

---

## Design Handoff Checklist

Before delivering mockups to developers:

- [ ] All states per screen: default · loading (Skeleton) · error (Alert) · empty · success
- [ ] All interactive states: hover · focus (ring) · pressed · disabled
- [ ] Mobile (390px) + Desktop (1440px) frames for every screen
- [ ] Component naming matches shadcn/ui component names exactly
- [ ] Spacing uses 4px grid; annotated with Tailwind class equivalents
- [ ] Icons annotated with lucide-react icon names
- [ ] TanStack Table columns labeled with `accessorKey` names from Transaction type
- [ ] Motion animations noted with duration and easing
- [ ] Prototype links: Login→Dashboard, full Transfer 3-step flow

---

*Screen Specifications v2.0 — Mini Digital Banking Platform*
