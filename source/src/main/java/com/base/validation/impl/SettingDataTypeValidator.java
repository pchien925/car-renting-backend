package com.base.validation.impl;

import com.base.constant.BaseConstant;
import com.base.validation.SettingDataType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Arrays;
import java.util.List;

public class SettingDataTypeValidator implements ConstraintValidator<SettingDataType, String> {

    private final List<String> validTypes = Arrays.asList(
            BaseConstant.SETTING_DATA_TYPE_INT,
            BaseConstant.SETTING_DATA_TYPE_STRING,
            BaseConstant.SETTING_DATA_TYPE_BOOLEAN,
            BaseConstant.SETTING_DATA_TYPE_DOUBLE,
            BaseConstant.SETTING_DATA_TYPE_RICH_TEXT,
            BaseConstant.SETTING_DATA_TYPE_JSON,
            BaseConstant.SETTING_DATA_TYPE_FILE
    );

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return validTypes.contains(value.toLowerCase());
    }
}