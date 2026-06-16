# Current Implementation Status

| Area | Status | Notes |
|---|---|---|
| API-001 to API-010 | Implemented | Controllers exist for auth, user profile, accounts, deposit, withdraw, transaction history, and transfer. |
| API-011 to API-012 | Planned | Refresh/logout endpoints do not exist in backend code. |
| API-013 to API-016 | Planned | Admin/back-office endpoints do not exist in backend code. |
| Account type | Planned | Backend `CreateAccountRequest` accepts only `currency`; account type is not stored in domain or schema. |
| VND-only enforcement | In Progress | Docs target VND-only, but backend `CurrencyCode` enum includes `VND`, `USD`, and `EUR`, and the database migration has no VND-only check. |
| Transaction history shape | Implemented in backend, divergent in frontend | Backend returns `ApiResponse<List<TransactionResponse>>`; frontend `transaction.api.ts` still expects `PaginatedResponse<Transaction>`. |
| Auth response shape | Divergent in frontend | Backend login returns `ApiResponse<TokenResponse>`; frontend auth client expects a bare `AuthResponse` with token and user. |
| Transfer idempotency | Implemented | Header is required by `TransferController`; service replays stored response for duplicate keys. Payload-conflict behavior is not yet implemented. |
