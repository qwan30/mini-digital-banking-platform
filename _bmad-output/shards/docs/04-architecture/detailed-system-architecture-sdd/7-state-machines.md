# 7. State Machines

## 6.1 Account Status

```
         ┌──────────────────────────────────────┐
         │                                      │
   POST /accounts                       Admin: suspend
         │                                      │
         ▼                                      │
    ┌─────────┐    Admin: suspend    ┌───────────────┐
    │ ACTIVE  │───────────────────► │  SUSPENDED    │
    │         │◄─────────────────── │               │
    └────┬────┘    Admin: reactivate └───────────────┘
         │
         │ Admin: close
         ▼
    ┌─────────┐
    │ CLOSED  │  (terminal — no transitions out)
    └─────────┘
```

| From        | To          | Trigger             | Guard                                 | Effect                                   |
|-------------|-------------|---------------------|---------------------------------------|------------------------------------------|
| —           | `ACTIVE`    | Account created     | User authenticated                    | Balance = 0; accountNumber assigned      |
| `ACTIVE`    | `SUSPENDED` | Admin suspend       | Account has no pending transactions   | All new transactions rejected with 422  |
| `SUSPENDED` | `ACTIVE`    | Admin reactivate    | —                                     | Transactions allowed again              |
| `ACTIVE`    | `CLOSED`    | Admin close         | Balance = 0                           | Terminal; no further state changes      |
| `SUSPENDED` | `CLOSED`    | Admin close         | Balance = 0                           | Terminal                                |

---

## 6.2 Transaction Lifecycle

```
    [Request received]
           │
           ▼
    ┌─────────────┐      Idempotency match     ┌────────────┐
    │  INITIATED  │────────────────────────────► REPLAYED   │ (200 returned)
    └──────┬──────┘                            └────────────┘
           │ Validation pass
           ▼
    ┌─────────────┐      Validation fail       ┌────────────┐
    │  VALIDATING │────────────────────────────► REJECTED   │ (422 returned)
    └──────┬──────┘                            └────────────┘
           │ DB transaction begin
           ▼
    ┌─────────────┐      DB error / exception  ┌────────────┐
    │  EXECUTING  │────────────────────────────► ROLLED_BACK│ (500 returned)
    └──────┬──────┘                            └────────────┘
           │ COMMIT
           ▼
    ┌─────────────┐
    │  COMPLETED  │  (immutable — record persisted)
    └─────────────┘
```

Transactions are **immutable** once `COMPLETED`. No UPDATE or DELETE is ever issued on the `transactions` table.

---
