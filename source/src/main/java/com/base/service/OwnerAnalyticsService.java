package com.base.service;

import com.base.dto.analytics.*;

import java.util.Date;
import java.util.List;

public interface OwnerAnalyticsService {
    OwnerOverviewDto getOverview(Date startDate, Date endDate);

    List<RevenueChartPointDto> getRevenueChart(String period, Date startDate, Date endDate);

    List<BookingStatusChartDto> getBookingStatusChart(Date startDate, Date endDate);

    List<CarPerformanceDto> getCarPerformance(Date startDate, Date endDate);

    List<BookingTrendPointDto> getBookingTrend(String period, Date startDate, Date endDate);

    List<TopCarDto> getTopCars(Date startDate, Date endDate, Integer limit);
}
