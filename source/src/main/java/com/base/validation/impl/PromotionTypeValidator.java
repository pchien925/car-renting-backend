package com.base.validation.impl;

import com.base.constant.BaseConstant;
import com.base.validation.PromotionType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.List;

public class PromotionTypeValidator implements ConstraintValidator<PromotionType, Integer> {

    private final List<Integer> validTypes = Arrays.asList(
            BaseConstant.PROMOTION_TYPE_FIXED,
            BaseConstant.PROMOTION_TYPE_PERCENTAGE
    );

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return validTypes.contains(value);
    }
}

