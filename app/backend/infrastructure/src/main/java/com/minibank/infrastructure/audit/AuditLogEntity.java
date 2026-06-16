package com.minibank.infrastructure.audit;

import com.minibank.domain.audit.AuditAction;
import com.minibank.domain.audit.AuditLog;
import com.minibank.domain.audit.AuditResult;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "audit_log")
public class AuditLogEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "actor", nullable = false, length = 128)
    private String actor;

    @Column(name = "target", nullable = false, length = 128)
    private String target;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, length = 64)
    private AuditAction action;

    @Enumerated(EnumType.STRING)
    @Column(name = "result", nullable = false, length = 32)
    private AuditResult result;

    @Column(name = "correlation_id", length = 128)
    private String correlationId;

    @Column(name = "reason", length = 500)
    private String reason;

    @Column(name = "created_at", nullable = false)
    private Instant timestamp;

    protected AuditLogEntity() {
        // required by JPA
    }

    public AuditLogEntity(UUID id, String actor, String target, AuditAction action,
                          AuditResult result, String correlationId, String reason,
                          Instant timestamp) {
        this.id = id;
        this.actor = actor;
        this.target = target;
        this.action = action;
        this.result = result;
        this.correlationId = correlationId;
        this.reason = reason;
        this.timestamp = timestamp;
    }

    public static AuditLogEntity fromDomain(AuditLog entry) {
        return new AuditLogEntity(entry.id(), entry.actor(), entry.target(), entry.action(),
            entry.result(), entry.correlationId(), entry.reason(), entry.timestamp());
    }

    public AuditLog toDomain() {
        return new AuditLog(id, actor, target, action, result, correlationId, reason, timestamp);
    }
}
