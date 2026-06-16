# 7. Database Migration Strategy

## 7.1 Flyway Migration Structure

```
src/main/resources/db/migration/
  V1__create_users_table.sql
  V2__create_accounts_table.sql
  V3__create_transactions_table.sql
  V4__create_idempotency_log_table.sql
  V5__add_indexes.sql
  V6__add_account_status_constraint.sql
```

## 7.2 Migration File Example

```sql
-- V3__create_transactions_table.sql
CREATE TABLE transactions (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_id          UUID NOT NULL REFERENCES accounts(id),
    type                VARCHAR(30) NOT NULL
                            CHECK (type IN (
                                'DEPOSIT', 'WITHDRAW',
                                'TRANSFER_DEBIT', 'TRANSFER_CREDIT'
                            )),
    amount              DECIMAL(19, 4) NOT NULL CHECK (amount > 0),
    balance_before      DECIMAL(19, 4) NOT NULL,
    balance_after       DECIMAL(19, 4) NOT NULL,
    counterpart_account_id UUID REFERENCES accounts(id),
    reference           VARCHAR(255),
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- Immutability enforced at DB level
-- No UPDATE or DELETE privileges granted on this table in production

CREATE INDEX idx_transactions_account_created
    ON transactions(account_id, created_at DESC);
```

## 7.3 Migration Rules

| Rule | Enforcement |
|------|-------------|
| Never modify an existing migration file | Flyway checksums detect tampering; migration fails |
| New changes always get a new version number | V1, V2, V3... sequentially |
| Migrations must be backward-compatible where possible | Avoids downtime during rolling deploys |
| Run `flyway validate` in CI before deploy | Catches drift between code and DB |
| No `DDL` in application code | Schema changes via Flyway only |

## 7.4 Zero-Downtime Migration Pattern

For schema changes that require downtime (column rename, type change):

```
Step 1: Add new column (backward compatible)        → deploy
Step 2: Dual-write to old + new column in app code  → deploy
Step 3: Migrate data in background batch job        → run
Step 4: Switch reads to new column                  → deploy
Step 5: Remove old column + dual-write code         → deploy
```

---
