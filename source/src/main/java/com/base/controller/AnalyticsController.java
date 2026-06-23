package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.analytics.AnalyticsDateRangeRequest;
import com.base.dto.analytics.BookingStatusChartDto;
import com.base.dto.analytics.CarHeatmapPointDto;
import com.base.dto.analytics.HeatmapRequest;
import com.base.dto.analytics.OverviewDto;
import com.base.dto.analytics.PendingActionsDto;
import com.base.dto.analytics.RevenueChartPointDto;
import com.base.dto.analytics.RevenueChartRequest;
import com.base.service.AnalyticsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class AnalyticsController extends ABasicController {

    private final AnalyticsService analyticsService;

    @GetMapping(value = "/overview", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ANA_L')")
    public ApiResponse<OverviewDto> overview(@Valid AnalyticsDateRangeRequest request) {
        return makeSuccessResponse(
                analyticsService.getOverview(request.getStartDate(), request.getEndDate()),
                "Get overview successfully");
    }

    @GetMapping(value = "/charts/revenue", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ANA_CHART_L')")
    public ApiResponse<List<RevenueChartPointDto>> revenueChart(@Valid RevenueChartRequest request) {
        return makeSuccessResponse(
                analyticsService.getRevenueChart(request.getPeriod(), request.getStartDate(), request.getEndDate()),
                "Get revenue chart successfully");
    }

    @GetMapping(value = "/charts/booking-state", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ANA_CHART_L')")
    public ApiResponse<List<BookingStatusChartDto>> bookingStatusChart(@Valid AnalyticsDateRangeRequest request) {
        return makeSuccessResponse(
                analyticsService.getBookingStatusChart(request.getStartDate(), request.getEndDate()),
                "Get booking status chart successfully");
    }

    @GetMapping(value = "/charts/car-heatmap", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ANA_CHART_L')")
    public ApiResponse<List<CarHeatmapPointDto>> carHeatmap(@Valid HeatmapRequest request) {
        return makeSuccessResponse(
                analyticsService.getCarHeatmap(request.getStartDate(), request.getEndDate()),
                "Get car heatmap successfully");
    }

    @GetMapping(value = "/dashboard/pending-actions", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ANA_DASH_L')")
    public ApiResponse<PendingActionsDto> pendingActions() {
        return makeSuccessResponse(
                analyticsService.getPendingActions(),
                "Get pending actions successfully");
    }
}
