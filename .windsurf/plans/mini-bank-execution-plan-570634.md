# Mini Bank Backend Execution Plan

This plan restores the full sequential backend roadmap for the Mini Digital Banking Platform across Phase 1 modular monolith, Phase 2 microservices with Kafka, and Phase 3 cloud hardening.

---

## Plan Conventions

| Field | Meaning |
|---|---|
| **T{phase}.{milestone}.{task}** | Task ID — execute in order, one commit per task |
| **Files** | Files created or modified relative to repo root |
| **Done when** | Objective acceptance criterion that can be verified |
| **Tests** | Unit, integration, security, or UAT checks added with the task |
| **Gate** | End-of-milestone smoke/UAT checklist before moving on |

**Per-task hygiene:**

- **Atomic commits:** One task equals one focused commit. Suggested format: `[T1.3.4] add JWT issuance to AuthService`.
- **Green local tests:** Run the narrowest relevant Maven test first, then `mvn verify` before each milestone gate.
- **Money safety:** Never use `float` or `double` for monetary values. Use `BigDecimal` across entities, DTOs, commands, and calculations.
- **Dependency style:** Constructor injection only. No field `@Autowired`.
- **Architecture boundary:** Keep the package/module dependency direction: `controller -> application -> domain`, `infrastructure -> domain`, `start -> all`.
- **Database migrations:** Use Flyway scripts named `V{version}__{description}.sql`; no manual DDL and no Hibernate `ddl-auto=update`.
- **Validation:** Every request body in controllers must use `@Valid` with Jakarta validation annotations.
- **Ownership:** Every protected account/transaction endpoint must prove the authenticated user owns the resource.

**Backend module map:** `domain` · `infrastructure` · `application` · `controller` · `start`

---

## Reference Map — Critical Patterns Only

Three reference repos live under `reference/`. Read only the cited files before implementing the matching tasks. Do not blind-copy; apply the listed divergences.

### R1 — `reference/spring-account-transfer/`

**Use for:** concurrent-transfer testing patterns, basic transactional transfer shape, and JPA update examples.

| File | Teaches |
|---|---|
| `src/main/java/com/vladmihalcea/spring/transfer/service/TransferService.java` | Minimum viable `@Transactional` transfer shape: read balance, verify sufficiency, paired debit/credit updates. |
| `src/main/java/com/vladmihalcea/spring/transfer/service/OptimisticLockingTransferService.java` | Anti-pattern for our project: Java-side balance mutation without deterministic lock ordering can expose lost updates/deadlocks. |
| `src/main/java/com/vladmihalcea/spring/transfer/repository/AccountRepository.java` | `@Query` + `@Modifying` update pattern for atomic arithmetic; useful context, but not our primary locking strategy. |
| `src/test/java/com/vladmihalcea/spring/transfer/service/TransferServiceTest.java` | `CountDownLatch`, `ExecutorService`, and parallel-transfer test structure. |

**Divergence:** This repo uses `long cents`; Mini Bank must use `BigDecimal`. It does not implement our required idempotency log, immutable transaction ledger rows, ownership checks, or deterministic two-account pessimistic lock ordering.

### R2 — `reference/Money-Transfer-Service-API/`

**Use for:** Spring Security 6, JWT filter chain, jjwt usage, and global exception-handler mapping style.

| File | Teaches |
|---|---|
| `src/main/java/com/banquemisr/moneytransactionservice/config/SecurityConfiguration.java` | `SecurityFilterChain`: CSRF disabled, stateless session, route permit-list, JWT filter before `UsernamePasswordAuthenticationFilter`. |
| `src/main/java/com/banquemisr/moneytransactionservice/service/security/AuthTokenFilter.java` | `OncePerRequestFilter` extracting `Bearer ` tokens and populating `SecurityContextHolder`. |
| `src/main/java/com/banquemisr/moneytransactionservice/utils/JwtUtils.java` | jjwt 0.11+ token build/parse/validate flow with HS256 and Base64 secret. |
| `src/main/java/com/banquemisr/moneytransactionservice/exception/MoneyTransferServiceExceptionHandler.java` | Per-exception `@ExceptionHandler` mapping pattern. |

**Divergence:** This repo uses Lombok and simpler error bodies. Mini Bank should use explicit constructors, standardized `ApiError` envelopes, `correlationId`, and the documented status codes, including `422 INSUFFICIENT_BALANCE`.

### R3 — `reference/microservice-fintech/`

**Use for:** Kafka/Zookeeper compose, `KafkaTemplate` producer, and `@KafkaListener` consumer shape.

| File | Teaches |
|---|---|
| `docker-compose.yml` | Local Kafka + Zookeeper service wiring with Confluent images and advertised listeners. |
| `payment-simulator-service/src/main/java/com/walletra/payment_simulator_service/kafka/PaymentEventPublisher.java` | Constructor-injected `KafkaTemplate<String, Object>` and `kafkaTemplate.send(topic, key, payload)`. |
| `ledger-service/src/main/java/com/walletra/ledger_service/kafka/TransactionConsumer.java` | Typed Kafka consumer using `@KafkaListener(topics = ..., groupId = ...)`. |

**Divergence:** This repo uses `Double` for amounts. Mini Bank must use `BigDecimal`. Kafka publish failure must never roll back a successful transfer; add try/catch or outbox behavior.

---

# Phase 1 — Modular Monolith MVP

**Goal:** Deliver one deployable Spring Boot JAR with auth, accounts, deposit, withdraw, transfer, transaction history, idempotency, structured logging, and full test coverage for P0 requirements.

---

## M1.0 — Backend Project Bootstrap

- [x] **T1.0.1 — Initialize Maven parent POM**
  - **Files:** `app/backend/pom.xml`, `.gitignore`, `.editorconfig`
  - **Done when:** Java 17, Spring Boot 3.x dependency management, and module declarations are present.
  - **Tests:** `mvn -q -N validate` passes.

- [x] **T1.0.2 — Scaffold child modules**
  - **Files:** `domain/pom.xml`, `infrastructure/pom.xml`, `application/pom.xml`, `controller/pom.xml`, `start/pom.xml`
  - **Done when:** Maven can resolve all child modules.
  - **Tests:** `mvn -q install -DskipTests` passes.

- [x] **T1.0.3 — Wire module dependency direction**
  - **Files:** all backend module POMs
  - **Done when:** `controller` depends on `application`, `application` depends on `domain`, `infrastructure` depends on `domain`, and `start` depends on all runtime modules.
  - **Tests:** `mvn dependency:tree` shows no circular dependency.

- [x] **T1.0.4 — Add Spring Boot entry point**
  - **Files:** `start/src/main/java/com/minibank/start/MinibankApplication.java`, `start/src/main/resources/application.yml`
  - **Done when:** App starts locally on port `8080`.
  - **Tests:** `ContextLoadsTest` with `@SpringBootTest`.

- [x] **T1.0.5 — Add baseline quality plugins**
  - **Files:** parent POM
  - **Done when:** Surefire, Failsafe, JaCoCo, and compiler plugin for Java 17 are configured.
  - **Tests:** `mvn verify` produces reports.

**Gate M1.0:** `mvn clean verify` passes and `GET /actuator/health` returns `200` when the app is running.

---

## M1.1 — Database and Migration Foundation

- [x] **T1.1.1 — Add PostgreSQL and Flyway dependencies**
  - **Files:** `infrastructure/pom.xml`, `start/pom.xml`
  - **Done when:** PostgreSQL driver and Flyway resolve in Maven.
  - **Tests:** App starts with Flyway enabled.

- [x] **T1.1.2 — Add local PostgreSQL compose setup**
  - **Files:** `app/backend/docker-compose.yml`, `start/src/main/resources/application-dev.yml`
  - **Done when:** PostgreSQL 15 starts locally and app connects with the `dev` profile.
  - **Tests:** Manual `docker compose up -d postgres` + app startup.

- [x] **T1.1.3 — Create `users` migration**
  - **Files:** `infrastructure/src/main/resources/db/migration/V1__create_users.sql`
  - **Done when:** `users` table has UUID PK, email unique index, password hash, full name, status, and timestamps.
  - **Tests:** Migration smoke test verifies table and unique email constraint.

- [x] **T1.1.4 — Create `accounts` migration**
  - **Files:** `V2__create_accounts.sql`
  - **Done when:** `accounts` has UUID PK, `user_id`, `account_number`, `balance DECIMAL(19,4)`, currency, status, and timestamps.
  - **Tests:** Migration smoke test verifies balance column type and unique account number.

- [x] **T1.1.5 — Create `transactions` migration**
  - **Files:** `V3__create_transactions.sql`
  - **Done when:** `transactions` has immutable ledger columns: type, amount, balance before/after, counterpart account, idempotency key, and created timestamp.
  - **Tests:** Migration smoke test verifies indexes for account history.

- [x] **T1.1.6 — Create `idempotency_log` migration**
  - **Files:** `V4__create_idempotency_log.sql`
  - **Done when:** table stores key, user, operation, response payload, transaction reference, and created timestamp.
  - **Tests:** Migration smoke test verifies primary key uniqueness.

- [x] **T1.1.7 — Add Testcontainers PostgreSQL base test**
  - **Files:** `infrastructure/src/test/java/.../AbstractPostgresIT.java`, `start/src/test/resources/application-test.yml`
  - **Done when:** Integration tests can boot PostgreSQL 15 in Docker.
  - **Tests:** `MigrationSmokeIT` asserts all tables exist.

**Gate M1.1:** `mvn verify` runs migrations against Testcontainers and passes.

---

## M1.2 — Cross-Cutting API Foundation

- [x] **T1.2.1 — Add standard API response envelopes**
  - **Files:** `controller/src/main/java/com/minibank/controller/shared/api/ApiResponse.java`, `ApiError.java`, `ApiMeta.java`
  - **Done when:** Success and error payloads match the API contract shape.
  - **Tests:** JSON serialization tests.

- [x] **T1.2.2 — Add error-code catalog**
  - **Files:** `domain/src/main/java/com/minibank/domain/shared/error/ErrorCode.java`
  - **Done when:** All API contract error codes are represented.
  - **Tests:** Enum coverage test for expected codes.

- [x] **T1.2.3 — Add domain exception hierarchy**
  - **Files:** `DomainException`, `ValidationException`, `BusinessRuleException`, `NotFoundException`, `ForbiddenException`, `ConflictException`
  - **Done when:** Exceptions carry `ErrorCode`, message, and optional details.
  - **Tests:** Unit tests for status/error-code mapping helper.

- [x] **T1.2.4 — Add `GlobalExceptionHandler`**
  - **Files:** `controller/src/main/java/com/minibank/controller/shared/exception/GlobalExceptionHandler.java`
  - **Done when:** Validation errors, domain exceptions, security errors, and fallback 500 errors return standard `ApiError` envelopes.
  - **Tests:** `@WebMvcTest` for 400, 401, 403, 404, 409, 422, and 500 mapping.
  - **Reference:** R2 `MoneyTransferServiceExceptionHandler.java`; copy the per-exception mapping style, but return Mini Bank `ApiError` with `timestamp`, `errorCode`, `path`, and `correlationId`.

- [x] **T1.2.5 — Add `CorrelationIdFilter`**
  - **Files:** `controller/src/main/java/com/minibank/controller/shared/web/CorrelationIdFilter.java`
  - **Done when:** Incoming `X-Correlation-Id` is reused or generated and echoed in responses.
  - **Tests:** MockMvc test asserts response header exists.

- [x] **T1.2.6 — Add structured request logging**
  - **Files:** `RequestLoggingFilter.java`, `start/src/main/resources/logback-spring.xml`
  - **Done when:** Every request logs method, path, status, duration, userId when available, and correlationId.
  - **Tests:** Output capture test for log fields.

- [x] **T1.2.7 — Add money validation utility**
  - **Files:** `domain/.../shared/money/Money.java`, `controller/.../shared/validation/MoneyAmount.java`
  - **Done when:** Amounts must be positive and have max two decimal places at API boundary.
  - **Tests:** Validator tests for zero, negative, too many decimals, and valid amount.

**Gate M1.2:** Invalid request returns a standard error envelope with `X-Correlation-Id`, and logs contain the same correlation ID.

---

## M1.3 — User, Auth, JWT, and Security

- [x] **T1.3.1 — Add `User` domain model**
  - **Files:** `domain/src/main/java/com/minibank/domain/user/User.java`, `UserStatus.java`, `Role.java`
  - **Done when:** User captures UUID, email, password hash, full name, status, role, timestamps.
  - **Tests:** Domain invariant tests.

- [x] **T1.3.2 — Add user persistence adapter**
  - **Files:** `UserRepository` port, `UserEntity`, `UserJpaRepository`, `UserRepositoryAdapter`
  - **Done when:** Application can save and query users by ID/email through a port.
  - **Tests:** `@DataJpaTest` for save/find/duplicate email.

- [x] **T1.3.3 — Add password encoder config**
  - **Files:** `SecurityConfig.java`
  - **Done when:** BCrypt encoder cost is at least 10.
  - **Tests:** Unit test verifies raw password matches encoded password and raw value is not persisted.

- [x] **T1.3.4 — Add registration use case**
  - **Files:** `AuthService`, `AuthServiceImpl`, `RegisterUserCommand`, `UserResponse`
  - **Done when:** Unique email creates user with hashed password; duplicate email throws conflict.
  - **Tests:** Mockito service tests for success and duplicate.

- [x] **T1.3.5 — Add `POST /api/v1/auth/register`**
  - **Files:** `AuthController`, `RegisterUserRequest`
  - **Done when:** Valid request returns 201; invalid body returns 400; duplicate returns 409.
  - **Tests:** `@WebMvcTest` controller tests.

- [x] **T1.3.6 — Add JWT provider**
  - **Files:** `JwtProvider.java`, `application.yml` JWT config
  - **Done when:** Issued token includes `sub=userId`, `role`, `iat`, and `exp`; expiry is 3600 seconds.
  - **Tests:** Roundtrip parse, invalid signature, and expired-token tests.
  - **Reference:** R2 `JwtUtils.java`; copy jjwt builder/parser/key style, but use UUID userId in `sub` and no Lombok.

- [x] **T1.3.7 — Add login use case and endpoint**
  - **Files:** `LoginRequest`, `TokenResponse`, `AuthService.login`, `AuthController.login`
  - **Done when:** Valid credentials return token; wrong password and unknown email both return 401 without user enumeration.
  - **Tests:** Service and controller tests for success, invalid credentials, malformed request.

- [x] **T1.3.8 — Add JWT auth filter and security chain**
  - **Files:** `JwtAuthFilter.java`, `AuthenticationEntryPoint`, `SecurityConfig.java`
  - **Done when:** `/auth/register`, `/auth/login`, and `/actuator/health` are public; all other routes require JWT.
  - **Tests:** Security integration tests for no token, valid token, expired token, and malformed token.
  - **Reference:** R2 `AuthTokenFilter.java` and `SecurityConfiguration.java`; copy `OncePerRequestFilter` and `SecurityFilterChain` structure, but route failures through Mini Bank `ApiError`.

- [x] **T1.3.9 — Add `GET /api/v1/users/me`**
  - **Files:** `UserController`, `UserService.getProfile`
  - **Done when:** Authenticated user can fetch only their profile.
  - **Tests:** 200 with token, 401 without token, no password fields in response.

**Gate M1.3:** Postman/curl flow: register → duplicate register returns 409 → login returns JWT → `/users/me` without token returns 401 → `/users/me` with token returns profile.

---

## M1.4 — Account Module

- [x] **T1.4.1 — Add `Account` domain model**
  - **Files:** `Account.java`, `AccountStatus.java`, `CurrencyCode.java`
  - **Done when:** Account has UUID, owner userId, account number, `BigDecimal` balance, currency, ACTIVE default status, timestamps.
  - **Tests:** Domain tests for default state and active check.

- [x] **T1.4.2 — Add account number generator**
  - **Files:** `AccountNumberGenerator.java`
  - **Done when:** Generated number is unique-shaped and non-guessable, e.g. `ACC-{UUID_FRAGMENT}`.
  - **Tests:** Format and uniqueness sample test.

- [x] **T1.4.3 — Add account persistence adapter**
  - **Files:** `AccountRepository` port, `AccountEntity`, `AccountJpaRepository`, `AccountRepositoryAdapter`
  - **Done when:** Can save, find by ID, find by userId, and enforce unique account numbers.
  - **Tests:** `@DataJpaTest` for save/list/unique constraint.

- [x] **T1.4.4 — Add create-account use case**
  - **Files:** `AccountService`, `AccountServiceImpl`, `CreateAccountCommand`, `AccountResponse`
  - **Done when:** Authenticated user can create account with balance `0.0000` and status `ACTIVE`.
  - **Tests:** Service tests for default VND and explicit currency.

- [x] **T1.4.5 — Add `POST /api/v1/accounts`**
  - **Files:** `AccountController`, `CreateAccountRequest`
  - **Done when:** Returns 201 with account ID, account number, balance, currency, and status.
  - **Tests:** `@WebMvcTest` for 201/400/401.

- [x] **T1.4.6 — Add `GET /api/v1/accounts`**
  - **Files:** `AccountService.listAccounts`, controller method
  - **Done when:** Returns only accounts owned by caller.
  - **Tests:** Integration test with two users proving isolation.

- [x] **T1.4.7 — Add `GET /api/v1/accounts/{id}`**
  - **Files:** Account controller/service updates
  - **Done when:** Owner receives 200; non-owner receives 403; missing account receives 404.
  - **Tests:** Controller/integration tests for all statuses.

**Gate M1.4:** Register/login → create two accounts → list accounts → second user cannot access first user's account.

---

## M1.5 — Deposit and Withdraw

- [x] **T1.5.1 — Add transaction domain model**
  - **Files:** `Transaction.java`, `TransactionType.java`
  - **Done when:** Transaction supports DEPOSIT, WITHDRAW, TRANSFER_DEBIT, TRANSFER_CREDIT and immutable balance snapshots.
  - **Tests:** Domain creation tests.

- [x] **T1.5.2 — Add transaction persistence adapter**
  - **Files:** `TransactionRepository` port, `TransactionEntity`, `TransactionJpaRepository`, `TransactionRepositoryAdapter`
  - **Done when:** Transaction rows can be appended and queried by account.
  - **Tests:** `@DataJpaTest` insert and paginated query.

- [x] **T1.5.3 — Add pessimistic lock query for accounts**
  - **Files:** `AccountJpaRepository`, `AccountRepository`, adapter method `findByIdForUpdate`
  - **Done when:** Account lookup for balance mutation uses `@Lock(LockModeType.PESSIMISTIC_WRITE)`.
  - **Tests:** Integration test verifies concurrent mutations serialize and SQL includes row locking where observable.
  - **Reference:** R1 `AccountRepository.java`; read `@Modifying` arithmetic pattern for context, but implement Mini Bank's `@Lock(PESSIMISTIC_WRITE)` strategy.

- [x] **T1.5.4 — Add deposit use case**
  - **Files:** `TransactionService.deposit`, `DepositCommand`, `TransactionResponse`
  - **Done when:** Owner deposits positive amount into ACTIVE account, balance increases, and ledger row records before/after balances.
  - **Tests:** Service tests for success, non-owner, inactive account, invalid amount.

- [x] **T1.5.5 — Add deposit endpoint**
  - **Files:** `TransactionController`, `DepositRequest`
  - **Done when:** `POST /api/v1/accounts/{id}/deposit` returns updated balance and transaction ID.
  - **Tests:** WebMvc tests for 200/400/401/403/404/422.

- [x] **T1.5.6 — Add withdraw use case**
  - **Files:** `TransactionService.withdraw`, `WithdrawCommand`
  - **Done when:** Owner withdraws only if balance is sufficient and account is ACTIVE.
  - **Tests:** Service tests for success, insufficient balance, non-owner, inactive account.

- [x] **T1.5.7 — Add withdraw endpoint**
  - **Files:** `WithdrawRequest`, controller method
  - **Done when:** `POST /api/v1/accounts/{id}/withdraw` returns updated balance; insufficient funds returns 422.
  - **Tests:** WebMvc tests for expected statuses.

- [x] **T1.5.8 — Add concurrent withdraw integration test**
  - **Files:** `TransactionConcurrencyIT.java`
  - **Done when:** Concurrent withdrawals never make the balance negative and success count reconciles with final balance.
  - **Tests:** Run test repeatedly with `ExecutorService` and shared start latch.
  - **Reference:** R1 `TransferServiceTest.java::testParallelExecutionUsingExecutorService`; copy concurrency skeleton, but assert exact `BigDecimal` balance reconciliation.

**Gate M1.5:** Deposit 1000 → withdraw 600 → balance 400 → withdraw 500 returns `422 INSUFFICIENT_BALANCE` → balance remains 400.

---

## M1.6 — Transfer Critical Path

- [x] **T1.6.1 — Add idempotency domain and persistence**
  - **Files:** `IdempotencyLog.java`, `IdempotencyLogEntity`, repository port/adapter
  - **Done when:** Unique idempotency keys can store replayable response payloads for at least 24h.
  - **Tests:** Repository tests for save/find/duplicate key.

- [x] **T1.6.2 — Add `IdempotencyService`**
  - **Files:** `IdempotencyService.java`, `IdempotencyServiceImpl.java`
  - **Done when:** First request proceeds; duplicate key returns stored response; expired key can be treated as new.
  - **Tests:** Unit tests for first-time, replay, and expired cases.

- [x] **T1.6.3 — Add transfer command/response types**
  - **Files:** `TransferCommand`, `TransferResponse`, `TransferRequest`
  - **Done when:** Transfer input validates fromAccount, toAccount, amount, and idempotency key.
  - **Tests:** DTO validation tests.

- [x] **T1.6.4 — Add transfer service implementation**
  - **Files:** `TransferService`, `TransferServiceImpl`
  - **Done when:** Transfer validates no self-transfer, checks idempotency, locks both accounts in deterministic UUID order, verifies ownership of sender, checks both accounts ACTIVE, debits sender, credits receiver, writes debit/credit ledger rows, stores idempotency response, and emits event after commit.
  - **Tests:** Unit tests for happy path, insufficient balance, self-transfer, inactive account, non-owner, duplicate idempotency key.
  - **Reference:** R1 `TransferService.java` for minimum transactional shape and `OptimisticLockingTransferService.java` as anti-pattern. Diverge by adding deterministic pessimistic locks, `BigDecimal`, immutable transaction rows, and same-transaction idempotency storage.

- [x] **T1.6.5 — Add transfer endpoint**
  - **Files:** `TransferController`, `TransferRequest`
  - **Done when:** `POST /api/v1/transactions/transfer` requires JWT and `X-Idempotency-Key`; returns 201 for first success and 200 replay for duplicate.
  - **Tests:** WebMvc tests for 201, 200 replay, 400 self-transfer, 401, 403, 422 insufficient balance.

- [x] **T1.6.6 — Add idempotency replay integration test**
  - **Files:** `TransferIdempotencyIT.java`
  - **Done when:** Same key and same request returns same transfer ID and debits sender only once.
  - **Tests:** Testcontainers integration test.

- [x] **T1.6.7 — Add reverse-transfer deadlock test**
  - **Files:** `TransferConcurrencyIT.java`
  - **Done when:** A→B and B→A transfers run concurrently without deadlock and total balances reconcile.
  - **Tests:** Repeat 100 iterations using executor/latch.
  - **Reference:** R1 `TransferServiceTest.java`; copy concurrency structure, then add reverse-direction assertions not present in the reference repo.

- [x] **T1.6.8 — Add atomic rollback integration test**
  - **Files:** `TransferAtomicityIT.java`
  - **Done when:** Injected failure during transfer leaves both balances, ledger rows, and idempotency log unchanged.
  - **Tests:** Testcontainers + mocked failing dependency where appropriate.

**Gate M1.6:** A transfers 100 to B successfully; duplicate idempotency key replays same response; self-transfer returns 400; insufficient balance returns 422; concurrent reverse-transfer test passes.

---

## M1.7 — Transaction History

- [x] **T1.7.1 — Add paginated account transaction history**
  - **Files:** `TransactionService.history`, `TransactionController.history`
  - **Done when:** Owner can retrieve paginated ledger rows sorted newest first.
  - **Tests:** Integration test with more than one page of data.

- [x] **T1.7.2 — Add history filters**
  - **Files:** history query criteria and repository adapter
  - **Done when:** Optional filters for type and date range work with pagination.
  - **Tests:** Integration tests for type and date filters.

**Gate M1.7:** After deposit, withdraw, and transfer, history endpoint returns immutable rows with correct before/after balances.

---

## M1.8 — Notification Event Foundation

- [x] **T1.8.1 — Add transfer completed domain event**
  - **Files:** `TransferCompleted.java`
  - **Done when:** Event contains transferId, sender account, receiver account, amount, currency, and completedAt.
  - **Tests:** Event construction test.

- [x] **T1.8.2 — Add event publisher port**
  - **Files:** `EventPublisher.java`, Spring adapter
  - **Done when:** Application service can publish domain events without knowing infrastructure details.
  - **Tests:** Unit test verifies event published after successful transfer.

- [x] **T1.8.3 — Add in-process notification listener**
  - **Files:** `NotificationListener.java`
  - **Done when:** Successful transfer logs notification after DB commit.
  - **Tests:** Output capture integration test.

- [x] **T1.8.4 — Add optional Kafka publisher bean disabled by default**
  - **Files:** `KafkaEventPublisher.java`, conditional config
  - **Done when:** Kafka can be enabled later without breaking Phase 1 when disabled.
  - **Tests:** Unit test ensures Kafka failure is swallowed/logged, not propagated.

**Gate M1.8:** Transfer succeeds and one notification log appears; app works with Kafka disabled.

---

## M1.9 — API Docs and Quality Gates

- [x] **T1.9.1 — Add JaCoCo service-layer coverage gate**
  - **Files:** parent POM
  - **Done when:** Build fails if application/service coverage drops below 80%.
  - **Tests:** `mvn verify` enforces coverage.

- [x] **T1.9.2 — Add static safety checks for monetary types**
  - **Files:** build config or CI script
  - **Done when:** New `float`/`double` usage in production code fails CI.
  - **Tests:** CI/local verify check.

- [x] **T1.9.3 — Add OpenAPI/Springdoc**
  - **Files:** `OpenApiConfig.java`, controller annotations where needed
  - **Done when:** `/api-docs` and Swagger UI expose all endpoints.
  - **Tests:** Integration test verifies `/api-docs` returns 200.

- [x] **T1.9.4 — Add endpoint documentation annotations**
  - **Files:** controllers and DTOs
  - **Done when:** Each endpoint has operation summary, request schema, success response, and error response documentation.
  - **Tests:** Manual Swagger review.

- [x] **T1.9.5 — Add root backend README**
  - **Files:** `app/backend/README.md`
  - **Done when:** Contains setup, run, test, Docker, API docs, and troubleshooting sections.
  - **Tests:** Manual doc review.

- [x] **T1.9.6 — Add Postman collection**
  - **Files:** `docs/postman/MiniBank.postman_collection.json`
  - **Done when:** Collection covers milestone gates from auth through transfer/history.
  - **Tests:** Manual Postman run green.

**Gate M1.9:** `mvn verify` passes with coverage; Swagger lists all endpoints; Postman collection passes locally.

---

## M1.10 — Docker and CI Wrap

- [x] **T1.10.1 — Add backend Dockerfile**
  - **Files:** `app/backend/start/Dockerfile`
  - **Done when:** Multi-stage Docker build creates runnable Java 17 image.
  - **Tests:** `docker build` and container startup.

- [x] **T1.10.2 — Add full local compose stack**
  - **Files:** `app/backend/docker-compose.yml`
  - **Done when:** App and Postgres start together and health check is green.
  - **Tests:** Manual `docker compose up` smoke test.

- [x] **T1.10.3 — Add CI workflow**
  - **Files:** `.github/workflows/ci.yml`
  - **Done when:** PRs run Maven verify and upload reports.
  - **Tests:** Workflow green on branch.

- [x] **T1.10.4 — Add Docker image workflow**
  - **Files:** `.github/workflows/docker.yml`
  - **Done when:** Main branch can build and tag container image.
  - **Tests:** Workflow dry run or first successful run.

- [x] **T1.10.5 — Document branch protection expectations**
  - **Files:** README or docs update
  - **Done when:** `main`, `staging`, and `develop` protection rules are documented.
  - **Tests:** Manual GitHub settings review.

**Phase 1 Final Gate:** Docker compose environment passes full Postman collection; all P0 backend FRs are implemented; CI is green; service-layer coverage is at least 80%.

---

# Phase 1B — Frontend (Bonus: Revolut-Inspired Web App)

**Goal:** Build a production-quality, mobile-first Next.js 16 web app that consumes all Phase 1 backend APIs, following the Revolut-inspired design system defined in `DESIGN.md` and detailed in `docs/UI/FE-01` through `FE-04`.

**Tech stack:** Next.js 16 · React 19 · TypeScript · Tailwind CSS v4 · shadcn/ui · Motion · React Hook Form + Zod · TanStack Query · TanStack Table · Zustand · Recharts

**Frontend conventions (supplement to plan conventions):**

- **File structure:** Follow the App Router layout in `docs/UI/FE-01_UI_Requirements.md` §3.
- **Forms:** React Hook Form + Zod for every form. No custom validation logic in components.
- **Data fetching:** TanStack Query for all server state. Zustand only for auth/client state.
- **Components:** shadcn/ui (New York style) for all UI primitives. No custom low-level components.
- **Amounts:** Always `string` from API. Use `Intl.NumberFormat` for display; integer-cent arithmetic for client-side calculations. Never `parseFloat` for display.
- **Design tokens:** All colors, fonts, radii, and spacing from `DESIGN.md` §2–§5 via Tailwind `@theme` in `globals.css`.

---

## M1B.0 — Frontend Project Bootstrap

- **T1B.0.1 — Initialize Next.js 16 project**
  - **Files:** `app/frontend/` directory with `package.json`, `tsconfig.json`, `next.config.ts`
  - **Done when:** `npx create-next-app@latest` creates project with TypeScript, Tailwind, ESLint, App Router, `src/` dir, and `@/*` import alias.
  - **Tests:** `npm run dev` starts on port 3000.

- **T1B.0.2 — Install core dependencies**
  - **Files:** `package.json`
  - **Done when:** `@tanstack/react-query`, `@tanstack/react-table`, `react-hook-form`, `@hookform/resolvers`, `zod`, `axios`, `next-themes`, `motion`, `recharts`, `zustand`, `sonner`, `lucide-react` are installed.
  - **Tests:** `npm run build` succeeds with no missing deps.

- **T1B.0.3 — Initialize shadcn/ui**
  - **Files:** `components.json`, `src/lib/utils.ts`, `src/components/ui/`
  - **Done when:** `npx shadcn@latest init` completes with New York style + CSS variables.
  - **Tests:** Import from `@/components/ui/button` resolves.

- **T1B.0.4 — Install shadcn/ui components**
  - **Files:** `src/components/ui/*.tsx`
  - **Done when:** button, card, input, label, form, select, sheet, dialog, alert, badge, skeleton, separator, sonner, avatar, dropdown-menu, table, pagination are added.
  - **Tests:** All imports resolve; `npm run build` passes.

- **T1B.0.5 — Add environment config**
  - **Files:** `.env.local`, `.env.example`
  - **Done when:** `NEXT_PUBLIC_API_BASE_URL=http://localhost:8080/api/v1` is configured.
  - **Tests:** Environment variable accessible at runtime.

**Gate M1B.0:** `npm run dev` renders a blank Next.js page; all shadcn/ui components importable; build passes.

---

## M1B.1 — Design System & Global Tokens

- **T1B.1.1 — Configure Tailwind v4 @theme tokens**
  - **Files:** `src/app/globals.css`
  - **Done when:** All `--color-rui-*` tokens, `--font-display/body/mono`, `--radius-*` from `DESIGN.md` §2–§5 are defined in `@theme {}`. shadcn/ui CSS variable overrides (`:root`, `.dark`) match `docs/UI/FE-02_Design_System.md` §2.1.
  - **Tests:** Tailwind classes `bg-rui-dark`, `text-rui-teal`, `font-display`, `rounded-pill` resolve.

- **T1B.1.2 — Configure fonts (Aeonik Pro fallback + Inter + JetBrains Mono)**
  - **Files:** `src/app/layout.tsx`
  - **Done when:** Display font (Plus Jakarta Sans as Aeonik Pro fallback), Inter, and JetBrains Mono loaded via `next/font/google` with CSS variables. Body uses `font-body`.
  - **Tests:** Headings render in display font; body in Inter; amounts in mono.
  - **Note:** Aeonik Pro is commercial — use Plus Jakarta Sans (weight 500, geometric grotesque) as open-source substitute unless user provides Aeonik Pro files.

- **T1B.1.3 — Add Revolut utility CSS classes**
  - **Files:** `src/app/globals.css`
  - **Done when:** `.display-mega`, `.display-hero`, `.heading-section`, `.amount` utility classes match `DESIGN.md` §3 typography hierarchy.
  - **Tests:** Visual check that typography classes render correctly.

- **T1B.1.4 — Override shadcn/ui Button with Revolut pill system**
  - **Files:** `src/components/ui/button.tsx`
  - **Done when:** Default variant uses `#191c1f` bg, `9999px` radius, `14px 32px` padding. Secondary, outline, ghost, destructive variants match `DESIGN.md` §4 and `docs/UI/FE-02` §6.
  - **Tests:** All 5 button variants render with pill shape and correct colors.

- **T1B.1.5 — Add dark mode support**
  - **Files:** `src/components/providers.tsx`, `src/app/layout.tsx`
  - **Done when:** `next-themes` ThemeProvider wraps app; `.dark` CSS variables from `FE-02` §10 apply. Toggle works.
  - **Tests:** Switching theme updates background/text colors.

- **T1B.1.6 — Add Motion animation tokens**
  - **Files:** `src/lib/animations.ts`
  - **Done when:** `fadeUp`, `stagger`, `spring` animation presets match `docs/UI/FE-02` §8.1.
  - **Tests:** Import and type-check passes.

**Gate M1B.1:** App renders with Revolut color palette, pill buttons, correct fonts, and dark mode toggle. No shadows anywhere.

---

## M1B.2 — Auth Infrastructure & Screens

- **T1B.2.1 — Add Zustand auth store**
  - **Files:** `src/store/auth.store.ts`
  - **Done when:** Store manages `token`, `user`, `isAuth`, `login()`, `logout()` per `docs/UI/FE-04` §2.2. Token stored in memory + httpOnly cookie.
  - **Tests:** Unit tests for login/logout state transitions.

- **T1B.2.2 — Add Axios API client with interceptors**
  - **Files:** `src/api/client.ts`
  - **Done when:** Base URL from env; request interceptor attaches JWT + `X-Correlation-Id`; response interceptor handles 401 → logout + redirect per `FE-04` §2.3.
  - **Tests:** Interceptor unit tests.

- **T1B.2.3 — Add auth API module**
  - **Files:** `src/api/auth.api.ts`
  - **Done when:** `register()` and `login()` call correct endpoints with typed responses.
  - **Tests:** Type-check passes.

- **T1B.2.4 — Add Next.js auth middleware**
  - **Files:** `src/middleware.ts`
  - **Done when:** `/login`, `/register` are public; all other routes require `auth-token` cookie; authenticated users redirected away from public routes per `FE-04` §2.4.
  - **Tests:** Manual middleware behavior verification.

- **T1B.2.5 — Add Zod auth schemas**
  - **Files:** `src/lib/schemas/auth.schema.ts`
  - **Done when:** `loginSchema` and `registerSchema` match `docs/UI/FE-03` SCR-01/SCR-02 specs including password strength rules and confirmPassword refinement.
  - **Tests:** Schema validation unit tests for valid/invalid inputs.

- **T1B.2.6 — Build Login page (SCR-01)**
  - **Files:** `src/app/(public)/login/page.tsx`
  - **Done when:** Layout matches `FE-03` SCR-01 wireframe. React Hook Form + Zod. shadcn/ui Input, Button, Alert. States: initial (auto-focus email), typing (button enabled when valid), submitting (spinner), 401 error (Alert destructive), success (redirect to `/dashboard`). Password show/hide toggle.
  - **Tests:** Render test; form validation test; error display test.

- **T1B.2.7 — Build Register page (SCR-02)**
  - **Files:** `src/app/(public)/register/page.tsx`, `src/components/password-strength.tsx`
  - **Done when:** Layout matches `FE-03` SCR-02 wireframe. Full name, email, password with Motion strength bar, confirm password. 409 duplicate email shows inline on email field. Success → toast + redirect `/login`.
  - **Tests:** Render test; Zod validation test; password strength component test.

- **T1B.2.8 — Add TanStack Query provider**
  - **Files:** `src/components/providers.tsx` update
  - **Done when:** `QueryClientProvider` wraps app with `staleTime: 30_000`, `retry: 1`, `refetchOnWindowFocus: false`. DevTools included in dev.
  - **Tests:** Provider renders without error.

**Gate M1B.2:** Register → duplicate email returns inline error → Login → invalid credentials shows Alert → valid login stores JWT and redirects to dashboard.

---

## M1B.3 — Dashboard & Account Cards

- **T1B.3.1 — Add protected layout with sidebar/bottom nav**
  - **Files:** `src/app/(protected)/layout.tsx`, `src/components/sidebar.tsx`, `src/components/bottom-nav.tsx`
  - **Done when:** Desktop shows 240px sidebar with nav links (Dashboard, Accounts, Transfer, Profile). Mobile shows bottom tab nav. Auth guard redirects to login if no token. User avatar + name in nav.
  - **Tests:** Responsive layout renders correctly at mobile and desktop widths.

- **T1B.3.2 — Add account API module and React Query hooks**
  - **Files:** `src/api/account.api.ts`, `src/hooks/useAccounts.ts`
  - **Done when:** `accountApi.list()`, `.getById()`, `.create()`, `.deposit()`, `.withdraw()` implemented. `useAccounts()`, `useAccount(id)` query hooks with `accountKeys` factory per `FE-04` §5.2.
  - **Tests:** Hook type-check; query key structure test.

- **T1B.3.3 — Add TypeScript types**
  - **Files:** `src/types/api.types.ts`, `src/types/account.types.ts`, `src/types/transaction.types.ts`
  - **Done when:** `ApiResponse<T>`, `PaginatedResponse<T>`, `ApiError`, `Account`, `Transaction`, and related types match `FE-04` §4 exactly. Amounts are `string`, never `number`.
  - **Tests:** Type compilation passes.

- **T1B.3.4 — Add amount/date formatting utilities**
  - **Files:** `src/lib/format.ts`
  - **Done when:** `formatAmount()` uses `Intl.NumberFormat('vi-VN')`. `formatDate()` uses relative/absolute formatting. `addAmounts()`, `subtractAmounts()` use integer-cent arithmetic per `FE-04` §9.2.
  - **Tests:** Unit tests for formatting edge cases.

- **T1B.3.5 — Add error message catalog**
  - **Files:** `src/lib/error-messages.ts`
  - **Done when:** `parseApiError()` and `getUserMessage()` match `FE-04` §8.1. All 11 error codes mapped.
  - **Tests:** Unit tests for error parsing.

- **T1B.3.6 — Build AnimatedBalance component**
  - **Files:** `src/components/animated-balance.tsx`
  - **Done when:** Motion `useMotionValue` count-up animation on mount per `FE-02` §8.2. Renders in mono font.
  - **Tests:** Component renders and displays formatted amount.

- **T1B.3.7 — Build AccountCard component**
  - **Files:** `src/components/account-card.tsx`
  - **Done when:** shadcn/ui Card with `border-l-4 border-l-primary`. Shows account number (mono), status Badge, AnimatedBalance, and quick action buttons (Deposit/Withdraw/Transfer). Matches `FE-02` §7.1.
  - **Tests:** Render test with mock account data.

- **T1B.3.8 — Build Dashboard page (SCR-03)**
  - **Files:** `src/app/(protected)/dashboard/page.tsx`, `src/components/dashboard-skeleton.tsx`
  - **Done when:** Greeting with user name + date. Total balance card with AnimatedBalance. Account cards grid (1-col mobile, 2-col desktop) with Motion stagger entrance. Recent 5 transactions list. Skeleton loaders while loading. Empty state with "Create your first account" CTA. Layout matches `FE-03` SCR-03 wireframe.
  - **Tests:** Render test with mock data; empty state render test; skeleton visibility during loading.

**Gate M1B.3:** Dashboard shows real account data from backend. Balance counts up on load. Account cards stagger in. Empty state shows correctly for new users. Skeleton loaders appear during fetch.

---

## M1B.4 — Account Detail & Transaction Table

- [x] **T1B.4.1 — Add transaction API module and React Query hooks**
  - **Files:** `src/api/transaction.api.ts`, `src/hooks/useTransactions.ts`
  - **Done when:** `transactionApi.getHistory()` with pagination params. `useTransactionHistory()` hook with `transactionKeys` factory, `placeholderData` for smooth pagination per `FE-04` §5.2.
  - **Tests:** Hook type-check passes.

- [x] **T1B.4.2 — Build TransactionsTable with TanStack Table**
  - **Files:** `src/components/transactions-table.tsx`
  - **Done when:** TanStack Table with shadcn/ui Table as render layer. Columns: Type (Badge), Amount (signed, colored), Balance After (mono), Date (sortable). Server-side pagination. Type filter via shadcn/ui Select. Column sorting. Matches `FE-03` SCR-04 wireframe and `FE-02` §7.3 implementation.
  - **Tests:** Table renders with mock data; pagination controls work; filter updates query.

- [x] **T1B.4.3 — Build TransactionDetail Sheet/Dialog**
  - **Files:** `src/components/transaction-detail.tsx`
  - **Done when:** Mobile: shadcn/ui Sheet (bottom). Desktop: shadcn/ui Dialog. Shows Amount, Reference, Date, Balance After, Transaction ID (mono, copyable). Matches `FE-03` SCR-04 detail spec.
  - **Tests:** Sheet opens on row click; displays correct data.

- [x] **T1B.4.4 — Build Account Detail page (SCR-04)**
  - **Files:** `src/app/(protected)/accounts/[accountId]/page.tsx`
  - **Done when:** Back button. Account number + status Badge. Balance hero with AnimatedBalance (`text-4xl font-mono`). Action buttons (Deposit/Withdraw/Transfer). TransactionsTable with filters and pagination. SUSPENDED account shows warning Alert with disabled CTAs. Matches `FE-03` SCR-04 wireframe.
  - **Tests:** Render with mock account + transactions; suspended account state test.

- [x] **T1B.4.5 — Build Create Account page (SCR-05)**
  - **Files:** `src/app/(protected)/accounts/new/page.tsx`
  - **Done when:** Currency selection (default VND). Create button. On success: toast + redirect to `/accounts`. Uses `useMutation` with `accountKeys.all()` invalidation.
  - **Tests:** Form submit test; success redirect test.

- [x] **T1B.4.6 — Build Accounts list page**
  - **Files:** `src/app/(protected)/accounts/page.tsx`
  - **Done when:** Grid of AccountCards. "New Account" CTA button. Links to account detail.
  - **Tests:** Render test with multiple accounts.

**Gate M1B.4:** Account detail page shows balance hero, action buttons, and paginated transaction table with type filter and sorting. Row click opens detail sheet. Create account flow works end-to-end.

---

## M1B.5 — Transfer, Deposit, Withdraw Flows

- [x] **T1B.5.1 — Add Zod schemas for transfer/deposit/withdraw**
  - **Files:** `src/lib/schemas/transfer.schema.ts`, `deposit.schema.ts`, `withdraw.schema.ts`
  - **Done when:** Schemas match `FE-04` §7.2 exactly. Transfer validates self-transfer. Withdraw validates against available balance.
  - **Tests:** Schema unit tests for all edge cases.

- [x] **T1B.5.2 — Add useTransfer mutation hook**
  - **Files:** `src/hooks/useTransfer.ts`
  - **Done when:** `useRef(crypto.randomUUID())` for idempotency key. Same key kept on error; new key on success. Invalidates `accountKeys.all()` on success. Matches `FE-04` §5.2.
  - **Tests:** Hook type-check; idempotency key behavior test.

- [x] **T1B.5.3 — Build Transfer page — 3-step flow (SCR-06/07/08)**
  - **Files:** `src/app/(protected)/transfer/page.tsx`, `src/components/transfer-form.tsx`
  - **Done when:** Single-page multi-step: Input → Review → Result. One React Hook Form instance spans all steps. Step 1: From account Select, To account Input (mono), Amount Input with quick-amount pills, Reference Textarea. Real-time balance check. Step 2: Review Card with all details + "Confirm & Send" destructive button. Step 3: Success with Motion checkmark SVG animation + transaction details, or Error with Alert + "Try Again". Matches `FE-03` SCR-06/07/08 wireframes.
  - **Tests:** Multi-step navigation test; form persistence across steps; success/error state rendering.

- [x] **T1B.5.4 — Build Deposit page (SCR-09)**
  - **Files:** `src/app/(protected)/deposit/[accountId]/page.tsx`
  - **Done when:** Current balance display. Amount input with quick-amount pills. On success: balance refetches with AnimatedBalance count-up, toast, form reset. Matches `FE-03` SCR-09 spec. Uses `useDeposit()` mutation.
  - **Tests:** Form submit test; balance update test.

- [x] **T1B.5.5 — Build Withdraw page (SCR-10)**
  - **Files:** `src/app/(protected)/withdraw/[accountId]/page.tsx`
  - **Done when:** Available balance prominent. Amount input with real-time "remaining after" calculation. Exceeds-balance warning in danger color. "Withdraw all" ghost button. Submit disabled if amount > balance. Matches `FE-03` SCR-10 spec. Uses `useWithdraw()` mutation.
  - **Tests:** Real-time balance check test; exceeds-balance UI test.

- [x] **T1B.5.6 — Add useDeposit and useWithdraw mutation hooks**
  - **Files:** `src/hooks/useAccounts.ts` update
  - **Done when:** Both hooks invalidate `accountKeys.all()`, `accountKeys.byId()`, and `transactionKeys.history()` on success. `useDeposit` includes optimistic update with rollback per `FE-04` §9.1.
  - **Tests:** Cache invalidation behavior test.

**Gate M1B.5:** Transfer 3-step flow works end-to-end with idempotency. Deposit updates balance with animation. Withdraw prevents overdraft client-side. All error states display user-friendly messages from error catalog.

---

## M1B.6 — Profile, Error Boundaries & Polish

- [x] **T1B.6.1 — Build Profile page (SCR-11)**
  - **Files:** `src/app/(protected)/profile/page.tsx`
  - **Done when:** Avatar with initials. Full name + email. Account count + member since. Theme toggle (light/dark via `next-themes`). Sign Out button (destructive ghost) → clears auth → redirect `/login`. Matches `FE-03` SCR-11 spec.
  - **Tests:** Sign out clears state and redirects.

- [x] **T1B.6.2 — Add 404 Not Found page (SCR-12)**
  - **Files:** `src/app/not-found.tsx`
  - **Done when:** Custom 404 with "Go Home" CTA. Matches design system styling.
  - **Tests:** Navigating to unknown route shows 404.

- [x] **T1B.6.3 — Add Error Boundary (SCR-13)**
  - **Files:** `src/app/error.tsx`, `src/app/(protected)/error.tsx`
  - **Done when:** Catches runtime errors. Shows "Something went wrong" with "Try Again" button. Logs error.
  - **Tests:** Error boundary catches thrown error.

- [x] **T1B.6.4 — Add page transitions with Motion**
  - **Files:** `src/components/page-transition.tsx`
  - **Done when:** `AnimatePresence` wraps route content with `fadeUp` transition. Respects `useReducedMotion()`.
  - **Tests:** Transition renders smoothly on route change.

- [x] **T1B.6.5 — Add Balance Trend chart (P1)**
  - **Files:** `src/components/balance-chart.tsx`
  - **Done when:** Recharts AreaChart with gradient fill, auto dark-mode colors via CSS variables. Displayed on desktop dashboard. Matches `FE-02` §9.1.
  - **Tests:** Chart renders with mock data.

- [x] **T1B.6.6 — Add Sonner toast provider**
  - **Files:** `src/app/layout.tsx` update
  - **Done when:** `<Toaster />` from sonner is mounted. All success/error operations use `toast.success()` / `toast.error()` per `FE-03` §Global toast patterns.
  - **Tests:** Toast appears on deposit success.

- [x] **T1B.6.7 — Responsive audit — mobile 390px and desktop 1440px**
  - **Files:** All page and component files as needed
  - **Done when:** Every P0 screen renders correctly at 390px (single column, bottom nav) and 1440px (sidebar, multi-column grid). No overflow, no broken layouts.
  - **Tests:** Manual visual check at both widths.

**Gate M1B.6:** Profile page works with theme toggle and sign out. Error boundaries catch failures gracefully. All screens responsive at mobile and desktop. Animations are smooth with reduced-motion support.

---

## M1B.7 — Frontend Testing, CI & Documentation

- [x] **T1B.7.1 — Add Vitest + React Testing Library**
  - **Files:** `vitest.config.ts`, `src/test/setup.ts`
  - **Done when:** Test runner configured with jsdom environment and path aliases.
  - **Tests:** A sample test runs.

- [x] **T1B.7.2 — Add unit tests for lib/ utilities**
  - **Files:** `src/lib/__tests__/format.test.ts`, `error-messages.test.ts`, `schemas/*.test.ts`
  - **Done when:** All Zod schemas, formatters, and error parser have test coverage.
  - **Tests:** `npm test` passes.

- [x] **T1B.7.3 — Add component tests for critical flows**
  - **Files:** `src/components/__tests__/*.test.tsx`
  - **Done when:** AccountCard, AnimatedBalance, TransactionsTable, PasswordStrength, and TransferForm have render + interaction tests.
  - **Tests:** All component tests pass.

- [x] **T1B.7.4 — Add E2E smoke test with Playwright**
  - **Files:** `e2e/auth-flow.spec.ts`, `e2e/transfer-flow.spec.ts`, `playwright.config.ts`
  - **Done when:** Register → Login → Create Account → Deposit → Transfer → Verify History flow passes against running backend.
  - **Tests:** `npx playwright test` passes.

- [x] **T1B.7.5 — Add frontend CI workflow**
  - **Files:** `.github/workflows/frontend-ci.yml`
  - **Done when:** PRs run `npm run lint`, `npm run build`, `npm test` for the frontend.
  - **Tests:** Workflow passes on branch.

- [x] **T1B.7.6 — Add frontend Dockerfile**
  - **Files:** `app/frontend/Dockerfile`
  - **Done when:** Multi-stage build produces optimized Next.js standalone image.
  - **Tests:** `docker build` succeeds; container serves on port 3000.

- [x] **T1B.7.7 — Update docker-compose with frontend service**
  - **Files:** `docker-compose.yml`
  - **Done when:** Frontend, backend, and Postgres start together. Frontend proxies API calls to backend.
  - **Tests:** `docker compose up` → frontend accessible at `localhost:3000`, backend at `localhost:8080`.

- [x] **T1B.7.8 — Add frontend README**
  - **Files:** `app/frontend/README.md`
  - **Done when:** Contains setup, dev, build, test, Docker, design system reference, and project structure documentation.
  - **Tests:** Manual doc review.

**Phase 1B Final Gate:** Full-stack compose environment (frontend + backend + Postgres) runs locally. Register → Login → Dashboard → Create Account → Deposit → Transfer → View History → Sign Out flow works end-to-end in the browser. Frontend CI is green. All P0 screens match Revolut design system: pill buttons, zero shadows, correct typography, dark mode.

---

# Phase 2 — Microservice Split and Kafka

**Goal:** Preserve Phase 1 functional behavior while splitting into independently deployable services and publishing transfer events asynchronously through Kafka.

---

## M2.1 — Multi-Service Repository Structure

- **T2.1.1 — Create service directories**
  - **Files:** `services/user-service`, `services/account-service`, `services/transaction-service`, `services/notification-service`, `shared-libs`
  - **Done when:** Each service has a Spring Boot entry point and builds independently.
  - **Tests:** `mvn verify` per service.

- **T2.1.2 — Extract shared libraries**
  - **Files:** shared error, response, correlation, and JWT validation modules
  - **Done when:** Services share contracts without direct domain-class coupling.
  - **Tests:** Shared library unit tests.

- **T2.1.3 — Configure ports and profiles**
  - **Files:** each service `application.yml`
  - **Done when:** user=8081, account=8082, transaction=8083, notification=8084.
  - **Tests:** Boot smoke test for each service.

**Gate M2.1:** All four services boot independently.

---

## M2.2 — User Service Extraction

- **T2.2.1 — Move auth/user code into `user-service`**
  - **Done when:** Register, login, and `/users/me` work on port 8081.
  - **Tests:** Phase 1 auth tests pass in service context.

- **T2.2.2 — Add internal user lookup endpoint**
  - **Done when:** Other services can validate user existence via internal authenticated call.
  - **Tests:** Internal auth tests.

- **T2.2.3 — Move user migrations**
  - **Done when:** `user-service` owns its schema migration lifecycle.
  - **Tests:** Testcontainers migration test.

- **T2.2.4 — Re-run auth UAT gate**
  - **Done when:** Register/login/profile flow passes against port 8081.
  - **Tests:** Postman/curl.

---

## M2.3 — Account Service Extraction

- **T2.3.1 — Move account code into `account-service`**
  - **Done when:** Create/list/get accounts work on port 8082.
  - **Tests:** Account tests pass.

- **T2.3.2 — Add user-service client**
  - **Done when:** Account service verifies user existence/ownership through `user-service` or JWT claims.
  - **Tests:** WireMock tests.

- **T2.3.3 — Add resilience to service calls**
  - **Done when:** Timeouts and circuit breaker are configured for internal calls.
  - **Tests:** WireMock timeout test.

- **T2.3.4 — Add internal balance mutation endpoints**
  - **Done when:** Transaction service can request locked debit/credit operations owned by account service.
  - **Tests:** Integration tests for lock and insufficient balance.

**Gate M2.3:** Authenticated user can create/list accounts through account service; another user cannot access them.

---

## M2.4 — Transaction Service Extraction

- **T2.4.1 — Move transaction and idempotency code**
  - **Done when:** Transaction service owns transaction and idempotency tables.
  - **Tests:** Migration and service tests pass.

- **T2.4.2 — Add account-service client**
  - **Done when:** Transaction service can fetch account data and request debit/credit.
  - **Tests:** WireMock contract tests.

- **T2.4.3 — Replace direct DB account locking with account-service lock ownership**
  - **Done when:** Only account service mutates account balances.
  - **Tests:** Cross-service transfer integration test.

- **T2.4.4 — Implement lightweight saga/compensation path**
  - **Done when:** Failed receiver credit compensates sender debit where necessary.
  - **Tests:** Failure-mode tests for compensation.

- **T2.4.5 — Re-run Phase 1 transfer guarantees cross-service**
  - **Done when:** Idempotency, atomicity-equivalent behavior, insufficient balance, and self-transfer tests pass.
  - **Tests:** E2E integration tests.

**Gate M2.4:** Cross-service transfer produces correct balances and no duplicate charge on retry.

---

## M2.5 — Kafka and Notification Service

- **T2.5.1 — Add Kafka and Zookeeper to compose**
  - **Files:** multi-service `docker-compose.yml`
  - **Done when:** Kafka broker starts locally and is reachable by services.
  - **Tests:** Compose smoke test.
  - **Reference:** R3 root `docker-compose.yml`; copy Confluent Kafka/Zookeeper wiring and add healthchecks.

- **T2.5.2 — Add transaction-service Kafka producer**
  - **Files:** `TransferCompletedEventPublisher`
  - **Done when:** Successful transfer publishes `TransferCompletedEvent` to `transfer-events`.
  - **Tests:** Producer test with embedded or mocked Kafka.
  - **Reference:** R3 `PaymentEventPublisher.java`; copy `KafkaTemplate` pattern, but use `BigDecimal` and `transferId` key.

- **T2.5.3 — Add notification-service Kafka consumer**
  - **Files:** `TransferCompletedConsumer`
  - **Done when:** Consumer logs simulated notification per event.
  - **Tests:** Consumer test with event payload.
  - **Reference:** R3 `TransactionConsumer.java`; copy `@KafkaListener` typed consumer pattern with `groupId="notification-service"`.

- **T2.5.4 — Add Kafka-down resilience test**
  - **Files:** transaction-service tests
  - **Done when:** Transfer still succeeds when Kafka is unavailable and warning is logged.
  - **Tests:** Stop Kafka / mock producer failure test.
  - **Reference note:** Reference repo does not demonstrate this; Mini Bank must add try/catch or outbox behavior to satisfy FR-042.

- **T2.5.5 — Add consumer idempotency**
  - **Files:** notification event dedupe table/repository
  - **Done when:** Duplicate Kafka event does not produce duplicate notification side effect.
  - **Tests:** Consumer duplicate-event test.

**Gate M2.5:** Transfer publishes event; notification service consumes it; transfer still succeeds when Kafka is unavailable.

---

## M2.6 — Transactional Outbox

- **T2.6.1 — Add outbox table**
  - **Done when:** Transfer writes event row in same DB transaction as transfer result.
  - **Tests:** Migration and transactional test.

- **T2.6.2 — Add outbox poller**
  - **Done when:** Poller publishes pending events and marks them shipped.
  - **Tests:** Poller unit/integration test.

- **T2.6.3 — Add outbox recovery test**
  - **Done when:** Publisher restart does not lose or duplicate events.
  - **Tests:** Failure/retry integration test.

**Gate M2.6:** No committed transfer is missing a Kafka event after poller recovery.

---

## M2.7 — Multi-Service E2E and Docs

- **T2.7.1 — Complete full multi-service compose stack**
  - **Done when:** 4 services, databases, Kafka, and Zookeeper start together.
  - **Tests:** Compose smoke test.

- **T2.7.2 — Add E2E Postman collection for microservices**
  - **Done when:** Register, login, create accounts, transfer, and notification log pass.
  - **Tests:** Postman run.

- **T2.7.3 — Update README and architecture docs**
  - **Done when:** Phase 2 runbook and service boundaries are documented.
  - **Tests:** Manual review.

**Phase 2 Final Gate:** Four services run locally, Postman E2E passes, Kafka-down transfer resilience is demonstrated, and Phase 1 behavior is preserved.

---

# Phase 3 — Cloud, Hardening, and Operations

**Goal:** Deploy securely to AWS, add production-grade hardening, improve observability, and verify non-functional requirements.

---

## M3.1 — AWS Foundation

- **T3.1.1 — Add Terraform skeleton**
  - **Files:** `infra/terraform`
  - **Done when:** VPC, subnets, security groups, EC2, and RDS PostgreSQL 15 resources are defined.
  - **Tests:** `terraform validate`.

- **T3.1.2 — Add secure EC2 access pattern**
  - **Done when:** EC2 can be accessed through SSM Session Manager, not public SSH.
  - **Tests:** SSM connection test.

- **T3.1.3 — Add secrets management**
  - **Done when:** JWT secret and DB password are loaded from AWS SSM Parameter Store or Secrets Manager.
  - **Tests:** Deployment smoke test without hardcoded secrets.

**Gate M3.1:** Infrastructure plan validates and secret values are not committed.

---

## M3.2 — Deployment Pipelines

- **T3.2.1 — Add SIT deploy pipeline**
  - **Files:** `.github/workflows/deploy-sit.yml`
  - **Done when:** Merge to `develop` deploys to SIT.
  - **Tests:** SIT health smoke after deploy.

- **T3.2.2 — Add UAT deploy pipeline**
  - **Files:** `.github/workflows/deploy-uat.yml`
  - **Done when:** Merge to `staging` deploys to UAT.
  - **Tests:** UAT health smoke.

- **T3.2.3 — Add PROD deploy pipeline with approval**
  - **Files:** `.github/workflows/deploy-prod.yml`
  - **Done when:** Merge to `main` requires manual approval before PROD deployment.
  - **Tests:** Dry-run or controlled deployment.

- **T3.2.4 — Add post-deploy smoke tests**
  - **Done when:** Pipeline verifies `/actuator/health` and a minimal auth/account flow.
  - **Tests:** Automated smoke job.

- **T3.2.5 — Add rollback workflow/runbook**
  - **Done when:** Previous image tag can be redeployed through documented workflow.
  - **Tests:** Rollback rehearsal in SIT.

**Gate M3.2:** SIT and UAT deploy automatically; PROD has approval; rollback is documented and tested in SIT.

---

## M3.3 — Redis Cache Layer

- **T3.3.1 — Add Redis local and cloud config**
  - **Files:** compose and profile config
  - **Done when:** Redis is available locally and configurable for AWS.
  - **Tests:** Connection health check.

- **T3.3.2 — Add balance read-through cache**
  - **Done when:** Balance reads can use Redis with short TTL.
  - **Tests:** Cache hit/miss unit test.

- **T3.3.3 — Add balance invalidation on money movement**
  - **Done when:** Deposit, withdraw, and transfer invalidate affected account balances.
  - **Tests:** Integration test verifies fresh balance after mutation.

- **T3.3.4 — Add cache metrics**
  - **Done when:** Micrometer exposes cache hit/miss metrics.
  - **Tests:** Metrics endpoint test.

**Gate M3.3:** Cached balance never returns stale value after money movement.

---

## M3.4 — Rate Limiting

- **T3.4.1 — Add login and transfer rate limits**
  - **Files:** rate-limit filter/config
  - **Done when:** Login is limited per IP; transfer is limited per authenticated user.
  - **Tests:** Burst tests.

- **T3.4.2 — Add standard 429 error response**
  - **Done when:** Exceeded limit returns `429` with `Retry-After` and standard envelope.
  - **Tests:** WebMvc test.

- **T3.4.3 — Add distributed rate-limit storage if needed**
  - **Done when:** Redis-backed limit buckets work across app instances.
  - **Tests:** Integration test.

**Gate M3.4:** Bursts are throttled and normal requests resume after window reset.

---

## M3.5 — Observability Hardening

- **T3.5.1 — Add Prometheus metrics endpoint**
  - **Files:** actuator/micrometer config
  - **Done when:** `/actuator/prometheus` exposes metrics.
  - **Tests:** Endpoint test.

- **T3.5.2 — Add custom business metrics**
  - **Done when:** transfer completed, transfer failed by code, and idempotency replay counters exist.
  - **Tests:** Metrics increment tests.

- **T3.5.3 — Add CloudWatch log shipping**
  - **Done when:** Application JSON logs appear in CloudWatch with correlationId.
  - **Tests:** Manual AWS log check.

- **T3.5.4 — Split liveness and readiness probes**
  - **Done when:** Readiness depends on DB/Kafka where relevant; liveness only proves process health.
  - **Tests:** Actuator health group tests.

**Gate M3.5:** A transfer can be traced by correlationId across logs and metrics.

---

## M3.6 — Security Hardening

- **T3.6.1 — Add HTTPS behind ALB**
  - **Done when:** PROD URL serves HTTPS with valid certificate.
  - **Tests:** Browser/curl TLS check.

- **T3.6.2 — Add dependency vulnerability scanning**
  - **Files:** CI workflow updates
  - **Done when:** CI fails on high severity vulnerabilities according to chosen policy.
  - **Tests:** Workflow run.

- **T3.6.3 — Restrict actuator endpoints**
  - **Done when:** Only health/info are public; sensitive actuator routes require internal access or admin auth.
  - **Tests:** Security tests.

- **T3.6.4 — Add refresh-token flow**
  - **Done when:** Access tokens remain one hour; refresh endpoint can issue new access tokens securely.
  - **Tests:** Auth integration tests.

- **T3.6.5 — Add login audit log**
  - **Done when:** Successful and failed login attempts are recorded without logging passwords or tokens.
  - **Tests:** Audit persistence tests.

**Gate M3.6:** Protected endpoints reject unauthenticated access, secrets are externalized, and actuator exposure is safe.

---

## M3.7 — Final UAT and NFR Verification

- **T3.7.1 — Run full Postman collection against UAT**
  - **Done when:** Every happy path and critical negative path passes.
  - **Tests:** Postman report.

- **T3.7.2 — Run concurrent transfer load test**
  - **Done when:** p99 transfer latency is below 500ms at 50 concurrent users and balances reconcile.
  - **Tests:** k6/JMeter report.

- **T3.7.3 — Verify public API documentation**
  - **Done when:** Swagger/OpenAPI is reachable in the intended environment and documents all endpoints.
  - **Tests:** Manual/API docs smoke.

- **T3.7.4 — Write operations runbook**
  - **Files:** `RUNBOOK.md`
  - **Done when:** Deploy, rollback, migration, incident triage, log tracing, and secret rotation are documented.
  - **Tests:** Manual runbook review.

**Phase 3 Final Gate:** PROD health is green over HTTPS, Postman passes against deployed environment, transfer NFR is met, and runbook is complete.

---

## Summary of Task Count

| Phase | Milestones | Approx. tasks | Solo effort |
|---|---:|---:|---:|
| Phase 1 — Modular Monolith | 11 | ~95 | ~6 weeks |
| Phase 1B — Frontend (Bonus) | 8 | ~48 | ~3 weeks |
| Phase 2 — Microservices + Kafka | 7 | ~30 | ~3 weeks |
| Phase 3 — Cloud + Hardening | 7 | ~25 | ~2 weeks |
| **Total** | **33** | **~198** | **~14 weeks** |

---

## Execution Rules

1. **One task, one commit, one verification loop.** Do not batch unrelated tasks.
2. **Tests ship with code.** Never defer test work to a later task.
3. **Milestone gates are blocking.** Do not start the next milestone until the UAT gate passes.
4. **BigDecimal everywhere for money.** Treat any `float`/`double` amount as a defect.
5. **Every protected endpoint gets ownership tests.** Use two-user scenarios for accounts and transactions.
6. **Transfer correctness is sacred.** Preserve idempotency, pessimistic locking, transaction atomicity, and event-after-commit behavior.
7. **If a task exceeds four hours, split it.** Keep tasks small enough to review and revert safely.
