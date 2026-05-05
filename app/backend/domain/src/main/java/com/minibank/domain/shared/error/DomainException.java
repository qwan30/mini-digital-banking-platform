package com.minibank.domain.shared.error;

/**
 * Base type for every domain / business exception thrown by the application.
 *
 * <p>Carries an {@link ErrorCode} so the controller advice can map any subclass to the
 * correct HTTP status and {@code error.code} payload without per-class wiring.</p>
 */
public abstract class DomainException extends RuntimeException {

    private final ErrorCode errorCode;

    protected DomainException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    protected DomainException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public ErrorCode errorCode() {
        return errorCode;
    }
}
