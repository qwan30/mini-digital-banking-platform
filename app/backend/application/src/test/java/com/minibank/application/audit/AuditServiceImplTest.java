package com.minibank.application.audit;

import com.minibank.domain.audit.AuditAction;
import com.minibank.domain.audit.AuditLog;
import com.minibank.domain.audit.AuditLogRepository;
import com.minibank.domain.audit.AuditResult;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuditServiceImplTest {

    private final AuditLogRepository auditLogs = mock(AuditLogRepository.class);
    private final AuditServiceImpl service = new AuditServiceImpl(auditLogs);

    @Test
    void logAuthEventPersistsEntry() {
        when(auditLogs.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.logAuthEvent(UUID.fromString("11111111-1111-1111-1111-111111111111"),
            AuditAction.LOGIN, AuditResult.SUCCESS, "cid-auth", "login accepted");

        AuditLog saved = captureSavedEntry();
        assertThat(saved.actor()).isEqualTo("11111111-1111-1111-1111-111111111111");
        assertThat(saved.action()).isEqualTo(AuditAction.LOGIN);
        assertThat(saved.result()).isEqualTo(AuditResult.SUCCESS);
        assertThat(saved.correlationId()).isEqualTo("cid-auth");
    }

    @Test
    void logMoneyMovementPersistsWithCorrelationId() {
        when(auditLogs.save(any())).thenAnswer(inv -> inv.getArgument(0));
        UUID actorId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();

        service.logMoneyMovement(actorId, accountId, AuditAction.DEPOSIT,
            AuditResult.SUCCESS, "cid-money", "deposit completed");

        AuditLog saved = captureSavedEntry();
        assertThat(saved.actor()).isEqualTo(actorId.toString());
        assertThat(saved.target()).isEqualTo(accountId.toString());
        assertThat(saved.action()).isEqualTo(AuditAction.DEPOSIT);
        assertThat(saved.correlationId()).isEqualTo("cid-money");
    }

    @Test
    void logAdminActionIncludesReasonField() {
        when(auditLogs.save(any())).thenAnswer(inv -> inv.getArgument(0));
        UUID actorId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();

        service.logAdminAction(actorId, accountId, AuditAction.ADMIN_STATUS_CHANGE,
            AuditResult.SUCCESS, "cid-admin", "Risk review");

        AuditLog saved = captureSavedEntry();
        assertThat(saved.actor()).isEqualTo(actorId.toString());
        assertThat(saved.target()).isEqualTo(accountId.toString());
        assertThat(saved.reason()).isEqualTo("Risk review");
    }

    @Test
    void logSecurityFailurePersistsEntry() {
        when(auditLogs.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.logSecurityFailure("anonymous", "/api/v1/admin/users",
            AuditAction.AUTH_FAILURE, "cid-security", "Access denied");

        AuditLog saved = captureSavedEntry();
        assertThat(saved.actor()).isEqualTo("anonymous");
        assertThat(saved.target()).isEqualTo("/api/v1/admin/users");
        assertThat(saved.action()).isEqualTo(AuditAction.AUTH_FAILURE);
        assertThat(saved.result()).isEqualTo(AuditResult.FAILURE);
    }

    private AuditLog captureSavedEntry() {
        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogs).save(captor.capture());
        return captor.getValue();
    }
}
