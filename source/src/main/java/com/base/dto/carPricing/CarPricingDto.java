package com.base.dto.carPricing;

import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
public class CarPricingDto {
    @JsonWebString
    private Long id;

    private BigDecimal dailyRate;

    private BigDecimal weekendRate;

    private BigDecimal securityDeposit;

    private Date startDate;

    private Date endDate;

    private Boolean isDefault;

    @JsonWebString
    private Long carId;
}

