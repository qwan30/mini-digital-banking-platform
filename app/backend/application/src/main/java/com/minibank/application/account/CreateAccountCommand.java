package com.minibank.application.account;

import com.minibank.domain.account.CurrencyCode;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Command to create a new bank account for the authenticated user.
 *
 * @param userId   authenticated user ID (populated by controller from JWT)
 * @param currency desired currency; defaults to VND if null
 */
public record CreateAccountCommand(
    @NotNull UUID userId,
    CurrencyCode currency
) {

    /** Create a command with the default VND currency. */
    public CreateAccountCommand(UUID userId) {
        this(userId, CurrencyCode.VND);
    }

    /** Resolve the effective currency, defaulting to VND. */
    public CurrencyCode effectiveCurrency() {
        return currency != null ? currency : CurrencyCode.VND;
    }
}
