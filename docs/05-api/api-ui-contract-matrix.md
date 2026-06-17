# API-UI Contract Matrix

| Field | Value |
|---|---|
| Project | Mini Digital Banking Platform |
| Status | Implemented customer backend/frontend contract aligned; backend admin framework exists; admin frontend remains planned |
| Last updated | 2026-06-16 |

## Contract Rules

- This matrix maps screens to backend endpoints so UI, API, tests, and docs stay aligned.
- `Mock OK` means UI/component tests may mock data for fast feedback.
- `Real API Required` means release evidence must use the actual backend/database.
- Phase 1 transaction history uses `ApiResponse<List<TransactionResponse>>`; UI must not require server pagination metadata until the backend contract changes.
- Admin rows describe backend-supported or planned contract targets. They are not evidence that `app/frontend/src/app/(admin)` routes exist.

## Screen to Endpoint Map

| Screen ID | Screen | Endpoints | Mock OK | Real API Required | Required States |
|---|---|---|---:|---:|---|
| SCR-001 | Landing/root | None or `GET /actuator/health` for status badge if implemented | Yes | No | Default, unavailable API if status shown |
| SCR-002 | Login/session | `POST /auth/login`, `POST /auth/refresh`, `POST /auth/logout` | Yes | Yes | Empty, validation error, invalid credentials, loading, success, refresh rotation, logout |
| SCR-003 | Register | `POST /auth/register` | Yes | Yes | Empty, validation error, duplicate email, loading, success |
| SCR-004 | Dashboard | `GET /users/me`, `GET /accounts`, optional recent `GET /accounts/{id}/transactions` | Yes | Yes | Loading, no accounts, account summary, API error |
| SCR-005 | Account list | `GET /accounts` | Yes | Yes | Loading, empty, account cards/table, forbidden/unauthorized |
| SCR-006 | New account | `POST /accounts` | Yes | Yes | Type selection, VND-only currency, validation, loading, success |
| SCR-007 | Account detail and ledger | `GET /accounts/{id}`, `GET /accounts/{id}/transactions` | Yes | Yes | Loading, not found, forbidden, ledger list, filtered list, empty ledger |
| SCR-008 | Deposit | `GET /accounts/{id}`, `POST /accounts/{id}/deposit` | Yes | Yes | Amount validation, loading, success, insufficient/invalid account state |
| SCR-009 | Withdraw | `GET /accounts/{id}`, `POST /accounts/{id}/withdraw` | Yes | Yes | Amount validation, loading, success, insufficient balance, invalid account state |
| SCR-010 | Transfer | `GET /accounts`, `POST /transactions/transfer` with `X-Idempotency-Key` | Yes | Yes | Source selection, destination entry, review, confirm, success, idempotent replay/conflict |
| SCR-011 | Profile | `GET /users/me` | Yes | Yes | Loading, profile display, unauthorized |
| SCR-012 | Admin dashboard | `GET /admin/users`, `GET /admin/accounts`; audit-log read endpoint remains planned | Yes | Yes before admin release | Unauthorized customer, admin summary, empty states |
| SCR-013 | Admin account review | `GET /admin/accounts`, `PATCH /admin/accounts/{id}/status` | Yes | Yes before admin release | Filter, account detail, status change reason, success, forbidden |
| SCR-014 | Audit log | Planned `GET /admin/audit-log`; dedicated audit writes already exist | Yes | Yes before admin release | Loading, filtered log list, empty, forbidden |

## Data Shape Expectations

| Area | Phase 1 Shape |
|---|---|
| API envelope | `ApiResponse<T>` with `data`, optional `pagination`, and required `meta`; transaction history does not include pagination metadata in Phase 1 |
| Auth token | `accessToken`, `tokenType`, `expiresIn`, `refreshToken` inside `ApiResponse<TokenResponse>` |
| Account | `accountId`, `userId`, `accountNumber`, `accountType`, `currency`, `balance`, `status`, `createdAt` |
| Account type | `CHECKING`, `SAVINGS`, `CURRENT` |
| Account status | `ACTIVE`, `FROZEN`, `CLOSED` |
| Currency | `VND` only |
| Transaction | `transactionId`, `accountId`, `type`, `amount`, `balanceBefore`, `balanceAfter`, optional `description`, `createdAt`; UI treats currency as VND fallback because backend transaction response has no currency field |
| Transaction history | List envelope, newest first unless otherwise documented |
| Transfer | Request body only includes `fromAccountId`, `toAccountId`, and `amount`; `X-Idempotency-Key` is required; response uses `TransferResponse` with `transferId` and both final balances |
| Admin status change | Target status and reason; every successful change creates audit log entry |
| Audit log writes | `actor`, `target`, `action`, `result`, `correlationId`, `reason`, `createdAt`; admin read endpoint remains planned |

## Mock vs Real API Policy

| Test/Doc Type | Mocked Data Allowed | Must Also Have Real API Evidence |
|---|---:|---:|
| Component/unit tests | Yes | No |
| Hook/schema tests | Yes | No |
| UI visual/wireframe examples | Yes, label as sample | No |
| Browser E2E release evidence | No | Yes |
| Docker Compose smoke | No | Yes |
| Reviewer demo runbook | No | Yes |

## Contract Gaps to Resolve

| Gap ID | Gap | Target Decision |
|---|---|---|
| C-GAP-001 | Static OpenAPI was too summary-level for final Phase 1 review. | Resolved in Phase 4 with endpoint, envelope, admin, refresh/logout, and error schemas. |
| C-GAP-002 | Frontend table docs and types mentioned pagination metadata in some places. | Resolved in Phase 4: transaction history remains a list envelope. |
| C-GAP-003 | Admin/back-office API was not implemented. | Resolved for backend user/account/status endpoints; frontend admin screens and audit read endpoint remain later work. |
| C-GAP-004 | Refresh/session API contract was not finalized. | Resolved: rotating DB-backed opaque refresh tokens with logout revocation. |
| C-GAP-005 | Deposit/withdraw idempotency is not finalized. | Decide during money-movement hardening. |
