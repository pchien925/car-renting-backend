package com.base.request.booking;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class BookingActionRequest {
    @NotNull(message = "Booking id cannot be null")
    private Long id;

    private String reason;
}

