package com.minibank.application.transfer;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Response for a completed transfer.
 */
public record TransferResponse(
    UUID transferId,
    UUID fromAccountId,
    UUID toAccountId,
    BigDecimal amount,
    BigDecimal senderBalanceAfter,
    BigDecimal receiverBalanceAfter,
    Instant createdAt
) {
}
