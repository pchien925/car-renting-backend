package com.base.request.booking;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.util.List;

@Getter
public class CreateHandoverReportRequest {
    @NotNull(message = "Booking id cannot be null")
    private Long bookingId;

    private Integer odometer;

    private Integer fuelLevel;

    private String note;

    @Valid
    private List<CreateHandoverImageRequest> images;
}

