package com.minibank.domain.idempotency;

import java.util.Optional;

/**
 * Domain-side port for {@link IdempotencyLog} persistence.
 */
public interface IdempotencyLogRepository {

    /** Persist a new idempotency log entry. */
    IdempotencyLog save(IdempotencyLog log);

    /** Find an existing entry by its idempotency key. */
    Optional<IdempotencyLog> findByKey(String key);
}
