package com.minibank.domain.audit;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AuditLogTest {

    @Test
    void createAuditEntryAllFieldsPresent() {
        UUID id = UUID.randomUUID();
        Instant timestamp = Instant.parse("2026-05-01T10:00:00Z");

        AuditLog entry = new AuditLog(
            id,
            "actor-1",
            "account-1",
            AuditAction.ADMIN_STATUS_CHANGE,
            AuditResult.SUCCESS,
            "correlation-1",
            "Risk review",
            timestamp);

        assertThat(entry.id()).isEqualTo(id);
        assertThat(entry.actor()).isEqualTo("actor-1");
        assertThat(entry.target()).isEqualTo("account-1");
        assertThat(entry.action()).isEqualTo(AuditAction.ADMIN_STATUS_CHANGE);
        assertThat(entry.result()).isEqualTo(AuditResult.SUCCESS);
        assertThat(entry.correlationId()).isEqualTo("correlation-1");
        assertThat(entry.reason()).isEqualTo("Risk review");
        assertThat(entry.timestamp()).isEqualTo(timestamp);
    }

    @Test
    void createAuditEntryNullActorThrowsValidation() {
        assertThatThrownBy(() -> new AuditLog(
            UUID.randomUUID(),
            null,
            "account-1",
            AuditAction.ADMIN_STATUS_CHANGE,
            AuditResult.SUCCESS,
            "correlation-1",
            "Risk review",
            Instant.now()))
            .isInstanceOf(NullPointerException.class)
            .hasMessageContaining("actor");
    }

    @Test
    void auditActionContainsExpectedValues() {
        assertThat(AuditAction.values()).contains(
            AuditAction.LOGIN,
            AuditAction.LOGOUT,
            AuditAction.REGISTER,
            AuditAction.DEPOSIT,
            AuditAction.WITHDRAW,
            AuditAction.TRANSFER,
            AuditAction.ACCOUNT_CREATE,
            AuditAction.ACCOUNT_SUSPEND,
            AuditAction.ACCOUNT_CLOSE,
            AuditAction.ADMIN_STATUS_CHANGE,
            AuditAction.AUTH_FAILURE);
    }
}
