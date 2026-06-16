# 1. Test Strategy

## 1.1 Testing Philosophy

> "Test the behavior, not the implementation."

Every test in this plan verifies an observable business outcome — not internal method calls. A test that breaks when you rename a private method is a bad test. A test that breaks when a transfer creates a negative balance is a good test.

## 1.2 Test Pyramid

```
                        ┌─────────────────┐
                        │   E2E / Manual  │  ← Postman smoke test
                        │  (few, slow)    │    on docker compose up
                        └────────┬────────┘
                   ┌─────────────┴──────────────┐
                   │   Integration Tests         │  ← Spring Boot Test
                   │   API + DB (real PgSQL)     │    + Testcontainers
                   │   (moderate, medium speed)  │
                   └─────────────┬──────────────┘
          ┌──────────────────────┴────────────────────────┐
          │              Unit Tests                        │  ← JUnit 5
          │   Service layer, pure logic, no I/O           │    + Mockito
          │   (many, fast, isolated)                      │
          └────────────────────────────────────────────────┘
```

| Layer            | Tool                              | Speed   | Count Target  | Coverage Goal    |
|------------------|-----------------------------------|---------|---------------|------------------|
| Unit             | JUnit 5 + Mockito                 | < 5s    | ≥ 60 tests    | ≥ 80% service layer |
| Integration      | Spring Boot Test + Testcontainers | 30–90s  | ≥ 30 tests    | All P0 flows      |
| Concurrency      | JUnit 5 (multi-thread)            | < 10s   | 3 critical tests | Transfer safety |
| Security         | MockMvc / RestAssured             | < 15s   | ≥ 10 tests    | Auth + authz      |
| Manual / Smoke   | Postman Collection                | Manual  | 1 collection  | Happy path end-to-end |

## 1.3 Test Naming Convention

```
methodName_stateUnderTest_expectedBehavior()

Examples:
  transfer_insufficientBalance_throwsInsufficientBalanceException()
  register_duplicateEmail_returns409Conflict()
  deposit_validAmount_increasesBalanceByExactAmount()
  transfer_concurrentRequests_noNegativeBalance()
```

---
