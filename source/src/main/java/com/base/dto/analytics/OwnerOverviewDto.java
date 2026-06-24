package com.base.dto.analytics;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OwnerOverviewDto {
    private BigDecimal totalRevenue;
    private BigDecimal totalCommission;
    private BigDecimal netIncome;
    private Long totalBookings;
    private Long totalCars;
    private Double emptyCarRate;
    private Double averageRating;
    private Long totalReviews;
}
