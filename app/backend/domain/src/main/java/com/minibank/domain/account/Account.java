package com.minibank.domain.account;

import com.minibank.domain.shared.error.BusinessRuleException;
import com.minibank.domain.shared.error.ErrorCode;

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
 * @param accountType   classification — {@code CHECKING}, {@code SAVINGS}, or {@code CURRENT}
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
    AccountType accountType,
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
        Objects.requireNonNull(accountType, "accountType");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(createdAt, "createdAt");
        Objects.requireNonNull(updatedAt, "updatedAt");
    }

    /**
     * Create a fresh ACTIVE account with zero balance and VND-only enforcement.
     *
     * @param id            account UUID
     * @param userId        owner user UUID
     * @param accountNumber generated unique account number
     * @param currency      ISO-4217 currency code (must be VND in Phase 1)
     * @param accountType   account classification
     * @return new account aggregate
     * @throws BusinessRuleException if currency is not VND
     */
    public static Account create(UUID id, UUID userId, String accountNumber,
                                  CurrencyCode currency, AccountType accountType) {
        enforceVndOnly(currency);
        Instant now = Instant.now();
        return new Account(id, userId, accountNumber, BigDecimal.ZERO, currency,
            accountType, AccountStatus.ACTIVE, now, now);
    }

    /**
     * Create a fresh ACTIVE account with VND currency and specified type.
     *
     * @param id            account UUID
     * @param userId        owner user UUID
     * @param accountNumber generated unique account number
     * @param accountType   account classification
     * @return new account aggregate with VND currency
     */
    public static Account create(UUID id, UUID userId, String accountNumber, AccountType accountType) {
        Instant now = Instant.now();
        return new Account(id, userId, accountNumber, BigDecimal.ZERO, CurrencyCode.VND,
            accountType, AccountStatus.ACTIVE, now, now);
    }

    /**
     * Legacy factory — defaults to VND + CHECKING for backward compatibility.
     *
     * @param id            account UUID
     * @param userId        owner user UUID
     * @param accountNumber generated unique account number
     * @param currency      ISO-4217 currency code
     * @return new account aggregate
     */
    public static Account create(UUID id, UUID userId, String accountNumber, CurrencyCode currency) {
        enforceVndOnly(currency);
        Instant now = Instant.now();
        return new Account(id, userId, accountNumber, BigDecimal.ZERO, currency,
            AccountType.CHECKING, AccountStatus.ACTIVE, now, now);
    }

    /** Whether the account is currently active and can accept transactions. */
    public boolean isActive() {
        return status == AccountStatus.ACTIVE;
    }

    // ── Account Lifecycle State Machine ──

    /**
     * Freeze this account (ACTIVE → FROZEN).
     *
     * @return new Account with FROZEN status and updated timestamp
     * @throws BusinessRuleException if not currently ACTIVE
     */
    public Account freeze() {
        if (status != AccountStatus.ACTIVE) {
            throw new BusinessRuleException(ErrorCode.INVALID_STATE_TRANSITION,
                "Cannot freeze account in " + status + " state"
                    + (status == AccountStatus.CLOSED ? " — account is closed" : ""));
        }
        return new Account(id, userId, accountNumber, balance, currency,
            accountType, AccountStatus.FROZEN, createdAt, Instant.now());
    }

    /**
     * Re-activate this account (FROZEN → ACTIVE).
     *
     * @return new Account with ACTIVE status and updated timestamp
     * @throws BusinessRuleException if not currently FROZEN
     */
    public Account activate() {
        if (status != AccountStatus.FROZEN) {
            throw new BusinessRuleException(ErrorCode.INVALID_STATE_TRANSITION,
                "Cannot activate account in " + status + " state");
        }
        return new Account(id, userId, accountNumber, balance, currency,
            accountType, AccountStatus.ACTIVE, createdAt, Instant.now());
    }

    /**
     * Permanently close this account (ACTIVE → CLOSED or FROZEN → CLOSED).
     *
     * @return new Account with CLOSED status and updated timestamp
     * @throws BusinessRuleException if already CLOSED
     */
    public Account close() {
        if (status == AccountStatus.CLOSED) {
            throw new BusinessRuleException(ErrorCode.INVALID_STATE_TRANSITION,
                "Cannot close account — already closed");
        }
        return new Account(id, userId, accountNumber, balance, currency,
            accountType, AccountStatus.CLOSED, createdAt, Instant.now());
    }

    /**
     * Phase 1 business rule: only VND is accepted.
     */
    private static void enforceVndOnly(CurrencyCode currency) {
        if (currency != CurrencyCode.VND) {
            throw new BusinessRuleException(ErrorCode.INVALID_CURRENCY,
                "Only VND currency is supported in Phase 1");
        }
    }
}
