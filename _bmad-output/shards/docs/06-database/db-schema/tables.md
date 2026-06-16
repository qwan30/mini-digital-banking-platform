# Tables

| Table | Migration | Purpose |
|---|---|---|
| `users` | `V1__create_users.sql` | Identity, credentials hash, user lifecycle |
| `accounts` | `V2__create_accounts.sql` | Customer accounts and balances; account type is not yet implemented |
| `transactions` | `V3__create_transactions.sql` | Append-only ledger entries |
| `idempotency_log` | `V4__create_idempotency_log.sql` | Duplicate request protection for money movement |
| `audit_log` | Target migration TBD | Dedicated audit trail for auth, admin, money movement, and security-significant actions |
