package com.minibank.application.audit;

import com.minibank.domain.audit.AuditAction;
import com.minibank.domain.audit.AuditLog;
import com.minibank.domain.audit.AuditLogRepository;
import com.minibank.domain.audit.AuditResult;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuditServiceImpl implements AuditService {

    private static final String CORRELATION_ID_KEY = "correlationId";

    private final AuditLogRepository auditLogs;

    public AuditServiceImpl(AuditLogRepository auditLogs) {
        this.auditLogs = auditLogs;
    }

    @Override
    public void logAuthEvent(UUID actorId, AuditAction action, AuditResult result,
                             String correlationId, String reason) {
        auditLogs.save(AuditLog.create(
            actorId.toString(),
            "auth",
            action,
            result,
            effectiveCorrelationId(correlationId),
            reason));
    }

    @Override
    public void logMoneyMovement(UUID actorId, UUID targetId, AuditAction action, AuditResult result,
                                 String correlationId, String reason) {
        auditLogs.save(AuditLog.create(
            actorId.toString(),
            targetId.toString(),
            action,
            result,
            effectiveCorrelationId(correlationId),
            reason));
    }

    @Override
    public void logAdminAction(UUID actorId, UUID targetId, AuditAction action, AuditResult result,
                               String correlationId, String reason) {
        auditLogs.save(AuditLog.create(
            actorId.toString(),
            targetId.toString(),
            action,
            result,
            effectiveCorrelationId(correlationId),
            reason));
    }

    @Override
    public void logSecurityFailure(String actor, String target, AuditAction action,
                                   String correlationId, String reason) {
        auditLogs.save(AuditLog.create(
            actor,
            target,
            action,
            AuditResult.FAILURE,
            effectiveCorrelationId(correlationId),
            reason));
    }

    private String effectiveCorrelationId(String correlationId) {
        if (correlationId != null && !correlationId.isBlank()) {
            return correlationId;
        }
        return MDC.get(CORRELATION_ID_KEY);
    }
}
