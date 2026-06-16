package com.minibank.application.admin;

import com.minibank.domain.account.AccountStatus;
import com.minibank.domain.account.AccountType;
import com.minibank.domain.account.CurrencyCode;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AdminAccountResponse(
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
