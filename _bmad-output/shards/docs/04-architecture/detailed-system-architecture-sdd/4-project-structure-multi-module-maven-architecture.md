# 4. Project Structure — Multi-Module Maven Architecture

## 4.1 Maven Module Layout

Following the **hospital-management-system** architecture pattern, this project is organized as **5 independent Maven modules** for clean separation of concerns:

```
mini-digital-banking-platform/
├── pom.xml                          ← Parent POM (aggregator)
│
├── domain/                          ← Layer 1: Domain Models
│   ├── pom.xml
│   └── src/main/java/com/minibank/core/
│       ├── user/
│       │   └── domain/ (User aggregate, UserEvents)
│       ├── account/
│       │   └── domain/ (Account aggregate, value objects)
│       └── transaction/
│           └── domain/ (Transfer aggregate, TransferCommand, TransferCompleted)
│
├── infrastructure/                  ← Layer 2: Data Access & External Services
│   ├── pom.xml
│   └── src/main/java/com/minibank/core/
│       ├── user/
│       │   └── infrastructure/ (UserRepository, UserEntity, JPA)
│       ├── account/
│       │   └── infrastructure/ (AccountRepository, AccountEntity, JPA)
│       ├── transaction/
│       │   └── infrastructure/ (TransferRepository, IdempotencyLogRepository)
│       └── shared/
│           └── infrastructure/ (Database config, Flyway migrations)
│
├── application/                     ← Layer 3: Business Logic & Use Cases
│   ├── pom.xml
│   └── src/main/java/com/minibank/core/
│       ├── user/
│       │   └── application/ (AuthService, UserService)
│       ├── account/
│       │   └── application/ (AccountService)
│       └── transaction/
│           └── application/ (TransferService ⭐ CORE LOGIC)
│
├── controller/                      ← Layer 4: REST API & Presentation
│   ├── pom.xml
│   └── src/main/java/com/minibank/
│       ├── api/
│       │   ├── auth/
│       │   │   └── AuthController
│       │   ├── accounts/
│       │   │   └── AccountController
│       │   └── transactions/
│       │       └── TransferController
│       └── shared/
│           ├── config/ (Spring Security, OpenAPI)
│           ├── exception/ (Global exception handler)
│           └── utils/ (Validation, DTOs)
│
└── start/                          ← Layer 5: Spring Boot Application Entry Point
    ├── pom.xml
    ├── src/main/java/com/minibank/MinibanApplication.java
    ├── src/main/resources/
    │   ├── application.yml
    │   ├── application-dev.yml
    │   └── application-prod.yml
    └── Dockerfile
```

## 4.2 Dependency Flow

**Unidirectional dependency graph (no circular dependencies):**

```
controller/ 
    ↓ depends on
application/
    ↓ depends on
domain/
    (no external dependencies)

infrastructure/
    ↓ depends on
domain/

start/
    ↓ depends on
    ├─ controller/
    ├─ application/
    ├─ infrastructure/
    └─ domain/
```

## 4.3 Why This Structure?

| Benefit | Rationale |
|---------|-----------|
| **Single Responsibility** | Each module has one clear purpose |
| **Testability** | Domain layer testable without DB; service layer testable with mocks |
| **Reusability** | Infrastructure can be swapped (e.g., JPA → MongoDB) |
| **Microservice Ready** | Phase 2 split: each service inherits same structure |
| **Parallel Development** | Teams can work on different modules independently |

---
