package com.base.validation.impl;

import com.base.constant.BaseConstant;
import com.base.validation.UserIdentificationType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.List;

public class UserIdentificationTypeValidator implements ConstraintValidator<UserIdentificationType, Integer> {

    private final List<Integer> validTypes = Arrays.asList(
            BaseConstant.USER_IDENTIFICATION_TYPE_CCCD,
            BaseConstant.USER_IDENTIFICATION_TYPE_GPLX
    );

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return validTypes.contains(value);
    }
}

