package com.base.validation.impl;

import com.base.constant.BaseConstant;
import com.base.validation.UserIdentificationState;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.List;

public class UserIdentificationStateValidator implements ConstraintValidator<UserIdentificationState, Integer> {

    private final List<Integer> validStates = Arrays.asList(
            BaseConstant.USER_IDENTIFICATION_STATE_PENDING,
            BaseConstant.USER_IDENTIFICATION_STATE_VERIFIED,
            BaseConstant.USER_IDENTIFICATION_STATE_REJECTED
    );

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return validStates.contains(value);
    }
}

