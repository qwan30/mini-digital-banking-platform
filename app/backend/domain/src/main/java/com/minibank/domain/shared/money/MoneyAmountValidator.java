package com.minibank.domain.shared.money;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.math.BigDecimal;

/**
 * Implements {@link MoneyAmount}: amount must be non-null, greater than zero,
 * and have a scale no larger than {@code maxScale} (default 2).
 *
 * <p>{@code null} is considered invalid here so callers can compose with {@code @NotNull}
 * if they want a separate "missing field" message; failing fast on null prevents accidental
 * silent acceptance.</p>
 */
public class MoneyAmountValidator implements ConstraintValidator<MoneyAmount, BigDecimal> {

    private int maxScale;

    @Override
    public void initialize(MoneyAmount annotation) {
        this.maxScale = annotation.maxScale();
    }

    @Override
    public boolean isValid(BigDecimal value, ConstraintValidatorContext context) {
        if (value == null) {
            return false;
        }
        if (value.signum() <= 0) {
            return false;
        }
        return value.stripTrailingZeros().scale() <= maxScale;
    }
}
