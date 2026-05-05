package com.minibank.domain.shared.error;

/**
 * Thrown when a state mutation collides with an existing resource (e.g. duplicate email,
 * idempotency key collision with a different payload).
 *
 * <p>Defaults to {@link ErrorCode#DUPLICATE_EMAIL} (HTTP 409); the constructor that
 * accepts an {@link ErrorCode} lets idempotency-layer code surface
 * {@link ErrorCode#IDEMPOTENCY_KEY_REUSED} while keeping a single 409 type.</p>
 */
public class ConflictException extends DomainException {

    public ConflictException(String message) {
        super(ErrorCode.DUPLICATE_EMAIL, message);
    }

    public ConflictException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }
}
