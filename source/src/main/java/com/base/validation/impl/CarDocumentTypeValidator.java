package com.base.validation.impl;

import com.base.constant.BaseConstant;
import com.base.validation.CarDocumentType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.List;

public class CarDocumentTypeValidator implements ConstraintValidator<CarDocumentType, Integer> {

    private final List<Integer> validTypes = Arrays.asList(
            BaseConstant.CAR_DOCUMENT_TYPE_REGISTRATION,
            BaseConstant.CAR_DOCUMENT_TYPE_INSPECTION
    );

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return validTypes.contains(value);
    }
}

