package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.analytics.*;
import com.base.service.OwnerAnalyticsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/owner-analytics")
@RequiredArgsConstructor
public class OwnerAnalyticsController extends ABasicController {

    private final OwnerAnalyticsService ownerAnalyticsService;

    @GetMapping(value = "/overview", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('OW_ANA_L')")
    public ApiResponse<OwnerOverviewDto> overview(@Valid AnalyticsDateRangeRequest request) {
        return makeSuccessResponse(
                ownerAnalyticsService.getOverview(request.getStartDate(), request.getEndDate()),
                "Get owner overview successfully");
    }

    @GetMapping(value = "/charts/revenue", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('OW_ANA_CHART_L')")
    public ApiResponse<List<RevenueChartPointDto>> revenueChart(@Valid RevenueChartRequest request) {
        return makeSuccessResponse(
                ownerAnalyticsService.getRevenueChart(request.getPeriod(), request.getStartDate(), request.getEndDate()),
                "Get owner revenue chart successfully");
    }

    @GetMapping(value = "/charts/booking-status", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('OW_ANA_CHART_L')")
    public ApiResponse<List<BookingStatusChartDto>> bookingStatusChart(@Valid AnalyticsDateRangeRequest request) {
        return makeSuccessResponse(
                ownerAnalyticsService.getBookingStatusChart(request.getStartDate(), request.getEndDate()),
                "Get owner booking status chart successfully");
    }

    @GetMapping(value = "/car-performance", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('OW_ANA_L')")
    public ApiResponse<List<CarPerformanceDto>> carPerformance(@Valid AnalyticsDateRangeRequest request) {
        return makeSuccessResponse(
                ownerAnalyticsService.getCarPerformance(request.getStartDate(), request.getEndDate()),
                "Get car performance successfully");
    }

    @GetMapping(value = "/charts/booking-trend", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('OW_ANA_CHART_L')")
    public ApiResponse<List<BookingTrendPointDto>> bookingTrend(@Valid RevenueChartRequest request) {
        return makeSuccessResponse(
                ownerAnalyticsService.getBookingTrend(request.getPeriod(), request.getStartDate(), request.getEndDate()),
                "Get owner booking trend successfully");
    }

    @GetMapping(value = "/top-cars", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('OW_ANA_L')")
    public ApiResponse<List<TopCarDto>> topCars(
            @Valid AnalyticsDateRangeRequest request,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        return makeSuccessResponse(
                ownerAnalyticsService.getTopCars(request.getStartDate(), request.getEndDate(), limit),
                "Get top cars successfully");
    }
}
