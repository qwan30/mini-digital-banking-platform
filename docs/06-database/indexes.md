# Indexes

| Index | Table | Columns | Purpose |
|---|---|---|---|
| `idx_users_email` | `users` | `email` | Login lookup |
| `idx_accounts_user_id` | `accounts` | `user_id` | List accounts for owner |
| `idx_tx_account_created` | `transactions` | `account_id`, `created_at DESC` | Account history retrieval |
| `idx_tx_correlation_group` | `transactions` | `correlation_group_id` | Transfer debit/credit grouping |
| `idx_tx_idempotency_key` | `transactions` | `idempotency_key` | Duplicate detection and investigation |
| `idx_idem_created_at` | `idempotency_log` | `created_at` | Cleanup/retention queries |
| `idx_idem_user_op` | `idempotency_log` | `user_id`, `operation` | User operation retry lookup |

