package com.base.dto.analytics;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
public class AnalyticsDateRangeRequest {
    @NotNull
    private Date startDate;

    @NotNull
    private Date endDate;
}
