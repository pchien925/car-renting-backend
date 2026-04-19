package com.base.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = com.base.validation.impl.CarDocumentTypeValidator.class)
@Documented
public @interface CarDocumentType {
    String message() default "Car document type is invalid";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

