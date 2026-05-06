package com.minibank.application.transaction;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Command to withdraw funds from an account.
 *
 * @param accountId target account UUID
 * @param callerId  authenticated user's UUID (for ownership check)
 * @param amount    positive withdrawal amount
 */
public record WithdrawCommand(UUID accountId, UUID callerId, BigDecimal amount) {
}
