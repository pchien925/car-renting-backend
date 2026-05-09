package com.base.validation.impl;

import com.base.constant.BaseConstant;
import com.base.validation.PromotionState;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.List;

public class PromotionStateValidator implements ConstraintValidator<PromotionState, Integer> {

    private final List<Integer> validStates = Arrays.asList(
            BaseConstant.PROMOTION_STATE_PENDING,
            BaseConstant.PROMOTION_STATE_ACTIVE,
            BaseConstant.PROMOTION_STATE_PAUSED,
            BaseConstant.PROMOTION_STATE_OUT_OF_STOCK,
            BaseConstant.PROMOTION_STATE_FINISHED
    );

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return validStates.contains(value);
    }
}

