package com.base.dto.analytics;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OverviewDto {
    private BigDecimal totalRevenue;
    private BigDecimal totalCommission;
    private Long totalNewUsers;
    private Double emptyCarRate;
    private Long totalBookings;
    private Long totalCars;
}
