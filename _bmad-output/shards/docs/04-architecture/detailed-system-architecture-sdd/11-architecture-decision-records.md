# 11. Architecture Decision Records

## ADR-001 — Modular Monolith before Microservices

| Field       | Detail                                                                                    |
|-------------|-------------------------------------------------------------------------------------------|
| **Status**  | Accepted                                                                                  |
| **Context** | Project starts as a portfolio piece for a fintech intern role. Microservices at day one would obscure domain logic behind network complexity, making the codebase harder to reason about and interview on. |
| **Decision** | Phase 1 ships as a modular monolith: one deployable JAR, three internal modules (user, account, transaction) with no cross-module direct class references — only via service interfaces. |
| **Consequences** | (+) Domain logic is clear and directly testable. (+) Module boundaries are proven before network is introduced. (+) Easier to run locally. (-) No distributed system experience until Phase 2. |
| **Phase 2 path** | Split on proven seams: user-service, account-service, transaction-service. The interfaces don't change — only the transport layer is added. |

---

## ADR-002 — Pessimistic Locking for Transfer Consistency

| Field       | Detail                                                                                    |
|-------------|-------------------------------------------------------------------------------------------|
| **Status**  | Accepted                                                                                  |
| **Context** | A transfer must debit sender and credit receiver atomically. Concurrent transfers from the same account can cause lost updates without coordination. Three strategies exist: (a) optimistic locking (version column + retry), (b) pessimistic locking (`SELECT FOR UPDATE`), and (c) atomic update queries (`UPDATE account SET balance = balance + ?`). The reference repo by Vlad Mihalcea (spring-account-transfer) uses strategy (c) — atomic updates — which avoids locking entirely by pushing arithmetic to a single SQL statement. |
| **Decision** | Use pessimistic locking (`SELECT FOR UPDATE`) on account balance reads inside the transfer transaction. |
| **Rationale** | Atomic update queries are elegant for simple increment/decrement but make it difficult to return business-specific errors (e.g., `INSUFFICIENT_BALANCE`) because the `UPDATE` succeeds or fails silently based on a `WHERE` clause, not an explicit balance check. Pessimistic locking allows explicit validation logic: read both accounts with locks, validate sender balance, perform the arithmetic in Java (BigDecimal), save both entities, and commit. This produces clean, testable service code with readable error paths. Optimistic locking was rejected because retry logic adds complexity and user-visible errors under contention. For a banking core where correctness is paramount and contention per-account is low, pessimistic locking is simpler and correct. |
| **Consequences** | (+) Zero risk of lost update. (+) No retry complexity in service code. (-) Slightly reduced throughput for high-contention accounts (acceptable at this scale). |

---

## ADR-003 — Idempotency Key in Idempotency Table (not Redis)

| Field       | Detail                                                                                    |
|-------------|-------------------------------------------------------------------------------------------|
| **Status**  | Accepted                                                                                  |
| **Context** | Transfer idempotency requires storing a key and checking it before each execution. Redis is the common choice for this. PostgreSQL is an alternative. |
| **Decision** | Store idempotency keys in the `idempotency_log` table in the same PostgreSQL database. The key check and the transfer are in the same DB transaction. |
| **Rationale** | Storing the key in Redis separate from the DB creates a distributed transaction problem: the DB transfer could succeed while the Redis write fails, making the key lookup unreliable. By storing the key in the same DB transaction, atomicity is guaranteed — if the transfer rolls back, the key is not stored; if it commits, the key is stored. Phase 3 can migrate to Redis if latency becomes a concern. |
| **Consequences** | (+) True atomicity between transfer and key storage. (+) No Redis dependency in Phase 1. (-) Table cleanup required (TTL via scheduled job). |

---

## ADR-004 — BigDecimal for All Monetary Values

| Field       | Detail                                                                                    |
|-------------|-------------------------------------------------------------------------------------------|
| **Status**  | Accepted                                                                                  |
| **Context** | Java offers `double`, `float`, and `BigDecimal` for numeric computation. |
| **Decision** | `BigDecimal` with `RoundingMode.HALF_EVEN` is used exclusively for all monetary values throughout the stack. `double` and `float` are forbidden. |
| **Rationale** | Binary floating-point cannot represent `0.1` exactly. Summing thousands of float transactions produces cumulative rounding errors — a catastrophic flaw in any financial system. `BigDecimal` provides arbitrary precision decimal arithmetic. `HALF_EVEN` (banker's rounding) minimizes statistical bias in rounding. |
| **Consequences** | (+) Correct arithmetic at all scales. (+) Matches `DECIMAL(19,4)` DB type exactly. (-) Slightly more verbose code; performance negligible at this scale. |

---

## ADR-005 — Kafka Publish Outside @Transactional Boundary

| Field       | Detail                                                                                    |
|-------------|-------------------------------------------------------------------------------------------|
| **Status**  | Accepted                                                                                  |
| **Context** | After a successful transfer, a `TransferCompletedEvent` must be published to Kafka for notification-service. The question is whether this publish should be inside or outside the `@Transactional` block. |
| **Decision** | The Kafka publish happens **after** the `@Transactional` method returns — outside the DB transaction boundary. Publish failures are caught and logged; they do not cause a transfer rollback. |
| **Rationale** | Including Kafka publish inside the DB transaction creates coupling between financial correctness (DB commit) and notification delivery (Kafka broker availability). If Kafka is down, transfers would fail — unacceptable. The transfer must succeed regardless of notification infrastructure. The tradeoff is at-most-once Kafka delivery. Phase 2 mitigates this with the Transactional Outbox pattern. |
| **Phase 2 upgrade** | Transactional Outbox: write event to `outbox` table in the same DB transaction; a relay process polls the table and publishes to Kafka, providing at-least-once guaranteed delivery. |

---

*System Architecture v1.0 — Mini Digital Banking Platform — GoTymeX Internship Portfolio*
