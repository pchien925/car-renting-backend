package com.base.dto.analytics;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingTrendPointDto {
    private String label;
    private Long count;
    private BigDecimal revenue;
}
