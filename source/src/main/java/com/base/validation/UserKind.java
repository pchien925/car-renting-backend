package com.base.validation;

import com.base.validation.impl.UserKindValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UserKindValidator.class)
@Documented
public @interface UserKind {
    String message() default "User kind is invalid";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}