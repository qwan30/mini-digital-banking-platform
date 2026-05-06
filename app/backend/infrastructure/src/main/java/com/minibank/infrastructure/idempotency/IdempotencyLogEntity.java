package com.minibank.infrastructure.idempotency;

import com.minibank.domain.idempotency.IdempotencyLog;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * JPA entity for the {@code idempotency_log} table.
 */
@Entity
@Table(name = "idempotency_log")
public class IdempotencyLogEntity {

    @Id
    @Column(name = "key", length = 64)
    private String key;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "operation", nullable = false, length = 30)
    private String operation;

    @Column(name = "transaction_id")
    private UUID transactionId;

    @Column(name = "response_payload", columnDefinition = "jsonb")
    private String responsePayload;

    @Column(name = "response_status", nullable = false)
    private int responseStatus;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected IdempotencyLogEntity() {
    }

    public static IdempotencyLogEntity fromDomain(IdempotencyLog d) {
        IdempotencyLogEntity e = new IdempotencyLogEntity();
        e.key = d.key();
        e.userId = d.userId();
        e.operation = d.operation();
        e.transactionId = d.transactionId();
        e.responsePayload = d.responsePayload();
        e.responseStatus = d.responseStatus();
        e.createdAt = d.createdAt();
        return e;
    }

    public IdempotencyLog toDomain() {
        return new IdempotencyLog(key, userId, operation, transactionId,
            responsePayload, responseStatus, createdAt);
    }
}
