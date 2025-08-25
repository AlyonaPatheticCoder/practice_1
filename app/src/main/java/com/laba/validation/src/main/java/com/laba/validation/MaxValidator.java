package com.laba.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.Duration;
import java.util.Collection;

/**
 * Validator implementation for {@link MaxConstraint}.
 */
public class MaxValidator implements ConstraintValidator<MaxConstraint, Object> {

    private long max;
    private LimitType type;

    @Override
    public void initialize(MaxConstraint constraintAnnotation) {
        this.max = constraintAnnotation.max();
        this.type = constraintAnnotation.type();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        boolean valid = true;

        switch (type) {
            case LimitType.STRING:
                valid = ((String) value).length() <= max;
                break;
            case LimitType.DURATION:
                valid = ((Duration) value).toHours() <= max;
                break;
            case LimitType.COLLECTION:
                valid = ((Collection<?>) value).size() <= max;
                break;
        }

        if (!valid) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    context.getDefaultConstraintMessageTemplate().replace("{max}", String.valueOf(max))
            ).addConstraintViolation();
        }

        return valid;
    }
}