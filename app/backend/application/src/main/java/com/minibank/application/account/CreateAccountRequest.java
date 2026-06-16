package com.minibank.application.account;

import com.minibank.domain.account.AccountType;
import com.minibank.domain.account.CurrencyCode;

/**
 * Request DTO for creating a new account via the API.
 *
 * @param currency    optional currency code; defaults to VND if null
 * @param accountType optional account classification; defaults to CHECKING if null
 */
public record CreateAccountRequest(
    CurrencyCode currency,
    AccountType accountType
) {
}
