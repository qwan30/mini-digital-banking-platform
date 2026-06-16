# 10. Dependencies

## Technical Dependencies

| Dependency         | Version      | Purpose                                | Risk if Unavailable               |
|--------------------|--------------|----------------------------------------|-----------------------------------|
| Java               | 17+          | Runtime language                       | Blocker                           |
| Spring Boot        | 3.x          | Application framework                  | Blocker                           |
| Spring Data JPA    | via Boot 3   | ORM layer                              | Blocker                           |
| PostgreSQL         | 15+          | Primary database                       | Blocker (MySQL is fallback)       |
| Flyway             | 9+           | DB migration management                | High — schema drift risk without  |
| Spring Security    | via Boot 3   | JWT auth                               | Blocker                           |
| jjwt               | 0.11+        | JWT library                            | High                              |
| Spring Kafka       | via Boot 3   | Kafka producer/consumer (Phase 2)      | Phase 2 only — not Phase 1 blocker |
| Docker             | 24+          | Containerization                       | Required for CI/CD phase          |
| GitHub Actions     | —            | CI/CD pipeline                         | Required for DevOps demo          |
| JUnit 5            | via Boot 3   | Unit + integration testing             | High — coverage gate depends on it |
| JaCoCo             | 0.8+         | Coverage reporting                     | Medium — CI gate depends on it    |
| Springdoc OpenAPI  | 2.x          | Swagger UI (Phase 3)                   | Phase 3 only                      |

## External Service Dependencies (Phase 3)

| Service    | Purpose              | Alternative               |
|------------|----------------------|---------------------------|
| AWS EC2    | Production compute   | Docker on any VPS         |
| AWS RDS    | Production database  | PostgreSQL on Docker       |

---

*PRD v1.0 — Mini Digital Banking Platform — GoTymeX Internship Portfolio*
