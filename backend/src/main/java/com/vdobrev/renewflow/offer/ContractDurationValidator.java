package com.vdobrev.renewflow.offer;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Set;

class ContractDurationValidator implements ConstraintValidator<ContractDuration, Integer> {

    private static final Set<Integer> SUPPORTED_MONTHS = Set.of(12, 24);

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        return value == null || SUPPORTED_MONTHS.contains(value);
    }
}
