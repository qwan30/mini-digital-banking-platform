package com.minibank.domain.transaction;

import java.time.Instant;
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

    /**
     * Find transactions with optional filters and pagination.
     *
     * @param accountId account to query
     * @param type      optional type filter (null = all)
     * @param from      optional start time inclusive (null = no lower bound)
     * @param to        optional end time inclusive (null = no upper bound)
     * @param page      0-based page index
     * @param size      page size
     * @return matching transactions ordered by createdAt DESC
     */
    List<Transaction> findByAccountIdFiltered(UUID accountId, TransactionType type,
                                              Instant from, Instant to, int page, int size);
}
