# Constraints

| Constraint | Table | Meaning |
|---|---|---|
| `uk_users_email` | `users` | Email is unique |
| `ck_users_status` | `users` | Status is `ACTIVE` or `SUSPENDED` |
| `fk_accounts_user` | `accounts` | Account belongs to user |
| `uk_accounts_account_number` | `accounts` | Account number is unique |
| `ck_accounts_status` | `accounts` | Status is `ACTIVE`, `FROZEN`, or `CLOSED` |
| `ck_accounts_type` | `accounts` | Target Phase 1 type is `CHECKING`, `SAVINGS`, or `CURRENT` |
| `ck_accounts_currency` | `accounts` | Target Phase 1 currency is `VND` |
| `ck_accounts_balance_nonneg` | `accounts` | Balance cannot be negative |
| `fk_tx_account` | `transactions` | Ledger row belongs to account |
| `fk_tx_counterpart` | `transactions` | Optional transfer counterpart account |
| `ck_tx_type` | `transactions` | Type is valid ledger type |
| `ck_tx_amount_pos` | `transactions` | Amount must be positive |
| `fk_idem_transaction` | `idempotency_log` | Optional transaction link |
| `ck_audit_action` | `audit_log` | Action is from approved audit action catalog |
