package com.base.validation;

import com.base.validation.impl.RoleKindValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = RoleKindValidator.class)
@Documented
public @interface RoleKind {
    String message() default "Role kind is invalid";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}