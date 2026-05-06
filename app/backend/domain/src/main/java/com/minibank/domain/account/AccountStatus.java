package com.minibank.domain.account;

/**
 * Lifecycle status of an {@link Account} aggregate.
 * <p>{@link #ACTIVE} accounts may receive deposits, withdrawals, and transfers;
 * {@link #FROZEN} accounts are temporarily blocked; {@link #CLOSED} accounts are
 * permanently deactivated.</p>
 */
public enum AccountStatus {
    ACTIVE,
    FROZEN,
    CLOSED
}
