package com.base.dto.analytics;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingStatusChartDto {
    private Integer state;
    private Long count;
    private Double percentage;
}
