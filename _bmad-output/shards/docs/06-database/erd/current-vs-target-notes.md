# Current vs Target Notes

- `users`, `accounts`, `transactions`, and `idempotency_log` are backed by current Flyway migrations.
- `accounts.type` is a Phase 1 target for `CHECKING`, `SAVINGS`, and `CURRENT`; it is not present in the current migration yet.
- `audit_log` is a Phase 1 target for security and admin auditability; it is not present in the current migration yet.
