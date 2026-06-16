package com.minibank.domain.shared.error;

/**
 * Catalog of every business / API error code emitted by the platform.
 *
 * <p>Mirrors {@code docs/04_API_Contract.md §7}. The HTTP status returned to clients
 * is bound to the code itself so the {@code GlobalExceptionHandler} stays declarative.</p>
 *
 * <p>{@link #IDEMPOTENT_REPLAY} is technically a success ({@code 200}), surfaced via the
 * normal envelope; it is included here so the response builder has a single source of truth.</p>
 *
 * <p>{@link #IDEMPOTENCY_KEY_REUSED} is internal-only — used by the idempotency layer to
 * signal "same key, different payload" so the controller can return the original 409 response.</p>
 */
public enum ErrorCode {

    VALIDATION_ERROR(400),
    SELF_TRANSFER_NOT_ALLOWED(400),
    INVALID_CURRENCY(400),

    INVALID_CREDENTIALS(401),
    UNAUTHORIZED(401),

    FORBIDDEN(403),

    NOT_FOUND(404),

    DUPLICATE_EMAIL(409),
    IDEMPOTENCY_KEY_REUSED(409),

    INSUFFICIENT_BALANCE(422),
    ACCOUNT_NOT_ACTIVE(422),
    INVALID_STATE_TRANSITION(422),

    IDEMPOTENT_REPLAY(200),

    INTERNAL_ERROR(500);

    private final int httpStatus;

    ErrorCode(int httpStatus) {
        this.httpStatus = httpStatus;
    }

    public int httpStatus() {
        return httpStatus;
    }
}
