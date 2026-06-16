# `transactions`

| Column | Type | Notes |
|---|---|---|
| `id` | UUID | Primary key |
| `account_id` | UUID | Account for this ledger row |
| `type` | VARCHAR(20) | `DEPOSIT`, `WITHDRAW`, `TRANSFER_DEBIT`, `TRANSFER_CREDIT` |
| `amount` | DECIMAL(19,4) | Positive amount |
| `balance_before` | DECIMAL(19,4) | Snapshot before mutation |
| `balance_after` | DECIMAL(19,4) | Snapshot after mutation |
| `counterpart_account_id` | UUID | Other account for transfer rows |
| `correlation_group_id` | UUID | Links debit and credit rows |
| `idempotency_key` | VARCHAR(64) | Optional client retry key |
| `description` | VARCHAR(255) | Human-readable description |
| `created_at` | TIMESTAMPTZ | Ledger timestamp |
