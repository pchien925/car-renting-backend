package com.base.validation;

import com.base.validation.impl.TicketStateValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = TicketStateValidator.class)
@Documented
public @interface TicketState {
    String message() default "Ticket state is invalid (1: OPEN, 2: IN_PROGRESS, 3: CLOSED)";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}