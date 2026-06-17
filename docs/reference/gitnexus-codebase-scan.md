# GitNexus Codebase Scan

**Status:** code-intelligence snapshot for committed `HEAD` plus source metrics refreshed on 2026-06-17.
**Primary source:** GitNexus index for `mini-digital-banking-platform`, verified with source, config, and test inventories.

## 1. GitNexus Index

| Field | Current value |
| --- | --- |
| Repository | `D:\projects\mini-digital-banking-platform` |
| Indexed commit | Current `HEAD` at the 2026-06-17 `npx.cmd gitnexus status` check |
| Index freshness | Up to date after `npx.cmd gitnexus analyze . --index-only` |
| Indexed files | 1,514 |
| Graph nodes | 7,437 |
| Graph edges | 11,833 |
| Clusters | 161 |
| Execution flows | 225 |
| Embeddings | 0 |

## 2. Current Architecture Shape

The backend is a five-module Maven reactor:

```text
controller -> application -> domain
infrastructure -> domain
start -> domain + infrastructure + application + controller
```

The frontend is a Next.js App Router application under `app/frontend/src/app`, with typed API clients under `app/frontend/src/api` and Playwright specs under `app/frontend/e2e`.

## 3. Source Anchors

| Area | GitNexus/source anchors | Documentation meaning |
| --- | --- | --- |
| Auth/session | `AuthController`, `AuthServiceImpl`, `SecurityConfig`, `AuthControllerTest`, `AuthServiceImplTest`, `V6__create_refresh_tokens.sql` | Register/login, refresh rotation, logout revocation, JWT security, and session tests exist. |
| Accounts | `AccountController`, `AccountServiceImpl`, `CreateAccountCommand`, `AccountServiceImplTest` | Account create/list/detail and VND/account-type behavior are implemented for customer workflows. |
| Money movement | `TransactionController`, `TransactionServiceImpl`, `TransferController`, `TransferServiceImpl`, `AccountJpaRepository.findByIdForUpdate` | Deposit, withdraw, transaction history, transfer, balance checks, and pessimistic locking exist. |
| Idempotency | `TransferController`, `TransferServiceImpl`, `V4__create_idempotency_log.sql`, `TransferIdempotencyIT` | Transfer requires `X-Idempotency-Key` and replays duplicate successful transfer responses. |
| Admin/back-office | `AdminController`, `AdminServiceImpl`, `SecurityConfigTest`, `AdminControllerTest` | Backend admin user/account/status APIs exist and require admin role. |
| Audit logging | `AuditLog`, `AuditServiceImpl`, `AuditLogRepositoryAdapter`, `AuditLogRepositoryIT`, `V7__create_audit_log.sql` | Dedicated audit writes exist; admin audit-log read API remains planned. |
| Frontend customer workflows | `login/page.tsx`, `register/page.tsx`, `dashboard/page.tsx`, `accounts`, `deposit`, `withdraw`, `transfer`, `profile`, `account.api.ts`, `transaction.api.ts` | Customer workflow routes and typed account/transaction clients exist. |
| Frontend auth client | `app/frontend/src/api/auth.api.ts` | Current auth client exposes login/register. Backend refresh/logout endpoints exist but are not mirrored as frontend auth-client exports. |

## 4. Route And API Reality

| Contract area | Current source-backed state |
| --- | --- |
| Auth API | `POST /api/v1/auth/register`, `POST /api/v1/auth/login`, `POST /api/v1/auth/refresh`, `POST /api/v1/auth/logout` |
| User API | `GET /api/v1/users/me` |
| Account API | `POST /api/v1/accounts`, `GET /api/v1/accounts`, `GET /api/v1/accounts/{id}` |
| Money movement API | `POST /api/v1/accounts/{id}/deposit`, `POST /api/v1/accounts/{id}/withdraw`, `GET /api/v1/accounts/{id}/transactions` |
| Transfer API | `POST /api/v1/transactions/transfer` with `X-Idempotency-Key` |
| Admin API | `GET /api/v1/admin/users`, `GET /api/v1/admin/accounts`, `PATCH /api/v1/admin/accounts/{accountId}/status` |
| Audit read API | Planned; audit writes and repository persistence exist. |
| Frontend admin routes | Planned contract targets; no `app/frontend/src/app/(admin)` route tree exists. |

## 5. Queries Used

```powershell
npx.cmd gitnexus status
npx.cmd gitnexus query "auth register login refresh logout JWT refresh token audit logging security config frontend auth client" -r mini-digital-banking-platform -g "Find auth/session documentation anchors" -c "Documentation refresh"
npx.cmd gitnexus query "account create list detail owner access account type VND account controller frontend account pages" -r mini-digital-banking-platform -g "Find account lifecycle anchors" -c "Documentation refresh"
npx.cmd gitnexus query "deposit withdraw transfer ledger idempotency transactions balance pessimistic locking audit" -r mini-digital-banking-platform -g "Find money movement anchors" -c "Documentation refresh"
npx.cmd gitnexus query "admin users accounts account status audit log role admin frontend admin pages" -r mini-digital-banking-platform -g "Find admin and audit anchors" -c "Documentation refresh"
```

## 6. Evidence Boundaries

- This scan proves source shape and GitNexus index freshness, not a fresh full test rerun.
- Full local validation pass evidence remains dated 2026-05-25 unless commands are rerun.
- Hosted GitHub Actions status, production deployment, regulated banking compliance, adoption, and live operations are not claimed from this workspace.
