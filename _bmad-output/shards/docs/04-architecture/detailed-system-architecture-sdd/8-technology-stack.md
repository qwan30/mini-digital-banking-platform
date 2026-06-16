# 8. Technology Stack

| Layer                | Technology              | Version    | Rationale                                                          |
|----------------------|-------------------------|------------|--------------------------------------------------------------------|
| **Language**         | Java                    | 17 LTS     | Long-term support; records, sealed classes, text blocks            |
| **Framework**        | Spring Boot             | 3.2.x      | Production standard; auto-config; Actuator; native image ready     |
| **Security**         | Spring Security         | 6.x        | Filter chain; JWT integration; method-level `@PreAuthorize`        |
| **JWT**              | jjwt (io.jsonwebtoken)  | 0.12.x     | Widely used; clean builder API; HS256 signing                      |
| **ORM**              | Spring Data JPA + Hibernate | 6.x    | Repository abstraction; avoids raw SQL boilerplate; type-safe      |
| **DB Migration**     | Flyway                  | 10.x       | Versioned SQL scripts; reproducible schema; CI-safe                |
| **Database**         | PostgreSQL               | 15+        | ACID guarantees; `SELECT FOR UPDATE`; `DECIMAL` precision          |
| **Validation**       | Jakarta Validation (Bean Validation 3.0) | — | `@Valid`, `@NotBlank`, `@DecimalMin` on DTOs              |
| **Messaging**        | Apache Kafka            | 3.6.x      | Phase 2; high-throughput; durable; consumer group offset mgmt      |
| **Logging**          | SLF4J + Logback         | —          | MDC for correlationId; JSON appender for structured logs           |
| **Testing — Unit**   | JUnit 5 + Mockito       | —          | Standard Spring test stack; `@ExtendWith(MockitoExtension.class)` |
| **Testing — Integration** | Spring Boot Test + Testcontainers | — | Full Spring context; real PostgreSQL in Docker for integration tests |
| **Coverage**         | JaCoCo                  | 0.8.x      | CI gate; ≥80% instruction coverage on service layer                |
| **API Docs**         | Springdoc OpenAPI       | 2.x        | Phase 3; Swagger UI at `/swagger-ui.html`                          |
| **Containerization** | Docker + Docker Compose | 24+        | Dev parity; compose brings up app + PgSQL + Kafka locally          |
| **CI/CD**            | GitHub Actions          | —          | On push/PR: `test → build → dockerize → push image`               |
| **Cloud**            | AWS EC2 + RDS           | —          | Phase 3; EC2 for compute; RDS PostgreSQL for managed DB            |
| **Monitoring**       | Spring Actuator         | via Boot   | `/health`, `/info`, `/metrics`; ready for Prometheus scrape        |

---
