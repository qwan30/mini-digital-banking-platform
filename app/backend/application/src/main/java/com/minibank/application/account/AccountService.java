package com.minibank.application.account;

import java.util.List;
import java.util.UUID;

/**
 * Account management use cases.
 */
public interface AccountService {

    /**
     * Create a new bank account for the authenticated user.
     *
     * @param command account creation payload (userId, currency)
     * @return the created account projection
     */
    AccountResponse createAccount(CreateAccountCommand command);

    /**
     * List all accounts owned by the authenticated user.
     *
     * @param userId authenticated user's UUID
     * @return list of account projections (may be empty)
     */
    List<AccountResponse> listAccounts(UUID userId);

    /**
     * Get a single account by ID.
     *
     * @param accountId account UUID
     * @param callerId  authenticated user's UUID (for ownership check)
     * @return account projection
     * @throws com.minibank.domain.shared.error.NotFoundException if account does not exist
     * @throws com.minibank.domain.shared.error.BusinessRuleException if caller does not own the account
     */
    AccountResponse getAccount(UUID accountId, UUID callerId);
}
