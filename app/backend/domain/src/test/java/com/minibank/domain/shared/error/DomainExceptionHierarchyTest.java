package com.minibank.domain.shared.error;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DomainExceptionHierarchyTest {

    @Test
    void validationExceptionCarriesValidationErrorCode() {
        ValidationException ex = new ValidationException("amount must be > 0");
        assertThat(ex.errorCode()).isEqualTo(ErrorCode.VALIDATION_ERROR);
        assertThat(ex.getMessage()).contains("amount");
    }

    @Test
    void notFoundExceptionCarriesNotFoundCode() {
        NotFoundException ex = new NotFoundException("Account not found");
        assertThat(ex.errorCode()).isEqualTo(ErrorCode.NOT_FOUND);
    }

    @Test
    void forbiddenExceptionCarriesForbiddenCode() {
        ForbiddenException ex = new ForbiddenException("not your account");
        assertThat(ex.errorCode()).isEqualTo(ErrorCode.FORBIDDEN);
    }

    @Test
    void conflictExceptionDefaultsToDuplicateEmailButAllowsOverride() {
        ConflictException withDefault = new ConflictException("email already used");
        assertThat(withDefault.errorCode()).isEqualTo(ErrorCode.DUPLICATE_EMAIL);

        ConflictException keyReused = new ConflictException(ErrorCode.IDEMPOTENCY_KEY_REUSED, "key reused");
        assertThat(keyReused.errorCode()).isEqualTo(ErrorCode.IDEMPOTENCY_KEY_REUSED);
    }

    @Test
    void businessRuleExceptionAcceptsAnyCode() {
        BusinessRuleException ex = new BusinessRuleException(ErrorCode.INSUFFICIENT_BALANCE, "balance < amount");
        assertThat(ex.errorCode()).isEqualTo(ErrorCode.INSUFFICIENT_BALANCE);
    }

    @Test
    void allConcreteExceptionsExtendDomainException() {
        assertThat(new ValidationException("x")).isInstanceOf(DomainException.class);
        assertThat(new NotFoundException("x")).isInstanceOf(DomainException.class);
        assertThat(new ForbiddenException("x")).isInstanceOf(DomainException.class);
        assertThat(new ConflictException("x")).isInstanceOf(DomainException.class);
        assertThat(new BusinessRuleException(ErrorCode.ACCOUNT_NOT_ACTIVE, "x")).isInstanceOf(DomainException.class);
    }
}
