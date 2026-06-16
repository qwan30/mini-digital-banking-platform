# 3. Product Vision & Goals

## 3.1 Vision Statement

> A minimal but production-honest banking core that any senior engineer would recognize as well-reasoned — not impressive because of features, but because of the decisions behind them.

## 3.2 Business Goals

| Goal ID | Goal                                                             | KPI                                                    | Target           |
|---------|------------------------------------------------------------------|--------------------------------------------------------|------------------|
| BG-01   | Demonstrate financial-grade transaction consistency              | Zero partial-state transfers under concurrent load test | 100% atomic       |
| BG-02   | Show mastery of REST API design standards                        | Error catalog coverage, idempotency compliance         | All P0 FRs pass  |
| BG-03   | Prove CI/CD and DevOps literacy                                  | Pipeline runs green on every PR merge                  | 0 broken builds  |
| BG-04   | Produce an interviewable codebase with depth                     | Interviewer can ask "why X?" on 5 decisions; all answered | 5/5 defensible |
| BG-05   | Cover all GoTymeX JD must-have requirements in one project       | JD requirement → implementation mapping documented     | 100% coverage    |

## 3.3 GoTymeX JD Requirement Coverage

| JD Requirement                                       | How This Project Covers It                                 |
|------------------------------------------------------|------------------------------------------------------------|
| Spring Boot patterns, REST API design                | Full REST API with controllers, services, exception handler |
| Professional SQL practices                           | JPA with proper schema, DECIMAL(19,4), constraints, indexes |
| Moving changes through SIT → UAT → Production       | GitHub Actions pipeline with env-based deployment stages   |
| Microservices, service boundaries, reliability       | Modular monolith Phase 1 → service split Phase 2           |
| Messaging concepts                                   | Kafka producer/consumer for notification events            |
| Git, PR reviews, CI/CD                               | GitHub workflow with branch protection + Actions           |
| AWS fundamentals                                     | EC2 + RDS deployment in Phase 3                            |
| Unit testing, logging, service metrics               | JUnit5 + JaCoCo + SLF4J + Actuator                        |
| Idempotency, error handling                          | Idempotency key on transfer, global exception handler      |
| Transactional outbox (nice-to-have)                 | Phase 2 bonus feature                                       |

---
