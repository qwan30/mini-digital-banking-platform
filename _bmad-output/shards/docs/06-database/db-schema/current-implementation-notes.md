# Current Implementation Notes

- `users`, `accounts`, `transactions`, and `idempotency_log` have Flyway migrations.
- `transactions` is the current append-only financial ledger.
- `accounts.type` and `ck_accounts_type` are target design only; no current migration stores `CHECKING`, `SAVINGS`, or `CURRENT`.
- `ck_accounts_currency` is target design only; current migration stores `CHAR(3)` currency without a VND-only check.
- `audit_log` is target design only; no current migration or write service exists.
