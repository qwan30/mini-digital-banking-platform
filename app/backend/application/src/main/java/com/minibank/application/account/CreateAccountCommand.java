package com.minibank.application.account;

import com.minibank.domain.account.AccountType;
import com.minibank.domain.account.CurrencyCode;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Command to create a new bank account for the authenticated user.
 *
 * @param userId      authenticated user ID (populated by controller from JWT)
 * @param currency    desired currency; defaults to VND if null
 * @param accountType account classification; defaults to CHECKING if null
 */
public record CreateAccountCommand(
    @NotNull UUID userId,
    CurrencyCode currency,
    AccountType accountType
) {

    /** Create a command with the default VND currency and CHECKING type. */
    public CreateAccountCommand(UUID userId) {
        this(userId, CurrencyCode.VND, AccountType.CHECKING);
    }

    /** Create a command with specified currency and default CHECKING type. */
    public CreateAccountCommand(UUID userId, CurrencyCode currency) {
        this(userId, currency, AccountType.CHECKING);
    }

    /** Resolve the effective currency, defaulting to VND. */
    public CurrencyCode effectiveCurrency() {
        return currency != null ? currency : CurrencyCode.VND;
    }

    /** Resolve the effective account type, defaulting to CHECKING. */
    public AccountType effectiveAccountType() {
        return accountType != null ? accountType : AccountType.CHECKING;
    }
}
