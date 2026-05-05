package com.minibank.domain.shared.error;

/**
 * Thrown when a request fails domain-level validation that the bean-validation layer
 * could not catch (e.g. cross-field invariants, business-format checks).
 *
 * <p>Maps to HTTP 400 / {@link ErrorCode#VALIDATION_ERROR}.</p>
 */
public class ValidationException extends DomainException {

    public ValidationException(String message) {
        super(ErrorCode.VALIDATION_ERROR, message);
    }
}
