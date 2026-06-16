# 3. Missing Screen Specs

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
