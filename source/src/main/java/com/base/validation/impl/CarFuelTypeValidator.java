package com.base.validation.impl;

import com.base.constant.BaseConstant;
import com.base.validation.CarFuelType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.List;

public class CarFuelTypeValidator implements ConstraintValidator<CarFuelType, Integer> {

    private final List<Integer> validTypes = Arrays.asList(
            BaseConstant.CAR_FUEL_TYPE_GASOLINE,
            BaseConstant.CAR_FUEL_TYPE_DIESEL,
            BaseConstant.CAR_FUEL_TYPE_ELECTRIC,
            BaseConstant.CAR_FUEL_TYPE_HYBRID
    );

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return validTypes.contains(value);
    }
}

