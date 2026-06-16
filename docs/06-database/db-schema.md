# Database Schema

| Field | Value |
|---|---|
| Database | PostgreSQL |
| Migrations | Flyway |
| Source | `app/backend/infrastructure/src/main/resources/db/migration` |

## Tables

| Table | Migration | Purpose |
|---|---|---|
| `users` | `V1__create_users.sql` | Identity, credentials hash, user lifecycle |
| `accounts` | `V2__create_accounts.sql`, `V5__add_account_type.sql` | Customer accounts, balances, and account type |
| `transactions` | `V3__create_transactions.sql` | Append-only ledger entries |
| `idempotency_log` | `V4__create_idempotency_log.sql` | Duplicate request protection for money movement |
| `refresh_tokens` | `V6__create_refresh_tokens.sql` | Rotating refresh-token session lifecycle for auth refresh/logout |
| `audit_log` | `V7__create_audit_log.sql` | Dedicated audit trail for auth, admin, money movement, and security-significant actions |

## Current Implementation Notes

- `users`, `accounts`, `transactions`, `idempotency_log`, `refresh_tokens`, and `audit_log` have Flyway migrations.
- `transactions` is the current append-only financial ledger.
- `accounts.account_type` and `ck_accounts_account_type` are implemented by `V5__add_account_type.sql`; valid values are `CHECKING`, `SAVINGS`, and `CURRENT`.
- `ck_accounts_currency` is target design only; current migration stores `VARCHAR(3)` currency without a VND-only check.
- `audit_log` stores application audit events separately from financial ledger rows.

## Constraints

| Constraint | Table | Meaning |
|---|---|---|
| `uk_users_email` | `users` | Email is unique |
| `ck_users_status` | `users` | Status is `ACTIVE` or `SUSPENDED` |
| `fk_accounts_user` | `accounts` | Account belongs to user |
| `uk_accounts_account_number` | `accounts` | Account number is unique |
| `ck_accounts_status` | `accounts` | Status is `ACTIVE`, `FROZEN`, or `CLOSED` |
| `ck_accounts_account_type` | `accounts` | Account type is `CHECKING`, `SAVINGS`, or `CURRENT` |
| `ck_accounts_currency` (not implemented) | `accounts` | Target-only database check for `VND`; current enforcement is domain/application level |
| `ck_accounts_balance_nonneg` | `accounts` | Balance cannot be negative |
| `fk_tx_account` | `transactions` | Ledger row belongs to account |
| `fk_tx_counterpart` | `transactions` | Optional transfer counterpart account |
| `ck_tx_type` | `transactions` | Type is valid ledger type |
| `ck_tx_amount_pos` | `transactions` | Amount must be positive |
| `fk_idem_transaction` | `idempotency_log` | Optional transaction link |
| `uk_refresh_tokens_token` | `refresh_tokens` | Refresh token value is unique |
| `fk_refresh_tokens_user` | `refresh_tokens` | Refresh token belongs to a user and is cascade-deleted with that user |
| `ck_audit_action` | `audit_log` | Action is from approved audit action catalog |
| `ck_audit_result` | `audit_log` | Result is `SUCCESS` or `FAILURE` |

## Target Schema Notes

- `transactions` is the financial ledger and should be append-only.
- `audit_log` is separate from the ledger. It records who did what and why, including admin/status/security actions.
- `accounts.account_type`, rotating `refresh_tokens`, and `audit_log` are backed by migrations; future target docs should not describe those tables/columns as pending.
