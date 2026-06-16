package com.minibank.domain.account;

/**
 * Classification of a bank account.
 *
 * <p>{@link #CHECKING} accounts are for day-to-day transactions;
 * {@link #SAVINGS} accounts are interest-bearing with limited withdrawals;
 * {@link #CURRENT} accounts are non-interest-bearing business accounts.</p>
 */
public enum AccountType {
    CHECKING,
    SAVINGS,
    CURRENT
}
