package com.minibank.infrastructure.user;

import com.minibank.domain.user.User;
import com.minibank.domain.user.UserStatus;
import com.minibank.infrastructure.AbstractPostgresIT;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(UserRepositoryAdapter.class)
@EnableJpaRepositories(basePackages = "com.minibank.infrastructure")
@EntityScan(basePackages = "com.minibank.infrastructure")
class UserRepositoryIT extends AbstractPostgresIT {

    @DynamicPropertySource
    static void registerDataSource(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", AbstractPostgresIT::jdbcUrl);
        r.add("spring.datasource.username", AbstractPostgresIT::username);
        r.add("spring.datasource.password", AbstractPostgresIT::password);
        r.add("spring.flyway.enabled", () -> "true");
        r.add("spring.flyway.locations", () -> "classpath:db/migration");
        r.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    static class TestApp {
    }

    @Autowired
    UserRepositoryAdapter repository;

    @Autowired
    UserJpaRepository jpa;

    @BeforeAll
    static void cleanContainer() {
        // ensure test isolation in shared container
    }

    @Test
    void saveAndFindByIdRoundtrip() {
        jpa.deleteAll();
        Instant now = Instant.now();
        User u = new User(UUID.randomUUID(), "alice@example.com", "$2a$10$hash",
            "Alice", UserStatus.ACTIVE, now, now);

        User saved = repository.save(u);
        assertThat(saved.id()).isEqualTo(u.id());

        var found = repository.findById(u.id());
        assertThat(found).isPresent();
        assertThat(found.get().email()).isEqualTo("alice@example.com");
        assertThat(found.get().status()).isEqualTo(UserStatus.ACTIVE);
    }

    @Test
    void findByEmailReturnsExistingUser() {
        jpa.deleteAll();
        Instant now = Instant.now();
        repository.save(new User(UUID.randomUUID(), "bob@example.com", "$2a$10$h",
            "Bob", UserStatus.ACTIVE, now, now));

        assertThat(repository.findByEmail("bob@example.com")).isPresent();
        assertThat(repository.findByEmail("nope@example.com")).isEmpty();
    }

    @Test
    void existsByEmailReportsCorrectly() {
        jpa.deleteAll();
        Instant now = Instant.now();
        repository.save(new User(UUID.randomUUID(), "carol@example.com", "$2a$10$h",
            "Carol", UserStatus.ACTIVE, now, now));

        assertThat(repository.existsByEmail("carol@example.com")).isTrue();
        assertThat(repository.existsByEmail("nope@example.com")).isFalse();
    }
}
