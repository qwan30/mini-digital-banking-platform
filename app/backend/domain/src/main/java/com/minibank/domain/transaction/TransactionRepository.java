package com.minibank.domain.transaction;

import java.util.List;
import java.util.UUID;

/**
 * Domain-side port for {@link Transaction} persistence (append-only ledger).
 */
public interface TransactionRepository {

    /** Append a new ledger entry. Returns the persisted transaction. */
    Transaction save(Transaction transaction);

    /** Find all transactions for an account, ordered by creation time descending. */
    List<Transaction> findByAccountId(UUID accountId);
}
