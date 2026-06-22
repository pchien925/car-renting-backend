package com.base.validation.impl;

import com.base.constant.BaseConstant;
import com.base.validation.TicketState;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Set;

public class TicketStateValidator implements ConstraintValidator<TicketState, Integer> {

    private static final Set<Integer> VALID_STATES = Set.of(
            BaseConstant.SUPPORT_TICKET_STATE_OPEN,
            BaseConstant.SUPPORT_TICKET_STATE_IN_PROGRESS,
            BaseConstant.SUPPORT_TICKET_STATE_CLOSED
    );

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return true; // @NotNull should handle null validation separately
        }
        return VALID_STATES.contains(value);
    }
}