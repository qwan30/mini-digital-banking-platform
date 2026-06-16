# 9. Database Design

## 8.1 Entity Relationship Diagram

```
┌──────────────────────┐         ┌────────────────────────────┐
│        users         │         │         accounts           │
├──────────────────────┤         ├────────────────────────────┤
│ id          UUID PK  │────────►│ id            UUID PK      │
│ email       VARCHAR  │  1  N   │ user_id       UUID FK      │
│ password_hash VARCHAR│         │ account_number VARCHAR UNIQ│
│ full_name   VARCHAR  │         │ balance    DECIMAL(19,4)   │
│ status      VARCHAR  │         │ currency      VARCHAR(3)   │
│ created_at  TIMESTAMP│         │ status        VARCHAR      │
│ updated_at  TIMESTAMP│         │ created_at    TIMESTAMP    │
└──────────────────────┘         │ updated_at    TIMESTAMP    │
                                 └──────────────┬─────────────┘
                                                │
                                                │ 1
                                                │
                                                ▼ N
                                 ┌────────────────────────────┐
                                 │       transactions         │
                                 ├────────────────────────────┤
                                 │ id             UUID PK     │
                                 │ account_id     UUID FK     │
                                 │ type           VARCHAR     │
                                 │ amount      DECIMAL(19,4)  │
                                 │ balance_before DECIMAL(19,4│
                                 │ balance_after  DECIMAL(19,4│
                                 │ counterpart_id UUID NULL   │
                                 │ reference      VARCHAR     │
                                 │ created_at     TIMESTAMP   │
                                 └────────────────────────────┘

                   ┌─────────────────────────────────────────┐
                   │          idempotency_log                 │
                   ├─────────────────────────────────────────┤
                   │ idempotency_key   VARCHAR PK             │
                   │ transaction_id    UUID FK → transactions │
                   │ response_snapshot TEXT (JSON)           │
                   │ created_at        TIMESTAMP              │
                   └─────────────────────────────────────────┘
```

## 8.2 Key Design Decisions

| Decision                                       | Rationale                                                                |
|------------------------------------------------|--------------------------------------------------------------------------|
| `DECIMAL(19,4)` for all monetary columns       | No floating-point rounding; sufficient range for any practical currency  |
| `transactions` is append-only                  | Financial audit trail must be immutable; no UPDATE/DELETE ever issued    |
| `SELECT FOR UPDATE` on balance during transfer | Prevents lost update in concurrent transactions from same account        |
| `idempotency_log` stores response snapshot     | Replay returns byte-identical response without re-executing logic        |
| All IDs are UUID v4                            | No sequential ID guessing; distributed-safe if services split in Phase 2 |
| Flyway for migrations                          | Schema changes are versioned, reviewable, and CI-reproducible            |

## 8.3 Critical Indexes

| Table              | Index                                    | Type    | Reason                                    |
|--------------------|------------------------------------------|---------|-------------------------------------------|
| `users`            | `idx_users_email`                        | UNIQUE  | Login lookup + duplicate email check      |
| `accounts`         | `idx_accounts_user_id`                   | B-TREE  | List accounts by user                     |
| `accounts`         | `idx_accounts_account_number`            | UNIQUE  | Account number uniqueness                 |
| `transactions`     | `idx_transactions_account_id_created_at` | B-TREE  | Paginated history query sorted by time    |
| `idempotency_log`  | `idempotency_key` (PK)                   | UNIQUE  | O(1) duplicate key lookup                 |

---
