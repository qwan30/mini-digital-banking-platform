# 6. Key Sequence Flows

## 5.1 User Registration

```
Client          AuthController      AuthService         UserRepository
  │                   │                  │                    │
  │ POST /register    │                  │                    │
  │──────────────────►│                  │                    │
  │                   │ register(req)    │                    │
  │                   │─────────────────►│                    │
  │                   │                  │ existsByEmail()    │
  │                   │                  │───────────────────►│
  │                   │                  │◄───────────────────│
  │                   │                  │ [if exists → 409]  │
  │                   │                  │                    │
  │                   │                  │ BCrypt.hash(pwd)   │
  │                   │                  │──────────────────  │
  │                   │                  │                    │
  │                   │                  │ save(user)         │
  │                   │                  │───────────────────►│
  │                   │                  │◄───────────────────│
  │                   │◄─────────────────│                    │
  │ 201 {userId}      │                  │                    │
  │◄──────────────────│                  │                    │
```

---

## 5.2 Money Transfer (Critical Path)

```
Client        TransactionController   TransactionService   IdempotencyService  AccountRepo(lock)  TxRepo  EventPublisher
  │                    │                     │                    │                  │              │          │
  │ POST /transfer     │                     │                    │                  │              │          │
  │ X-Idempotency-Key  │                     │                    │                  │              │          │
  │───────────────────►│                     │                    │                  │              │          │
  │                    │ transfer(cmd)        │                    │                  │              │          │
  │                    │────────────────────►│                    │                  │              │          │
  │                    │                     │ checkKey(key)      │                  │              │          │
  │                    │                     │───────────────────►│                  │              │          │
  │                    │                     │  [if found → 200 replay]              │              │          │
  │                    │                     │◄───────────────────│                  │              │          │
  │                    │                     │                    │                  │              │          │
  │                    │                     │  ╔═══════════════ @Transactional ════════════════╗  │          │
  │                    │                     │  ║                 │                  │           ║  │          │
  │                    │                     │  ║ lock(fromAccId) │                  │           ║  │          │
  │                    │                     │  ║─────────────────────────────────── SELECT FOR UPDATE        │
  │                    │                     │  ║ lock(toAccId)   │                  │           ║  │          │
  │                    │                     │  ║─────────────────────────────────── SELECT FOR UPDATE        │
  │                    │                     │  ║                 │                  │           ║  │          │
  │                    │                     │  ║ validate balance│                  │           ║  │          │
  │                    │                     │  ║ [if fail → 422 INSUFFICIENT_BALANCE]          ║  │          │
  │                    │                     │  ║                 │                  │           ║  │          │
  │                    │                     │  ║ deduct sender   │                  │           ║  │          │
  │                    │                     │  ║ add receiver    │                  │           ║  │          │
  │                    │                     │  ║─────────────────────────────────────────────────────────► save(tx_debit)
  │                    │                     │  ║─────────────────────────────────────────────────────────► save(tx_credit)
  │                    │                     │  ║ storeKey(key)   │                  │           ║  │          │
  │                    │                     │  ║───────────────►(idempotency_log)  │           ║  │          │
  │                    │                     │  ╚═══════════════ COMMIT ══════════════════════════╝  │          │
  │                    │                     │                    │                  │              │          │
  │                    │                     │ publishEvent()     │                  │              │          │
  │                    │                     │────────────────────────────────────────────────────────────────►│
  │                    │                     │  [try-catch: failure here does NOT rollback transfer]           │
  │                    │◄────────────────────│                    │                  │              │          │
  │ 201 {transferId}   │                     │                    │                  │              │          │
  │◄───────────────────│                     │                    │                  │              │          │
```

**Why this flow matters — interview talking points:**

- The `@Transactional` boundary wraps only the DB operations. Kafka publish is **outside** the transaction boundary on purpose — Kafka failure does not rollback the transfer.
- `SELECT FOR UPDATE` (pessimistic lock) on both accounts prevents race conditions where two concurrent transfers from the same account both read the same balance before either writes.
- Idempotency key is stored **inside** the transaction — if the transaction rolls back, the key is not stored, so the next retry is correctly treated as a new attempt.
- Lock ordering is always `min(accountId, otherAccountId)` first to prevent deadlock between two concurrent reverse transfers.

---

## 5.3 JWT Authentication Filter (Every Protected Request)

```
Client         JwtAuthFilter         JwtService        SecurityContext
  │                  │                    │                  │
  │ GET /accounts    │                    │                  │
  │ Authorization:   │                    │                  │
  │ Bearer <token>   │                    │                  │
  │─────────────────►│                    │                  │
  │                  │ extractToken()     │                  │
  │                  │───────────────────►│                  │
  │                  │ validateToken()    │                  │
  │                  │───────────────────►│                  │
  │                  │ [if invalid → 401 UNAUTHORIZED]       │
  │                  │                    │                  │
  │                  │ extractClaims()    │                  │
  │                  │ {userId, role}     │                  │
  │                  │───────────────────►│                  │
  │                  │◄───────────────────│                  │
  │                  │                    │                  │
  │                  │ setAuthentication({userId, role})     │
  │                  │──────────────────────────────────────►│
  │                  │                    │                  │
  │                  │ chain.doFilter()   │                  │
  │ → next handler   │                    │                  │
```

---
