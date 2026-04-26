package com.base.request.booking;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class CompleteBookingRequest {
    @NotNull(message = "Booking id cannot be null")
    private Long id;

    @DecimalMin(value = "0.0", inclusive = true, message = "Additional amount must be greater than or equal to 0")
    private BigDecimal additionalAmount;

    private String reason;
}

