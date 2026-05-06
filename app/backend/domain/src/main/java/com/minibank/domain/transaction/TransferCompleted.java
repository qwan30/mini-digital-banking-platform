package com.minibank.domain.transaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Domain event emitted after a transfer is successfully committed.
 *
 * <p>Contains all information needed for downstream consumers (notifications,
 * analytics) to act on the completed transfer.</p>
 *
 * @param transferId       unique correlation group ID linking debit/credit
 * @param senderAccountId  the account that was debited
 * @param receiverAccountId the account that was credited
 * @param amount           transfer amount (positive {@link BigDecimal})
 * @param currency         ISO-4217 currency code
 * @param completedAt      UTC instant the transfer was committed
 */
public record TransferCompleted(
    UUID transferId,
    UUID senderAccountId,
    UUID receiverAccountId,
    BigDecimal amount,
    String currency,
    Instant completedAt
) {
    public TransferCompleted {
        Objects.requireNonNull(transferId, "transferId");
        Objects.requireNonNull(senderAccountId, "senderAccountId");
        Objects.requireNonNull(receiverAccountId, "receiverAccountId");
        Objects.requireNonNull(amount, "amount");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(completedAt, "completedAt");
    }
}
