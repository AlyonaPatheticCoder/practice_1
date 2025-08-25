package com.laba.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Custom constraint annotation for validation.
 *
 */
@Documented
@Constraint(validatedBy = MaxValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface MaxConstraint {

    String message() default "Value exceeds maximum allowed";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    long max();

    LimitType type();
}