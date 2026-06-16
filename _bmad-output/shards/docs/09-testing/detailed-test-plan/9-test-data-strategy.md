# 9. Test Data Strategy

## 9.1 Builder / Factory Pattern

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

## 9.2 Test Isolation

- Unit tests: all state is in-memory; no shared mutable state between tests
- Integration tests: each test method is `@Transactional` — rolls back after completion
- Concurrency tests: explicitly clean up test accounts after each test via `@AfterEach`

## 9.3 Sensitive Data

- Test passwords: `Test@1234` (meets validation rules; clearly fake)
- Test emails: `{uuid}@test.minibank.local` (never real addresses)
- JWT secrets in tests: `test-secret-key-at-least-256-bits-long-for-hs256-algorithm` (hardcoded in test config only)

---
