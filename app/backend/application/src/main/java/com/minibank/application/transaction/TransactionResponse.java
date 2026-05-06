package com.minibank.application.transaction;

import com.minibank.domain.transaction.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Public projection of a {@code Transaction} returned to API callers.
 */
public record TransactionResponse(
    UUID transactionId,
    UUID accountId,
    TransactionType type,
    BigDecimal amount,
    BigDecimal balanceBefore,
    BigDecimal balanceAfter,
    String description,
    Instant createdAt
) {
}
