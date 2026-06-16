# 4. Non-Functional Requirements

| NFR ID  | Category      | Requirement                                                                       | Target / Metric                                              | Verification                               |
|---------|---------------|-----------------------------------------------------------------------------------|--------------------------------------------------------------|--------------------------------------------|
| NFR-001 | Performance   | Transfer API p99 latency under normal load                                         | < 500ms for p99 at 50 concurrent users                       | JMeter / k6 load test                      |
| NFR-002 | Performance   | Deposit/Withdraw p99 latency                                                       | < 300ms at 50 concurrent users                               | Load test                                  |
| NFR-003 | Availability  | API uptime (single-node, non-HA for portfolio)                                     | 99% in demo environment                                      | UptimeRobot or AWS CloudWatch              |
| NFR-004 | Security      | Passwords are never stored in plaintext                                            | BCrypt hash with cost ≥ 10                                    | Code review + DB inspection                |
| NFR-005 | Security      | JWT is required for all protected endpoints                                        | 401 returned without valid Bearer token                      | Integration test                           |
| NFR-006 | Security      | SQL injection attempts on any input field are rejected                             | No raw SQL concatenation; JPA parameterized queries only     | Code review + OWASP ZAP scan               |
| NFR-007 | Security      | Sensitive fields (password) are never returned in any API response                 | No `password` field in any response body                     | Response inspection in tests               |
| NFR-008 | Scalability   | Application is stateless — no session stored in-process                            | JWT-only auth; no HttpSession                                | Code review                                |
| NFR-009 | Scalability   | Transfer logic handles concurrent requests without race condition                  | `@Transactional` + DB-level row locking; no lost update       | Concurrent load test with assertion on final balance |
| NFR-010 | Observability | Structured JSON logging for all key events                                         | Logback/SLF4J; format includes: timestamp, level, correlationId, message | Log output inspection        |
| NFR-011 | Observability | Application exposes health check endpoint                                          | GET /actuator/health returns 200 with `{"status":"UP"}`      | Integration test                           |
| NFR-012 | Maintainability | Code coverage on service layer ≥ 80%                                            | JaCoCo report in CI shows ≥ 80%                              | CI pipeline gate                           |
| NFR-013 | Compliance    | All financial amounts stored as DECIMAL(19,4) — no floating point                 | Schema uses `DECIMAL(19,4)` for all monetary columns          | DB schema review                           |
| NFR-014 | Compliance    | Transaction records are immutable — no UPDATE/DELETE on transaction table         | No delete/update endpoint; DB audit log if possible           | Code review                                |
| NFR-015 | Usability     | API error messages are human-readable and actionable                               | Error message indicates what went wrong and how to fix        | Manual review of error catalog             |

---
