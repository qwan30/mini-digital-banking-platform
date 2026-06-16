# Endpoints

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
| API-011 | POST | `/auth/refresh` | Refresh session | Refresh token/session request | `200 ApiResponse<TokenResponse>` |
| API-012 | POST | `/auth/logout` | JWT or refresh session | None or refresh token/session handle | `204 No Content` or `200 ApiResponse<Void>` |
| API-013 | GET | `/admin/users` | Admin JWT | filters TBD | `200 ApiResponse<List<AdminUserResponse>>` |
| API-014 | GET | `/admin/accounts` | Admin JWT | filters TBD | `200 ApiResponse<List<AdminAccountResponse>>` |
| API-015 | PATCH | `/admin/accounts/{id}/status` | Admin JWT | `{ "status": "ACTIVE|FROZEN|CLOSED", "reason": "..." }` | `200 ApiResponse<AccountResponse>` |
| API-016 | GET | `/admin/audit-log` | Admin JWT | filters TBD | `200 ApiResponse<List<AuditLogResponse>>` |
