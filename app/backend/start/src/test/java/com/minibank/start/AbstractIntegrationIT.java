package com.minibank.start;

import com.minibank.domain.user.User;
import com.minibank.domain.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

/**
 * Base class for full-stack integration tests that run against a real PostgreSQL
 * instance managed by Testcontainers.
 *
 * <p>All IT subclasses share a single container per JVM to keep execution fast.
 * The {@code it} profile provides non-mocked datasource configuration.</p>
 */
@SpringBootTest(classes = MinibankApplication.class, webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("it")
@Testcontainers
public abstract class AbstractIntegrationIT {

    @Autowired
    protected UserRepository userRepository;

    protected static final PostgreSQLContainer<?> POSTGRES =
        new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("minibank_it")
            .withUsername("minibank")
            .withPassword("minibank")
            .withReuse(true);

    static {
        POSTGRES.start();
    }

    @DynamicPropertySource
    static void postgresProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    protected void createUser(UUID userId) {
        userRepository.save(User.newUser(
            userId,
            "it-" + userId + "@example.com",
            "$2a$10$integration-test-password-hash",
            "Integration Test User"));
    }
}
