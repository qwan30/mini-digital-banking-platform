# Mini Digital Banking Platform

> A production-minded banking backend that demonstrates financial transaction integrity, event-driven architecture, and clean REST API design — built for GoTymeX internship evaluation and fintech engineering interviews.

---

## 📋 Quick Overview

**What is this?**
A modular monolith (Phase 1) that evolves into microservices (Phase 2), solving one core problem: **How to safely transfer money between bank accounts under concurrent load without data loss or corruption.**

**Tech Stack:**
- **Phase 1:** Java 17 + Spring Boot 3.x + PostgreSQL + JWT
- **Phase 2:** Microservices + Apache Kafka + Docker
- **Frontend:** Next.js 16 + React 19 + shadcn/ui + Revolut design system

**Key Challenge Solved:**
```
User A transfers 1000 from shared account (balance: 1500)
User B transfers 1000 from shared account (balance: 1500)
↓
Without proper locking → account balance becomes -500 (data corruption)
With pessimistic locking → one transfer succeeds, other gets INSUFFICIENT_BALANCE
```

This project **implements the correct solution**.

---

## 📚 Full Project Documentation

All architectural decisions, requirements, and design specs are in `/docs`:

| Document | Purpose |
|----------|---------|
| [01_Business_Case_BRD.md](docs/01_Business_Case_BRD.md) | Business problem statement & market context |
| [02_PRD_Product_Requirements.md](docs/02_PRD_Product_Requirements.md) | Product vision, features, KPIs |
| [03_PRD_SRS_Requirements.md](docs/03_PRD_SRS_Requirements.md) | Functional & non-functional requirements |
| [04_API_Contract.md](docs/04_API_Contract.md) | REST API specification & error codes |
| [05_System_Architecture_SDD.md](docs/05_System_Architecture_SDD.md) | C4 architecture, database design, ADRs |
| [06_Test_Plan.md](docs/06_Test_Plan.md) | Unit, integration, load testing strategy |
| [07_Deployment_CICD.md](docs/07_Deployment_CICD.md) | Docker, GitHub Actions, AWS deployment |

**UI/Frontend:**
| Document | Purpose |
|----------|---------|
| [FE-01_UI_Requirements.md](docs/UI/FE-01_UI_Requirements.md) | Frontend user flows & requirements |
| [FE-02_Design_System.md](docs/UI/FE-02_Design_System.md) | Tailwind v4, shadcn/ui, Revolut aesthetic |
| [FE-03_Screen_Specs.md](docs/UI/FE-03_Screen_Specs.md) | Detailed screen wireframes & components |
| [FE-04_API_Integration_Guide.md](docs/UI/FE-04_API_Integration_Guide.md) | Frontend ↔ Backend integration |

---

## 🏗️ Architecture Overview

### Phase 1: Modular Monolith ✅ (Current)

**Single Spring Boot JAR with clean domain boundaries:**

```
src/main/java/com/minibank/
├── user/                          # User registration, JWT auth
│   ├── domain/
│   ├── application/
│   ├── infrastructure/
│   └── presentation/
│
├── account/                       # Account management
│   ├── domain/
│   ├── application/
│   ├── infrastructure/
│   └── presentation/
│
├── transaction/                   ⭐ CORE MODULE ⭐
│   ├── domain/
│   │   ├── Transfer.java          # Aggregate root
│   │   ├── TransferCommand.java
│   │   ├── TransferCompleted.java # Domain event
│   │   └── IdempotencyKey.java    # Replay safety
│   ├── application/
│   │   └── TransferService.java   # Business logic
│   ├── infrastructure/
│   │   ├── TransferRepository.java
│   │   └── IdempotencyLogRepository.java
│   └── presentation/
│       └── TransferController.java
│
└── shared/                        # Infrastructure
    ├── domain/
    │   ├── DomainEvent.java
    │   └── AggregateRoot.java
    ├── application/
    │   └── EventPublisher.java
    └── infrastructure/
        ├── logging (SLF4J + MDC)
        ├── exception handling (Global error responses)
        └── security (Spring Security 6.x + JWT)
```

**Database Design (PostgreSQL):**
- `users` — authentication
- `accounts` — balance, status
- `transactions` — transfer log
- `idempotency_log` — duplicate request detection ⭐

**Key Design Decisions:**

| Decision | Rationale | Reference |
|----------|-----------|-----------|
| **Pessimistic Locking** (`SELECT FOR UPDATE`) | Prevent Lost Update race condition | [SDD §10.2](docs/05_System_Architecture_SDD.md#10-scalability--resilience) |
| **SERIALIZABLE Isolation** | Highest guarantee against concurrent anomalies | [SDD §11 ADRs](docs/05_System_Architecture_SDD.md#11-architecture-decision-records) |
| **Idempotency Log** | Safe retries without double-charging | [SRS FR-008](docs/03_PRD_SRS_Requirements.md) |
| **Structured Logging + MDC** | Trace every request via correlationId | [SDD §9 Security](docs/05_System_Architecture_SDD.md#9-security-architecture) |
| **Domain-Driven Design** | Easy microservice split in Phase 2 | [SDD §1.2 Constraints](docs/05_System_Architecture_SDD.md#12-architecture-constraints) |

### Phase 2: Microservice Split 🚀 (Future)

```
├── user-service:8081
├── account-service:8082
├── transaction-service:8083 + Kafka Publisher
└── notification-service:8084 (Kafka Consumer)
```

Kafka handles async notification without coupling service failure.

---

## 🔗 Reference Implementations

This project is inspired by 3 production-grade GitHub repositories. **You should not copy entire repos**, but rather learn specific patterns from each:

### 1️⃣ **Concurrent Transfer Logic** (Pessimistic Locking)

**Repo:** [vladmihalcea/spring-account-transfer](https://github.com/vladmihalcea/spring-account-transfer)

**What to Learn:**
- How to configure JPA `@Lock(LockModeType.PESSIMISTIC_WRITE)` correctly
- How to set isolation level (`Isolation.SERIALIZABLE`) on `@Transactional`
- How to write tests with JUnit 5 + Testcontainers (PostgreSQL)
- How to use JMeter to load test transfer endpoint and verify zero data loss

**Where to Use It:**
When implementing `TransactionService.transfer()` in `/src/main/java/com/minibank/transaction/application/`:
```java
@Service
public class TransferService {
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public TransferResult transfer(TransferCommand cmd) {
        // Use @Lock(LockModeType.PESSIMISTIC_WRITE) on account reads
        Account fromAccount = accountRepository.findByIdForUpdate(cmd.fromAccountId);
        // ... transfer logic
        // ✅ This pattern comes from Vlad's repo
    }
}
```

**Specific Files to Reference:**
- `src/main/java/.../AccountTransferService.java` — transfer logic with locking
- `src/test/java/com/vladmihalcea/.../JdbcConnectionUtilTest.java` — isolation level testing

---

### 2️⃣ **Microservice Kafka Setup** (Phase 2)

**Repo:** [rishabhrawat05/microservice-fintech](https://github.com/rishabhrawat05/microservice-fintech)

**What to Learn:**
- How to write `docker-compose.yml` with Zookeeper + Kafka + multiple Spring Boot services
- How to configure Kafka Producer in transaction-service
- How to configure Kafka Consumer in notification-service
- How to implement Orchestration-based Saga for distributed transactions
- How to write compensation logic if a service fails

**Where to Use It:**
When transitioning to Phase 2 (Microservices), reference this to:
1. Setup Kafka locally in `docker-compose.yml`
2. Publish `TransferCompletedEvent` to Kafka in transaction-service
3. Consume event in notification-service to send emails/push

**Specific Files to Reference:**
- `docker-compose.yml` — Kafka + Zookeeper setup
- `WalletService.java` — how to publish Kafka events
- `TransactionLedgerConsumer.java` — how to consume events

**Note:** Our Phase 2 is simpler (we only have 1 business transaction path), so we won't need full Saga compensation, but the Kafka setup will be identical.

---

### 3️⃣ **REST API + Spring Security 6.x** (Phase 1)

**Repo:** [Abdulrahman-K-S/Money-Transaction-Service-Backend](https://github.com/Abdulrahman-K-S/Money-Transaction-Service-Backend)

**What to Learn:**
- JWT token generation & validation in Spring Security 6.x (new approach with SecurityFilterChain)
- Custom `@RestControllerAdvice` for global exception handling
- `@Valid` + Zod-like request validation
- OpenAPI 3.0 (Swagger) integration for API documentation
- MySQL setup + Spring Data JPA patterns
- Structure of controllers, services, repositories

**Where to Use It:**
For all REST endpoint scaffolding:
- Auth endpoints (register, login)
- Account endpoints (GET, POST)
- Transfer endpoint (POST)
- Transaction history (GET + filters)

**Specific Files to Reference:**
- `AuthController.java` + `AuthService.java` — JWT flow
- `GlobalExceptionHandler.java` — consistent error responses
- `pom.xml` — dependencies (use this to ensure compatibility)
- `SecurityConfig.java` — Spring Security 6.x filter chain

**Note:** We'll use PostgreSQL instead of MySQL, but JPA code is identical.

---

## 🎯 Development Roadmap

### Phase 1: Foundation (MVP — Monolith)

- [ ] **Step 1:** Spring Boot project skeleton + dependencies
- [ ] **Step 2:** Database schema + Flyway migrations
- [ ] **Step 3:** User & Account modules (basic CRUD)
- [ ] **Step 4:** Transfer logic (core) — with pessimistic locking
- [ ] **Step 5:** Error handling + validation
- [ ] **Step 6:** Unit & integration tests
- [ ] **Step 7:** Minimal frontend (4 screens: Login, Register, Dashboard, Transfer)
- [ ] **Step 8:** Local Docker setup

**Estimated Time:** 20-25 hours

### Phase 2: Distributed (Microservices — if time allows)

- [ ] Kafka setup in docker-compose.yml
- [ ] Split transaction-service
- [ ] Create notification-service
- [ ] GitHub Actions CI/CD
- [ ] Docker multi-service orchestration

**Estimated Time:** 10-15 hours

### Phase 3: Cloud (Stretch — if time allows)

- [ ] AWS EC2 + RDS setup
- [ ] GitHub Actions deploy pipeline
- [ ] Redis caching (optional)

---

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+
- Docker & Docker Compose
- Node.js 18+ (for frontend)
- PostgreSQL 15+ (or use Docker)

### Local Setup

```bash
# 1. Clone & navigate
git clone https://github.com/[YOUR_GITHUB_USERNAME]/mini-digital-banking-platform.git
cd mini-digital-banking-platform

# 2. Start PostgreSQL
docker compose -f docker-compose.local.yml up -d postgres

# 3. Backend
cd backend
mvn clean install
mvn spring-boot:run
# API available at http://localhost:8080

# 4. Frontend (in another terminal)
cd ../frontend
npm install
npm run dev
# UI available at http://localhost:3000
```

### Test Transfer Logic

```bash
# 1. Register user & create accounts
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"alice@example.com","password":"SecurePass123","fullName":"Alice"}'

# 2. Create account
curl -X POST http://localhost:8080/api/accounts \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Savings","currency":"USD"}'

# 3. Deposit funds
curl -X POST http://localhost:8080/api/accounts/{accountId}/deposit \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"amount":"5000"}'

# 4. Transfer (the critical test)
curl -X POST http://localhost:8080/api/transactions/transfer \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"fromAccountId":"...","toAccountId":"...","amount":"1000"}'
```

See [04_API_Contract.md](docs/04_API_Contract.md) for full API specification.

---

## 📊 Why This Project?

### For Interviewers
- **Demonstrates transaction consistency expertise** — candidates who understand why `SERIALIZABLE` isolation and pessimistic locking matter are rare
- **Shows architectural thinking** — DDD structure makes sense for Phase 1→Phase 2 migration
- **Reveals debugging skills** — structured logging + MDC allows tracing any request
- **Proves fintech understanding** — idempotency, balance consistency, audit trail all present

### For Portfolio
- **Depth over breadth** — one problem solved excellently > 10 features done poorly
- **Production-grade decisions** — every architectural choice has rationale documented
- **Realistic constraints** — monetary values use BigDecimal, no floats; proper error messages; security baked in

---

## 📖 Design System & Frontend

The frontend uses the **Revolut design aesthetic** for fintech confidence:
- **Typography:** Aeonik Pro (display) + Inter (body) with aggressive tracking
- **Colors:** Near-black (#191c1f) + white binary; semantic colors for product UI
- **Buttons:** Universal pill shape (9999px radius) with generous padding
- **Framework:** Next.js 16 + shadcn/ui components + Tailwind CSS v4

See [docs/UI/FE-02_Design_System.md](docs/UI/FE-02_Design_System.md) for full design token spec.

---

## 🧪 Testing Strategy

### Unit Tests
- Domain logic (Transfer aggregate) without DB
- Service layer with Mockito

### Integration Tests  
- Testcontainers (PostgreSQL)
- Concurrent transfer scenarios
- Verify zero data loss under load

### Load Testing
- JMeter script to fire 1000 concurrent transfers
- Verify balance consistency

See [06_Test_Plan.md](docs/06_Test_Plan.md) for detailed test scenarios.

---

## 📝 Key Files to Understand

| File | Purpose |
|------|---------|
| `TransferService.java` | Core business logic (locking, isolation) |
| `TransferRepository.java` | Data access with pessimistic lock |
| `IdempotencyLogRepository.java` | Duplicate request detection |
| `TransferController.java` | REST endpoint routing |
| `GlobalExceptionHandler.java` | Consistent error responses |
| `schema.sql` (Flyway) | Database schema + constraints |

---

## 🔐 Security Checklist

- [x] Password hashing (BCrypt, cost ≥10)
- [x] JWT token (exp=1h, includes userId + role)
- [x] Spring Security filter chain (authorization checks)
- [x] Request validation (Zod/Jakarta Bean Validation)
- [x] Structured logging (no sensitive data logged)
- [x] CSRF protection (if added)

---

## 🤝 Contributing & Feedback

This is a **learning project**, not production software. If you fork this:
1. Read the architecture decision records (ADRs) in [SDD §11](docs/05_System_Architecture_SDD.md#11-architecture-decision-records)
2. Understand the trade-offs (pessimistic vs optimistic locking, isolation levels)
3. Run the concurrent transfer tests before modifying transaction logic

---

## 📞 Design Review Questions

If you're here to interview or review this project, consider these questions:

1. **Concurrency:** Why use `SERIALIZABLE` isolation + pessimistic locking vs optimistic locking?
2. **Idempotency:** How does the `IdempotencyLog` prevent double-charging on retry?
3. **Scalability:** What are the bottlenecks of Phase 1 monolith, and how does Phase 2 address them?
4. **Error Handling:** What happens if Kafka is down in Phase 2? Does the transfer still succeed?
5. **Testing:** How would you load test this with JMeter to prove zero data loss?

---

## 📄 License

This project is created for educational purposes (GoTymeX internship evaluation + portfolio). Use freely for learning.

---

**Last Updated:** May 5, 2026  
**Status:** Phase 1 (Monolith) — In Development  
**Author:** [Author Name]
