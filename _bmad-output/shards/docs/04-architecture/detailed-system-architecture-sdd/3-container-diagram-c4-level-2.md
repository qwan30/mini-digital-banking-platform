# 3. Container Diagram — C4 Level 2

## Phase 1 — Modular Monolith

```
┌───────────────────────────────────────────────────────────────┐
│                    mini-bank (Spring Boot JAR)                │
│                                                               │
│  ┌─────────────┐  ┌─────────────┐  ┌──────────────────────┐  │
│  │ user-module │  │account-mod  │  │  transaction-module  │  │
│  └─────────────┘  └─────────────┘  └──────────────────────┘  │
│                                                               │
│  ┌──────────────────────────────────────────────────────┐     │
│  │            shared / infrastructure layer             │     │
│  │  (security filter, exception handler, logging, MDC)  │     │
│  └──────────────────────────────────────────────────────┘     │
└────────────────────────────┬──────────────────────────────────┘
                             │ JDBC / JPA
                             ▼
                   ┌──────────────────┐
                   │   PostgreSQL 15  │
                   │  (local Docker   │
                   │   / AWS RDS)     │
                   └──────────────────┘
```

## Phase 2 — Microservice Split

```
┌────────────────┐    REST     ┌─────────────────┐
│  user-service  │ ◄─────────► │ account-service  │
│  :8081         │             │ :8082            │
└────────────────┘             └────────┬─────────┘
        ▲                               │ REST
        │ REST                          ▼
        │                    ┌──────────────────────┐
        └────────────────────│ transaction-service  │
                             │ :8083                │
                             └──────────┬───────────┘
                                        │ Kafka publish
                                        ▼
                             ┌──────────────────────┐
                             │ notification-service │
                             │ :8084 (consumer)     │
                             └──────────────────────┘
```

## Container Inventory

| Container               | Technology          | Responsibility                                             | Phase |
|-------------------------|---------------------|------------------------------------------------------------|-------|
| **mini-bank-api**       | Spring Boot 3 JAR   | Single app hosting all modules in Phase 1                  | 1     |
| **user-service**        | Spring Boot 3 JAR   | User registration, login, JWT issuance                     | 2     |
| **account-service**     | Spring Boot 3 JAR   | Account creation, balance reads/writes                     | 2     |
| **transaction-service** | Spring Boot 3 JAR   | Deposit, withdraw, transfer; Kafka publisher               | 2     |
| **notification-service**| Spring Boot 3 JAR   | Kafka consumer; logs / sends notification                  | 2     |
| **postgresql**          | PostgreSQL 15       | Relational data store; one DB per service in Phase 2       | 1+2   |
| **kafka + zookeeper**   | Apache Kafka 3.x    | Async event bus for `TransferCompletedEvent`               | 2     |
| **github-actions**      | GitHub-hosted runner| CI pipeline: test → build → Dockerize → push image         | 1+2   |

---
