# Test Plan
## Mini Digital Banking Platform

---

| Field     | Value                                      |
|-----------|--------------------------------------------|
| Project   | Mini Digital Banking Platform              |
| Version   | 1.0                                        |
| Status    | Draft Done                                 |
| Author    | [Author Name]                                |
| Date      | 2026-05-01                                 |

---

## Document Control

| Version | Date       | Author      | Changes                          |
|---------|------------|-------------|----------------------------------|
| 0.1     | 2026-05-01 | [Author Name] | Initial draft                    |
| 1.0     | 2026-05-01 | [Author Name] | Full Test Plan — all sections    |
| 1.1     | 2026-05-06 | Cascade     | Documented T1.3.5 registration automated coverage |
| 1.2     | 2026-05-06 | Cascade     | Documented T1.3.6 JWT provider automated coverage |
| 1.3     | 2026-05-06 | Cascade     | Documented T1.3.7 login automated coverage |

---

## Table of Contents

1. [Test Strategy](#1-test-strategy)
2. [Test Scope](#2-test-scope)
3. [Test Environment](#3-test-environment)
4. [Unit Tests — Service Layer](#4-unit-tests--service-layer)
5. [Integration Tests — API Layer](#5-integration-tests--api-layer)
6. [Concurrency & Correctness Tests](#6-concurrency--correctness-tests)
7. [Security Tests](#7-security-tests)
8. [Test Coverage Gates](#8-test-coverage-gates)
9. [Test Data Strategy](#9-test-data-strategy)
10. [Defect Classification](#10-defect-classification)

---

## 1. Test Strategy

### 1.1 Testing Philosophy

> "Test the behavior, not the implementation."

Every test in this plan verifies an observable business outcome — not internal method calls. A test that breaks when you rename a private method is a bad test. A test that breaks when a transfer creates a negative balance is a good test.

### 1.2 Test Pyramid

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

### 1.3 Test Naming Convention

```
methodName_stateUnderTest_expectedBehavior()

Examples:
  transfer_insufficientBalance_throwsInsufficientBalanceException()
  register_duplicateEmail_returns409Conflict()
  deposit_validAmount_increasesBalanceByExactAmount()
  transfer_concurrentRequests_noNegativeBalance()
```

---

## 2. Test Scope

### 2.1 In Scope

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

### 2.2 Out of Scope

| Area                           | Reason                                               |
|--------------------------------|------------------------------------------------------|
| Frontend / UI testing          | No UI in this project                                |
| Performance load testing       | Phase 3 concern; basic concurrency test is sufficient|
| Kafka broker reliability tests | Infrastructure test; mocked in integration tests     |
| AWS infrastructure testing     | Phase 3 smoke tests via Postman                      |

---

## 3. Test Environment

### 3.1 Unit Test Environment

- No external dependencies
- All repositories mocked via `@MockitoExtension`
- Pure JVM — runs in < 5 seconds total
- No Spring context loaded

```java
@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {
    @Mock AccountRepository accountRepository;
    @Mock TransactionRepository transactionRepository;
    @Mock IdempotencyService idempotencyService;
    @InjectMocks TransactionServiceImpl transactionService;
}
```

### 3.2 Integration Test Environment

- Spring Boot full context loaded (`@SpringBootTest`)
- Real PostgreSQL via Testcontainers (Docker must be running)
- `@Transactional` on each test — auto-rollback after each test, no data leak between tests
- MockMvc for HTTP layer testing

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class TransferIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres =
        new PostgreSQLContainer<>("postgres:15-alpine");

    @DynamicPropertySource
    static void configureDataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }
}
```

### 3.3 Environment Variables for Tests

```properties
# src/test/resources/application-test.yml
spring:
  datasource:
    url: ${TEST_DB_URL:jdbc:tc:postgresql:15-alpine:///testdb}
  jpa:
    hibernate:
      ddl-auto: validate
  flyway:
    enabled: true

app:
  jwt:
    secret: test-secret-key-min-256-bits-long-for-hs256
    expiry-seconds: 3600
```

---

## 4. Unit Tests — Service Layer

### 4.1 AuthService Unit Tests

| TC ID  | Test Case                                           | Input                                    | Expected Result                                           | Priority |
|--------|-----------------------------------------------------|------------------------------------------|-----------------------------------------------------------|----------|
| TC-001 | `register_validInput_returnsUserDto`                | Valid email, password, fullName          | UserDto returned; `save()` called once                    | Must     |
| TC-002 | `register_duplicateEmail_throwsDuplicateEmailEx`    | Email already in repository              | `DuplicateEmailException` thrown                          | Must     |
| TC-003 | `register_validInput_passwordIsHashed`              | Plain password input                     | `passwordHash` passed to `save()` is not plaintext        | Must     |
| TC-004 | `login_validCredentials_returnsJwtToken`            | Correct email + password                 | JWT string returned; token is non-null, non-empty         | Must     |
| TC-005 | `login_wrongPassword_throwsInvalidCredentialsEx`    | Correct email, wrong password            | `InvalidCredentialsException` thrown                      | Must     |
| TC-006 | `login_nonExistentEmail_throwsInvalidCredentialsEx` | Email not in repository                  | `InvalidCredentialsException` thrown (same error as TC-005) | Must  |

```java
// Example: TC-003
@Test
void register_validInput_passwordIsHashed() {
    // Arrange
    RegisterRequest req = new RegisterRequest("alex@test.com", "Secure@123", "Alex");
    when(userRepository.existsByEmail(any())).thenReturn(false);
    when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    // Act
    authService.register(req);

    // Assert
    ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
    verify(userRepository).save(captor.capture());
    assertThat(captor.getValue().getPasswordHash())
        .isNotEqualTo("Secure@123")
        .startsWith("$2a$");  // BCrypt prefix
}
```

---

### 4.2 AccountService Unit Tests

| TC ID  | Test Case                                                   | Input                            | Expected Result                                            | Priority |
|--------|-------------------------------------------------------------|----------------------------------|------------------------------------------------------------|----------|
| TC-010 | `createAccount_validInput_returnsAccountDto`                | Authenticated userId, currency   | AccountDto with balance=0, status=ACTIVE                   | Must     |
| TC-011 | `createAccount_generatesUniqueAccountNumber`                | Two sequential calls             | Two distinct `accountNumber` values                        | Must     |
| TC-012 | `getAccount_callerIsOwner_returnsAccount`                   | AccountId owned by caller        | Account returned                                           | Must     |
| TC-013 | `getAccount_callerIsNotOwner_throwsForbiddenEx`             | AccountId owned by another user  | `ForbiddenException` thrown                                | Must     |
| TC-014 | `getAccount_nonExistentId_throwsNotFoundException`          | Random UUID not in repository    | `ResourceNotFoundException` thrown                         | Must     |

---

### 4.3 TransactionService Unit Tests — Deposit / Withdraw

| TC ID  | Test Case                                                       | Input                              | Expected Result                                              | Priority |
|--------|-----------------------------------------------------------------|------------------------------------|--------------------------------------------------------------|----------|
| TC-020 | `deposit_validAmount_balanceIncreasedByExactAmount`             | Amount = 500,000                   | `balanceAfter = balanceBefore + 500000`                      | Must     |
| TC-021 | `deposit_zeroAmount_throwsValidationEx`                         | Amount = 0                         | `ValidationException` thrown before repository called       | Must     |
| TC-022 | `deposit_negativeAmount_throwsValidationEx`                     | Amount = -100                      | `ValidationException` thrown                                 | Must     |
| TC-023 | `deposit_accountNotActive_throwsAccountNotActiveEx`             | Account status = SUSPENDED         | `AccountNotActiveException` thrown                           | Must     |
| TC-024 | `deposit_validAmount_transactionRecordPersisted`                | Amount = 100,000                   | `transactionRepository.save()` called with type=DEPOSIT      | Must     |
| TC-025 | `deposit_validAmount_balanceBeforeAndAfterCorrect`              | Initial balance = 200,000, deposit 50,000 | `balanceBefore=200000`, `balanceAfter=250000` in record | Must     |
| TC-030 | `withdraw_sufficientBalance_balanceDecreased`                   | Balance = 1,000,000, withdraw 300,000 | `balanceAfter = 700000`                                  | Must     |
| TC-031 | `withdraw_insufficientBalance_throwsInsufficientBalanceEx`      | Balance = 100, withdraw 500        | `InsufficientBalanceException` thrown; no save called        | Must     |
| TC-032 | `withdraw_insufficientBalance_balanceUnchanged`                 | Balance = 100, withdraw 500        | `accountRepository.save()` never called                      | Must     |
| TC-033 | `withdraw_exactBalance_succeeds`                                | Balance = 500, withdraw 500        | `balanceAfter = 0.00`; no exception                          | Must     |

---

### 4.4 TransactionService Unit Tests — Transfer

| TC ID  | Test Case                                                           | Input                                     | Expected Result                                                    | Priority |
|--------|---------------------------------------------------------------------|-------------------------------------------|--------------------------------------------------------------------|----------|
| TC-040 | `transfer_validInput_senderDebited`                                 | Sender balance 1M, transfer 100K          | Sender `balanceAfter = 900,000`                                    | Must     |
| TC-041 | `transfer_validInput_receiverCredited`                              | Receiver balance 500K, transfer 100K      | Receiver `balanceAfter = 600,000`                                  | Must     |
| TC-042 | `transfer_validInput_twoTransactionRecordsPersisted`                | Valid transfer                            | `save()` called twice: TRANSFER_DEBIT + TRANSFER_CREDIT            | Must     |
| TC-043 | `transfer_insufficientBalance_throwsInsufficientBalanceEx`          | Sender balance 100, transfer 500          | `InsufficientBalanceException` thrown                              | Must     |
| TC-044 | `transfer_insufficientBalance_noBalancesModified`                   | Sender balance 100, transfer 500          | Neither `save()` on accounts called                                | Must     |
| TC-045 | `transfer_selfTransfer_throwsSelfTransferNotAllowedException`       | fromAccountId == toAccountId              | `SelfTransferNotAllowedException` thrown                           | Must     |
| TC-046 | `transfer_senderAccountNotActive_throwsAccountNotActiveEx`          | Sender status = SUSPENDED                 | `AccountNotActiveException` thrown                                 | Must     |
| TC-047 | `transfer_receiverAccountNotActive_throwsAccountNotActiveEx`        | Receiver status = CLOSED                  | `AccountNotActiveException` thrown                                 | Must     |
| TC-048 | `transfer_callerNotSenderOwner_throwsForbiddenEx`                   | fromAccountId belongs to another user     | `ForbiddenException` thrown                                        | Must     |
| TC-049 | `transfer_duplicateIdempotencyKey_returnsOriginalResult`            | Same key submitted twice                  | `idempotencyService.check()` returns existing result; no re-execute | Must    |
| TC-050 | `transfer_newIdempotencyKey_keyStoredAfterSuccess`                  | Fresh key, valid transfer                 | `idempotencyService.store(key, response)` called after commit       | Must    |
| TC-051 | `transfer_publishEventCalled_afterSuccessfulTransfer`               | Valid transfer                            | `eventPublisher.publish()` called once with correct payload         | Should  |
| TC-052 | `transfer_publishEventFails_transferStillSucceeds`                  | Kafka publisher throws RuntimeException   | No exception propagated; transfer result returned normally          | Should  |

```java
// Example: TC-044 — verifying no side effects on failure
@Test
void transfer_insufficientBalance_noBalancesModified() {
    // Arrange
    Account sender = buildAccount("acc-1", "usr-1", new BigDecimal("100.00"));
    Account receiver = buildAccount("acc-2", "usr-2", new BigDecimal("500.00"));
    when(accountRepository.findByIdWithLock("acc-1")).thenReturn(Optional.of(sender));
    when(accountRepository.findByIdWithLock("acc-2")).thenReturn(Optional.of(receiver));

    TransferCommand cmd = TransferCommand.of("acc-1", "acc-2",
        new BigDecimal("500.00"), "key-001", "usr-1");

    // Act + Assert
    assertThatThrownBy(() -> transactionService.transfer(cmd))
        .isInstanceOf(InsufficientBalanceException.class);

    verify(accountRepository, never()).save(any());
    verify(transactionRepository, never()).save(any());
}
```

---

### 4.5 IdempotencyService Unit Tests

| TC ID  | Test Case                                                         | Input                            | Expected Result                                      | Priority |
|--------|-------------------------------------------------------------------|----------------------------------|------------------------------------------------------|----------|
| TC-060 | `check_keyNotFound_returnsEmpty`                                  | Fresh idempotency key            | `Optional.empty()` returned                          | Must     |
| TC-061 | `check_keyFound_returnsStoredResponse`                            | Key exists in log                | Stored response snapshot returned                    | Must     |
| TC-062 | `store_newKey_persistedToRepository`                              | Fresh key + response snapshot    | `idempotencyLogRepository.save()` called             | Must     |

---

## 5. Integration Tests — API Layer

Integration tests load the full Spring context and test against a real PostgreSQL container. Each test is isolated via `@Transactional` rollback or explicit data cleanup.

### 5.1 Auth API Integration Tests

| TC ID  | Test Case                                              | Method | Endpoint         | Expected Status | Expected Body / Assertion                                |
|--------|--------------------------------------------------------|--------|------------------|-----------------|----------------------------------------------------------|
| TC-100 | Register with valid input                              | POST   | `/auth/register` | 201             | Body contains `userId`, `email`; no `password` field     |
| TC-101 | Register with duplicate email                          | POST   | `/auth/register` | 409             | `errorCode = DUPLICATE_EMAIL`                            |
| TC-102 | Register with missing `email` field                    | POST   | `/auth/register` | 400             | `errorCode = VALIDATION_ERROR`; `details` lists `email`  |
| TC-103 | Register with weak password (< 8 chars)               | POST   | `/auth/register` | 400             | `errorCode = VALIDATION_ERROR`                           |
| TC-104 | Login with valid credentials                           | POST   | `/auth/login`    | 200             | `accessToken` non-null; `expiresIn = 3600`               |
| TC-105 | Login with wrong password                              | POST   | `/auth/login`    | 401             | `errorCode = INVALID_CREDENTIALS`                        |
| TC-106 | Login with non-existent email                          | POST   | `/auth/login`    | 401             | `errorCode = INVALID_CREDENTIALS` (same as TC-105)       |

T1.3.5 automated coverage maps the registration cases to `AuthServiceImplTest` for hashing, duplicate detection, email normalization, and response secrecy, plus `AuthControllerTest` for 201 envelope, 409 duplicate email, and 400 validation responses.

T1.3.7 automated coverage maps login cases to `AuthServiceImplTest` for valid credentials, wrong password, and unknown email without token issuance, plus `AuthControllerTest` for 200 token envelope, 401 invalid credentials, and 400 validation responses.

---

### 5.2 Account API Integration Tests

| TC ID  | Test Case                                              | Auth   | Method | Endpoint               | Expected Status | Assertion                                                |
|--------|--------------------------------------------------------|--------|--------|------------------------|-----------------|----------------------------------------------------------|
| TC-110 | Create account with valid currency                     | ✅     | POST   | `/accounts`            | 201             | `balance = "0.00"`, `status = "ACTIVE"`, unique `accountNumber` |
| TC-111 | Create account without auth token                      | ❌     | POST   | `/accounts`            | 401             | `errorCode = UNAUTHORIZED`                               |
| TC-112 | List accounts — returns only caller's accounts         | ✅     | GET    | `/accounts`            | 200             | Array; all items have `userId` matching caller           |
| TC-113 | Get account owned by caller                            | ✅     | GET    | `/accounts/{id}`       | 200             | Full account detail returned                             |
| TC-114 | Get account owned by another user                      | ✅     | GET    | `/accounts/{otherId}`  | 403             | `errorCode = FORBIDDEN`                                  |
| TC-115 | Get non-existent account                               | ✅     | GET    | `/accounts/{randomId}` | 404             | `errorCode = NOT_FOUND`                                  |

---

### 5.3 Transaction API Integration Tests — Deposit / Withdraw

| TC ID  | Test Case                                                    | Method | Endpoint                       | Expected Status | Assertion                                                  |
|--------|--------------------------------------------------------------|--------|--------------------------------|-----------------|------------------------------------------------------------|
| TC-120 | Deposit valid amount                                         | POST   | `/accounts/{id}/deposit`       | 200             | `balanceAfter = balanceBefore + amount`                    |
| TC-121 | Deposit zero amount                                          | POST   | `/accounts/{id}/deposit`       | 400             | `errorCode = VALIDATION_ERROR`; balance unchanged in DB    |
| TC-122 | Deposit to suspended account                                 | POST   | `/accounts/{id}/deposit`       | 422             | `errorCode = ACCOUNT_NOT_ACTIVE`                           |
| TC-123 | Deposit to another user's account                            | POST   | `/accounts/{otherId}/deposit`  | 403             | `errorCode = FORBIDDEN`                                    |
| TC-124 | Withdraw with sufficient balance                             | POST   | `/accounts/{id}/withdraw`      | 200             | `balanceAfter = balanceBefore - amount`                    |
| TC-125 | Withdraw with insufficient balance                           | POST   | `/accounts/{id}/withdraw`      | 422             | `errorCode = INSUFFICIENT_BALANCE`; balance unchanged in DB |
| TC-126 | Withdraw exact balance (boundary)                            | POST   | `/accounts/{id}/withdraw`      | 200             | `balanceAfter = "0.00"`                                    |
| TC-127 | Deposit creates transaction record in DB                     | POST   | `/accounts/{id}/deposit`       | 200             | Transaction record exists with correct type, amounts       |

---

### 5.4 Transfer API Integration Tests

| TC ID  | Test Case                                                        | Expected Status | Assertion                                                                  |
|--------|------------------------------------------------------------------|-----------------|----------------------------------------------------------------------------|
| TC-130 | Transfer valid amount between two active accounts                | 201             | Sender balance decreased; receiver balance increased; both by exact amount |
| TC-131 | Transfer — both debit and credit records created in DB           | 201             | Two transaction records: TRANSFER_DEBIT + TRANSFER_CREDIT                 |
| TC-132 | Transfer — sender's final balance = initialBalance - amount      | 201             | DB query confirms exact arithmetic                                          |
| TC-133 | Transfer — receiver's final balance = initialBalance + amount    | 201             | DB query confirms exact arithmetic                                          |
| TC-134 | Transfer with insufficient balance                               | 422             | `INSUFFICIENT_BALANCE`; both balances unchanged in DB                      |
| TC-135 | Transfer to self (same accountId)                                | 400             | `SELF_TRANSFER_NOT_ALLOWED`                                                |
| TC-136 | Transfer from suspended sender account                           | 422             | `ACCOUNT_NOT_ACTIVE`                                                       |
| TC-137 | Transfer to suspended receiver account                           | 422             | `ACCOUNT_NOT_ACTIVE`                                                       |
| TC-138 | Duplicate transfer — same idempotency key                        | 200             | Response body identical to original; balance not changed second time       |
| TC-139 | Transfer without idempotency key header                          | 400             | `VALIDATION_ERROR` — `X-Idempotency-Key` missing                          |
| TC-140 | Transfer from another user's account                             | 403             | `FORBIDDEN`                                                                |
| TC-141 | Transfer to non-existent receiver account                        | 404             | `NOT_FOUND`                                                                |

---

### 5.5 Transaction History Integration Tests

| TC ID  | Test Case                                                     | Expected Status | Assertion                                              |
|--------|---------------------------------------------------------------|-----------------|--------------------------------------------------------|
| TC-150 | List transactions for own account — returns ledger list envelope | 200             | Array non-empty; no server total counts required       |
| TC-151 | List transactions — optional `page`/`size` does not break list response | 200             | `data` remains an array of ledger entries              |
| TC-152 | List transactions with type filter `DEPOSIT`                  | 200             | All returned items have `type = "DEPOSIT"`             |
| TC-153 | List transactions for another user's account                  | 403             | `FORBIDDEN`                                            |
| TC-154 | Get single transaction by ID — owned by caller                | 200             | Full transaction detail returned                       |
| TC-155 | Get single transaction by ID — not owned by caller            | 403             | `FORBIDDEN`                                            |

---

## 6. Concurrency & Correctness Tests

These are the most important tests for a banking system — and the ones most candidates forget.

> **Testing approach note:** Concurrency tests (`TC-200`–`TC-202`) use `TestRestTemplate` to fire real HTTP requests against the running server. `MockMvc` is single-threaded and does not exercise the servlet container's request dispatch thread pool, so it cannot reliably reproduce race conditions. For all other integration tests, `MockMvc` is preferred for speed and isolation.

### 6.1 TC-200 — Concurrent Withdrawals: No Negative Balance

**Scenario:** Two threads simultaneously withdraw from the same account that only has enough balance for one withdrawal.

```java
@Test
void withdraw_concurrentRequests_balanceNeverGoesNegative() throws InterruptedException {
    // Arrange: account with balance 500,000
    String accountId = createAccountWithBalance("500000.00");
    int threadCount = 10;
    BigDecimal withdrawAmount = new BigDecimal("100000.00");  // Total: 1,000,000 > balance

    ExecutorService executor = Executors.newFixedThreadPool(threadCount);
    AtomicInteger successCount = new AtomicInteger(0);
    AtomicInteger failCount = new AtomicInteger(0);
    CountDownLatch latch = new CountDownLatch(threadCount);

    // Act: fire all withdrawals simultaneously
    for (int i = 0; i < threadCount; i++) {
        executor.submit(() -> {
            try {
                testRestTemplate.postForEntity(
                    "/api/v1/accounts/" + accountId + "/withdraw",
                    Map.of("amount", "100000.00"), Object.class);
                successCount.incrementAndGet();
            } catch (Exception e) {
                failCount.incrementAndGet();
            } finally {
                latch.countDown();
            }
        });
    }
    latch.await(10, TimeUnit.SECONDS);

    // Assert
    BigDecimal finalBalance = getAccountBalance(accountId);
    assertThat(finalBalance).isGreaterThanOrEqualTo(BigDecimal.ZERO);
    assertThat(successCount.get()).isEqualTo(5);  // Only 5 of 10 can succeed
    assertThat(finalBalance).isEqualByComparingTo("0.00");
}
```

**Expected:** Final balance = `0.00`. Never negative. Exactly 5 success + 5 failure responses.

---

### 6.2 TC-201 — Concurrent Transfers: No Lost Update

**Scenario:** Two threads simultaneously transfer FROM the same account to two different receivers. Total transfer = exactly the available balance.

```java
@Test
void transfer_concurrentFromSameAccount_noLostUpdate() throws InterruptedException {
    // Arrange: sender with 1,000,000; two receivers
    String senderId = createAccountWithBalance("1000000.00");
    String receiver1 = createAccountWithBalance("0.00");
    String receiver2 = createAccountWithBalance("0.00");

    CountDownLatch ready = new CountDownLatch(2);
    CountDownLatch start = new CountDownLatch(1);

    Runnable transfer1 = () -> {
        ready.countDown();
        awaitUninterruptibly(start);
        doTransfer(senderId, receiver1, "500000.00", "key-t1");
    };
    Runnable transfer2 = () -> {
        ready.countDown();
        awaitUninterruptibly(start);
        doTransfer(senderId, receiver2, "500000.00", "key-t2");
    };

    new Thread(transfer1).start();
    new Thread(transfer2).start();
    ready.await();
    start.countDown();  // Release both threads simultaneously

    Thread.sleep(2000);

    // Assert: total money conserved
    BigDecimal senderFinal   = getAccountBalance(senderId);
    BigDecimal receiver1Final = getAccountBalance(receiver1);
    BigDecimal receiver2Final = getAccountBalance(receiver2);

    BigDecimal totalMoney = senderFinal.add(receiver1Final).add(receiver2Final);
    assertThat(totalMoney).isEqualByComparingTo("1000000.00");  // Money conserved
    assertThat(senderFinal).isGreaterThanOrEqualTo(BigDecimal.ZERO);
}
```

**Expected:** Total money across all accounts = `1,000,000.00` (conservation law). No negative balance.

---

### 6.3 TC-202 — Idempotency Under Concurrency: No Double Charge

**Scenario:** Same transfer request sent 5 times simultaneously with the same idempotency key.

```java
@Test
void transfer_sameIdempotencyKey_concurrentRequests_noDoubleCharge()
        throws InterruptedException {
    String senderId = createAccountWithBalance("1000000.00");
    String receiverId = createAccountWithBalance("0.00");
    String idempotencyKey = UUID.randomUUID().toString();

    int threadCount = 5;
    ExecutorService executor = Executors.newFixedThreadPool(threadCount);
    CountDownLatch latch = new CountDownLatch(threadCount);
    List<Integer> statusCodes = Collections.synchronizedList(new ArrayList<>());

    for (int i = 0; i < threadCount; i++) {
        executor.submit(() -> {
            int status = doTransferGetStatus(senderId, receiverId, "100000.00", idempotencyKey);
            statusCodes.add(status);
            latch.countDown();
        });
    }
    latch.await(10, TimeUnit.SECONDS);

    // Assert: only one transfer happened
    BigDecimal senderFinal = getAccountBalance(senderId);
    assertThat(senderFinal).isEqualByComparingTo("900000.00");  // Deducted exactly once

    BigDecimal receiverFinal = getAccountBalance(receiverId);
    assertThat(receiverFinal).isEqualByComparingTo("100000.00");  // Credited exactly once

    // All 5 calls returned either 201 (first) or 200 (replay)
    assertThat(statusCodes).allMatch(s -> s == 200 || s == 201);
}
```

**Expected:** Sender debited exactly `100,000` regardless of 5 simultaneous requests.

---

## 7. Security Tests

| TC ID  | Test Case                                                     | Expected | Assertion                                              |
|--------|---------------------------------------------------------------|----------|--------------------------------------------------------|
| TC-300 | Access protected endpoint without token                       | 401      | `UNAUTHORIZED` — no resource data leaked              |
| TC-301 | Access protected endpoint with expired token                  | 401      | `UNAUTHORIZED`                                         |
| TC-302 | Access protected endpoint with malformed token                | 401      | `UNAUTHORIZED`                                         |
| TC-303 | Access another user's account                                 | 403      | `FORBIDDEN`                                            |
| TC-304 | Deposit to another user's account                             | 403      | `FORBIDDEN`                                            |
| TC-305 | Transfer from another user's account                          | 403      | `FORBIDDEN`                                            |
| TC-306 | View transaction history of another user's account            | 403      | `FORBIDDEN`                                            |
| TC-307 | Register endpoint is accessible without token                 | 201      | Public endpoint works without auth                     |
| TC-308 | Login endpoint is accessible without token                    | 200/401  | Public endpoint; returns token on success              |
| TC-309 | Health endpoint is accessible without token                   | 200      | Public endpoint; no auth needed                        |
| TC-310 | API response never contains `password` field                  | Any      | Parse all response bodies; assert no `password` key    |
| TC-311 | SQL injection attempt in `email` field on register            | 400      | Treated as invalid input; no DB error surfaced          |
| TC-312 | Token signed with rotated (old) secret returns 401            | 401      | `UNAUTHORIZED` — verifies secret rotation handling      |

T1.3.6 automated coverage maps JWT provider behavior to `JwtProviderTest`: token issue/parse roundtrip with `sub`, `role`, `iat`, and `exp`; invalid signature rejection; and expired-token rejection.

---

## 8. Test Coverage Gates

JaCoCo is configured in `pom.xml` to enforce minimum coverage as a CI gate. Build fails if any threshold is breached.

```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.11</version>
    <executions>
        <execution>
            <id>check</id>
            <goals><goal>check</goal></goals>
            <configuration>
                <rules>
                    <rule>
                        <element>PACKAGE</element>
                        <includes>
                            <include>com.minibank.*.service.*</include>
                        </includes>
                        <limits>
                            <limit>
                                <counter>INSTRUCTION</counter>
                                <value>COVEREDRATIO</value>
                                <minimum>0.80</minimum>
                            </limit>
                            <limit>
                                <counter>BRANCH</counter>
                                <value>COVEREDRATIO</value>
                                <minimum>0.75</minimum>
                            </limit>
                        </limits>
                    </rule>
                </rules>
            </configuration>
        </execution>
    </executions>
</plugin>
```

### Coverage Targets by Package

| Package                          | Instruction Coverage | Branch Coverage |
|----------------------------------|----------------------|-----------------|
| `*.service.*` (business logic)   | ≥ 80%                | ≥ 75%           |
| `*.controller.*` (API layer)     | ≥ 70% (via integration tests) | ≥ 65% |
| `*.repository.*` (JPA)          | Not gated (Spring-managed) | —          |
| `*.config.*` (infrastructure)    | Not gated             | —               |

---

## 9. Test Data Strategy

### 9.1 Builder / Factory Pattern

All test data is created via builder methods, not raw constructors, to make tests resilient to entity field changes.

> **Implementation note:** If Lombok is not used, replace builder methods with either Java Records (for DTOs) or factory methods (for JPA entities). The builder pattern shown below assumes Lombok `@Builder`; adapt to your chosen construction style.

```java
// TestDataFactory.java (shared across all test classes)
public class TestDataFactory {

    public static User buildUser(String email) {
        return User.builder()
            .id(UUID.randomUUID())
            .email(email)
            .passwordHash(BCrypt.hashpw("Test@1234", BCrypt.gensalt()))
            .fullName("Test User")
            .status(UserStatus.ACTIVE)
            .createdAt(Instant.now())
            .build();
    }

    public static Account buildAccount(String userId, BigDecimal balance) {
        return Account.builder()
            .id(UUID.randomUUID())
            .userId(UUID.fromString(userId))
            .accountNumber("ACC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
            .balance(balance)
            .currency("VND")
            .status(AccountStatus.ACTIVE)
            .createdAt(Instant.now())
            .build();
    }
}
```

### 9.2 Test Isolation

- Unit tests: all state is in-memory; no shared mutable state between tests
- Integration tests: each test method is `@Transactional` — rolls back after completion
- Concurrency tests: explicitly clean up test accounts after each test via `@AfterEach`

### 9.3 Sensitive Data

- Test passwords: `Test@1234` (meets validation rules; clearly fake)
- Test emails: `{uuid}@test.minibank.local` (never real addresses)
- JWT secrets in tests: `test-secret-key-at-least-256-bits-long-for-hs256-algorithm` (hardcoded in test config only)

---

## 10. Defect Classification

| Severity    | Definition                                                                       | Example                                          | SLA to Fix |
|-------------|----------------------------------------------------------------------------------|--------------------------------------------------|------------|
| **S1 — Critical** | Money is created or destroyed; balance incorrect after committed transaction | Transfer succeeds but sender not debited         | Immediate  |
| **S2 — High**     | Security boundary violated; data of another user exposed                   | 200 returned when accessing another user's data  | Same day   |
| **S3 — Medium**   | Incorrect error code or status; idempotency broken; test gate missed       | `INSUFFICIENT_BALANCE` returned as 400 not 422  | Next commit |
| **S4 — Low**      | Minor formatting, non-functional, cosmetic                                  | Timestamp format inconsistent across responses  | Next sprint |

### S1 Invariants — These Must Always Be True

These are the absolute invariants the system must never violate. If any of these fail, it is an S1 defect:

1. **Money conservation:** `sum(all account balances)` before transfer == `sum(all account balances)` after transfer
2. **No negative balance:** No account's balance ever goes below `0.00`
3. **Idempotency:** Submitting the same transfer twice with the same key never results in two debits
4. **Atomicity:** A transfer either appears in both sender and receiver history, or neither

---

*Test Plan v1.0 — Mini Digital Banking Platform — GoTymeX Internship Portfolio*
