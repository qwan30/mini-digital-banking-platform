# Frontend UI Requirements Document
## Mini Digital Banking Platform — FE-DOC-01

---

| Field      | Value                                            |
|------------|--------------------------------------------------|
| Project    | Mini Digital Banking Platform                    |
| Version    | 2.0                                              |
| Audience   | UI/UX Designer, Frontend Developer               |
| Tech Stack | Next.js 16 · React 19 · TypeScript · Tailwind v4 |
| Backend Ref| API Contract v1.0, SRS v1.0                      |
| Date       | 2026-05-01                                       |

---

## Table of Contents

1. [Product Context for Frontend](#1-product-context-for-frontend)
2. [User Personas & Goals](#2-user-personas--goals)
3. [Information Architecture](#3-information-architecture)
4. [User Flows](#4-user-flows)
5. [Screen Inventory](#5-screen-inventory)
6. [Functional Requirements per Screen](#6-functional-requirements-per-screen)
7. [Global UI Requirements](#7-global-ui-requirements)
8. [Responsive & Platform Requirements](#8-responsive--platform-requirements)

---

## 1. Product Context for Frontend

### 1.1 What Is This Product?

A **mobile-first digital banking web app** (Next.js App Router) where users can:
- Register and log in securely
- Open and manage multiple accounts (wallets)
- Deposit, withdraw, and transfer money
- View full transaction history with filters and data tables

### 1.2 Product Tone & Brand Direction

| Attribute       | Direction                                                                 |
|-----------------|---------------------------------------------------------------------------|
| **Tone**        | Trustworthy, modern, calm — neobank aesthetic (Wise, Revolut, Tide)       |
| **Feeling**     | "My money is safe and I am in control"                                    |
| **NOT**         | Traditional bank (heavy, corporate); startup chaos (flashy, gimmicky)     |
| **Key emotion** | Confidence + clarity                                                      |

### 1.3 Key Design Principles

1. **Balance is the hero** — The balance number is the most important element on every account screen. Make it readable from across the room.
2. **Errors must never panic** — Insufficient balance, failed transfer: communicate clearly, suggest next action, never expose raw API or Zod errors.
3. **Loading states are trust signals** — A spinner during transfer tells the user "we are working on it, don't tap again."
4. **Irreversible actions need confirmation** — Transfer, withdraw: always show a review step before final submit.
5. **Forms are first-class citizens** — React Hook Form + Zod handles all validation; no custom validation logic in components.

---

## 2. User Personas & Goals

### Persona A — Alex (Primary User)
- **Age:** 22–35 | **Device:** Mobile first, sometimes desktop
- **Goal:** Send money quickly, check balance, track spending
- **Frustration:** Slow apps, confusing errors, worried about double-charging

**Top 3 jobs to be done:**
1. "Transfer 200,000 VND to my friend right now"
2. "Check if my salary arrived"
3. "See how much I spent this week"

### Persona B — Sam (Power User)
- **Age:** 25–40 | **Device:** Desktop 60%, Mobile 40%
- **Goal:** Manage multiple accounts, analyze transaction history with table filters
- **Frustration:** Can't filter/sort transactions, slow balance updates

---

## 3. Information Architecture

### Next.js App Router Structure

```
app/
├── (public)/
│   ├── login/
│   │   └── page.tsx           ← Login screen
│   └── register/
│       └── page.tsx           ← Register screen
│
├── (protected)/
│   ├── layout.tsx             ← Auth guard + sidebar layout
│   ├── dashboard/
│   │   └── page.tsx           ← Home: account cards + recent txns
│   ├── accounts/
│   │   ├── page.tsx           ← Account list
│   │   ├── new/
│   │   │   └── page.tsx       ← Create account
│   │   └── [accountId]/
│   │       └── page.tsx       ← Account detail + transaction table
│   ├── transfer/
│   │   └── page.tsx           ← Transfer multi-step flow
│   ├── deposit/
│   │   └── [accountId]/
│   │       └── page.tsx       ← Deposit flow
│   ├── withdraw/
│   │   └── [accountId]/
│   │       └── page.tsx       ← Withdraw flow
│   └── profile/
│       └── page.tsx           ← User profile
│
└── api/
    └── [...]/                 ← Next.js Route Handlers (optional BFF layer)
```

### Navigation Structure

```
Bottom Nav (Mobile)            Sidebar (Desktop)
─────────────────              ──────────────────
[Home]    [Transfer]           Dashboard
[Accounts][Profile]            Accounts
                               Transfer
                               Profile
```

---

## 4. User Flows

### 4.1 Registration Flow

```
/register
    │
    ├── React Hook Form + Zod validation (client-side, real-time)
    │       │
    │       ├── [Error: zod] field-level inline errors
    │       ├── [Error: 409 DUPLICATE_EMAIL] → inline error on email field
    │       └── [Success] → toast via shadcn/ui Sonner → redirect /login
```

### 4.2 Login Flow

```
/login
    │
    ├── React Hook Form + Zod
    │       │
    │       ├── [Error: 401] → shadcn/ui Alert "Email or password is incorrect"
    │       └── [Success] → store JWT → redirect /dashboard
```

### 4.3 Transfer Flow (Critical — Multi-Step)

```
STEP 1: /transfer — Fill form (React Hook Form + Zod)
    ├── shadcn/ui Select for "From" account
    ├── shadcn/ui Input for "To" account number
    ├── Amount Input (formatted with Intl.NumberFormat)
    ├── shadcn/ui Textarea for reference
    └── "Review" button (disabled until form.formState.isValid) →

STEP 2: Review — read-only summary card
    ├── shadcn/ui Card showing all transfer details
    ├── Balance after calculation shown
    ├── [Back] → preserve form state (React Hook Form keeps values)
    └── [Confirm & Send] with Motion loading animation →

STEP 3: Processing
    ├── Motion animate presence — full overlay
    ├── Idempotency key generated once per submit attempt
    └── →

STEP 4: Result
    ├── [Success] → Motion checkmark animation + confetti (optional)
    └── [Error] → shadcn/ui Alert with mapped error message
```

---

## 5. Screen Inventory

| Screen ID | Screen Name             | Route                        | Auth | Priority |
|-----------|-------------------------|------------------------------|------|----------|
| SCR-01    | Login                   | `/login`                     | ❌   | P0       |
| SCR-02    | Register                | `/register`                  | ❌   | P0       |
| SCR-03    | Dashboard               | `/dashboard`                 | ✅   | P0       |
| SCR-04    | Account Detail          | `/accounts/[accountId]`      | ✅   | P0       |
| SCR-05    | Create Account          | `/accounts/new`              | ✅   | P0       |
| SCR-06    | Transfer — Input        | `/transfer`                  | ✅   | P0       |
| SCR-07    | Transfer — Review       | `/transfer` (step 2)         | ✅   | P0       |
| SCR-08    | Transfer — Result       | `/transfer` (step 3)         | ✅   | P0       |
| SCR-09    | Deposit                 | `/deposit/[accountId]`       | ✅   | P0       |
| SCR-10    | Withdraw                | `/withdraw/[accountId]`      | ✅   | P0       |
| SCR-11    | Profile                 | `/profile`                   | ✅   | P1       |
| SCR-12    | 404 Not Found           | `not-found.tsx`              | —    | P1       |
| SCR-13    | Error Boundary          | `error.tsx`                  | —    | P1       |

---

## 6. Functional Requirements per Screen

### SCR-01 — Login

| Req ID   | Requirement                                                                       |
|----------|-----------------------------------------------------------------------------------|
| SCR01-01 | React Hook Form with Zod schema: `email` (z.string().email()), `password` (z.string().min(1)) |
| SCR01-02 | shadcn/ui `<Button>` disabled when `!form.formState.isValid` or `isSubmitting`    |
| SCR01-03 | On 401: shadcn/ui `<Alert variant="destructive">` — "Email or password is incorrect" |
| SCR01-04 | Loading: shadcn/ui `<Button disabled>` with `<Loader2 className="animate-spin">` from lucide-react |
| SCR01-05 | On success: store JWT → `router.push('/dashboard')`                               |
| SCR01-06 | shadcn/ui `<Input type="password">` with show/hide toggle                         |

---

### SCR-03 — Dashboard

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

### SCR-04 — Account Detail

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

### SCR-06/07/08 — Transfer Flow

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

## 7. Global UI Requirements

### 7.1 Auth Guard (Next.js Middleware)

```typescript
// middleware.ts — runs on Edge Runtime
// Protected routes redirect to /login if no valid JWT
// /login and /register redirect to /dashboard if already authenticated
```

### 7.2 Loading States

All async operations must show loading. **Never show a blank screen.**

| Operation          | shadcn/ui Component                                  |
|--------------------|------------------------------------------------------|
| Page initial load  | `<Skeleton>` placeholders matching layout            |
| Form submit        | `<Button disabled>` + `<Loader2 className="animate-spin">` |
| Transfer confirm   | Motion full-screen overlay "Sending money..."        |
| Balance refresh    | React Query background refetch indicator             |

### 7.3 Toast / Notification

Use **shadcn/ui Sonner** (built-in toast system):

```typescript
import { toast } from 'sonner'

toast.success('500,000 VND deposited')
toast.error('Transfer failed — insufficient balance')
```

### 7.4 Form Validation Strategy

All forms use **React Hook Form + Zod**. Never write custom validation logic in components.

```typescript
// Validation errors shown via shadcn/ui <FormMessage>
// which reads from form.formState.errors automatically
```

### 7.5 Accessibility

- shadcn/ui components are ARIA-compliant by default (Radix UI primitives)
- Focus management in modals/sheets handled by Radix UI
- All custom inputs must include `<FormLabel>` (shadcn/ui)
- Touch targets: minimum 44×44px (shadcn/ui default buttons meet this)

---

## 8. Responsive & Platform Requirements

| Breakpoint  | Width       | Layout                                              |
|-------------|-------------|-----------------------------------------------------|
| Mobile      | < 768px     | Single column; bottom tab nav; full-width cards      |
| Tablet      | 768–1024px  | 2-column optional; top or bottom nav                |
| Desktop     | > 1024px    | shadcn/ui sidebar nav; multi-column dashboard       |

### Tailwind CSS v4 Breakpoint Usage

```typescript
// Use Tailwind v4 responsive utilities
// sm: md: lg: xl: — same breakpoint system as v3
// New in v4: @container queries for component-level responsive design
```

### Platform Targets

| Platform    | Priority | Notes                                             |
|-------------|----------|---------------------------------------------------|
| Mobile Web  | P0       | iOS Safari 16+, Chrome Android; Next.js PWA-ready |
| Desktop Web | P1       | Chrome, Firefox, Safari (latest 2 versions)       |

---

*Frontend UI Requirements v2.0 — Mini Digital Banking Platform*
