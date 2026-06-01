package com.base.validation;

import com.base.validation.impl.ReportTypeValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ReportTypeValidator.class)
@Documented
public @interface ReportType {
    String message() default "Report type is invalid";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}