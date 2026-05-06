package com.minibank.domain.idempotency;

import java.time.Instant;
import java.util.UUID;

/**
 * Idempotency log entry. Captures idempotency key → original response mapping so
 * that duplicate requests within a TTL window replay the stored result.
 *
 * @param key             client-supplied idempotency key (primary key)
 * @param userId          authenticated user who made the request
 * @param operation       operation name (e.g. TRANSFER, DEPOSIT, WITHDRAW)
 * @param transactionId   the original transaction UUID (nullable for non-tx ops)
 * @param responsePayload serialized JSON response body
 * @param responseStatus  HTTP status code of the original response
 * @param createdAt       timestamp for TTL checks
 */
public record IdempotencyLog(
    String key,
    UUID userId,
    String operation,
    UUID transactionId,
    String responsePayload,
    int responseStatus,
    Instant createdAt
) {
}
