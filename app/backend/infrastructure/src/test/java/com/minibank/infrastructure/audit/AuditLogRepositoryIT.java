package com.minibank.infrastructure.audit;

import com.minibank.domain.audit.AuditAction;
import com.minibank.domain.audit.AuditLog;
import com.minibank.domain.audit.AuditResult;
import com.minibank.infrastructure.AbstractPostgresIT;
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
@Import(AuditLogRepositoryAdapter.class)
@EnableJpaRepositories(basePackageClasses = AuditLogJpaRepository.class)
@EntityScan(basePackageClasses = AuditLogEntity.class)
class AuditLogRepositoryIT extends AbstractPostgresIT {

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
    AuditLogRepositoryAdapter repository;

    @Autowired
    AuditLogJpaRepository jpa;

    @Test
    void saveAndFindByCorrelationIdReturnsEntry() {
        jpa.deleteAll();
        AuditLog entry = new AuditLog(
            UUID.randomUUID(),
            "actor-1",
            "account-1",
            AuditAction.ADMIN_STATUS_CHANGE,
            AuditResult.SUCCESS,
            "cid-audit",
            "Risk review",
            Instant.parse("2026-05-01T10:00:00Z"));

        repository.save(entry);

        assertThat(repository.findByCorrelationId("cid-audit"))
            .singleElement()
            .satisfies(found -> {
                assertThat(found.actor()).isEqualTo("actor-1");
                assertThat(found.action()).isEqualTo(AuditAction.ADMIN_STATUS_CHANGE);
                assertThat(found.reason()).isEqualTo("Risk review");
            });
    }
}
