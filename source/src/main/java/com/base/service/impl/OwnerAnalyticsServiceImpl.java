package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.analytics.*;
import com.base.exception.NotFoundException;
import com.base.exception.ErrorCode;
import com.base.model.User;
import com.base.repository.BookingRepository;
import com.base.repository.CarRepository;
import com.base.repository.ReviewRepository;
import com.base.repository.SettingRepository;
import com.base.repository.UserRepository;
import com.base.service.ABasicService;
import com.base.service.OwnerAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OwnerAnalyticsServiceImpl extends ABasicService implements OwnerAnalyticsService {

    private final BookingRepository bookingRepository;
    private final CarRepository carRepository;
    private final ReviewRepository reviewRepository;
    private final SettingRepository settingRepository;
    private final UserRepository userRepository;

    @Override
    public OwnerOverviewDto getOverview(Date startDate, Date endDate) {
        Long ownerId = getCurrentOwnerId();

        BigDecimal totalRevenue = bookingRepository.sumRevenueByOwner(
                ownerId, BaseConstant.BOOKING_STATE_COMPLETED, startDate, endDate);

        Long totalBookings = bookingRepository.countAllBookingsByOwner(ownerId, startDate, endDate);

        Long totalCars = carRepository.countByOwnerId(ownerId);

        BigDecimal commissionRate = getCommissionRate();
        BigDecimal totalCommission = totalRevenue.multiply(commissionRate)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal netIncome = totalRevenue.subtract(totalCommission);

        Double averageRating = reviewRepository.avgOwnerRatingByOwner(ownerId, startDate, endDate);
        Long totalReviews = reviewRepository.countReviewsByOwner(ownerId, startDate, endDate);

        List<Long> bookedCarIds = bookingRepository.findCarIdsWithBookingsInRange(
                BaseConstant.BOOKING_STATE_CANCELLED, startDate, endDate);

        long totalCarsValue = totalCars != null ? totalCars : 0;
        long bookedCount = 0;
        if (bookedCarIds != null) {
            for (Long carId : bookedCarIds) {
                if (isOwnerCar(carId, ownerId)) {
                    bookedCount++;
                }
            }
        }
        double emptyCarRate = totalCarsValue > 0
                ? (double) (totalCarsValue - bookedCount) / totalCarsValue * 100
                : 0.0;

        return OwnerOverviewDto.builder()
                .totalRevenue(totalRevenue)
                .totalCommission(totalCommission)
                .netIncome(netIncome)
                .totalBookings(totalBookings)
                .totalCars(totalCars)
                .emptyCarRate(Math.round(emptyCarRate * 100.0) / 100.0)
                .averageRating(averageRating != null ? Math.round(averageRating * 10.0) / 10.0 : 0.0)
                .totalReviews(totalReviews)
                .build();
    }

    @Override
    public List<RevenueChartPointDto> getRevenueChart(String period, Date startDate, Date endDate) {
        Long ownerId = getCurrentOwnerId();

        List<Object[]> results;
        if ("MONTH".equalsIgnoreCase(period)) {
            results = bookingRepository.sumRevenueGroupByMonthForOwner(
                    ownerId, BaseConstant.BOOKING_STATE_COMPLETED, startDate, endDate);
        } else if ("WEEK".equalsIgnoreCase(period)) {
            results = bookingRepository.sumRevenueGroupByWeekForOwner(
                    ownerId, BaseConstant.BOOKING_STATE_COMPLETED, startDate, endDate);
        } else if ("YEAR".equalsIgnoreCase(period)) {
            results = bookingRepository.sumRevenueGroupByYearForOwner(
                    ownerId, BaseConstant.BOOKING_STATE_COMPLETED, startDate, endDate);
        } else {
            results = bookingRepository.sumRevenueGroupByDayForOwner(
                    ownerId, BaseConstant.BOOKING_STATE_COMPLETED, startDate, endDate);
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
    public List<BookingStatusChartDto> getBookingStatusChart(Date startDate, Date endDate) {
        Long ownerId = getCurrentOwnerId();

        List<Object[]> results = bookingRepository.countByStateGroupedByOwner(ownerId, startDate, endDate);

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
    public List<CarPerformanceDto> getCarPerformance(Date startDate, Date endDate) {
        Long ownerId = getCurrentOwnerId();

        List<Object[]> carBasics = carRepository.findCarBasicInfoByOwnerId(ownerId);
        List<CarPerformanceDto> performanceList = new ArrayList<>();

        if (carBasics != null) {
            for (Object[] car : carBasics) {
                Long carId = (Long) car[0];
                String carName = (String) car[1];
                String plateNumber = (String) car[2];

                List<Object[]> stateResults = bookingRepository.countByStateForCar(carId, startDate, endDate);
                long totalBookings = 0;
                long completedBookings = 0;
                long cancelledBookings = 0;
                BigDecimal carRevenue = BigDecimal.ZERO;
                if (stateResults != null) {
                    for (Object[] row : stateResults) {
                        Integer state = (Integer) row[0];
                        Long count = (Long) row[1];
                        totalBookings += count;
                        if (BaseConstant.BOOKING_STATE_COMPLETED.equals(state)) {
                            completedBookings = count;
                        } else if (BaseConstant.BOOKING_STATE_CANCELLED.equals(state)) {
                            cancelledBookings = count;
                        }
                    }
                }

                carRevenue = bookingRepository.sumRevenueByCarId(carId, BaseConstant.BOOKING_STATE_COMPLETED, startDate, endDate);

                Double avgCarRating = reviewRepository.avgCarRatingByCarId(carId, startDate, endDate);
                Long reviewCount = reviewRepository.countReviewsByCarId(carId, startDate, endDate);

                performanceList.add(CarPerformanceDto.builder()
                        .carId(carId)
                        .carName(carName)
                        .plateNumber(plateNumber)
                        .totalRevenue(carRevenue)
                        .totalBookings(totalBookings)
                        .completedBookings(completedBookings)
                        .cancelledBookings(cancelledBookings)
                        .averageRating(avgCarRating != null ? Math.round(avgCarRating * 10.0) / 10.0 : 0.0)
                        .ratingCount(reviewCount != null ? reviewCount.intValue() : 0)
                        .build());
            }
        }
        return performanceList;
    }

    @Override
    public List<BookingTrendPointDto> getBookingTrend(String period, Date startDate, Date endDate) {
        Long ownerId = getCurrentOwnerId();

        List<Object[]> results;
        if ("MONTH".equalsIgnoreCase(period)) {
            results = bookingRepository.sumRevenueGroupByMonthForOwner(
                    ownerId, BaseConstant.BOOKING_STATE_COMPLETED, startDate, endDate);
        } else if ("WEEK".equalsIgnoreCase(period)) {
            results = bookingRepository.sumRevenueGroupByWeekForOwner(
                    ownerId, BaseConstant.BOOKING_STATE_COMPLETED, startDate, endDate);
        } else if ("YEAR".equalsIgnoreCase(period)) {
            results = bookingRepository.sumRevenueGroupByYearForOwner(
                    ownerId, BaseConstant.BOOKING_STATE_COMPLETED, startDate, endDate);
        } else {
            results = bookingRepository.sumRevenueGroupByDayForOwner(
                    ownerId, BaseConstant.BOOKING_STATE_COMPLETED, startDate, endDate);
        }

        List<BookingTrendPointDto> trendData = new ArrayList<>();
        if (results != null) {
            for (Object[] row : results) {
                trendData.add(BookingTrendPointDto.builder()
                        .label((String) row[0])
                        .revenue((BigDecimal) row[1])
                        .count((Long) row[2])
                        .build());
            }
        }
        return trendData;
    }

    @Override
    public List<TopCarDto> getTopCars(Date startDate, Date endDate, Integer limit) {
        Long ownerId = getCurrentOwnerId();

        List<Object[]> results = bookingRepository.findTopCarsByRevenueForOwner(
                ownerId, BaseConstant.BOOKING_STATE_COMPLETED, startDate, endDate);

        List<TopCarDto> topCars = new ArrayList<>();
        if (results != null) {
            int count = 0;
            int maxResults = limit != null && limit > 0 ? limit : 10;
            for (Object[] row : results) {
                if (count >= maxResults) break;
                topCars.add(TopCarDto.builder()
                        .carId((Long) row[0])
                        .carName((String) row[1])
                        .plateNumber((String) row[2])
                        .totalRevenue((BigDecimal) row[3])
                        .totalBookings((Long) row[4])
                        .averageRating(row[5] != null ? Math.round((Double) row[5] * 10.0) / 10.0 : 0.0)
                        .build());
                count++;
            }
        }
        return topCars;
    }

    private Long getCurrentOwnerId() {
        Long accountId = getCurrentUser();
        User user = userRepository.findFirstByAccount_Id(accountId)
                .orElseThrow(() -> new NotFoundException("[User] not found", ErrorCode.USER_ERROR_NOT_FOUND));
        return user.getId();
    }

    private BigDecimal getCommissionRate() {
        return settingRepository.findFirstByKeyName("commission_rate")
                .map(s -> new BigDecimal(s.getValueData()))
                .orElse(BigDecimal.ZERO);
    }

    private boolean isOwnerCar(Long carId, Long ownerId) {
        return carRepository.findById(carId)
                .filter(car -> car.getOwner() != null && car.getOwner().getId().equals(ownerId))
                .isPresent();
    }
}
