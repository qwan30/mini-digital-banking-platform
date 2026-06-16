# Validation Rules

| Field | Rule |
|---|---|
| Amount | Required, decimal, minimum `0.01` |
| Account IDs | Required UUIDs |
| Account type | Phase 1 supports `CHECKING`, `SAVINGS`, and `CURRENT` |
| Currency | Phase 1 supports `VND` only |
| Transfer idempotency key | Required request header |
| Authenticated identity | Derived from JWT subject, not request body |
| Transaction history response | Phase 1 returns list envelope; UI must not require server `totalElements` unless the API is changed |
| Admin status change | Requires admin role and non-empty reason |
