package com.base.request.payment;

import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotNull;

@Getter
@Setter
public class CreatePaymentRequest {
    @NotNull
    Long bookingId;

    /** 1 = deposit, 2 = full */
    @NotNull
    Integer type;
}

