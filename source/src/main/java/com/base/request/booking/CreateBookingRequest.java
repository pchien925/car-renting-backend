package com.base.request.booking;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.util.Date;

@Getter
public class CreateBookingRequest {
    @NotNull(message = "Car id cannot be null")
    private Long carId;

    @NotNull(message = "Start date cannot be null")
    private Date startDate;

    @NotNull(message = "End date cannot be null")
    private Date endDate;

    private String note;

    private String couponCode;
}

