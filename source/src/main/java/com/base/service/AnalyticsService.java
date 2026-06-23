package com.base.service;

import com.base.dto.analytics.BookingStatusChartDto;
import com.base.dto.analytics.CarHeatmapPointDto;
import com.base.dto.analytics.OverviewDto;
import com.base.dto.analytics.PendingActionsDto;
import com.base.dto.analytics.RevenueChartPointDto;

import java.util.Date;
import java.util.List;

public interface AnalyticsService {
    OverviewDto getOverview(Date startDate, Date endDate);

    List<RevenueChartPointDto> getRevenueChart(String period, Date startDate, Date endDate);

    List<BookingStatusChartDto> getBookingStatusChart(Date startDate, Date endDate);

    PendingActionsDto getPendingActions();

    List<CarHeatmapPointDto> getCarHeatmap(Date startDate, Date endDate);
}
