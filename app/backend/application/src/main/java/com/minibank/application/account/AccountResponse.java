package com.minibank.application.account;

import com.minibank.domain.account.AccountStatus;
import com.minibank.domain.account.AccountType;
import com.minibank.domain.account.CurrencyCode;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Public projection of an {@code Account} returned to API callers.
 * Internal fields like owner userId are intentionally excluded from some usages,
 * but included here for completeness since the caller is always the owner.
 */
public record AccountResponse(
    UUID accountId,
    UUID userId,
    String accountNumber,
    BigDecimal balance,
    CurrencyCode currency,
    AccountType accountType,
    AccountStatus status,
    Instant createdAt
) {
}
