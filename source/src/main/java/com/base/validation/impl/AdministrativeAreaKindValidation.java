package com.base.validation.impl;


import com.base.constant.BaseConstant;
import com.base.validation.AdministrativeAreaKind;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.List;

public class AdministrativeAreaKindValidation implements ConstraintValidator<AdministrativeAreaKind,Integer> {

    private final List<Integer> validAdministrativeAreaKinds = Arrays.asList(
            BaseConstant.ADMINISTRATIVE_AREA_KIND_PROVINCE,
            BaseConstant.ADMINISTRATIVE_AREA_KIND_WARD
    );

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return validAdministrativeAreaKinds.contains(value);
    }
}
