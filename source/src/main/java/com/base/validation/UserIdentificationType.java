package com.base.validation;

import com.base.validation.impl.UserIdentificationTypeValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UserIdentificationTypeValidator.class)
@Documented
public @interface UserIdentificationType {
    String message() default "User identification type is invalid";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

