package com.base.validation.impl;


import com.base.constant.BaseConstant;
import com.base.validation.LocationKind;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.List;

public class LocationKindValidation implements ConstraintValidator<LocationKind,Integer> {

    private final List<Integer> validLocationKinds = Arrays.asList(
            BaseConstant.ADMINISTRATIVE_AREA_KIND_PROVINCE,
            BaseConstant.ADMINISTRATIVE_AREA_KIND_DISTRICT,
            BaseConstant.ADMINISTRATIVE_AREA_KIND_WARD
    );

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return validLocationKinds.contains(value);
    }
}
