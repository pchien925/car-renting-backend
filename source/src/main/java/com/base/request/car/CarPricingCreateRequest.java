package com.base.request.car;

import java.math.BigDecimal;

public record CarPricingCreateRequest(
    BigDecimal dailyRate,
    BigDecimal weekendRate,
    BigDecimal securityDeposit,
    String startDate
) {
    
}
