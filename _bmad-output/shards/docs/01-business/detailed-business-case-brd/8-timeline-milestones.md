# 8. Timeline & Milestones

## 8.1 Phase 1 — Modular Monolith (6 Weeks)

| Milestone | Description                                                           | Target      | Owner       | Status  |
|-----------|-----------------------------------------------------------------------|-------------|-------------|---------|
| M-01      | Project setup: Spring Boot, PostgreSQL, Flyway, Docker Compose        | Week 1      | [Author Name] | Planned |
| M-02      | User module: Register, Login, JWT auth                                | Week 1–2    | [Author Name] | Planned |
| M-03      | Account module: Create, List, Balance                                 | Week 2      | [Author Name] | Planned |
| M-04      | Transaction module: Deposit, Withdraw                                 | Week 3      | [Author Name] | Planned |
| M-05      | Transfer: Atomic, Idempotent, Race-safe                               | Week 3–4    | [Author Name] | Planned |
| M-06      | Cross-cutting: Exception handler, Logging, Validation, Actuator       | Week 4      | [Author Name] | Planned |
| M-07      | Unit tests (≥80% coverage), Integration tests (key flows)            | Week 5      | [Author Name] | Planned |
| M-08      | CI/CD: GitHub Actions pipeline + Docker image push                    | Week 5–6    | [Author Name] | Planned |
| M-09      | README, Postman collection, Architecture diagram                      | Week 6      | [Author Name] | Planned |
| **M-10**  | **Phase 1 complete — ready for GoTymeX submission**                  | **Week 6**  | [Author Name] | Planned |

## 8.2 Phase 2 — Microservices + Kafka (3 Weeks, Bonus)

| Milestone | Description                                                           | Target      | Owner       | Status  |
|-----------|-----------------------------------------------------------------------|-------------|-------------|---------|
| M-11      | Extract user-service, account-service, transaction-service            | Week 7–8    | [Author Name] | Planned |
| M-12      | Kafka producer (transaction-service) + consumer (notification-service)| Week 8      | [Author Name] | Planned |
| M-13      | Transactional Outbox pattern implementation                           | Week 9      | [Author Name] | Planned |

## 8.3 Phase 3 — Cloud Hardening (2 Weeks, Stretch)

| Milestone | Description                                                           | Target      | Owner       | Status  |
|-----------|-----------------------------------------------------------------------|-------------|-------------|---------|
| M-14      | AWS EC2 + RDS deployment; update README with live URL                 | Week 10     | [Author Name] | Planned |
| M-15      | Rate limiting (Bucket4j), Redis cache, Swagger/OpenAPI                | Week 11     | [Author Name] | Planned |

---
