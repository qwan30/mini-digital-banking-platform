package com.minibank.infrastructure.transaction;

import com.minibank.domain.transaction.Transaction;
import com.minibank.domain.transaction.TransactionType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * JPA entity for the {@code transactions} table.
 */
@Entity
@Table(name = "transactions")
public class TransactionEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private TransactionType type;

    @Column(name = "amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(name = "balance_before", nullable = false, precision = 19, scale = 4)
    private BigDecimal balanceBefore;

    @Column(name = "balance_after", nullable = false, precision = 19, scale = 4)
    private BigDecimal balanceAfter;

    @Column(name = "counterpart_account_id")
    private UUID counterpartAccountId;

    @Column(name = "correlation_group_id")
    private UUID correlationGroupId;

    @Column(name = "idempotency_key", length = 64)
    private String idempotencyKey;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected TransactionEntity() {
        // required by JPA
    }

    public static TransactionEntity fromDomain(Transaction t) {
        TransactionEntity e = new TransactionEntity();
        e.id = t.id();
        e.accountId = t.accountId();
        e.type = t.type();
        e.amount = t.amount();
        e.balanceBefore = t.balanceBefore();
        e.balanceAfter = t.balanceAfter();
        e.counterpartAccountId = t.counterpartAccountId();
        e.correlationGroupId = t.correlationGroupId();
        e.idempotencyKey = t.idempotencyKey();
        e.description = t.description();
        e.createdAt = t.createdAt();
        return e;
    }

    public Transaction toDomain() {
        return new Transaction(id, accountId, type, amount, balanceBefore, balanceAfter,
            counterpartAccountId, correlationGroupId, idempotencyKey, description, createdAt);
    }
}
