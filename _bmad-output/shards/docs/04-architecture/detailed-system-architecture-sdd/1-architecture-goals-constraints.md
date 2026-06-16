# 1. Architecture Goals & Constraints

## 1.1 Quality Attributes

| Quality Attribute  | Requirement                                                        | Current Approach                                                       |
|--------------------|--------------------------------------------------------------------|------------------------------------------------------------------------|
| **Correctness**    | Transfer must be atomic — no partial state under any failure       | `@Transactional` + DB-level pessimistic row lock on account balance    |
| **Idempotency**    | Duplicate transfer requests must not double-charge                 | `IdempotencyLog` table; lookup before execute; same response replayed  |
| **Security**       | Only authenticated users access protected resources                | JWT Bearer; Spring Security filter chain; resource ownership check     |
| **Observability**  | Every request traceable from log alone                             | Structured SLF4J JSON logging; `correlationId` propagated via MDC      |
| **Testability**    | Service layer fully testable without a running DB                  | Dependency injection; repository interfaces; Mockito in unit tests     |
| **Maintainability**| Modules independent; changes to one don't cascade to others        | Package-by-module structure; no cross-module direct class references   |
| **Deployability**  | Single-command local startup; CI runs on every push                | Docker Compose locally; GitHub Actions on PR + merge                   |
| **Extensibility**  | Monolith splits into microservices without rewriting business logic | Module boundaries drawn on domain seams; interfaces not implementations |

## 1.2 Architecture Constraints

| ID    | Constraint                                                                 |
|-------|----------------------------------------------------------------------------|
| AC-01 | Java 17 + Spring Boot 3.x — no other JVM language                        |
| AC-02 | Relational DB only — PostgreSQL 15+ (MySQL as fallback)                   |
| AC-03 | No in-process state — stateless API, JWT-only auth                        |
| AC-04 | No `float` / `double` for monetary values — `BigDecimal` throughout        |
| AC-05 | Phase 1 ships as a single deployable JAR — no Kubernetes                  |
| AC-06 | Open-source dependencies only — no paid SaaS in Phase 1                   |
| AC-07 | Kafka is optional in Phase 1 — app must work without it                   |

---
