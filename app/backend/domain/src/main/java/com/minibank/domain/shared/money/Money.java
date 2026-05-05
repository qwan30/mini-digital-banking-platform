package com.minibank.domain.shared.money;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Immutable monetary value combining a {@link BigDecimal} amount with an ISO-4217 currency.
 *
 * <p>All arithmetic enforces same-currency operands and rejects null / negative inputs at the
 * factory boundary. Per AC-04, the platform never uses {@code float} or {@code double} for money;
 * this record is the single representation flowing through service and controller layers.</p>
 *
 * @param amount   non-null, non-negative amount; precision capped at {@code DECIMAL(19,4)} at the DB layer
 * @param currency three-letter ISO-4217 currency code
 */
public record Money(BigDecimal amount, String currency) {

    public Money {
        if (amount == null) {
            throw new IllegalArgumentException("amount must not be null");
        }
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("currency must not be blank");
        }
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("amount must be >= 0");
        }
    }

    public static Money zero(String currency) {
        return new Money(BigDecimal.ZERO, currency);
    }

    public Money plus(Money other) {
        requireSameCurrency(other);
        return new Money(this.amount.add(other.amount), this.currency);
    }

    public Money minus(Money other) {
        requireSameCurrency(other);
        return new Money(this.amount.subtract(other.amount), this.currency);
    }

    public boolean isLessThan(Money other) {
        requireSameCurrency(other);
        return this.amount.compareTo(other.amount) < 0;
    }

    public boolean isGreaterThanOrEqualTo(Money other) {
        requireSameCurrency(other);
        return this.amount.compareTo(other.amount) >= 0;
    }

    private void requireSameCurrency(Money other) {
        Objects.requireNonNull(other, "other");
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("currency mismatch: " + this.currency + " vs " + other.currency);
        }
    }
}
