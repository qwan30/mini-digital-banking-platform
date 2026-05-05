package com.minibank.domain.shared.money;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Bean Validation constraint enforcing the API Contract §1.9 monetary rules:
 * <ul>
 *   <li>amount > 0</li>
 *   <li>scale &le; 2 decimal places</li>
 * </ul>
 *
 * <p>Apply to {@code BigDecimal} fields on request DTOs.</p>
 */
@Documented
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = MoneyAmountValidator.class)
public @interface MoneyAmount {

    String message() default "must be > 0 with at most 2 decimal places";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    int maxScale() default 2;
}
