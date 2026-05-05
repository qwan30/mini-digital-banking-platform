package com.minibank.domain.shared.error;

/**
 * Thrown when an operation is rejected by a business rule that cannot be expressed
 * as bean-validation (e.g. insufficient balance, account not active, self-transfer).
 *
 * <p>The caller must supply the appropriate {@link ErrorCode} so the controller advice
 * maps to the correct HTTP status (typically 400 or 422).</p>
 */
public class BusinessRuleException extends DomainException {

    public BusinessRuleException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }
}
