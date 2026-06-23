package com.base.dto.analytics;

import lombok.Data;

import java.util.Date;

@Data
public class HeatmapRequest {
    private Date startDate;

    private Date endDate;
}
