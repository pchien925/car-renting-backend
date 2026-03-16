package com.base.validation.impl;

import com.base.constant.BaseConstant;
import com.base.validation.UserKind;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Arrays;
import java.util.List;

public class UserKindValidator implements ConstraintValidator<UserKind, Integer> {

    private final List<Integer> validKinds = Arrays.asList(
            BaseConstant.USER_KIND_ADMIN,
            BaseConstant.USER_KIND_STAFF,
            BaseConstant.USER_KIND_OWNER,
            BaseConstant.USER_KIND_RENTER
    );

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return validKinds.contains(value);
    }
}