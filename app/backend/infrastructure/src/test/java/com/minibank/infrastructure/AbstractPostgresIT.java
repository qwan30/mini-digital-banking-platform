package com.minibank.infrastructure;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Base class for integration tests that require a real PostgreSQL instance.
 *
 * <p>A single container is shared across all tests in the JVM (started lazily,
 * stopped automatically when the JVM exits) to amortise the ~3s startup cost.
 * Subclasses that need Spring autoconfiguration should expose connection
 * properties via {@code @DynamicPropertySource}.</p>
 */
@Testcontainers
public abstract class AbstractPostgresIT {

    protected static final PostgreSQLContainer<?> POSTGRES =
        new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("minibank_test")
            .withUsername("minibank")
            .withPassword("minibank")
            .withReuse(true);

    static {
        POSTGRES.start();
    }

    protected static String jdbcUrl() {
        return POSTGRES.getJdbcUrl();
    }

    protected static String username() {
        return POSTGRES.getUsername();
    }

    protected static String password() {
        return POSTGRES.getPassword();
    }
}
