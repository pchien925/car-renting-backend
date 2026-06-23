package com.base.dto.analytics;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class RevenueChartRequest extends AnalyticsDateRangeRequest {
    @NotBlank
    private String period;
}
