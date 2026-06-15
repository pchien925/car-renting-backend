package com.base.request.payment;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RefundActionRequest {
    @NotNull(message = "Booking id cannot be null")
    private Long bookingId;

    private String reason;
}