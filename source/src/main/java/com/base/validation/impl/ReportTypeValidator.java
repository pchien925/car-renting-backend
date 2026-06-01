package com.base.validation.impl;

import com.base.constant.BaseConstant;
import com.base.validation.ReportType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Arrays;
import java.util.List;

public class ReportTypeValidator implements ConstraintValidator<ReportType, Integer> {

    private final List<Integer> validTypes = Arrays.asList(
            BaseConstant.REPORT_TYPE_PICKUP,
            BaseConstant.REPORT_TYPE_RETURN
    );

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return validTypes.contains(value);
    }
}