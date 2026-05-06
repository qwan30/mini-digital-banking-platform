package com.minibank.domain.account;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Pure-domain {@code Account} aggregate root.
 *
 * <p>Persisted via the {@code AccountRepository} port; no JPA / framework annotations live in
 * this class so the domain module stays free of infrastructure concerns.</p>
 *
 * @param id            UUID primary key
 * @param userId        owner's user ID
 * @param accountNumber unique human-readable account identifier
 * @param balance       current balance with 4 decimal places (never negative)
 * @param currency      ISO-4217 currency code
 * @param status        lifecycle status — {@code ACTIVE}, {@code FROZEN}, or {@code CLOSED}
 * @param createdAt     UTC instant the account was created
 * @param updatedAt     UTC instant of the last mutation
 */
public record Account(
    UUID id,
    UUID userId,
    String accountNumber,
    BigDecimal balance,
    CurrencyCode currency,
    AccountStatus status,
    Instant createdAt,
    Instant updatedAt
) {

    public Account {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(userId, "userId");
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("accountNumber must not be blank");
        }
        Objects.requireNonNull(balance, "balance");
        if (balance.signum() < 0) {
            throw new IllegalArgumentException("balance must not be negative");
        }
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(createdAt, "createdAt");
        Objects.requireNonNull(updatedAt, "updatedAt");
    }

    /**
     * Create a fresh ACTIVE account with zero balance.
     *
     * @param id            account UUID
     * @param userId        owner user UUID
     * @param accountNumber generated unique account number
     * @param currency      ISO-4217 currency code
     * @return new account aggregate
     */
    public static Account create(UUID id, UUID userId, String accountNumber, CurrencyCode currency) {
        Instant now = Instant.now();
        return new Account(id, userId, accountNumber, BigDecimal.ZERO, currency, AccountStatus.ACTIVE, now, now);
    }

    /** Whether the account is currently active and can accept transactions. */
    public boolean isActive() {
        return status == AccountStatus.ACTIVE;
    }
}
