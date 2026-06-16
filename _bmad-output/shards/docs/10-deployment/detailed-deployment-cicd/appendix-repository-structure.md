# Appendix — Repository Structure

```
mini-digital-bank/
├── .github/
│   └── workflows/
│       └── ci.yml                    ← Full CI/CD pipeline
├── docs/
│   ├── 00-overview/
│   ├── 01-business/
│   ├── 02-product/
│   ├── 03-requirements/
│   ├── 04-architecture/
│   ├── 05-api/
│   ├── 06-database/
│   ├── 07-flows/
│   ├── 08-ui-ux/
│   ├── 09-testing/
│   ├── 10-deployment/
│   ├── 11-operations/
│   ├── 12-handover/
│   ├── architecture-diagram.png      ← Export from draw.io or Excalidraw
│   └── README.md
├── src/
│   ├── main/
│   │   ├── java/com/minibank/
│   │   │   ├── auth/                 ← AuthController, AuthService, JwtService
│   │   │   ├── user/                 ← UserController, UserService, UserRepository
│   │   │   ├── account/              ← AccountController, AccountService, AccountRepository
│   │   │   ├── transaction/          ← TransactionController, TransactionService
│   │   │   │   ├── idempotency/      ← IdempotencyService, IdempotencyLogRepository
│   │   │   │   └── event/            ← EventPublisher, TransferCompletedEvent
│   │   │   └── shared/              ← Filters, ExceptionHandler, SecurityConfig
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-local.yml
│   │       ├── application-prod.yml
│   │       └── db/migration/         ← Flyway SQL scripts
│   └── test/
│       ├── java/com/minibank/
│       │   ├── auth/                 ← AuthServiceTest, AuthControllerIT
│       │   ├── account/              ← AccountServiceTest, AccountControllerIT
│       │   └── transaction/          ← TransactionServiceTest, TransferIT, ConcurrencyIT
│       └── resources/
│           └── application-test.yml
├── .dockerignore
├── .env.example
├── .gitignore
├── docker-compose.yml               ← Local dev
├── docker-compose.prod.yml          ← Production
├── Dockerfile                       ← Multi-stage build
├── pom.xml                          ← JaCoCo gate configured here
└── README.md                        ← Setup guide + architecture overview
```

---

*Deployment & CI/CD Guide v1.0 — Mini Digital Banking Platform — GoTymeX Internship Portfolio*
