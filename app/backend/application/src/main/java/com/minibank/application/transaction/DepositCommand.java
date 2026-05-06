package com.minibank.application.transaction;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Command to deposit funds into an account.
 *
 * @param accountId target account UUID
 * @param callerId  authenticated user's UUID (for ownership check)
 * @param amount    positive deposit amount
 */
public record DepositCommand(UUID accountId, UUID callerId, BigDecimal amount) {
}
