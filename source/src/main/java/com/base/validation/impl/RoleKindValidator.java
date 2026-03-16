package com.base.validation.impl;

import com.base.constant.BaseConstant;
import com.base.validation.RoleKind;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Arrays;
import java.util.List;

public class RoleKindValidator implements ConstraintValidator<RoleKind, Integer> {

    private final List<Integer> validRoleKinds = Arrays.asList(
            BaseConstant.ROLE_KIND_ADMIN,
            BaseConstant.ROLE_KIND_STAFF,
            BaseConstant.ROLE_KIND_OWNER,
            BaseConstant.ROLE_KIND_RENTER
    );

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return validRoleKinds.contains(value);
    }
}