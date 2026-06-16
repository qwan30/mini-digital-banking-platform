# 4. Unit Tests — Service Layer

## 4.1 AuthService Unit Tests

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

## 4.2 AccountService Unit Tests

| TC ID  | Test Case                                                   | Input                            | Expected Result                                            | Priority |
|--------|-------------------------------------------------------------|----------------------------------|------------------------------------------------------------|----------|
| TC-010 | `createAccount_validInput_returnsAccountDto`                | Authenticated userId, currency   | AccountDto with balance=0, status=ACTIVE                   | Must     |
| TC-011 | `createAccount_generatesUniqueAccountNumber`                | Two sequential calls             | Two distinct `accountNumber` values                        | Must     |
| TC-012 | `getAccount_callerIsOwner_returnsAccount`                   | AccountId owned by caller        | Account returned                                           | Must     |
| TC-013 | `getAccount_callerIsNotOwner_throwsForbiddenEx`             | AccountId owned by another user  | `ForbiddenException` thrown                                | Must     |
| TC-014 | `getAccount_nonExistentId_throwsNotFoundException`          | Random UUID not in repository    | `ResourceNotFoundException` thrown                         | Must     |

---

## 4.3 TransactionService Unit Tests — Deposit / Withdraw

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

## 4.4 TransactionService Unit Tests — Transfer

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

## 4.5 IdempotencyService Unit Tests

| TC ID  | Test Case                                                         | Input                            | Expected Result                                      | Priority |
|--------|-------------------------------------------------------------------|----------------------------------|------------------------------------------------------|----------|
| TC-060 | `check_keyNotFound_returnsEmpty`                                  | Fresh idempotency key            | `Optional.empty()` returned                          | Must     |
| TC-061 | `check_keyFound_returnsStoredResponse`                            | Key exists in log                | Stored response snapshot returned                    | Must     |
| TC-062 | `store_newKey_persistedToRepository`                              | Fresh key + response snapshot    | `idempotencyLogRepository.save()` called             | Must     |

---
