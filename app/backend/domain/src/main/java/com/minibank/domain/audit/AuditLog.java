package com.minibank.domain.audit;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record AuditLog(
    UUID id,
    String actor,
    String target,
    AuditAction action,
    AuditResult result,
    String correlationId,
    String reason,
    Instant timestamp
) {

    public AuditLog {
        Objects.requireNonNull(id, "id");
        if (actor == null || actor.isBlank()) {
            throw new NullPointerException("actor");
        }
        if (target == null || target.isBlank()) {
            throw new NullPointerException("target");
        }
        Objects.requireNonNull(action, "action");
        Objects.requireNonNull(result, "result");
        Objects.requireNonNull(timestamp, "timestamp");
    }

    public static AuditLog create(String actor, String target, AuditAction action,
                                  AuditResult result, String correlationId, String reason) {
        return new AuditLog(
            UUID.randomUUID(),
            actor,
            target,
            action,
            result,
            correlationId,
            reason,
            Instant.now());
    }
}
