# 11. Scalability & Resilience

## 10.1 Stateless API Design

The API has no in-process session state. Every request carries its own identity via JWT. This means:
- Any number of instances can serve the same user — no sticky sessions needed
- Horizontal scaling is a `docker service scale` command, nothing more

## 10.2 Concurrency Safety

The most dangerous race condition is two concurrent withdrawals reading the same balance before either writes:

```
Thread A: read balance=1000, proceed (haven't written yet)
Thread B: read balance=1000, proceed (sees old value)
Thread A: write balance=900
Thread B: write balance=900  ← Lost update: should be 800
```

**Solution:** `@Lock(LockModeType.PESSIMISTIC_WRITE)` on the balance-read query inside the `@Transactional` method. This translates to `SELECT ... FOR UPDATE` at the DB level, serializing concurrent access to the same row.

**Lock ordering for deadlock prevention:** When transferring A→B, always lock the account with the lower UUID first. This ensures A→B and B→A concurrent transfers acquire locks in the same order, preventing circular wait.

## 10.3 Kafka Resilience (Phase 2)

| Scenario                         | Behavior                                                               |
|----------------------------------|------------------------------------------------------------------------|
| Kafka broker unavailable         | `EventPublisher` catches exception; logs warning; transfer returns 201 |
| Notification-service consumer down | Kafka retains message on topic (7-day retention); consumed on restart |
| Duplicate Kafka message delivery | Consumer is idempotent — logs notification, checks txId before acting  |
| Transactional outbox (Phase 2+)  | Write event to `outbox` table in same transaction; relay process polls and publishes |

## 10.4 Failure Modes & Recovery

| Failure                              | Impact                                  | Recovery                                           |
|--------------------------------------|-----------------------------------------|----------------------------------------------------|
| App crash mid-transfer (before COMMIT) | DB transaction auto-rolls back; no money moved | Client retries with same idempotencyKey          |
| App crash after COMMIT, before response | Transfer succeeded in DB               | Client retries → idempotency replay → 200 returned |
| DB connection timeout during transfer | Spring throws exception; `@Transactional` rolls back | Client retries with same key                 |
| RDS failover (Phase 3)               | ~30s downtime during failover           | Spring connection pool retries; app recovers automatically |

---
