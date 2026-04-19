package com.base.request.car;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;

import java.util.Date;

@Getter
public class UpdateCarCalendarExceptionRequest {
    @NotNull(message = "Id cannot be null")
    private Long id;

    @NotNull(message = "Start date cannot be null")
    private Date startDate;

    @NotNull(message = "End date cannot be null")
    private Date endDate;

    @Size(max = 255, message = "Reason must be less than or equal to 255 characters")
    private String reason;

    @NotNull(message = "Car id cannot be null")
    private Long carId;

    private Integer status;
}

