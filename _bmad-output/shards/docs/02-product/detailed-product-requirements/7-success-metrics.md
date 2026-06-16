# 7. Success Metrics

## Engineering Quality Metrics (measurable in CI)

| Metric                          | Target          | How Measured                        |
|---------------------------------|-----------------|-------------------------------------|
| Service layer test coverage     | ≥ 80%           | JaCoCo in GitHub Actions            |
| All P0 FR unit/integration tests pass | 100%      | `mvn test` exit 0                   |
| Transfer atomicity under concurrency | 0 partial states | JMeter concurrent test + balance assertion |
| Docker image builds cleanly     | 100% CI builds  | GitHub Actions green badge          |
| No `double` or `float` for money | 0 occurrences  | Code review / SpotBugs              |

## Interview Readiness Metrics (qualitative)

| Signal                                         | How You Demonstrate It                                 |
|------------------------------------------------|--------------------------------------------------------|
| Can explain transfer atomicity                 | Walk through `@Transactional` + DB isolation level     |
| Can explain idempotency implementation         | Show IdempotencyLog table + lookup-before-process flow |
| Can explain why modular monolith before microservice | "Proved domain boundaries first; split on seams"  |
| Can explain Kafka non-blocking publish         | "Try-catch on publish; business operation not coupled" |
| Can explain BigDecimal vs double for money     | "Floating point binary representation causes rounding errors in financial aggregation" |

---
