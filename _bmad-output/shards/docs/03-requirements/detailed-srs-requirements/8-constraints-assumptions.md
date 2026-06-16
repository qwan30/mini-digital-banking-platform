# 8. Constraints & Assumptions

## Constraints

| ID   | Constraint                                                                                |
|------|-------------------------------------------------------------------------------------------|
| C-01 | Implementation language is Java 17+ with Spring Boot 3.x                                |
| C-02 | Database must be relational (PostgreSQL preferred; MySQL acceptable)                      |
| C-03 | Authentication is JWT-based; no OAuth2 / SSO required in Phase 1                         |
| C-04 | No frontend UI required — API-first, tested via Postman / integration tests              |
| C-05 | Phase 1 must run as a single deployable JAR; no Kubernetes required                      |
| C-06 | All monetary arithmetic must use `BigDecimal` — `double`/`float` forbidden               |
| C-07 | Open-source libraries only; no paid SaaS dependencies in Phase 1                         |

## Assumptions

| ID   | Assumption                                                                                |
|------|-------------------------------------------------------------------------------------------|
| A-01 | Currency is single (e.g., VND or USD) — multi-currency FX not in scope for Phase 1       |
| A-02 | User roles are: `USER` and `ADMIN`; role-based features are minimal in Phase 1            |
| A-03 | Demo environment is non-HA (single node) — SLA targets are for functional correctness    |
| A-04 | Kafka is optional for Phase 1; the app must function correctly without it                 |
| A-05 | No regulatory compliance (PCI-DSS, SBV) required — this is a portfolio project           |
| A-06 | Rate limiting (Phase 3) is implemented at the application level via a filter or library  |

---
