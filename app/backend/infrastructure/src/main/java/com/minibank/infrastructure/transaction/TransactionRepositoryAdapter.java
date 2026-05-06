package com.minibank.infrastructure.transaction;

import com.minibank.domain.transaction.Transaction;
import com.minibank.domain.transaction.TransactionRepository;
import com.minibank.domain.transaction.TransactionType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Adapter implementing the domain {@link TransactionRepository} port on top of
 * {@link TransactionJpaRepository}.
 */
@Component
public class TransactionRepositoryAdapter implements TransactionRepository {

    private final TransactionJpaRepository jpa;
    private final EntityManager em;

    public TransactionRepositoryAdapter(TransactionJpaRepository jpa, EntityManager em) {
        this.jpa = jpa;
        this.em = em;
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

    @Override
    public List<Transaction> findByAccountIdFiltered(UUID accountId, TransactionType type,
                                                     Instant from, Instant to, int page, int size) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<TransactionEntity> cq = cb.createQuery(TransactionEntity.class);
        Root<TransactionEntity> root = cq.from(TransactionEntity.class);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(root.get("accountId"), accountId));
        if (type != null) {
            predicates.add(cb.equal(root.get("type"), type));
        }
        if (from != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from));
        }
        if (to != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), to));
        }

        cq.where(predicates.toArray(new Predicate[0]));
        cq.orderBy(cb.desc(root.get("createdAt")));

        TypedQuery<TransactionEntity> query = em.createQuery(cq);
        query.setFirstResult(page * size);
        query.setMaxResults(size);

        return query.getResultList().stream()
            .map(TransactionEntity::toDomain)
            .toList();
    }
}
