# 2. System Context — C4 Level 1

```
╔══════════════════════════════════════════════════════════════════╗
║                         SYSTEM BOUNDARY                         ║
║                                                                  ║
║   ┌──────────┐   REST/HTTPS   ┌──────────────────────────────┐  ║
║   │  Client  │ ─────────────► │                              │  ║
║   │ (Postman │                │   Mini Digital Bank API      │  ║
║   │ /Mobile) │ ◄───────────── │       (Spring Boot)          │  ║
║   └──────────┘   JSON         │                              │  ║
║                               └──────────┬───────────────────┘  ║
║                                          │                       ║
║                          ┌───────────────┼────────────┐         ║
║                          │               │            │         ║
║                          ▼               ▼            ▼         ║
║                   ┌─────────┐    ┌──────────┐  ┌──────────┐    ║
║                   │  RDBMS  │    │  Kafka   │  │  Docker  │    ║
║                   │(PgSQL)  │    │ (Phase 2)│  │ Registry │    ║
║                   └─────────┘    └──────────┘  └──────────┘    ║
║                                                                  ║
╚══════════════════════════════════════════════════════════════════╝
```

## Actors & External Systems

| Actor / System        | Type     | Interaction                                                         |
|-----------------------|----------|---------------------------------------------------------------------|
| **End User / Client** | Person   | Calls REST API via Postman, mobile app, or web client              |
| **PostgreSQL**        | Database | Primary data store; all domain entities persisted here             |
| **Kafka**             | Messaging | Event bus for `TransferCompletedEvent`; Phase 2 only               |
| **GitHub Actions**    | CI/CD    | Triggers on push/PR; runs test → build → image push pipeline       |
| **Docker Registry**   | Infra    | Stores built application image; pulled by deployment target        |
| **AWS EC2 + RDS**     | Cloud    | Production runtime (Phase 3); replaces local Docker + local PgSQL  |

---
