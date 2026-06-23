package com.base.dto.analytics;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarHeatmapPointDto {
    private BigDecimal lat;
    private BigDecimal lon;
    private Long weight;
}
