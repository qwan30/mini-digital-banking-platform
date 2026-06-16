# TDD Execution Plan — Mini Digital Banking Platform

Orchestrated red-green-refactor execution of all 20 execution slices, organized into dependency-ordered waves with strict test-first discipline.

---

## User Review Required

> [!IMPORTANT]
> **Technology Stack Confirmation**: The backend is a Spring Boot 3.3.5 / Java 17 modular monolith with Testcontainers + JUnit 5. The frontend is Next.js with Vitest + Playwright. This plan assumes these stacks remain stable. Confirm before proceeding.

> [!WARNING]
> **Slice Execution Order Differs From Numbering**: Slices are reordered by dependency. Slices 01, 19, 20 (already Completed) are excluded from active work. Slice 18 (Operations & Handover) is treated as a continuous activity, not a wave.

> [!CAUTION]
> **Frontend Is Currently Failing**: Lint, build, and E2E gates are red. Multiple frontend types diverge from backend envelopes. The plan addresses this in Phase 5 but it will require significant reconciliation work.

---

## Open Questions

> [!IMPORTANT]
> 1. **Idempotency for Deposit/Withdraw (Slice 06)**: Should deposit and withdraw require idempotency keys in Phase 1, or only transfer? This impacts test scope significantly.
> 2. **Same-Key Different-Payload Conflict (Slice 07)**: What HTTP status and behavior should the system return? `409 Conflict` with original response, or error-only?
> 3. **Refresh Token Scope (Slice 04)**: Is a simple token blacklist (in-memory or DB) sufficient for Phase 1, or should we implement rotating refresh tokens?
> 4. **Server-Side Pagination (Slice 08)**: The plan removes conflicting pagination expectations from frontend. Confirm this is acceptable for Phase 1.
> 5. **Account Type (Slice 02)**: Backend currently has no `accountType` field. Should we add `CHECKING`, `SAVINGS`, `CURRENT` as an enum in the domain now, or defer to a later phase?

---

## Current State Assessment

### What Exists (Tests That Pass)
| Layer | Tests | Status |
|-------|-------|--------|
| Domain unit tests | 9 files (Account, Money, Transaction, User, Error, etc.) | ✅ Exist |
| Application unit tests | 6 files (AccountService, TransactionService, TransferService, AuthService, UserService, JWT) | ✅ Exist |
| Controller unit tests | 11 files (all controllers + security + exception handler) | ✅ Exist |
| Infrastructure ITs | 3 files (UserRepository, Migration, AbstractPostgres) | ✅ Exist |
| Integration ITs | 5 files (Concurrency, History, Atomicity, Idempotency) | ✅ Exist |
| Frontend unit tests | 6 files (schemas, format, error-messages, components) | ⚠️ Exist but lint/build failing |
| Frontend E2E | Playwright suite | ❌ Mocked and failing |

### What's Missing (Red Zones)
- No `AccountType` enum or field in backend domain/entity/API
- No VND-only currency enforcement tests
- No refresh token / session lifecycle
- No logout / session invalidation
- No admin endpoints, roles, or permissions
- No `audit_log` table, migration, or service
- No same-key different-payload conflict handling in transfer
- Frontend types diverge from backend response envelopes
- No real-stack E2E tests (only mocked Playwright)
- No accessibility or responsive evidence
- Docker Compose smoke flow blocked by quality gates

---

## Reference Code Catalog

Three reference projects in [reference/](file:///d:/projects/mini-digital-banking-platform/reference) provide proven patterns that map directly to execution slices. **Adapt patterns only — do not copy code verbatim.** Our project uses no Lombok (pure records/constructors), hexagonal module boundaries, and BigDecimal/Money for amounts.

### 📦 1. spring-account-transfer (Vlad Mihalcea)
**Path:** [reference/spring-account-transfer/](file:///d:/projects/mini-digital-banking-platform/reference/spring-account-transfer)

| Reusable Pattern | Reference File | Maps to Wave | Adaptation Notes |
|---|---|---|---|
| Atomic balance update via SQL `UPDATE SET balance = balance + :cents` | [AccountRepository.java](file:///d:/projects/mini-digital-banking-platform/reference/spring-account-transfer/src/main/java/com/vladmihalcea/spring/transfer/repository/AccountRepository.java) | 2.2, 2.3 | Already partially used. Verify our `AccountJpaRepository` uses `@Modifying` + `@Query` for atomic ops, not in-memory read-modify-write |
| `@Transactional` transfer with `findByIbanWithHolder` + double `setBalance` | [TransferService.java](file:///d:/projects/mini-digital-banking-platform/reference/spring-account-transfer/src/main/java/com/vladmihalcea/spring/transfer/service/TransferService.java) | 2.3 | Our `TransferServiceImpl` should match this shape. Confirm pessimistic lock exists at JPA level |
| Concurrent transfer test with `CountDownLatch` + thread pool | [TransferServiceTest.java](file:///d:/projects/mini-digital-banking-platform/reference/spring-account-transfer/src/test/java/com/vladmihalcea/spring/transfer/service/TransferServiceTest.java) | 2.3, 6.1 | Reuse the `CountDownLatch` + `ExecutorService` pattern for `TransferConcurrencyIT` and `TransactionConcurrencyIT` |
| `@Repository @Transactional(readOnly = true)` on repo interface | [AccountRepository.java L15](file:///d:/projects/mini-digital-banking-platform/reference/spring-account-transfer/src/main/java/com/vladmihalcea/spring/transfer/repository/AccountRepository.java#L15) | All | Apply `readOnly=true` default to all repo interfaces per java-reviewer checklist |
| JMeter load test config | [spring-account-transfer.jmx](file:///d:/projects/mini-digital-banking-platform/reference/spring-account-transfer/spring-account-transfer.jmx) | 6.2 | Reference for future performance testing |

---

### 📦 2. Money-Transfer-Service-API (BanqueMisr)
**Path:** [reference/Money-Transfer-Service-API/](file:///d:/projects/mini-digital-banking-platform/reference/Money-Transfer-Service-API)

| Reusable Pattern | Reference File | Maps to Wave | Adaptation Notes |
|---|---|---|---|
| `RefreshToken` entity: `id`, `token` (UUID), `expiryDate` (Instant), `@OneToOne User` | [RefreshToken.java](file:///d:/projects/mini-digital-banking-platform/reference/Money-Transfer-Service-API/src/main/java/com/banquemisr/moneytransactionservice/model/RefreshToken.java) | 3.1 | Adapt to our domain model (no Lombok). Use `UUID` for token, `Instant` for expiry. Map `@OneToOne` to user |
| `RefreshTokenService`: `createRefreshToken()` → save to DB, `verifyExpiration()` → delete if expired + throw | [RefreshTokenService.java](file:///d:/projects/mini-digital-banking-platform/reference/Money-Transfer-Service-API/src/main/java/com/banquemisr/moneytransactionservice/service/impl/RefreshTokenService.java) | 3.1 | Core refresh flow. Adapt: constructor injection, no Lombok, custom exception hierarchy. Use 30min expiry |
| `BlackListedTokens` entity: token PK for logout invalidation | [BlackListedTokens.java](file:///d:/projects/mini-digital-banking-platform/reference/Money-Transfer-Service-API/src/main/java/com/banquemisr/moneytransactionservice/model/BlackListedTokens.java) | 3.1 | Simple and effective. We can simplify to a `revoked_tokens` table with `token_hash` + `expires_at` for cleanup |
| `AuthenticatorService.login()`: authenticate → create refresh token → generate JWT → return both | [AuthenticatorService.java L70-87](file:///d:/projects/mini-digital-banking-platform/reference/Money-Transfer-Service-API/src/main/java/com/banquemisr/moneytransactionservice/service/impl/AuthenticatorService.java#L70-L87) | 3.1 | Proven login flow shape. Adapt to return our `TokenResponse` record |
| `AuthenticatorService.refreshToken()`: find token → verify expiry → generate new JWT | [AuthenticatorService.java L100-115](file:///d:/projects/mini-digital-banking-platform/reference/Money-Transfer-Service-API/src/main/java/com/banquemisr/moneytransactionservice/service/impl/AuthenticatorService.java#L100-L115) | 3.1 | Map-chain pattern is clean. Adapt exception types to our hierarchy |
| `AuthenticatorService.logout()`: save token to blacklist | [AuthenticatorService.java L90-97](file:///d:/projects/mini-digital-banking-platform/reference/Money-Transfer-Service-API/src/main/java/com/banquemisr/moneytransactionservice/service/impl/AuthenticatorService.java#L90-L97) | 3.1 | Straightforward. Add to `JwtAuthFilter` to check blacklist on every request |
| Per-exception `@ExceptionHandler` with typed `ErrorResponse` | [MoneyTransferServiceExceptionHandler.java](file:///d:/projects/mini-digital-banking-platform/reference/Money-Transfer-Service-API/src/main/java/com/banquemisr/moneytransactionservice/exception/MoneyTransferServiceExceptionHandler.java) | All | Compare with our `GlobalExceptionHandler`. Ensure `RefreshTokenExpiredException` and `AccountNotActiveException` are covered |
| Custom exceptions: `AccountNotActiveException`, `NotEnoughMoneyInAccountException`, `RefreshTokenExpiredException` | [exception/custom/](file:///d:/projects/mini-digital-banking-platform/reference/Money-Transfer-Service-API/src/main/java/com/banquemisr/moneytransactionservice/exception/custom) | All | Compare with our domain exception hierarchy. Ensure all scenarios have mapped exception types |

---

### 📦 3. microservice-fintech (Walletra)
**Path:** [reference/microservice-fintech/](file:///d:/projects/mini-digital-banking-platform/reference/microservice-fintech)

| Reusable Pattern | Reference File | Maps to Wave | Adaptation Notes |
|---|---|---|---|
| `LedgerEntry` model: `transactionId`, `walletId`, `direction` (DEBIT/CREDIT), `amount`, `currency`, `eventType`, `createdAt` | [LedgerEntry.java](file:///d:/projects/mini-digital-banking-platform/reference/microservice-fintech/ledger-service/src/main/java/com/walletra/ledger_service/models/LedgerEntry.java) | 3.3 | Map to our `AuditLog` entity design. Use `direction` enum concept for debit/credit audit entries |
| Idempotent ledger writes: `existsByTransactionIdAndDirectionAndEventType()` guard before save | [LedgerEntryService.java L24-28](file:///d:/projects/mini-digital-banking-platform/reference/microservice-fintech/ledger-service/src/main/java/com/walletra/ledger_service/services/LedgerEntryService.java#L24-L28) | 3.3 | Apply this guard pattern to audit log writes to prevent duplicate audit entries |
| `WalletService.handleDebit()`: idempotency check → balance check → debit → record transaction → publish event | [WalletService.java L35-58](file:///d:/projects/mini-digital-banking-platform/reference/microservice-fintech/wallet-service/src/main/java/com/walletra/wallet_service/services/WalletService.java#L35-L58) | 2.2, 2.3 | Our `TransactionServiceImpl.deposit()/withdraw()` and `TransferServiceImpl.transfer()` should follow this sequence |
| Java `record` for domain events: `TransactionInitiatedEvent(UUID txId, UUID src, UUID dst, amount, currency, timestamp)` | [TransactionInitiatedEvent.java](file:///d:/projects/mini-digital-banking-platform/reference/microservice-fintech/walletra-events/src/main/java/com/walletra/events/TransactionInitiatedEvent.java) | 3.3 | Our `TransferCompleted` already uses this. Extend pattern for audit domain events |
| Saga compensation: failed debit records a `FAILED` transaction + publishes failure event | [WalletService.java L61-71](file:///d:/projects/mini-digital-banking-platform/reference/microservice-fintech/wallet-service/src/main/java/com/walletra/wallet_service/services/WalletService.java#L61-L71) | Future | Phase 2 reference only. Do not implement saga in Phase 1 |

---

> [!TIP]
> **Anti-patterns to avoid from references:**
> - Walletra uses `Double` for monetary amounts — we use `BigDecimal` via `Money` value object
> - BanqueMisr uses Lombok everywhere — we use Java records and explicit constructors
> - Vlad's repo has no idempotency — we already have `IdempotencyLog` which is superior
> - BanqueMisr has `int id` on RefreshToken — we use `UUID` for all entity IDs

---

## TDD Execution Waves

### Phase 1 — Domain Foundation (Slices 02, 03)
*Dependency: None. This is the base layer.*

---

#### Wave 1.1 — Account Type & VND Currency (Slice 02)

> 📎 **Reference**: No direct reference match. This is new domain modeling.

##### 🔴 RED — Write Failing Tests First

**File:** [AccountTest.java](file:///d:/projects/mini-digital-banking-platform/app/backend/domain/src/test/java/com/minibank/domain/account/AccountTest.java)
- Add test: `createAccount_withCheckingType_setsTypeCorrectly()`
- Add test: `createAccount_withSavingsType_setsTypeCorrectly()`
- Add test: `createAccount_withCurrentType_setsTypeCorrectly()`
- Add test: `createAccount_withNullType_throwsValidation()`
- Add test: `createAccount_defaultCurrency_isVND()`
- Add test: `createAccount_withNonVndCurrency_throwsBusinessRule()`

**File:** `[NEW] AccountTypeTest.java` in `domain/src/test/java/com/minibank/domain/account/`
- Add test: `values_containsCheckingSavingsCurrent()`
- Add test: `fromString_validValue_returnsEnum()`
- Add test: `fromString_invalidValue_throwsIllegalArgument()`

**File:** [AccountServiceImplTest.java](file:///d:/projects/mini-digital-banking-platform/app/backend/application/src/test/java/com/minibank/application/account/AccountServiceImplTest.java)
- Add test: `createAccount_passesAccountTypeToCommand()`
- Add test: `createAccount_responseSurfacesAccountType()`

**File:** [AccountControllerTest.java](file:///d:/projects/mini-digital-banking-platform/app/backend/controller/src/test/java/com/minibank/controller/api/account/AccountControllerTest.java)
- Add test: `createAccount_withAccountType_returns201WithType()`
- Add test: `createAccount_withoutAccountType_returns400()`

##### 🟢 GREEN — Minimal Implementation

#### [NEW] `AccountType.java` in `domain/src/main/java/com/minibank/domain/account/`
- Create enum: `CHECKING`, `SAVINGS`, `CURRENT`

#### [MODIFY] [Account.java](file:///d:/projects/mini-digital-banking-platform/app/backend/domain/src/main/java/com/minibank/domain/account/Account.java)
- Add `accountType` field with validation
- Add VND-only currency enforcement in constructor

#### [MODIFY] [AccountEntity.java](file:///d:/projects/mini-digital-banking-platform/app/backend/infrastructure/src/main/java/com/minibank/infrastructure/account/AccountEntity.java)
- Add `account_type` column mapping

#### [MODIFY] [CreateAccountRequest.java](file:///d:/projects/mini-digital-banking-platform/app/backend/application/src/main/java/com/minibank/application/account/CreateAccountRequest.java)
- Add `accountType` field

#### [MODIFY] [AccountResponse.java](file:///d:/projects/mini-digital-banking-platform/app/backend/application/src/main/java/com/minibank/application/account/AccountResponse.java)
- Add `accountType` to response

##### 🔄 REFACTOR
- Extract currency validation into `CurrencyCode.enforcePhaseOne()` if not already encapsulated
- Ensure account lifecycle state tests (already passing per Slice 02 evidence) are not broken

---

#### Wave 1.2 — Account Lifecycle State Machine (Slice 02)

##### 🔴 RED
**File:** [AccountTest.java](file:///d:/projects/mini-digital-banking-platform/app/backend/domain/src/test/java/com/minibank/domain/account/AccountTest.java)
- Add test: `activate_fromPending_succeeds()`
- Add test: `activate_fromActive_throwsBusinessRule()`
- Add test: `suspend_fromActive_succeeds()`
- Add test: `suspend_fromClosed_throwsBusinessRule()`
- Add test: `close_fromActive_succeeds()`
- Add test: `close_fromSuspended_succeeds()`
- Add test: `close_fromPending_throwsBusinessRule()`
- Add test: `reject_fromPending_succeeds()`
- Add test: `reject_fromActive_throwsBusinessRule()`

##### 🟢 GREEN
#### [MODIFY] [Account.java](file:///d:/projects/mini-digital-banking-platform/app/backend/domain/src/main/java/com/minibank/domain/account/Account.java)
- Add `activate()`, `suspend()`, `close()`, `reject()` methods with state transition guards

##### 🔄 REFACTOR
- Consider extracting state machine to a dedicated `AccountStateMachine` class if transitions grow

---

#### Wave 1.3 — Ledger Invariants (Slice 03)

> [!NOTE]
> Slice 03 is already marked as all tasks complete. This wave validates the existing tests remain green and adds any missing edge cases.

##### 🔴 RED — Verify & Extend
**File:** [TransactionTest.java](file:///d:/projects/mini-digital-banking-platform/app/backend/domain/src/test/java/com/minibank/domain/transaction/TransactionTest.java)
- Verify test: ledger entries for `DEPOSIT`, `WITHDRAW`, `TRANSFER_DEBIT`, `TRANSFER_CREDIT`
- Add test: `createTransaction_withZeroAmount_throwsValidation()`
- Add test: `createTransaction_withNegativeAmount_throwsValidation()`

**File:** [MoneyTest.java](file:///d:/projects/mini-digital-banking-platform/app/backend/domain/src/test/java/com/minibank/domain/shared/money/MoneyTest.java)
- Verify: `subtract_insufficientFunds_throwsBusinessRule()`
- Add test: `add_overflowProtection_throwsBusinessRule()` (if not exists)

##### 🟢 GREEN — Fix any newly failing tests

##### 🔄 REFACTOR — No expected changes

---

### Phase 2 — Core Money Movement (Slices 05, 06, 07, 08)
*Dependency: Phase 1 (AccountType, VND currency)*

---

#### Wave 2.1 — Account API with Type Support (Slice 05)

##### 🔴 RED
**File:** [AccountControllerTest.java](file:///d:/projects/mini-digital-banking-platform/app/backend/controller/src/test/java/com/minibank/controller/api/account/AccountControllerTest.java)
- Add test: `createAccount_withValidType_returns201WithTypeInResponse()`
- Add test: `createAccount_withInvalidType_returns400WithValidationError()`
- Add test: `createAccount_missingCurrency_defaultsToVND()`
- Verify existing: `getAccount_foreignUser_returns403()`
- Verify existing: `listAccounts_onlyOwned_returns200()`

**File:** [AccountServiceImplTest.java](file:///d:/projects/mini-digital-banking-platform/app/backend/application/src/test/java/com/minibank/application/account/AccountServiceImplTest.java)
- Add test: `createAccount_withType_persistsAndReturnsType()`
- Verify existing: ownership rejection tests

##### 🟢 GREEN
- Align `CreateAccountRequest` → `CreateAccountCommand` → `Account` pipeline with `accountType`
- Ensure `AccountResponse` includes `accountType` and `currency`

##### 🔄 REFACTOR
- Unify request validation (use Jakarta Bean Validation annotations)

---

#### Wave 2.2 — Deposit & Withdraw Reliability (Slice 06)

##### 🔴 RED
**File:** [TransactionControllerTest.java](file:///d:/projects/mini-digital-banking-platform/app/backend/controller/src/test/java/com/minibank/controller/api/transaction/TransactionControllerTest.java)
- Verify existing: deposit/withdraw success tests
- Add test: `deposit_inactiveAccount_returns400()`
- Add test: `withdraw_insufficientFunds_returns400WithErrorCode()`
- Add test: `deposit_zeroAmount_returns400()`
- Add test: `withdraw_negativeAmount_returns400()`

**File:** [TransactionServiceImplTest.java](file:///d:/projects/mini-digital-banking-platform/app/backend/application/src/test/java/com/minibank/application/transaction/TransactionServiceImplTest.java)
- Verify: validation for positive amount, active account, sufficient funds
- Add test: `deposit_createsLedgerEntry_withCorrectType()`
- Add test: `withdraw_createsLedgerEntry_withCorrectType()`

##### 🟢 GREEN — Fix any newly failing tests from validation tightening

##### 🔄 REFACTOR
- If idempotency keys are approved for deposit/withdraw, add `IdempotencyKey` parameter (deferred until Open Question #1 is answered)

---

#### Wave 2.3 — Transfer Safety & Idempotency (Slice 07)

> 📎 **References**:
> - Atomic balance update pattern → [spring-account-transfer/AccountRepository.java](file:///d:/projects/mini-digital-banking-platform/reference/spring-account-transfer/src/main/java/com/vladmihalcea/spring/transfer/repository/AccountRepository.java)
> - Concurrent test pattern (CountDownLatch) → [TransferServiceTest.java](file:///d:/projects/mini-digital-banking-platform/reference/spring-account-transfer/src/test/java/com/vladmihalcea/spring/transfer/service/TransferServiceTest.java)
> - Idempotent write guard → [LedgerEntryService.java](file:///d:/projects/mini-digital-banking-platform/reference/microservice-fintech/ledger-service/src/main/java/com/walletra/ledger_service/services/LedgerEntryService.java)

##### 🔴 RED
**File:** [TransferControllerTest.java](file:///d:/projects/mini-digital-banking-platform/app/backend/controller/src/test/java/com/minibank/controller/api/transfer/TransferControllerTest.java)
- Verify existing: success, insufficient funds, ownership, replay tests
- Add test: `transfer_sameKeyDifferentPayload_returns409WithConflictError()`
- Add test: `transfer_selfTransfer_returns400()`

**File:** [TransferServiceImplTest.java](file:///d:/projects/mini-digital-banking-platform/app/backend/application/src/test/java/com/minibank/application/transfer/TransferServiceImplTest.java)
- Add test: `transfer_sameKeyDifferentPayload_throwsConflictException()`
- Verify: debit and credit ledger entries are atomic (already documented as passing)

**File:** [TransferIdempotencyIT.java](file:///d:/projects/mini-digital-banking-platform/app/backend/start/src/test/java/com/minibank/start/TransferIdempotencyIT.java)
- Add integration test: `transfer_sameKeyDifferentPayload_returns409()`
- Verify: replay returns original response

##### 🟢 GREEN
#### [MODIFY] [TransferServiceImpl.java](file:///d:/projects/mini-digital-banking-platform/app/backend/application/src/main/java/com/minibank/application/transfer/TransferServiceImpl.java)
- Add payload hash comparison on duplicate idempotency key
- Throw `ConflictException` when key matches but payload differs

##### 🔄 REFACTOR
- Extract idempotency check to a reusable `IdempotencyGuard` if deposit/withdraw will also use it

---

#### Wave 2.4 — Transaction History as Ledger List (Slice 08)

##### 🔴 RED
**File:** [TransactionControllerTest.java](file:///d:/projects/mini-digital-banking-platform/app/backend/controller/src/test/java/com/minibank/controller/api/transaction/TransactionControllerTest.java)
- Add test: `getTransactionHistory_returnsApiResponseWrappedList_notPaginated()`
- Add test: `getTransactionHistory_emptyAccount_returnsEmptyList()`
- Add test: `getTransactionHistory_foreignAccount_returns403()`

**File:** [TransactionHistoryIT.java](file:///d:/projects/mini-digital-banking-platform/app/backend/start/src/test/java/com/minibank/start/TransactionHistoryIT.java)
- Verify: response shape is `ApiResponse<List<TransactionResponse>>`
- Add test: `getHistory_afterDepositWithdrawTransfer_allEntriesPresent()`

##### 🟢 GREEN
- Ensure controller returns `ApiResponse<List<TransactionResponse>>` (not paginated)
- Remove any server-side total-count logic if present

##### 🔄 REFACTOR
- Document `// Phase 2: Add cursor-based pagination` comment in controller

---

### Phase 3 — Security & Auth (Slices 04, 09, 10)
*Dependency: Phases 1-2 (core domain stable)*

---

#### Wave 3.1 — Refresh Token & Session Lifecycle (Slice 04)

> 📎 **References** (primary reuse opportunity):
> - `RefreshToken` entity shape → [Money-Transfer-Service-API/RefreshToken.java](file:///d:/projects/mini-digital-banking-platform/reference/Money-Transfer-Service-API/src/main/java/com/banquemisr/moneytransactionservice/model/RefreshToken.java)
> - `RefreshTokenService` create/verify flow → [RefreshTokenService.java](file:///d:/projects/mini-digital-banking-platform/reference/Money-Transfer-Service-API/src/main/java/com/banquemisr/moneytransactionservice/service/impl/RefreshTokenService.java)
> - Login → JWT + refresh token response → [AuthenticatorService.java#login](file:///d:/projects/mini-digital-banking-platform/reference/Money-Transfer-Service-API/src/main/java/com/banquemisr/moneytransactionservice/service/impl/AuthenticatorService.java#L70-L87)
> - Refresh → verify → new JWT → [AuthenticatorService.java#refreshToken](file:///d:/projects/mini-digital-banking-platform/reference/Money-Transfer-Service-API/src/main/java/com/banquemisr/moneytransactionservice/service/impl/AuthenticatorService.java#L100-L115)
> - Logout → blacklist token → [BlackListedTokens.java](file:///d:/projects/mini-digital-banking-platform/reference/Money-Transfer-Service-API/src/main/java/com/banquemisr/moneytransactionservice/model/BlackListedTokens.java)

##### 🔴 RED
**File:** [AuthControllerTest.java](file:///d:/projects/mini-digital-banking-platform/app/backend/controller/src/test/java/com/minibank/controller/api/auth/AuthControllerTest.java)
- Add test: `refreshToken_validRefresh_returnsNewAccessToken()`
- Add test: `refreshToken_expiredRefresh_returns401()`
- Add test: `refreshToken_revokedRefresh_returns401()`
- Add test: `logout_validToken_returns204()`
- Add test: `logout_invalidToken_returns401()`

**File:** [AuthServiceImplTest.java](file:///d:/projects/mini-digital-banking-platform/app/backend/application/src/test/java/com/minibank/application/user/AuthServiceImplTest.java)
- Add test: `refresh_validToken_generatesNewAccessToken()`
- Add test: `refresh_expiredToken_throwsAuthException()`
- Add test: `logout_blacklistsRefreshToken()`

**File:** [JwtProviderTest.java](file:///d:/projects/mini-digital-banking-platform/app/backend/application/src/test/java/com/minibank/application/security/JwtProviderTest.java)
- Add test: `generateRefreshToken_longerExpiry_thanAccessToken()`
- Add test: `validateRefreshToken_validToken_returnsTrue()`

##### 🟢 GREEN
#### [NEW] `RefreshToken.java` in `domain/src/main/java/com/minibank/domain/user/`
#### [NEW] `RefreshTokenRepository.java` in `domain/src/main/java/com/minibank/domain/user/`
#### [NEW] `RefreshTokenEntity.java` in `infrastructure/src/main/java/com/minibank/infrastructure/user/`
#### [MODIFY] [AuthController.java](file:///d:/projects/mini-digital-banking-platform/app/backend/controller/src/main/java/com/minibank/controller/api/auth/AuthController.java)
- Add `POST /api/auth/refresh` endpoint
- Add `POST /api/auth/logout` endpoint
#### [MODIFY] [AuthServiceImpl.java](file:///d:/projects/mini-digital-banking-platform/app/backend/application/src/main/java/com/minibank/application/user/AuthServiceImpl.java)
- Add `refresh()` and `logout()` methods
#### [MODIFY] [JwtProvider.java](file:///d:/projects/mini-digital-banking-platform/app/backend/application/src/main/java/com/minibank/application/security/JwtProvider.java)
- Add refresh token generation and validation

#### [NEW] DB migration: `V{next}__add_refresh_tokens.sql`

##### 🔄 REFACTOR
- Extract token lifecycle into `TokenLifecycleService` if complexity grows

---

#### Wave 3.2 — Admin Framework (Slice 09)

##### 🔴 RED
**File:** `[NEW] AdminUserControllerTest.java` in `controller/src/test/java/com/minibank/controller/api/admin/`
- Add test: `listUsers_asAdmin_returns200WithUserList()`
- Add test: `listUsers_asCustomer_returns403()`
- Add test: `suspendAccount_asAdmin_withReason_returns200()`
- Add test: `suspendAccount_asAdmin_withoutReason_returns400()`
- Add test: `activateAccount_asAdmin_withReason_returns200()`
- Add test: `closeAccount_asAdmin_withReason_returns200()`

**File:** `[NEW] AdminAccountControllerTest.java` in `controller/src/test/java/com/minibank/controller/api/admin/`
- Add test: `listAllAccounts_asAdmin_returns200()`
- Add test: `changeAccountStatus_asAdmin_returns200WithAuditReason()`

**File:** `[NEW] AdminServiceImplTest.java` in `application/src/test/java/com/minibank/application/admin/`
- Add test: `suspendAccount_recordsReasonAndActor()`
- Add test: `listUsers_returnsAllUsers()`

##### 🟢 GREEN
#### [NEW] `AdminController.java` in `controller/src/main/java/com/minibank/controller/api/admin/`
#### [NEW] `AdminService.java` / `AdminServiceImpl.java` in `application/src/main/java/com/minibank/application/admin/`
#### [MODIFY] [SecurityConfig.java](file:///d:/projects/mini-digital-banking-platform/app/backend/controller/src/main/java/com/minibank/controller/shared/config/SecurityConfig.java)
- Add `/api/admin/**` path restricted to `ADMIN` role

#### [MODIFY] [Role.java](file:///d:/projects/mini-digital-banking-platform/app/backend/domain/src/main/java/com/minibank/domain/user/Role.java)
- Ensure `ADMIN` role exists

##### 🔄 REFACTOR
- Ensure all admin actions accept a mandatory `reason` field for audit trail

---

#### Wave 3.3 — Audit Log Table & Events (Slice 10)

> 📎 **References**:
> - `LedgerEntry` model for audit entity shape → [LedgerEntry.java](file:///d:/projects/mini-digital-banking-platform/reference/microservice-fintech/ledger-service/src/main/java/com/walletra/ledger_service/models/LedgerEntry.java)
> - Idempotent audit write guard pattern → [LedgerEntryService.java](file:///d:/projects/mini-digital-banking-platform/reference/microservice-fintech/ledger-service/src/main/java/com/walletra/ledger_service/services/LedgerEntryService.java)
> - `Direction` enum (DEBIT/CREDIT) → adapt for audit `AuditAction` enum
> - Exception handling coverage → [MoneyTransferServiceExceptionHandler.java](file:///d:/projects/mini-digital-banking-platform/reference/Money-Transfer-Service-API/src/main/java/com/banquemisr/moneytransactionservice/exception/MoneyTransferServiceExceptionHandler.java)

##### 🔴 RED
**File:** `[NEW] AuditLogTest.java` in `domain/src/test/java/com/minibank/domain/audit/`
- Add test: `createAuditEntry_allFieldsPresent()`
- Add test: `createAuditEntry_nullActor_throwsValidation()`
- Add test: `auditAction_containsExpectedValues()`

**File:** `[NEW] AuditServiceImplTest.java` in `application/src/test/java/com/minibank/application/audit/`
- Add test: `logAuthEvent_persistsEntry()`
- Add test: `logMoneyMovement_persistsWithCorrelationId()`
- Add test: `logAdminAction_includesReasonField()`
- Add test: `logSecurityFailure_persistsEntry()`

**File:** `[NEW] AuditLogRepositoryIT.java` in `infrastructure/src/test/java/com/minibank/infrastructure/audit/`
- Add test: `save_andFindByCorrelationId_returnsEntry()`

##### 🟢 GREEN
#### [NEW] `AuditLog.java` in `domain/src/main/java/com/minibank/domain/audit/`
- Fields: `id`, `actor`, `target`, `action`, `result`, `correlationId`, `reason`, `timestamp`
#### [NEW] `AuditAction.java` enum in `domain/src/main/java/com/minibank/domain/audit/`
- Values: `LOGIN`, `LOGOUT`, `REGISTER`, `DEPOSIT`, `WITHDRAW`, `TRANSFER`, `ACCOUNT_CREATE`, `ACCOUNT_SUSPEND`, `ACCOUNT_CLOSE`, `ADMIN_STATUS_CHANGE`, `AUTH_FAILURE`
#### [NEW] `AuditLogRepository.java` in `domain/src/main/java/com/minibank/domain/audit/`
#### [NEW] `AuditLogEntity.java` in `infrastructure/src/main/java/com/minibank/infrastructure/audit/`
#### [NEW] `AuditLogRepositoryAdapter.java` in `infrastructure/src/main/java/com/minibank/infrastructure/audit/`
#### [NEW] `AuditService.java` / `AuditServiceImpl.java` in `application/src/main/java/com/minibank/application/audit/`
#### [NEW] DB migration: `V{next}__add_audit_log.sql`

##### 🔄 REFACTOR
- Wire audit logging into existing services via Spring AOP or event listeners (use `@TransactionalEventListener`)

---

### Phase 4 — API Contract & Documentation (Slices 11, 12)
*Dependency: Phases 1-3 (all endpoints stable)*

---

#### Wave 4.1 — OpenAPI & Postman Contract (Slice 11)

##### 🔴 RED — Contract Tests
**File:** `[NEW] OpenApiContractTest.java` in `start/src/test/java/com/minibank/start/`
- Add test: `openApiSpec_containsAllAuthEndpoints()`
- Add test: `openApiSpec_containsAllAccountEndpoints()`
- Add test: `openApiSpec_containsAllTransactionEndpoints()`
- Add test: `openApiSpec_containsAllTransferEndpoints()`
- Add test: `openApiSpec_containsAllAdminEndpoints()`
- Add test: `openApiSpec_containsErrorResponseSchemas()`

##### 🟢 GREEN
#### [MODIFY] [OpenApiConfig.java](file:///d:/projects/mini-digital-banking-platform/app/backend/start/src/main/java/com/minibank/start/config/OpenApiConfig.java)
- Add comprehensive schema definitions for all endpoints
- Add response envelope schemas (`ApiResponse`, `ApiError`, `FieldViolation`)

#### [MODIFY] OpenAPI YAML / Swagger annotations on all controllers

##### 🔄 REFACTOR
- Generate Postman collection from OpenAPI spec

---

#### Wave 4.2 — API/UI Contract Matrix & Frontend Types (Slice 12)

##### 🔴 RED
**File (Frontend):** `[NEW] api-types.test.ts` in `frontend/src/__tests__/`
- Add test: `AccountResponse type matches backend envelope`
- Add test: `TransactionResponse type matches backend list envelope`
- Add test: `AuthResponse type includes accessToken and refreshToken`
- Add test: `ApiResponse wrapper has success, data, error, meta fields`

**File (Frontend):** `[NEW] account.api.test.ts` in `frontend/src/__tests__/`
- Add test: `createAccount sends accountType in request body`
- Add test: `getTransactions returns List not PaginatedResponse`

##### 🟢 GREEN
#### [MODIFY] [api.types.ts](file:///d:/projects/mini-digital-banking-platform/app/frontend/src/types/api.types.ts)
- Align `ApiResponse<T>` wrapper with backend `ApiResponse<T>`
- Add `accountType` to `Account` type
- Remove `PaginatedResponse<T>` for transaction history

#### [MODIFY] [transaction.api.ts](file:///d:/projects/mini-digital-banking-platform/app/frontend/src/api/transaction.api.ts)
- Change return type from `PaginatedResponse<Transaction>` to `ApiResponse<Transaction[]>`

#### [MODIFY] [account.api.ts](file:///d:/projects/mini-digital-banking-platform/app/frontend/src/api/account.api.ts)
- Add `accountType` to create account request

##### 🔄 REFACTOR
- Extract shared type definitions into a `types/api-contract.ts` single source of truth

---

### Phase 5 — Frontend Alignment (Slices 13, 14)
*Dependency: Phase 4 (types aligned)*

---

#### Wave 5.1 — UI Screen Specs & Behavior (Slice 13)

##### 🔴 RED
**Frontend component tests (Vitest):**
- Add test: `AccountCard displays accountType badge`
- Add test: `TransferForm validates required fields and shows inline errors`
- Add test: `DepositForm shows success toast on submission`
- Add test: `WithdrawForm shows insufficient funds error`
- Add test: `TransactionsTable renders list without pagination controls`
- Add test: `Navigation highlights active route`

##### 🟢 GREEN
- Fix each component to match the screen spec documentation
- Ensure forms show validation errors, disabled states, and success feedback

##### 🔄 REFACTOR
- Extract shared form patterns into a `FormField` wrapper component
- Ensure animations are tied to component state changes

---

#### Wave 5.2 — Accessibility & Responsive Quality (Slice 14)

##### 🔴 RED
**File:** `[NEW] accessibility.spec.ts` in `frontend/e2e/`
- Add test: `login form has associated labels for all inputs`
- Add test: `keyboard navigation through main flows works`
- Add test: `error messages are associated with inputs via aria-describedby`
- Add test: `focus order follows visual order`
- Add test: `color contrast meets WCAG AA for all text`

**File:** `[NEW] responsive.spec.ts` in `frontend/e2e/`
- Add test: `mobile viewport renders single column layout`
- Add test: `desktop viewport renders full sidebar navigation`
- Add test: `tablet viewport collapses navigation to hamburger`

##### 🟢 GREEN
- Fix label associations, ARIA attributes, focus management
- Add responsive breakpoints per [DESIGN.md](file:///d:/projects/mini-digital-banking-platform/DESIGN.md) specifications

##### 🔄 REFACTOR
- Add `axe-core` integration for automated accessibility scanning in CI

---

### Phase 6 — DevOps & Quality Gates (Slices 15, 16, 17)
*Dependency: Phases 1-5 (all code stable)*

---

#### Wave 6.1 — Real Backend E2E (Slice 15)

##### 🔴 RED
**File:** `[NEW] real-stack-e2e.spec.ts` in `frontend/e2e/`
- Add test: `register → login → create account → deposit → withdraw → transfer → view history`
- Add test: `concurrent deposits maintain balance consistency`
- Add test: `unauthorized access is rejected at all protected endpoints`

**Setup:**
- Define test data factories for users, accounts, transactions
- Define cleanup hooks (truncate test data after suite)

##### 🟢 GREEN
- Configure Playwright to target real backend (Docker Compose backend + PostgreSQL)
- Separate `playwright.config.real.ts` from mocked config

##### 🔄 REFACTOR
- Extract test utilities into `e2e/helpers/` directory

---

#### Wave 6.2 — Docker Compose Smoke (Slice 16)

##### 🔴 RED
**File:** `[NEW] docker-smoke.test.sh` (shell-based smoke test)
- Test: `docker compose up --build` exits cleanly
- Test: PostgreSQL health check passes
- Test: Backend `/actuator/health` returns `UP`
- Test: Frontend serves HTML on port 3000
- Test: Full business flow via `curl` (register → login → create → deposit → transfer)

##### 🟢 GREEN
- Fix any Docker build failures
- Ensure environment variables are correct in [docker-compose.yml](file:///d:/projects/mini-digital-banking-platform/docker-compose.yml)

##### 🔄 REFACTOR
- Add health check to Docker Compose for both backend and frontend services

---

#### Wave 6.3 — CI Gates & Release Evidence (Slice 17)

##### 🔴 RED
**File:** `[NEW or MODIFY] .github/workflows/ci.yml`
- Gate: Backend unit tests pass (`mvn test`)
- Gate: Backend integration tests pass (`mvn verify`)
- Gate: Frontend lint passes (`npm run lint`)
- Gate: Frontend type check passes (`npx tsc --noEmit`)
- Gate: Frontend build passes (`npm run build`)
- Gate: Frontend unit tests pass (`npm run test`)
- Gate: Docker Compose smoke passes

##### 🟢 GREEN
- Fix all blocking test failures
- Make integration gate blocking (not just informational)

##### 🔄 REFACTOR
- Add JaCoCo coverage threshold enforcement
- Add test summary report generation

---

## Test Pyramid Strategy

```
         ╱╲
        ╱  ╲        E2E (Playwright real-stack) — 5-10 tests
       ╱────╲       Smoke tests, critical business flows
      ╱      ╲
     ╱────────╲     Integration (Testcontainers) — 20-30 tests
    ╱          ╲    Repository, service-to-DB, API-to-DB
   ╱────────────╲
  ╱              ╲  Controller/API (MockMvc) — 40-60 tests
 ╱────────────────╲ Request/response shapes, auth, validation
╱                  ╲
╱────────────────────╲  Unit (JUnit/Vitest) — 80-120 tests
                        Domain, services, utilities, components
```

---

## Verification Plan

### Automated Tests
```bash
# Backend unit tests
cd app/backend && mvn test -pl domain,application,controller

# Backend integration tests (requires Docker for Testcontainers)
cd app/backend && mvn verify -pl infrastructure,start

# Frontend unit tests
cd app/frontend && npm run test

# Frontend lint + type check
cd app/frontend && npm run lint && npx tsc --noEmit

# Frontend E2E (mocked)
cd app/frontend && npx playwright test

# Frontend E2E (real-stack, requires docker compose up)
cd app/frontend && npx playwright test --config=playwright.config.real.ts

# Docker Compose smoke
docker compose up --build -d && ./scripts/smoke-test.sh
```

### Manual Verification
- Run Docker Compose locally and complete full banking flow in browser
- Verify Swagger UI at `/swagger-ui.html` shows all endpoints
- Verify admin endpoints are restricted to admin role

---

## Execution Order Summary

| Wave | Slices | Focus | Test Types | Est. Tests |
|------|--------|-------|------------|------------|
| 1.1 | 02 | AccountType + VND | Unit | ~12 |
| 1.2 | 02 | State Machine | Unit | ~9 |
| 1.3 | 03 | Ledger Invariants | Unit (verify) | ~4 |
| 2.1 | 05 | Account API | Unit + Controller | ~8 |
| 2.2 | 06 | Deposit/Withdraw | Unit + Controller | ~8 |
| 2.3 | 07 | Transfer Conflict | Unit + Controller + IT | ~6 |
| 2.4 | 08 | History List | Controller + IT | ~4 |
| 3.1 | 04 | Refresh/Logout | Unit + Controller | ~10 |
| 3.2 | 09 | Admin Framework | Unit + Controller | ~10 |
| 3.3 | 10 | Audit Log | Unit + IT | ~8 |
| 4.1 | 11 | OpenAPI Contract | Contract | ~6 |
| 4.2 | 12 | Frontend Types | Unit | ~6 |
| 5.1 | 13 | UI Behavior | Component | ~6 |
| 5.2 | 14 | A11y/Responsive | E2E | ~8 |
| 6.1 | 15 | Real E2E | E2E | ~3 |
| 6.2 | 16 | Docker Smoke | Shell | ~5 |
| 6.3 | 17 | CI Gates | CI config | ~7 |
| **Total** | | | | **~120** |

### Excluded Slices (Already Completed)
- **Slice 01** — Documentation Control (Completed)
- **Slice 18** — Operations & Handover (continuous, updated as waves complete)
- **Slice 19** — Microservices Entry Gate (Completed, gated)
- **Slice 20** — Kafka/VPS/AWS Roadmap (Completed, deferred)

---

## Phase 7 — Code Review & Quality Audit
*Dependency: After each Phase (1-6) completes, run before proceeding to the next phase.*

Two complementary review passes are applied at each phase boundary.

---

### 7.1 — Java Reviewer (`/java-reviewer`)

**Skill:** [java-reviewer](file:///C:/Users/NITRO/.gemini/config/skills/cc-agent-java-reviewer/SKILL.md)

**When:** After completing any backend wave (Phases 1, 2, 3, 4.1, 6).

**Execution steps:**
1. Run `git diff -- '*.java'` to see changes since last review
2. Run `mvn verify -q` from `app/backend/` to confirm build + tests pass
3. Review all modified `.java` files against the priority checklist:

**CRITICAL checks (block if found):**
- SQL injection: no string concat in `@Query`
- Hardcoded secrets: no API keys in source
- Missing `@Valid` on `@RequestBody` params
- Swallowed exceptions (empty catch blocks)
- `.get()` on Optional without `.orElseThrow()`
- Wrong HTTP status codes

**HIGH checks (require fix):**
- Field injection (`@Autowired` on fields) → require constructor injection
- Business logic in controllers → delegate to service
- `@Transactional` on controller/repo instead of service
- Missing `@Transactional(readOnly = true)` on read methods
- JPA entity exposed directly in response → use DTO/record
- N+1 queries (FetchType.EAGER on collections)

**MEDIUM checks (warning):**
- Mutable singleton fields in `@Service`
- `@SpringBootTest` for unit tests (use `@WebMvcTest`, `@DataJpaTest`)
- Missing Mockito extension
- Idempotency key checked after processing (must be before)
- Missing state transition guards on account lifecycle

**Diagnostic commands:**
```bash
cd app/backend
git diff -- '*.java'
mvn verify -q
grep -rn "@Autowired" src/main/java --include="*.java"
grep -rn "FetchType.EAGER" src/main/java --include="*.java"
mvn spotbugs:check
```

**Approval criteria:**
- ✅ **Approve**: No CRITICAL or HIGH issues
- ⚠️ **Warning**: MEDIUM issues only — log and fix in refactor
- 🛑 **Block**: CRITICAL or HIGH found — fix before proceeding

---

### 7.2 — BMAD Code Review (`/bmad-code-review`)

**Skill:** [bmad-code-review](file:///d:/projects/mini-digital-banking-platform/.agents/skills/bmad-code-review/SKILL.md)

**When:** After completing each full Phase (1, 2, 3, 4, 5, 6).

**Execution steps:**
1. Load config from `_bmad/bmm/config.yaml`
2. Gather context: diff, modified files, project context
3. Run 3 parallel adversarial review layers:

**Layer 1 — Blind Hunter:**
- Scan for code that "looks wrong" without knowing the intent
- Find dead code, unused imports, orphan variables
- Detect copy-paste errors and inconsistent naming

**Layer 2 — Edge Case Hunter:**
- Find missing null checks, boundary conditions
- Identify race conditions in concurrent paths
- Spot missing error handling on I/O boundaries
- Check for missing cleanup in test `@AfterEach`

**Layer 3 — Acceptance Auditor:**
- Verify implementation matches execution slice done-evidence
- Confirm all `[ ]` tasks in the slice are addressed
- Check that tests cover documented acceptance criteria
- Verify no slice requirements were silently dropped

**Triage output:**
- 🔴 **Must Fix** — security, data integrity, acceptance gaps
- 🟡 **Should Fix** — code quality, test coverage, naming
- 🟢 **Nice to Have** — style, documentation, minor DRY

**Process:**
1. Run the review after each Phase
2. Fix all 🔴 findings before moving to next Phase
3. Log 🟡 findings as tech debt — address in REFACTOR step of next wave
4. 🟢 findings are optional but encouraged

---

### 7.3 — Review Schedule

| After Phase | java-reviewer | bmad-code-review | Gate |
|---|---|---|---|
| Phase 1 (Domain) | ✅ Backend domain/entity changes | ✅ Full review | Must pass before Phase 2 |
| Phase 2 (Money Movement) | ✅ Service/controller changes | ✅ Full review | Must pass before Phase 3 |
| Phase 3 (Security/Auth) | ✅ Auth/admin/audit code | ✅ Full review | Must pass before Phase 4 |
| Phase 4 (API Contract) | ✅ OpenAPI/annotation changes | ⬜ Light review | Advisory only |
| Phase 5 (Frontend) | ⬜ N/A (TypeScript) | ✅ Full review | Must pass before Phase 6 |
| Phase 6 (DevOps) | ⬜ N/A | ✅ Full review | Must pass before docs refresh |

---

## Phase 8 — Documentation Refresh (`/refresh-project-docs`)
*Dependency: All Phases 1-7 complete. All code reviews pass.*

**Skill:** [refresh-project-docs](file:///d:/projects/mini-digital-banking-platform/.agents/skills/refresh-project-docs/SKILL.md)

**Mode:** `Docs execution` — inspect the repo and update docs directly.

---

### 8.1 — Inventory Documentation Surface

Scan and identify all docs that need updating:

| Document Group | Path | Update Trigger |
|---|---|---|
| Project README | `README.md` (root) | Stack, setup, API changes |
| Backend README | `app/backend/README.md` | Module, build, test changes |
| Frontend README | `app/frontend/README.md` | Build, route, component changes |
| API Contract | `docs/05-api/api-contract.md` | New endpoints (refresh, logout, admin) |
| Detailed API Contract | `docs/05-api/detailed-api-contract.md` | Request/response shape changes |
| API/UI Contract Matrix | `docs/05-api/api-ui-contract-matrix.md` | Frontend type alignment |
| DB Schema | `docs/06-database/db-schema.md` | New tables (refresh_tokens, audit_log) |
| Data Dictionary | `docs/06-database/data-dictionary.md` | New columns (account_type) |
| Security Architecture | `docs/04-architecture/security-architecture.md` | Refresh/logout/blacklist |
| Security Checklist | `docs/04-architecture/security-checklist.md` | Items resolved |
| Test Plan | `docs/09-testing/test-plan.md` | New test categories |
| Test Summary | `docs/09-testing/test-summary-report.md` | Latest run evidence |
| Known Issues | `docs/12-handover/known-issues.md` | Resolved vs remaining |
| Current Status | `docs/00-overview/current-implementation-status.md` | Overall progress |
| OpenAPI | `docs/05-api/openapi.yaml` | Schema completeness |
| Postman Notes | `docs/05-api/postman-collection-notes.md` | New endpoints |
| Handover | `docs/12-handover/handover-document.md` | Final state |
| Operations Guide | `docs/11-operations/operations-guide.md` | New audit/admin ops |

---

### 8.2 — Rebuild Current State from Code

Treat the repository as the source of truth:
1. Check `pom.xml` for actual dependencies and Spring Boot version
2. Check `package.json` for actual frontend dependencies
3. Check migration files for actual DB schema
4. Check controller annotations for actual endpoint paths
5. Check test output for actual pass/fail counts
6. Compare existing docs against code — flag stale content

---

### 8.3 — Apply Evergreen Rewrites

Rules (from skill spec):
- ✅ Describe the present state, not the history of how it changed
- ✅ Remove stale wording instead of narrating the transition
- ✅ Preserve the project's voice and structure
- ✅ Update every relevant doc file that carries affected info
- ❌ No `"we added"`, `"now supports"`, `"recently"`, `"has been updated"`

---

### 8.4 — Verify Consistency

1. All commands and examples match the real interface
2. Options and config names match current code
3. Duplicated docs agree with each other
4. Stale statements and contradictions are removed
5. Links still resolve (run link checker on `docs/`)

---

### 8.5 — Update Execution Slices

After all code and docs are refreshed, update each execution slice:
- Mark completed `[ ]` tasks as `[x]`
- Update "Done evidence" sections with actual results
- Update "Current repo gap" notes to reflect resolved items
- Change slice status from `In Progress` → `Completed` where applicable

---

## Execution Order Summary (Updated)

| Wave | Slices | Focus | Test Types | Est. Tests |
|------|--------|-------|------------|------------|
| 1.1 | 02 | AccountType + VND | Unit | ~12 |
| 1.2 | 02 | State Machine | Unit | ~9 |
| 1.3 | 03 | Ledger Invariants | Unit (verify) | ~4 |
| **Review Gate** | — | `/java-reviewer` + `/bmad-code-review` | — | — |
| 2.1 | 05 | Account API | Unit + Controller | ~8 |
| 2.2 | 06 | Deposit/Withdraw | Unit + Controller | ~8 |
| 2.3 | 07 | Transfer Conflict | Unit + Controller + IT | ~6 |
| 2.4 | 08 | History List | Controller + IT | ~4 |
| **Review Gate** | — | `/java-reviewer` + `/bmad-code-review` | — | — |
| 3.1 | 04 | Refresh/Logout | Unit + Controller | ~10 |
| 3.2 | 09 | Admin Framework | Unit + Controller | ~10 |
| 3.3 | 10 | Audit Log | Unit + IT | ~8 |
| **Review Gate** | — | `/java-reviewer` + `/bmad-code-review` | — | — |
| 4.1 | 11 | OpenAPI Contract | Contract | ~6 |
| 4.2 | 12 | Frontend Types | Unit | ~6 |
| **Review Gate** | — | `/java-reviewer` (light) | — | — |
| 5.1 | 13 | UI Behavior | Component | ~6 |
| 5.2 | 14 | A11y/Responsive | E2E | ~8 |
| **Review Gate** | — | `/bmad-code-review` | — | — |
| 6.1 | 15 | Real E2E | E2E | ~3 |
| 6.2 | 16 | Docker Smoke | Shell | ~5 |
| 6.3 | 17 | CI Gates | CI config | ~7 |
| **Review Gate** | — | `/bmad-code-review` (final) | — | — |
| **8.0** | All | `/refresh-project-docs` | — | — |
| **Total** | | | | **~120** |
