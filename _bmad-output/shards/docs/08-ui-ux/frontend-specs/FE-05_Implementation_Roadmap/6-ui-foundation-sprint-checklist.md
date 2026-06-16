# 6. UI Foundation Sprint Checklist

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
