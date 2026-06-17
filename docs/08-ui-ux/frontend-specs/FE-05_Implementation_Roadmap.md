# Frontend Implementation Roadmap
## Mini Digital Banking Platform — FE-DOC-05

---

| Field      | Value                                                    |
|------------|----------------------------------------------------------|
| Project    | Mini Digital Banking Platform                            |
| Version    | 1.0                                                      |
| Audience   | Frontend Lead, Senior Developer                          |
| Purpose    | Clarity on setup, dependencies, screen registry, state matrix before coding |
| Date       | 2026-05-22                                               |

---

## Executive Summary

The UI documentation suite (FE-01 to FE-04) is **7.5/10 implementation-ready**: clear product tone, user flows, screen inventory, design system, shadcn/ui mapping, React Query patterns, Zod validation, and accessibility targets are defined.

**However, jumping directly into per-screen coding risks**: style inconsistency, scope creep, duplicate component definitions, shadcn component confusion, and accessibility gaps. 

**Before implementing screens, execute a UI Foundation Sprint** to establish shared infrastructure, choke clarity on contradictions (font, dark mode, screen IDs), and baseline component contracts.

---

## 1. Pre-Implementation Decisions

### 1.1 Dependencies: shadcn/ui (DO INSTALL), NOT MUI

**Decision**: Install and commit shadcn/ui components at the start. Do NOT default-install Material UI.

**Rationale**:
- Project stack is `Next.js + React + TypeScript + Tailwind v4 + shadcn/ui + Motion + TanStack Query + RHF/Zod`.
- shadcn/ui is a **code distribution system**, not a runtime CDN library. The `shadcn add` CLI copies component code into your project at development time, not runtime. You own the code and can customize it.
- MUI would add `@mui/material`, `@emotion/react`, `@emotion/styled`—additional bundle overhead, style conflicts with Tailwind, and cognitive load.
- For this project, you already chose **TanStack Table + shadcn Table**; mixing MUI is redundant.

**Action**: Run on day 1 of UI Foundation Sprint.

```bash
# Install core dependencies
npm install \
  @tanstack/react-query \
  @tanstack/react-table \
  react-hook-form \
  @hookform/resolvers \
  zod \
  axios \
  next-themes \
  motion \
  recharts \
  zustand \
  sonner \
  lucide-react

# Initialize shadcn/ui
npx shadcn@latest init

# Add component suite
npx shadcn@latest add \
  button card input label form \
  select sheet dialog alert badge \
  skeleton separator sonner \
  avatar dropdown-menu \
  table pagination \
  date-picker textarea tooltip popover calendar \
  alert-dialog progress checkbox radio-group tabs \
  breadcrumb scroll-area command
```

**Commit all to repo**: `components.json`, `tsconfig.json` updates, `globals.css`, all generated component code under `src/components/ui/`.

---

### 1.2 Font Stack: Chop the Aeonik Pro Contradiction

**Contradiction in docs**:
- FE-02 imports `Aeonik_Pro` as if from Google Fonts (`next/font/google`).
- `design-system.md` recommends **Inter Display / General Sans** as open-source alternatives.

**Decision**: Use **Inter as the sole font stack** for Phase 1 until Aeonik Pro is licensed.

**Rationale**:
- `design-system.md` is correct: Inter is open-source, available from Google Fonts, and is the declared fallback in the Revolut spec.
- Aeonik Pro is a commercial/proprietary font; importing it via `next/font/google` is incorrect. If you license it later, use `next/font/local`.
- Inter at weight 400 (body), 600 (headings), 700 (emphatic) covers all needs.

**Action in FE-02**:
```typescript
// src/app/layout.tsx
import { Inter } from 'next/font/google'

const inter = Inter({
  subsets: ['latin'],
  display: 'swap',
})

export default function RootLayout({
  children,
}: {
  children: React.ReactNode
}) {
  return (
    <html lang="en" suppressHydrationWarning>
      <body className={inter.className}>{children}</body>
    </html>
  )
}
```

---

### 1.3 Dark Mode: Chop the Scope Contradiction

**Contradiction in docs**:
- FE-02 says setup `next-themes` for dark mode support.
- `design-system.md` says dark mode toggle is out of scope Phase 1.

**Decision**: Setup `next-themes` infrastructure now, but **dark mode toggle is NOT exposed to users in Phase 1**. System defaults to light mode.

**Rationale**:
- Setting up `next-themes` now prevents costly refactors later (CSS, Tailwind dark: prefix adoption, modal accessibility).
- Hiding the toggle (removing from nav/settings) is trivial; infrastructure cost is upfront.
- Phase 2 can flip the toggle visible without code restructure.

**Action**:
1. Install and setup `next-themes` in `layout.tsx`.
2. Add `data-theme="light"` to `<html>` by default; never expose user toggle in Phase 1.
3. Add colour tokens for dark mode surfaces in `globals.css` (ready for Phase 2), but don't style screens in dark mode yet.

---

## 2. Screen Registry & Unified Navigation

**Problem**: Screen IDs, routes, and auth requirements are scattered and inconsistent.

- FE-01 uses `SCR-01`, `SCR-02`, etc. in `/routes` column.
- `screen-list.md` uses `SCR-001`, `SCR-002` (different numbering).
- Routes are scattered: `(public)` vs `(auth)` folder structure not clearly mapped.
- Admin screens (`SCR-012–014`) are mentioned but not specced.

**Decision**: Use **`screen-registry.md`** as the canonical route/source inventory.

**Action**: Populate with table:

```markdown
| Screen ID | Route Path | Auth | Priority | Component | API Calls | Owner |
|---|---|---|---|---|---|---|
| SCR-001 | `/login` | Public | P0 | `LoginPage` | `POST /auth/login` | @frontend |
| SCR-002 | `/register` | Public | P0 | `RegisterPage` | `POST /auth/register` | @frontend |
| SCR-003 | `/dashboard` | Private | P0 | `DashboardPage` | `GET /users/me`, `GET /accounts` | @frontend |
| SCR-004 | `/accounts` | Private | P0 | `AccountListPage` | `GET /accounts` | @frontend |
| SCR-005 | `/accounts/new` | Private | P0 | `CreateAccountPage` | `POST /accounts` | @frontend |
| SCR-006 | `/accounts/:id` | Private | P0 | `AccountDetailPage` | `GET /accounts/:id`, `GET /transactions?account=:id` | @frontend |
| SCR-007 | `/transfer` | Private | P0 | `TransferPage` | `POST /transfers` (idempotency) | @frontend |
| SCR-008 | `/deposit` | Private | P0 | `DepositPage` | `POST /deposits` | @frontend |
| SCR-009 | `/withdraw` | Private | P0 | `WithdrawPage` | `POST /withdrawals` | @frontend |
| SCR-010 | `/profile` | Private | P0 | `ProfilePage` | `GET /users/me`, `PATCH /users/me` | @frontend |
| SCR-011 | `(error)` | All | P1 | `ErrorBoundary`, `404`, `500` | — | @frontend |
| SCR-012 | Planned `/admin` | Private (admin) | P1 | `AdminDashboardPage` | `GET /admin/users`, `GET /admin/accounts` | @frontend |
| SCR-013 | Planned `/admin/accounts` | Private (admin) | P1 | `AdminAccountsPage` | `GET /admin/accounts`, `PATCH /admin/accounts/{accountId}/status` | @frontend |
| SCR-014 | Planned `/admin/audit-log` | Private (admin) | P1 | `AdminAuditLogPage` | Planned `GET /admin/audit-log` | @frontend |
```

Current source inventory on 2026-06-16 has no `app/frontend/src/app/(admin)` route group. Admin rows are roadmap targets, while backend admin APIs already exist.

**Link in FE-01, FE-03, wireframe-spec.md**: "See screen-registry.md for canonical route and auth mapping."

---

## 3. Missing Screen Specs

FE-03 has detailed specs for Login, Register, Dashboard. But several screens are **missing full spec**:

### 3.1 Account List (`/accounts`)
- Show all user accounts in a card grid or list.
- Each card: account number, type, status badge, balance (major hero), last transaction date.
- Empty state: "You have no accounts. Create one." → button to `/accounts/new`.
- CTA: "Create Account" floating action or header button.

**Add to FE-03**: Full SCR-004 spec with layout, shadcn components, Zod schema (if filterable), states.

### 3.2 Create Account (`/accounts/new`)
- Simple form: Account Type (radio), Currency (fixed to VND), confirm CTA.
- Success: redirect to `/accounts/:id` or toast + go back.
- Error: API error banner (duplicate account check if relevant).

**Add to FE-03**: Full SCR-005 spec.

### 3.3 Error Boundary & 404
- `<ErrorBoundary>` wraps all screens; catches JS errors, shows "Something went wrong" + error ID + retry button.
- 404 page: "Page not found. Go back to dashboard."
- 403: "You don't have permission to view this."
- Session expired: Modal with "Session ended. Log in again."

**Add to FE-03**: SCR-011 (error surfaces).

### 3.4 Empty States
- Dashboard with no accounts.
- Transaction history with no data.
- Transfer with no destination accounts (self only).

**Add to FE-03**: Pattern for each.

---

## 4. Money Precision: Standardize Type & Utility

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

## 5. Accessibility: From TBD to Acceptance Criteria

**Current state**: Accessibility checklist exists but is TBD for all screens.

**Decision**: Each screen spec in FE-03 must include **Accessibility Acceptance Criteria** section.

**Pattern**:
```markdown
### Accessibility Acceptance Criteria

- [ ] Form labels are visible and associated via `htmlFor` matching input `id`.
- [ ] Error messages are linked via `aria-describedby="inputId-error"`.
- [ ] Focus indicators are visible (min 3px ring).
- [ ] Interactive elements are reachable via Tab key.
- [ ] Form can be submitted via keyboard (Tab + Space/Enter).
- [ ] Screen reader announces form state (disabled, invalid, required).
- [ ] Colour is not the only indicator of status (e.g., error + red icon + text).
- [ ] All icons have `aria-label` or adjacent text.
- [ ] Modal has focus trap; Escape closes.
- [ ] Contrast ≥ 4.5:1 (normal text) checked via WebAIM.
```

**Mandatory for**: Login, Register, Transfer, Withdraw, Deposit, ProfilePanel.

---

## 6. UI Foundation Sprint Checklist

Before implementing the first screen, execute these tasks:

### Phase 1: Repository Setup (Day 1–2)

- [ ] Install all dependencies (see § 1.1).
- [ ] Initialize shadcn/ui; commit `components.json`, `globals.css`, `src/components/ui/`.
- [ ] Setup `next-themes` in `layout.tsx` (light mode default).
- [ ] Add Inter font via `next/font/google`.
- [ ] Create `src/config/motion-tokens.ts` (timing, easing, variants from design-system.md).
- [ ] Create `src/config/color-tokens.ts` (colour palette from design-system.md, Tailwind theme extension).
- [ ] Create `src/lib/money.ts` (MoneyAmount type, parsing, formatting).
- [ ] Create `src/lib/api-client.ts` (axios instance, interceptors, error mapping).
- [ ] Create `src/hooks/useMotionConfig.ts` (prefers-reduced-motion).
- [ ] Create app shell: `src/app/layout.tsx`, `src/app/(public)/layout.tsx`, `src/app/(private)/layout.tsx`.
- [ ] Setup providers: `src/components/providers.tsx` (React Query, next-themes, Sonner, Zustand).
- [ ] Create `src/components/app-shell.tsx` (top nav, breadcrumb, footer skeleton).

### Phase 2: Component Contracts (Day 3–4)

- [ ] Define `MoneyInput` component (wraps shadcn Input, Zod validation, formatting).
- [ ] Define `AccountCard` component (balance hero, type badge, status, layout).
- [ ] Define `TransactionRow` component (type icon, counterparty, amount, date, ledger safety).
- [ ] Define `ErrorBanner` component (API error, correlation ID, dismissible).
- [ ] Define `SuccessAlert` component (transaction confirm, amount, auto-dismiss).
- [ ] Define `LoadingSkeleton` component (card, row, input skeletons per screen).
- [ ] Define `ConfirmPanel` component (modal/drawer for irreversible actions).
- [ ] Define `StatusBadge` component (account/user status, not colour-only).
- [ ] Define `FormSection` component (group inputs, spacing, labels).
- [ ] Export all from `src/components/index.ts`.

### Phase 3: Screen State Matrix (Day 5)

- [ ] Create `screen-state-matrix.md`: for each screen, map states (default, loading, empty, validation error, API error, success, disabled, unauthorized, session expired).
- [ ] For each state, define UI change and API behaviour.
- [ ] Example:
  ```markdown
  | Screen | State | UI | API Call | Next Action |
  | Login | Initial | Email focused, button disabled | — | User types |
  | Login | Submitting | Button disabled, spinner visible | POST /auth/login | Await response |
  | Login | 401 Error | Alert visible, form enabled | — | User retries |
  | Login | Success | Redirect to /dashboard | — | App loads dashboard |
  ```

### Phase 4: Mock Data & Fixtures (Day 6)

- [ ] Create `src/fixtures/accounts.ts` (3–5 mock accounts, VND amounts).
- [ ] Create `src/fixtures/transactions.ts` (10–20 mock transactions, variety of types).
- [ ] Create `src/fixtures/users.ts` (mock users for admin screens).
- [ ] Create `src/mocks/handlers.ts` (MSW handlers for development, optional for E2E).
- [ ] Populate dashboard with mock data first, no API calls yet.

### Phase 5: Accessibility Baseline (Day 7)

- [ ] Run Lighthouse accessibility audit on Login (target ≥ 90).
- [ ] Test keyboard-only navigation on Login (Tab, Shift+Tab, Enter, Escape).
- [ ] Test screen reader (NVDA on Windows, VoiceOver on Mac) on Login form.
- [ ] Verify all form labels, error messages, button text are accessible.
- [ ] Check contrast on all colour pairs (WebAIM Contrast Checker).
- [ ] Document baseline findings in `accessibility-baseline.md`.

---

## 7. Component Contract Spec Template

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

## 8. Accessibility & QA Checklist

### Pre-Launch Screen QA

For each screen, before marking "done":

**Mobile (390px, 425px)**
- [ ] Layout single column, no horizontal scroll.
- [ ] Touch targets ≥ 44px (buttons, inputs, links).
- [ ] Form can be submitted via keyboard + touch.
- [ ] Modals have close button accessible.

**Tablet (768px, 1024px)**
- [ ] 2-up grid if applicable (accounts, transactions).
- [ ] Nav adapts (hamburger or visible).

**Desktop (1440px)**
- [ ] Max content width ~1200px.
- [ ] Whitespace reasonable.

**Keyboard Navigation**
- [ ] Tab order logical (left-to-right, top-to-bottom).
- [ ] All buttons/inputs/links reachable via Tab.
- [ ] Escape closes modal/drawer.
- [ ] Enter submits forms.

**Accessibility (Lighthouse + Manual)**
- [ ] Lighthouse Accessibility ≥ 90.
- [ ] NVDA (Windows) / VoiceOver (Mac) reads all labels, errors, status.
- [ ] Colour contrast ≥ 4.5:1 (normal text), ≥ 3:1 (large text).
- [ ] No colour-only status indicators (use icon + text).
- [ ] `prefers-reduced-motion: reduce` respected (animations disabled).

**Error & Empty States**
- [ ] Error messages visible, not buried.
- [ ] Empty states have actionable next step (button, link).
- [ ] Loading state does not trap keyboard.

---

## 9. Recommended Screen Build Order

1. **Login / Register** (2 days) — Foundation for all other screens. No API integration yet (use mock POST handler if needed).
2. **Dashboard** (2 days) — Hero view, empty state, quick actions.
3. **Account List & Create Account** (1.5 days) — Simple CRUD, no money movement.
4. **Account Detail** (1.5 days) — Transaction list, filters, pagination.
5. **Transfer** (2 days) — Confirmation, idempotency, error retry.
6. **Deposit & Withdraw** (1 day) — Simpler than transfer; reuse transfer patterns.
7. **Profile** (0.5 days) — Update settings, logout.
8. **Error Boundary & 404** (0.5 days) — Global error handling.
9. **Admin Screens** (2 days, P1) — Dashboard, account status review, and audit-log read UI after the route group and audit read API are implemented.

**Total: ~13 days**, assuming 1 dev, starting after Foundation Sprint.

---

## 10. Known Contradictions Fixed

| Item | Old | New | Ref |
|---|---|---|---|
| Font | FE-02 imports Aeonik_Pro from Google; design-system recommends Inter Display. | Use Inter as sole font (open-source). Aeonik Pro is future if licensed. | § 1.2 |
| Dark Mode | FE-02 setup next-themes; design-system says out of scope. | Setup next-themes infrastructure; hide toggle in Phase 1; Phase 2 reveals it. | § 1.3 |
| Screen IDs | FE-01 uses SCR-01; screen-list.md uses SCR-001. | Unified in screen-registry.md (SCR-001 format). | § 2 |
| Money Precision | Docs say no parseFloat; examples use it. | Standardize via MoneyAmount type + utility. | § 4 |
| Accessibility | Checklist exists but all TBD. | Each screen must include Acceptance Criteria section (checkboxes). | § 5 |

---

## 11. Next Steps

1. **This week**: Approve decisions § 1–3 (font, dark mode, screen registry).
2. **Next week, Day 1–7**: Execute UI Foundation Sprint checklist (§ 6).
3. **Week 3**: Start Login/Register build (§ 9).
4. **Weekly**: QA each screen against checklist (§ 8).

**Owner**: Frontend Lead  
**Stakeholder review**: Architect, Product, Design  
**Estimated effort**: 1 dev-week (foundation) + 2 dev-weeks (screens) = 3 weeks to Phase 1 ready.

---

## Appendix: File Structure After Foundation Sprint

```
src/
├── app/
│   ├── layout.tsx                   ← next-themes, providers, Inter font
│   ├── (public)/
│   │   ├── layout.tsx
│   │   ├── login/page.tsx           ← SCR-001
│   │   └── register/page.tsx        ← SCR-002
│   ├── (private)/
│   │   ├── layout.tsx               ← auth guard, app shell
│   │   ├── dashboard/page.tsx       ← SCR-003
│   │   ├── accounts/
│   │   │   ├── page.tsx             ← SCR-004
│   │   │   ├── new/page.tsx         ← SCR-005
│   │   │   └── [id]/page.tsx        ← SCR-006
│   │   ├── transfer/page.tsx        ← SCR-007
│   │   ├── deposit/page.tsx         ← SCR-008
│   │   ├── withdraw/page.tsx        ← SCR-009
│   │   └── profile/page.tsx         ← SCR-010
│   ├── (error)/
│   │   ├── error.tsx                ← Error Boundary
│   │   └── not-found.tsx            ← 404
│   └── (admin)/                     ← planned, not present in current source
│       ├── layout.tsx               ← admin guard
│       ├── dashboard/page.tsx       ← SCR-012
│       ├── accounts/page.tsx        ← SCR-013
│       └── audit-log/page.tsx       ← SCR-014
├── components/
│   ├── ui/                          ← shadcn/ui (auto-generated)
│   ├── app-shell.tsx
│   ├── error-banner.tsx
│   ├── success-alert.tsx
│   ├── money-input.tsx
│   ├── account-card.tsx
│   ├── transaction-row.tsx
│   ├── confirm-panel.tsx
│   ├── status-badge.tsx
│   ├── loading-skeleton.tsx
│   ├── form-section.tsx
│   ├── providers.tsx
│   └── index.ts                     ← export all
├── config/
│   ├── motion-tokens.ts
│   ├── color-tokens.ts
│   └── api-config.ts
├── lib/
│   ├── money.ts
│   ├── api-client.ts
│   └── auth.ts
├── hooks/
│   ├── useMotionConfig.ts
│   ├── useAuth.ts
│   └── useApi.ts
├── fixtures/
│   ├── accounts.ts
│   ├── transactions.ts
│   └── users.ts
├── types/
│   ├── models.ts                    ← Account, Transaction, User types
│   ├── api.ts                       ← API request/response types
│   └── index.ts
└── styles/
    └── globals.css                  ← Tailwind, colour tokens, motion
```

---

## Document References

- [FE-01: UI Requirements](FE-01_UI_Requirements.md)
- [FE-02: Design System](FE-02_Design_System.md)
- [FE-03: Screen Specs](FE-03_Screen_Specs.md)
- [FE-04: API Integration Guide](FE-04_API_Integration_Guide.md)
- [Design System](../design-system.md)
- [Screen Registry](../screen-registry.md) *(to be created)*
- [Screen State Matrix](../screen-state-matrix.md) *(to be created)*
- [Accessibility Baseline](../accessibility-baseline.md) *(to be created after foundation)*
