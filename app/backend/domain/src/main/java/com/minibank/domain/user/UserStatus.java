package com.minibank.domain.user;

/**
 * Lifecycle status of a {@link User} aggregate.
 * <p>{@link #ACTIVE} users may authenticate and operate on accounts; {@link #SUSPENDED}
 * users are blocked from login and from creating any new transactions.</p>
 */
public enum UserStatus {
    ACTIVE,
    SUSPENDED
}
