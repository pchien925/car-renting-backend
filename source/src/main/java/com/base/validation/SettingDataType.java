package com.base.validation;

import com.base.validation.impl.SettingDataTypeValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = SettingDataTypeValidator.class)
@Documented
public @interface SettingDataType {
    String message() default "Invalid data type. Allowed: int, string, boolean, double, richText";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}