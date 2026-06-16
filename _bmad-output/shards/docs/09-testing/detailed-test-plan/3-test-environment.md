# 3. Test Environment

## 3.1 Unit Test Environment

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

## 3.2 Integration Test Environment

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

## 3.3 Environment Variables for Tests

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
