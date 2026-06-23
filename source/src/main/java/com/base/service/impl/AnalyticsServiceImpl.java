package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.analytics.BookingStatusChartDto;
import com.base.dto.analytics.CarHeatmapPointDto;
import com.base.dto.analytics.OverviewDto;
import com.base.dto.analytics.PendingActionsDto;
import com.base.dto.analytics.RevenueChartPointDto;
import com.base.model.Setting;
import com.base.repository.BookingRepository;
import com.base.repository.CarRepository;
import com.base.repository.SettingRepository;
import com.base.repository.SupportTicketRepository;
import com.base.repository.UserIdentificationRepository;
import com.base.repository.UserRepository;
import com.base.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final BookingRepository bookingRepository;
    private final CarRepository carRepository;
    private final UserRepository userRepository;
    private final UserIdentificationRepository userIdentificationRepository;
    private final SupportTicketRepository supportTicketRepository;
    private final SettingRepository settingRepository;

    @Override
    public OverviewDto getOverview(Date startDate, Date endDate) {
        BigDecimal totalRevenue = bookingRepository.sumRevenueByCompletedBookings(
                BaseConstant.BOOKING_STATE_COMPLETED, startDate, endDate);

        Long totalBookings = bookingRepository.countCompletedBookings(
                BaseConstant.BOOKING_STATE_COMPLETED, startDate, endDate);

        Long totalCars = carRepository.countByState(BaseConstant.CAR_STATE_VERIFIED);

        List<Long> carIdsWithBookings = bookingRepository.findCarIdsWithBookingsInRange(
                BaseConstant.BOOKING_STATE_CANCELLED, startDate, endDate);

        Double emptyCarRate = 0.0;
        if (totalCars != null && totalCars > 0) {
            long bookedCarsCount = carIdsWithBookings != null ? carIdsWithBookings.size() : 0;
            long emptyCars = totalCars - bookedCarsCount;
            emptyCarRate = (double) emptyCars / totalCars * 100;
        }

        BigDecimal commissionRate = getCommissionRate();
        BigDecimal totalCommission = totalRevenue.multiply(commissionRate)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        Long totalNewUsers = userRepository.countNewUsersByKinds(
                Arrays.asList(BaseConstant.USER_KIND_OWNER, BaseConstant.USER_KIND_RENTER),
                startDate, endDate);

        return OverviewDto.builder()
                .totalRevenue(totalRevenue)
                .totalCommission(totalCommission)
                .totalNewUsers(totalNewUsers)
                .emptyCarRate(emptyCarRate)
                .totalBookings(totalBookings)
                .totalCars(totalCars)
                .build();
    }

    @Override
    public List<RevenueChartPointDto> getRevenueChart(String period, Date startDate, Date endDate) {
        List<Object[]> results;
        if ("MONTH".equalsIgnoreCase(period)) {
            results = bookingRepository.sumRevenueGroupByMonth(
                    BaseConstant.BOOKING_STATE_COMPLETED, startDate, endDate);
        } else if ("WEEK".equalsIgnoreCase(period)) {
            results = bookingRepository.sumRevenueGroupByWeek(
                    BaseConstant.BOOKING_STATE_COMPLETED, startDate, endDate);
        } else if ("YEAR".equalsIgnoreCase(period)) {
            results = bookingRepository.sumRevenueGroupByYear(
                    BaseConstant.BOOKING_STATE_COMPLETED, startDate, endDate);
        } else {
            results = bookingRepository.sumRevenueGroupByDay(
                    BaseConstant.BOOKING_STATE_COMPLETED, startDate, endDate);
        }

        List<RevenueChartPointDto> chartData = new ArrayList<>();
        if (results != null) {
            for (Object[] row : results) {
                chartData.add(RevenueChartPointDto.builder()
                        .label((String) row[0])
                        .revenue((BigDecimal) row[1])
                        .orderCount((Long) row[2])
                        .build());
            }
        }
        return chartData;
    }

    @Override
    public PendingActionsDto getPendingActions() {
        Long pendingUserKYC = userIdentificationRepository.countByState(
                BaseConstant.USER_IDENTIFICATION_STATE_PENDING);

        Long pendingCarVerification = carRepository.countByState(
                BaseConstant.CAR_STATE_PENDING);

        Long openSupportTickets = supportTicketRepository.countByState(
                BaseConstant.SUPPORT_TICKET_STATE_OPEN);

        return PendingActionsDto.builder()
                .pendingUserKYC(pendingUserKYC)
                .pendingCarVerification(pendingCarVerification)
                .openSupportTickets(openSupportTickets)
                .build();
    }

    @Override
    public List<BookingStatusChartDto> getBookingStatusChart(Date startDate, Date endDate) {
        List<Object[]> results = bookingRepository.countByStateGrouped(startDate, endDate);

        long total = 0;
        if (results != null) {
            for (Object[] row : results) {
                total += (Long) row[1];
            }
        }

        List<BookingStatusChartDto> chartData = new ArrayList<>();
        if (results != null) {
            for (Object[] row : results) {
                Integer state = (Integer) row[0];
                Long count = (Long) row[1];
                double percentage = total > 0 ? (double) count / total * 100 : 0.0;

                chartData.add(BookingStatusChartDto.builder()
                        .state(state)
                        .count(count)
                        .percentage(Math.round(percentage * 100.0) / 100.0)
                        .build());
            }
        }
        return chartData;
    }

    @Override
    public List<CarHeatmapPointDto> getCarHeatmap(Date startDate, Date endDate) {
        List<Object[]> results = bookingRepository.countBookingsByCarLocation(
                BaseConstant.CAR_STATE_VERIFIED,
                BaseConstant.BOOKING_STATE_COMPLETED,
                startDate,
                endDate);

        List<CarHeatmapPointDto> heatmapData = new ArrayList<>();
        if (results != null) {
            for (Object[] row : results) {
                heatmapData.add(CarHeatmapPointDto.builder()
                        .lat((java.math.BigDecimal) row[0])
                        .lon((java.math.BigDecimal) row[1])
                        .weight((Long) row[2])
                        .build());
            }
        }
        return heatmapData;
    }

    private BigDecimal getCommissionRate() {
        return settingRepository.findFirstByKeyName("commission_rate")
                .map(s -> new BigDecimal(s.getValueData()))
                .orElse(BigDecimal.ZERO);
    }
}
