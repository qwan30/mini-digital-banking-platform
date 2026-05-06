package com.minibank.infrastructure.idempotency;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository for {@link IdempotencyLogEntity}.
 */
public interface IdempotencyLogJpaRepository extends JpaRepository<IdempotencyLogEntity, String> {
}
