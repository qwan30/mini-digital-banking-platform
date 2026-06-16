# 6. Feature Roadmap

## Phase 1 — Modular Monolith (MVP)

```
Week 1–2: Foundation
  ├── Project setup (Spring Boot 3, PostgreSQL, Flyway migrations)
  ├── User module: Register, Login, JWT
  └── Account module: Create account, View balance

Week 3–4: Transaction Core
  ├── Deposit & Withdraw with validation
  ├── Transfer with atomicity + idempotency
  └── Transaction history (paginated)

Week 5: Cross-cutting & Quality
  ├── Global exception handler + error catalog
  ├── Request logging + correlationId
  ├── Unit tests (service layer, ≥80% coverage)
  └── Integration tests (API layer, happy + error paths)

Week 6: DevOps
  ├── Dockerize application
  ├── GitHub Actions CI: test → build → image push
  └── README with architecture diagram + Postman collection
```

## Phase 2 — Microservice Split + Messaging

```
  ├── Extract user-service, account-service, transaction-service
  ├── Kafka producer in transaction-service
  ├── notification-service as Kafka consumer
  ├── Service-to-service REST calls (account-service ← transaction-service)
  └── Transactional outbox pattern (bonus)
```

## Phase 3 — Cloud + Hardening

```
  ├── AWS EC2 deployment + AWS RDS
  ├── Redis cache for balance reads
  ├── Rate limiting (Bucket4j or Spring filter)
  └── Swagger/OpenAPI documentation at /api-docs
```

---
