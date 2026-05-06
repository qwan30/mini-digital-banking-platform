package com.minibank.application.transfer;

/**
 * Transfer use case.
 */
public interface TransferService {

    /**
     * Execute a transfer between two accounts.
     * <p>Uses pessimistic locking in deterministic order to prevent deadlocks.
     * Idempotency key ensures exactly-once semantics within a 24h window.</p>
     *
     * @param command transfer payload
     * @return result with updated balances
     */
    TransferResponse transfer(TransferCommand command);
}
