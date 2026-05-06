package com.minibank.application.transfer;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Command to transfer funds between two accounts.
 *
 * @param fromAccountId sender account UUID
 * @param toAccountId   receiver account UUID
 * @param callerId      authenticated user's UUID (must own fromAccount)
 * @param amount        positive transfer amount
 * @param idempotencyKey client-supplied key for duplicate detection
 */
public record TransferCommand(
    UUID fromAccountId,
    UUID toAccountId,
    UUID callerId,
    BigDecimal amount,
    String idempotencyKey
) {
}
