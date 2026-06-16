# 9. Risks & Mitigations

| Risk ID | Risk                                                                       | Probability | Impact | Mitigation                                                               |
|---------|----------------------------------------------------------------------------|-------------|--------|--------------------------------------------------------------------------|
| R-01    | Race condition in concurrent transfers causes negative balance             | Medium      | High   | `SELECT FOR UPDATE` or `@Lock(PESSIMISTIC_WRITE)` on account balance; integration test with concurrent threads |
| R-02    | Idempotency key collision (two different operations, same key)              | Low         | High   | Key is scoped per user + operation type; document in API contract        |
| R-03    | Kafka broker down causes transfer failures                                 | Medium      | High   | Try-catch on publish; Kafka publish is fire-and-forget; transfer result not coupled to notification success |
| R-04    | BigDecimal rounding mode inconsistency across operations                   | Low         | Medium | Fix rounding mode globally: `HALF_EVEN`; enforce in service layer        |
| R-05    | JWT secret leaked in source code                                           | Medium      | High   | Read secret from environment variable / Docker secret; never hardcode    |
| R-06    | Test coverage drops below 80% as codebase grows                           | Medium      | Medium | JaCoCo minimum coverage gate in CI; build fails if threshold not met     |
| R-07    | Database migration scripts not idempotent, causing CI failures             | Low         | Medium | Use Flyway; all migrations are versioned and repeatable                  |

---
