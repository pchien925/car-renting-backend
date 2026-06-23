package com.base.dto.analytics;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RevenueChartPointDto {
    private String label;
    private BigDecimal revenue;
    private Long orderCount;
}
