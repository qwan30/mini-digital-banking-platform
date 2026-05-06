package com.minibank.domain.transaction;

/**
 * Type of financial transaction.
 * <p>{@link #DEPOSIT} and {@link #WITHDRAW} are single-account operations.
 * {@link #TRANSFER_DEBIT} and {@link #TRANSFER_CREDIT} are linked via
 * {@code correlationGroupId} for internal transfers.</p>
 */
public enum TransactionType {
    DEPOSIT,
    WITHDRAW,
    TRANSFER_DEBIT,
    TRANSFER_CREDIT
}
