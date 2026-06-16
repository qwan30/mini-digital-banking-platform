package com.minibank.application.audit;

import com.minibank.domain.audit.AuditAction;
import com.minibank.domain.audit.AuditResult;

import java.util.UUID;

public interface AuditService {

    void logAuthEvent(UUID actorId, AuditAction action, AuditResult result,
                      String correlationId, String reason);

    void logMoneyMovement(UUID actorId, UUID targetId, AuditAction action, AuditResult result,
                          String correlationId, String reason);

    void logAdminAction(UUID actorId, UUID targetId, AuditAction action, AuditResult result,
                        String correlationId, String reason);

    void logSecurityFailure(String actor, String target, AuditAction action,
                            String correlationId, String reason);
}
