# 2. Screen Registry & Unified Navigation

**Problem**: Screen IDs, routes, and auth requirements are scattered and inconsistent.

- FE-01 uses `SCR-01`, `SCR-02`, etc. in `/routes` column.
- `screen-list.md` uses `SCR-001`, `SCR-002` (different numbering).
- Routes are scattered: `(public)` vs `(auth)` folder structure not clearly mapped.
- Admin screens (`SCR-012–014`) are mentioned but not specced.

**Decision**: Create a single **`screen-registry.md`** canonical source.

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
| SCR-012 | `/admin/users` | Private (admin) | P1 | `AdminUsersPage` | `GET /admin/users` | @frontend |
| SCR-013 | `/admin/accounts` | Private (admin) | P1 | `AdminAccountsPage` | `GET /admin/accounts` | @frontend |
| SCR-014 | `/admin/transactions` | Private (admin) | P1 | `AdminTransactionsPage` | `GET /admin/transactions` | @frontend |
```

**Link in FE-01, FE-03, wireframe-spec.md**: "See screen-registry.md for canonical route and auth mapping."

---
