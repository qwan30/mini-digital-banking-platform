package com.minibank.infrastructure.transaction;

import com.minibank.domain.transaction.Transaction;
import com.minibank.domain.transaction.TransactionRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/**
 * Adapter implementing the domain {@link TransactionRepository} port on top of
 * {@link TransactionJpaRepository}.
 */
@Component
public class TransactionRepositoryAdapter implements TransactionRepository {

    private final TransactionJpaRepository jpa;

    public TransactionRepositoryAdapter(TransactionJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Transaction save(Transaction transaction) {
        TransactionEntity saved = jpa.save(TransactionEntity.fromDomain(transaction));
        return saved.toDomain();
    }

    @Override
    public List<Transaction> findByAccountId(UUID accountId) {
        return jpa.findByAccountIdOrderByCreatedAtDesc(accountId).stream()
            .map(TransactionEntity::toDomain)
            .toList();
    }
}
