package com.minibank.application.transaction;

import com.minibank.domain.transaction.TransactionType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Transaction use cases — deposit, withdraw, and history.
 */
public interface TransactionService {

    /**
     * Deposit funds into an account owned by the caller.
     *
     * @param command deposit payload
     * @return transaction record with updated balance
     */
    TransactionResponse deposit(DepositCommand command);

    /**
     * Withdraw funds from an account owned by the caller.
     *
     * @param command withdraw payload
     * @return transaction record with updated balance
     */
    TransactionResponse withdraw(WithdrawCommand command);

    /**
     * Retrieve paginated transaction history for an account.
     *
     * @param accountId target account
     * @param callerId  authenticated user (for ownership check)
     * @param type      optional transaction type filter
     * @param from      optional start instant
     * @param to        optional end instant
     * @param page      0-based page index
     * @param size      page size
     * @return list of transactions matching criteria
     */
    List<TransactionResponse> history(UUID accountId, UUID callerId,
                                       TransactionType type, Instant from, Instant to,
                                       int page, int size);
}
