package com.base.validation.impl;

import com.base.constant.BaseConstant;
import com.base.validation.CarState;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.List;

public class CarStateValidator implements ConstraintValidator<CarState, Integer> {

    private final List<Integer> validStates = Arrays.asList(
            BaseConstant.CAR_STATE_PENDING,
            BaseConstant.CAR_STATE_VERIFIED,
            BaseConstant.CAR_STATE_REJECTED
    );

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return validStates.contains(value);
    }
}

