package com.base.request.car;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
public class UpdateCarPricingRequest {
    @NotNull(message = "Id cannot be null")
    private Long id;

    @NotNull(message = "Daily rate cannot be null")
    @Digits(integer = 17, fraction = 2, message = "Daily rate must be a valid decimal number")
    private BigDecimal dailyRate;

    @NotNull(message = "Weekend rate cannot be null")
    @Digits(integer = 17, fraction = 2, message = "Weekend rate must be a valid decimal number")
    private BigDecimal weekendRate;

    @NotNull(message = "Security deposit cannot be null")
    @Digits(integer = 17, fraction = 2, message = "Security deposit must be a valid decimal number")
    private BigDecimal securityDeposit;

    @NotNull(message = "Start date cannot be null")
    private Date startDate;

    @NotNull(message = "End date cannot be null")
    private Date endDate;

    @NotNull(message = "Car id cannot be null")
    private Long carId;

    @NotNull(message = "Default flag cannot be null")
    private Boolean isDefault;

    private Integer status;
}
