package com.minibank.domain.transaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Immutable append-only ledger entry. Each row captures a before/after balance
 * snapshot for its account.
 *
 * @param id                   unique transaction ID
 * @param accountId            the account this transaction belongs to
 * @param type                 DEPOSIT, WITHDRAW, TRANSFER_DEBIT, or TRANSFER_CREDIT
 * @param amount               positive amount transacted
 * @param balanceBefore        account balance before this transaction
 * @param balanceAfter         account balance after this transaction
 * @param counterpartAccountId for transfers, the other account's UUID (nullable)
 * @param correlationGroupId   for transfers, links debit and credit legs (nullable)
 * @param idempotencyKey       optional idempotency key for duplicate detection (nullable)
 * @param description          optional human-readable description (nullable)
 * @param createdAt            UTC instant the transaction was created
 */
public record Transaction(
    UUID id,
    UUID accountId,
    TransactionType type,
    BigDecimal amount,
    BigDecimal balanceBefore,
    BigDecimal balanceAfter,
    UUID counterpartAccountId,
    UUID correlationGroupId,
    String idempotencyKey,
    String description,
    Instant createdAt
) {

    public Transaction {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(accountId, "accountId");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(amount, "amount");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        Objects.requireNonNull(balanceBefore, "balanceBefore");
        Objects.requireNonNull(balanceAfter, "balanceAfter");
        Objects.requireNonNull(createdAt, "createdAt");
    }

    /** Create a deposit transaction. */
    public static Transaction deposit(UUID accountId, BigDecimal amount,
                                      BigDecimal balanceBefore, BigDecimal balanceAfter) {
        return new Transaction(UUID.randomUUID(), accountId, TransactionType.DEPOSIT,
            amount, balanceBefore, balanceAfter, null, null, null, "Deposit", Instant.now());
    }

    /** Create a withdrawal transaction. */
    public static Transaction withdraw(UUID accountId, BigDecimal amount,
                                       BigDecimal balanceBefore, BigDecimal balanceAfter) {
        return new Transaction(UUID.randomUUID(), accountId, TransactionType.WITHDRAW,
            amount, balanceBefore, balanceAfter, null, null, null, "Withdrawal", Instant.now());
    }
}
