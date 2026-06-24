package com.base.dto.analytics;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopCarDto {
    private Long carId;
    private String carName;
    private String plateNumber;
    private BigDecimal totalRevenue;
    private Long totalBookings;
    private Double averageRating;
}
