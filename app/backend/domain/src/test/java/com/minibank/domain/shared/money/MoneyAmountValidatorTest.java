package com.minibank.domain.shared.money;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class MoneyAmountValidatorTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        if (factory != null) {
            factory.close();
        }
    }

    record AmountWrapper(@MoneyAmount BigDecimal amount) {
    }

    @Test
    void rejectsNullAmount() {
        var violations = validator.validate(new AmountWrapper(null));
        assertThat(violations).isNotEmpty();
    }

    @Test
    void rejectsZeroAndNegative() {
        assertThat(validator.validate(new AmountWrapper(BigDecimal.ZERO))).isNotEmpty();
        assertThat(validator.validate(new AmountWrapper(new BigDecimal("-1")))).isNotEmpty();
    }

    @Test
    void rejectsScaleGreaterThanTwo() {
        assertThat(validator.validate(new AmountWrapper(new BigDecimal("1.234")))).isNotEmpty();
    }

    @Test
    void acceptsPositiveAmountsWithScaleAtMostTwo() {
        assertThat(validator.validate(new AmountWrapper(new BigDecimal("0.01")))).isEmpty();
        assertThat(validator.validate(new AmountWrapper(new BigDecimal("100.50")))).isEmpty();
        assertThat(validator.validate(new AmountWrapper(new BigDecimal("100")))).isEmpty();
        assertThat(validator.validate(new AmountWrapper(new BigDecimal("100.00")))).isEmpty();
    }
}
