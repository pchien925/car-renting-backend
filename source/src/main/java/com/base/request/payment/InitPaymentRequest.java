package com.base.request.payment;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class InitPaymentRequest {

    @NotNull(message = "Booking ID is required")
    private Long bookingId;

    @NotNull(message = "Payment type is required")
    private Integer paymentType;
}