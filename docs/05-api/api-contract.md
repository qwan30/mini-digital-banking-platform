# API Contract

| Field | Value |
|---|---|
| Project | Mini Digital Banking Platform |
| Base URL | `http://localhost:8080/api/v1` |
| Auth | Bearer JWT except public auth endpoints |
| Status | Aligned for implemented backend/customer frontend contract; admin frontend and audit read API remain planned |
| Last updated | 2026-06-17 |

## Headers

| Header | Required | Applies To | Notes |
|---|---:|---|---|
| `Content-Type: application/json` | Yes | Requests with body | POST requests |
| `Authorization: Bearer <token>` | Yes | Protected endpoints | All except register/login/refresh/logout |
| `X-Idempotency-Key` | Yes | `POST /transactions/transfer` | Prevents duplicate transfer execution. Deposit/withdraw idempotency is tracked as a hardening decision. |
| `X-Correlation-Id` | No | All endpoints | Echoed or generated for tracing |

## Endpoints

| ID | Method | Path | Auth | Request | Success |
|---|---|---|---|---|---|
| API-001 | POST | `/auth/register` | Public | `RegisterUserRequest` | `201 ApiResponse<UserResponse>` |
| API-002 | POST | `/auth/login` | Public | `LoginRequest` | `200 ApiResponse<TokenResponse>` |
| API-003 | GET | `/users/me` | JWT | None | `200 ApiResponse<UserResponse>` |
| API-004 | POST | `/accounts` | JWT | Optional `CreateAccountRequest` | `201 ApiResponse<AccountResponse>` |
| API-005 | GET | `/accounts` | JWT | None | `200 ApiResponse<List<AccountResponse>>` |
| API-006 | GET | `/accounts/{id}` | JWT | Path UUID | `200 ApiResponse<AccountResponse>` |
| API-007 | POST | `/accounts/{id}/deposit` | JWT | `{ "amount": 1000.00 }` | `200 ApiResponse<TransactionResponse>` |
| API-008 | POST | `/accounts/{id}/withdraw` | JWT | `{ "amount": 1000.00 }` | `200 ApiResponse<TransactionResponse>` |
| API-009 | GET | `/accounts/{id}/transactions` | JWT | `type`, `from`, `to`, `page`, `size` | `200 ApiResponse<List<TransactionResponse>>` |
| API-010 | POST | `/transactions/transfer` | JWT + idempotency | Transfer request body | `201 ApiResponse<TransferResponse>` |
| API-011 | POST | `/auth/refresh` | Public refresh token | `{ "refreshToken": "..." }` | `200 ApiResponse<TokenResponse>` |
| API-012 | POST | `/auth/logout` | Public refresh token | `{ "refreshToken": "..." }` | `204 No Content` |
| API-013 | GET | `/admin/users` | Admin JWT | Optional future query filters; current backend supports list response | `200 ApiResponse<List<AdminUserResponse>>` |
| API-014 | GET | `/admin/accounts` | Admin JWT | Optional future query filters; current backend supports list response | `200 ApiResponse<List<AdminAccountResponse>>` |
| API-015 | PATCH | `/admin/accounts/{accountId}/status` | Admin JWT | `{ "status": "ACTIVE|FROZEN|CLOSED", "reason": "..." }` | `200 ApiResponse<AdminAccountStatusResponse>` |
| API-016 | GET | `/admin/audit-log` | Admin JWT | Planned filter shape to be defined with endpoint implementation | `200 ApiResponse<List<AuditLogResponse>>` |

## Current Implementation Status

| Area | Status | Notes |
|---|---|---|
| API-001 to API-015 | Implemented | Controllers exist for auth, user profile, accounts, deposit, withdraw, transaction history, transfer, refresh, logout, and admin user/account/status actions. |
| API-016 | Planned | Dedicated audit writes exist; admin audit-log read endpoint and response schema remain pending. |
| Account type | Implemented | Backend account creation accepts `CHECKING`, `SAVINGS`, and `CURRENT`; account type is stored in domain, API response, and schema. |
| VND-only enforcement | Implemented in domain/API | Account creation rejects non-VND currency in domain/application flow; database-level currency check remains a later hardening option. |
| Transaction history shape | Implemented and frontend-aligned | Backend returns `ApiResponse<List<TransactionResponse>>`; frontend transaction client and table consume the list envelope without requiring pagination metadata. |
| Auth response shape | Implemented and frontend-aligned | Backend login and refresh return `ApiResponse<TokenResponse>` with `accessToken`, `tokenType`, `expiresIn`, and `refreshToken`; frontend auth client unwraps `data` and stores the access/refresh token pair. |
| Transfer idempotency | Implemented | Header is required by `TransferController`; service replays stored response for duplicate keys. Same-key different-payload behavior follows the current replay evidence until a later contract deliberately changes it. |
| Static OpenAPI/Postman | Updated | `openapi.yaml` and the Postman collection cover refresh/logout, admin account management, transfer idempotency, account type, and shared envelopes. |
| Frontend client coverage | Customer-flow aligned | Frontend account/transaction clients cover implemented customer banking flows. Backend refresh/logout/admin endpoints exist, but current frontend auth client exports login/register and admin routes are not present. |

## Transfer Request

```json
{
  "fromAccountId": "00000000-0000-0000-0000-000000000001",
  "toAccountId": "00000000-0000-0000-0000-000000000002",
  "amount": 1000.00
}
```

## Validation Rules

| Field | Rule |
|---|---|
| Amount | Required, decimal, minimum `0.01` |
| Account IDs | Required UUIDs |
| Account type | Phase 1 supports `CHECKING`, `SAVINGS`, and `CURRENT` |
| Currency | Phase 1 supports `VND` only |
| Transfer idempotency key | Required request header |
| Authenticated identity | Derived from JWT subject, not request body |
| Refresh token lifecycle | Rotating DB-backed opaque refresh tokens; refresh revokes/replaces the submitted token; logout revokes the submitted token |
| Transaction history response | Phase 1 returns list envelope; UI must not require server `totalElements` unless the API is changed |
| Admin status change | Requires admin role and non-empty reason |

## Phase 1 Contract Decisions

- Swagger/OpenAPI must be complete enough for frontend integration and reviewer execution in Phase 1.
- Transaction history is an immutable ledger view.
- Mocked UI tests may exist, but real-stack API behavior must be documented separately.
- Admin/back-office backend API is part of the Phase 1 target spec. Frontend admin routes and audit-log read API remain planned work.
- Refresh token/session lifecycle uses rotating DB-backed opaque refresh tokens.

## Cross-References

- Requirements: [../03-requirements/functional-requirements.md](../03-requirements/functional-requirements.md)
- API/UI Matrix: [api-ui-contract-matrix.md](api-ui-contract-matrix.md)
- Errors: [error-codes.md](error-codes.md)
- OpenAPI: [openapi.yaml](openapi.yaml)
