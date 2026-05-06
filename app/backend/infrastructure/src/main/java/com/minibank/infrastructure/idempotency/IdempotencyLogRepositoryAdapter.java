package com.minibank.infrastructure.idempotency;

import com.minibank.domain.idempotency.IdempotencyLog;
import com.minibank.domain.idempotency.IdempotencyLogRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Adapter implementing the domain {@link IdempotencyLogRepository} port.
 */
@Component
public class IdempotencyLogRepositoryAdapter implements IdempotencyLogRepository {

    private final IdempotencyLogJpaRepository jpa;

    public IdempotencyLogRepositoryAdapter(IdempotencyLogJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public IdempotencyLog save(IdempotencyLog log) {
        return jpa.save(IdempotencyLogEntity.fromDomain(log)).toDomain();
    }

    @Override
    public Optional<IdempotencyLog> findByKey(String key) {
        return jpa.findById(key).map(IdempotencyLogEntity::toDomain);
    }
}
