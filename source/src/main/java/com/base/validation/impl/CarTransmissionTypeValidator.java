package com.base.validation.impl;

import com.base.constant.BaseConstant;
import com.base.validation.CarTransmissionType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.List;

public class CarTransmissionTypeValidator implements ConstraintValidator<CarTransmissionType, Integer> {

    private final List<Integer> validTypes = Arrays.asList(
            BaseConstant.CAR_TRANSMISSION_TYPE_MANUAL,
            BaseConstant.CAR_TRANSMISSION_TYPE_AUTOMATIC
    );

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return validTypes.contains(value);
    }
}

