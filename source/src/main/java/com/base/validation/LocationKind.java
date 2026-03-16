package com.base.validation;

import com.base.validation.impl.LocationKindValidation;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = LocationKindValidation.class)
@Documented
public @interface LocationKind {
    boolean allowNull() default false;
    String message() default  "Kind invalid!";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
