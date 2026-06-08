package com.base.validation;

import com.base.validation.impl.AdministrativeAreaKindValidation;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = AdministrativeAreaKindValidation.class)
@Documented
public @interface AdministrativeAreaKind {
    boolean allowNull() default false;
    String message() default  "Kind invalid!";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}