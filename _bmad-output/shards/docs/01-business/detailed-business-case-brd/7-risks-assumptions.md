# 7. Risks & Assumptions

## 7.1 Risk Register

| Risk ID | Risk Description                                                                 | Probability | Impact | Mitigation Strategy                                                            |
|---------|----------------------------------------------------------------------------------|-------------|--------|--------------------------------------------------------------------------------|
| R-01    | Concurrent transfer race condition causes negative balance                       | Medium      | High   | Pessimistic DB lock (`SELECT FOR UPDATE`); integration test with concurrent threads |
| R-02    | Idempotency key collision causes incorrect replay                                | Low         | High   | Scope key per user + operation; document TTL and collision behavior in API contract |
| R-03    | Kafka unavailability causes transfer failures                                    | Medium      | High   | Publish outside `@Transactional`; try-catch on publish; transfer not coupled to notification |
| R-04    | BigDecimal rounding inconsistency across operations                              | Low         | Medium | Fix rounding mode globally (`HALF_EVEN`) in service layer; no rounding in controller |
| R-05    | JWT secret committed to source code                                              | Medium      | High   | Read from environment variable only; `.env` in `.gitignore`; CI secret in GitHub Secrets |
| R-06    | Test coverage drops below 80% as codebase grows                                 | Medium      | Medium | JaCoCo minimum gate in CI; build fails below threshold; enforced on every PR  |
| R-07    | DB schema drift between environments due to manual changes                       | Low         | Medium | Flyway versioned migrations; no manual schema changes allowed                  |
| R-08    | Phase 2 microservice split underestimated in complexity                          | Medium      | Low    | Phase 2 is bonus; Phase 1 monolith is the primary deliverable                 |
| R-09    | AWS costs exceed free tier during Phase 3                                        | Low         | Low    | Monitor with AWS Cost Explorer; set billing alerts; stop instances when not in use |

## 7.2 Assumption Register

| ID    | Assumption                                                                         | If Wrong...                                              |
|-------|------------------------------------------------------------------------------------|----------------------------------------------------------|
| AS-01 | Single currency per account; no FX required                                        | Add currency field to transfer; out of current scope     |
| AS-02 | No real money is processed; portfolio only                                          | Requires PCI-DSS, regulatory approval — out of scope     |
| AS-03 | Developer environment has Java 17, Docker, Git                                     | Setup time increases; add to README prerequisites       |
| AS-04 | GoTymeX evaluates based on GitHub repo + interview; no take-home test              | Adjust deliverable format if take-home test is required |
| AS-05 | Kafka is available as Docker image for Phase 2 local testing                        | Use Spring's in-memory test channel as fallback         |

---
