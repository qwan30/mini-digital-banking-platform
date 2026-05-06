package com.minibank.application.transaction;

/**
 * Transaction use cases — deposit and withdraw.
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
}
