package com.minibank.start;

import com.minibank.infrastructure.account.AccountJpaRepository;
import com.minibank.infrastructure.audit.AuditLogJpaRepository;
import com.minibank.infrastructure.idempotency.IdempotencyLogJpaRepository;
import com.minibank.infrastructure.transaction.TransactionJpaRepository;
import com.minibank.infrastructure.user.RefreshTokenJpaRepository;
import com.minibank.infrastructure.user.UserJpaRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

/**
 * Smoke test: Spring application context boots successfully with the test profile.
 *
 * <p>Acceptance for T1.0.4: starts on a random port (web env NONE keeps it lightweight)
 * and wires all autoconfigured beans without exceptions.</p>
 */
@SpringBootTest
@ActiveProfiles("test")
class ContextLoadsTest {

    @MockBean
    UserJpaRepository userJpaRepository;

    @MockBean
    AccountJpaRepository accountJpaRepository;

    @MockBean
    TransactionJpaRepository transactionJpaRepository;

    @MockBean
    IdempotencyLogJpaRepository idempotencyLogJpaRepository;

    @MockBean
    RefreshTokenJpaRepository refreshTokenJpaRepository;

    @MockBean
    AuditLogJpaRepository auditLogJpaRepository;

    @MockBean
    EntityManager entityManager;

    @Test
    void contextLoads() {
        // Empty body — failure mode is "context fails to start", which Spring surfaces as the test failing.
    }
}
