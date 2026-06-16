# 2. Test Scope

## 2.1 In Scope

| Module         | Unit Tests | Integration Tests | Concurrency Tests | Security Tests |
|----------------|------------|-------------------|-------------------|----------------|
| Auth           | ✅         | ✅                | —                 | ✅             |
| User           | ✅         | ✅                | —                 | ✅             |
| Account        | ✅         | ✅                | —                 | ✅             |
| Deposit        | ✅         | ✅                | —                 | ✅             |
| Withdraw       | ✅         | ✅                | —                 | ✅             |
| Transfer       | ✅         | ✅                | ✅                | ✅             |
| Idempotency    | ✅         | ✅                | ✅                | —              |
| Notification   | ✅         | ✅ (mock Kafka)   | —                 | —              |
| Error Handling | —          | ✅                | —                 | —              |
| Logging / MDC  | —          | ✅                | —                 | —              |

## 2.2 Out of Scope

| Area                           | Reason                                               |
|--------------------------------|------------------------------------------------------|
| Frontend / UI testing          | No UI in this project                                |
| Performance load testing       | Phase 3 concern; basic concurrency test is sufficient|
| Kafka broker reliability tests | Infrastructure test; mocked in integration tests     |
| AWS infrastructure testing     | Phase 3 smoke tests via Postman                      |

---
