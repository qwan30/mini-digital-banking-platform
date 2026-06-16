# 3. Scope / Out-of-Scope

## 3.1 In Scope

| Area                  | Description                                                                        |
|-----------------------|------------------------------------------------------------------------------------|
| User Management       | Registration, login with JWT, profile retrieval                                    |
| Account Management    | Create account (wallet), view balance, list accounts per user                      |
| Deposit               | Add funds to an account; validation; transaction record                            |
| Withdrawal            | Remove funds; insufficient balance check; transaction record                       |
| Transfer              | Atomic debit/credit between two accounts; idempotency; race condition safety       |
| Transaction History   | Paginated query per account; type filtering                                        |
| Async Notification    | Kafka event publish on transfer; notification-service consumer (Phase 2)           |
| CI/CD Pipeline        | GitHub Actions: test → build → Dockerize → image push                             |
| Documentation         | BRD, PRD, SRS, API Contract, System Architecture in repo                          |
| Containerization      | Docker + Docker Compose for local dev; Dockerfile for CI                           |
| Cloud Deployment      | AWS EC2 (app) + RDS (database) — Phase 3                                           |
| Observability         | Structured logging, correlationId, Spring Actuator health endpoint                 |

## 3.2 Out of Scope

| Area                           | Reason                                                                     |
|--------------------------------|----------------------------------------------------------------------------|
| Frontend / Mobile UI           | API-first; UI is a separate engineering concern                            |
| Multi-currency / FX conversion | Excessive domain complexity; not tested in backend interviews              |
| OAuth2 / Social login (Google) | JWT is sufficient to demonstrate auth patterns                             |
| KYC / Identity verification    | Regulatory domain; outside portfolio scope                                 |
| Loan / credit module           | Too complex for 6-week solo build; separate domain                         |
| Real email / SMS sending       | Simulated log output demonstrates the pattern without infra cost           |
| Admin backoffice               | No admin user stories in Phase 1                                           |
| GDPR / data erasure            | Compliance scope; not relevant for portfolio                               |
| PCI-DSS compliance             | Regulatory; portfolio project is not a real bank                           |
| Performance testing suite      | Basic concurrency correctness tested; full perf suite is Phase 3+          |

## 3.3 Assumptions & Constraints

| ID    | Type        | Statement                                                                         |
|-------|-------------|-----------------------------------------------------------------------------------|
| AS-01 | Assumption  | Single currency per account (VND or USD); no multi-currency transactions          |
| AS-02 | Assumption  | This is a portfolio project; it does not process real money                       |
| AS-03 | Assumption  | Developer has local Docker, Java 17+, and Git installed                           |
| AS-04 | Assumption  | GitHub free tier sufficient for Actions CI                                        |
| AS-05 | Constraint  | Java 17 + Spring Boot 3.x; no alternative JVM languages                           |
| AS-06 | Constraint  | PostgreSQL as primary database; MySQL acceptable fallback                         |
| AS-07 | Constraint  | All monetary arithmetic must use BigDecimal; float/double forbidden               |
| AS-08 | Constraint  | Phase 1 must ship as a single deployable JAR; no Kubernetes required             |

---
