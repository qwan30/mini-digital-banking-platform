package com.minibank.domain.shared.error;

/**
 * Thrown when a referenced resource does not exist or has been deleted.
 *
 * <p>Maps to HTTP 404 / {@link ErrorCode#NOT_FOUND}.</p>
 */
public class NotFoundException extends DomainException {

    public NotFoundException(String message) {
        super(ErrorCode.NOT_FOUND, message);
    }
}
