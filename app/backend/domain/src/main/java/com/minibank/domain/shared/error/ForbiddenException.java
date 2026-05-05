package com.minibank.domain.shared.error;

/**
 * Thrown when an authenticated caller attempts to act on a resource they do not own.
 *
 * <p>Maps to HTTP 403 / {@link ErrorCode#FORBIDDEN}.</p>
 */
public class ForbiddenException extends DomainException {

    public ForbiddenException(String message) {
        super(ErrorCode.FORBIDDEN, message);
    }
}
