package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.review.ReviewDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.ReviewMapper;
import com.base.model.Booking;
import com.base.model.Car;
import com.base.model.Review;
import com.base.model.User;
import com.base.model.criteria.ReviewCriteria;
import com.base.repository.BookingRepository;
import com.base.repository.CarRepository;
import com.base.repository.ReviewRepository;
import com.base.repository.UserRepository;
import com.base.request.review.CreateReviewRequest;
import com.base.request.review.UpdateReviewRequest;
import com.base.service.ABasicService;
import com.base.service.ReviewService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl extends ABasicService implements ReviewService {
    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final CarRepository carRepository;
    private final UserRepository userRepository;
    private final ReviewMapper reviewMapper;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public ReviewDto create(CreateReviewRequest request) {
        Booking booking = getBookingOrThrow(request.getBookingId());
        validateRenterBookingPermission(booking);

        Review review = reviewMapper.fromCreateRequestToEntity(request);
        review.setBooking(booking);
        review.setStatus(BaseConstant.STATUS_ACTIVE);

        Review savedReview = reviewRepository.save(review);

        updateCarRatingStats(booking.getCar(), request.getCarRating(), null);

        updateOwnerRatingStats(booking.getCar().getOwner(), request.getOwnerRating(), null);

        return reviewMapper.fromEntityToReviewDto(savedReview);
    }

    @Override
    @Transactional
    public ReviewDto update(UpdateReviewRequest request) {
        Review review = reviewRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Review not found", ErrorCode.REVIEW_ERROR_NOT_FOUND));

        Booking booking = getBookingOrThrow(request.getBookingId());
        validateRenterBookingPermission(booking);

        Integer oldCarRating = review.getCarRating();
        Integer oldOwnerRating = review.getOwnerRating();
        Car car = booking.getCar();
        User owner = car.getOwner();

        review.setBooking(booking);
        reviewMapper.fromUpdateRequestToEntity(request, review);

        Review savedReview = reviewRepository.save(review);

        updateCarRatingStats(car, request.getCarRating(), oldCarRating);

        updateOwnerRatingStats(owner, request.getOwnerRating(), oldOwnerRating);

        return reviewMapper.fromEntityToReviewDto(savedReview);
    }

    @Override
    @Transactional(readOnly = true)
    public ReviewDto getById(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Review not found", ErrorCode.REVIEW_ERROR_NOT_FOUND));
        validateRenterBookingPermission(review.getBooking());
        return reviewMapper.fromEntityToReviewDto(review);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Review not found", ErrorCode.REVIEW_ERROR_NOT_FOUND));

        validateRenterBookingPermission(review.getBooking());

        Car car = review.getBooking().getCar();
        User owner = car.getOwner();

        updateCarRatingStats(car, null, review.getCarRating());

        updateOwnerRatingStats(owner, null, review.getOwnerRating());

        reviewRepository.delete(review);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseListDto<List<ReviewDto>> list(ReviewCriteria criteria, Pageable pageable) {
        if (isRenter()) {
            criteria.setRenterAccountId(getCurrentUser());
        }

        Page<Review> page = reviewRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<ReviewDto>>builder()
                .content(reviewMapper.fromEntityToReviewDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseListDto<List<ReviewDto>> publicList(ReviewCriteria criteria, Pageable pageable) {
        criteria.setStatus(BaseConstant.STATUS_ACTIVE);

        Page<Review> page = reviewRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<ReviewDto>>builder()
                .content(reviewMapper.fromEntityToReviewDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    private Booking getBookingOrThrow(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Booking not found", ErrorCode.BOOKING_ERROR_NOT_FOUND));
    }

    private void validateRenterBookingPermission(Booking booking) {
        if (!isRenter()) {
            return;
        }

        if (booking == null || booking.getRenter() == null || booking.getRenter().getAccount() == null) {
            throw new BadRequestException("Booking is not linked to renter account", ErrorCode.BOOKING_ERROR_PERMISSION_DENIED);
        }

        Long renterAccountId = booking.getRenter().getAccount().getId();
        if (renterAccountId == null || !renterAccountId.equals(getCurrentUser())) {
            throw new BadRequestException("You do not have permission for this booking", ErrorCode.BOOKING_ERROR_PERMISSION_DENIED);
        }
    }

    private void updateCarRatingStats(Car car, Integer newRating, Integer oldRating) {
        if (car == null) return;

        int currentCount = car.getRatingCount() != null ? car.getRatingCount() : 0;
        double currentAvg = car.getRatingAverage() != null ? car.getRatingAverage() : 0.0;
        Map<String, Integer> distribution = parseDistribution(car.getRatingDistribution());

        if (oldRating != null && newRating != null) {
            if (currentCount > 0) {
                double totalScore = currentAvg * currentCount;
                totalScore = totalScore - oldRating + newRating;
                car.setRatingAverage(totalScore / currentCount);
            }
            distribution.merge(String.valueOf(oldRating), -1, Integer::sum);
            distribution.merge(String.valueOf(newRating), 1, Integer::sum);
        } else if (newRating != null && oldRating == null) {
            int newCount = currentCount + 1;
            double totalScore = currentAvg * currentCount + newRating;
            car.setRatingAverage(totalScore / newCount);
            car.setRatingCount(newCount);
            distribution.merge(String.valueOf(newRating), 1, Integer::sum);
        } else if (oldRating != null && newRating == null) {
            int newCount = currentCount - 1;
            if (newCount > 0) {
                double totalScore = currentAvg * currentCount - oldRating;
                car.setRatingAverage(totalScore / newCount);
            } else {
                car.setRatingAverage(0.0);
            }
            car.setRatingCount(Math.max(0, newCount));
            distribution.merge(String.valueOf(oldRating), -1, Integer::sum);
        }

        car.setRatingDistribution(serializeDistribution(distribution));
        carRepository.save(car);
    }

    private void updateOwnerRatingStats(User owner, Integer newRating, Integer oldRating) {
        if (owner == null) return;

        int currentCount = owner.getRatingCount() != null ? owner.getRatingCount() : 0;
        double currentAvg = owner.getRatingAverage() != null ? owner.getRatingAverage() : 0.0;
        Map<String, Integer> distribution = parseDistribution(owner.getRatingDistribution());

        if (oldRating != null && newRating != null) {
            if (currentCount > 0) {
                double totalScore = currentAvg * currentCount;
                totalScore = totalScore - oldRating + newRating;
                owner.setRatingAverage(totalScore / currentCount);
            }
            distribution.merge(String.valueOf(oldRating), -1, Integer::sum);
            distribution.merge(String.valueOf(newRating), 1, Integer::sum);
        } else if (newRating != null && oldRating == null) {
            int newCount = currentCount + 1;
            double totalScore = currentAvg * currentCount + newRating;
            owner.setRatingAverage(totalScore / newCount);
            owner.setRatingCount(newCount);
            distribution.merge(String.valueOf(newRating), 1, Integer::sum);
        } else if (oldRating != null && newRating == null) {
            int newCount = currentCount - 1;
            if (newCount > 0) {
                double totalScore = currentAvg * currentCount - oldRating;
                owner.setRatingAverage(totalScore / newCount);
            } else {
                owner.setRatingAverage(0.0);
            }
            owner.setRatingCount(Math.max(0, newCount));
            distribution.merge(String.valueOf(oldRating), -1, Integer::sum);
        }

        owner.setRatingDistribution(serializeDistribution(distribution));
        userRepository.save(owner);
    }

    private Map<String, Integer> parseDistribution(String json) {
        Map<String, Integer> distribution = new HashMap<>();
        distribution.put("1", 0);
        distribution.put("2", 0);
        distribution.put("3", 0);
        distribution.put("4", 0);
        distribution.put("5", 0);
        if (json != null && !json.isEmpty()) {
            try {
                Map<String, Integer> parsed = objectMapper.readValue(json, new TypeReference<Map<String, Integer>>() {});
                distribution.putAll(parsed);
            } catch (Exception e) {
                log.warn("Failed to parse rating distribution: {}", json, e);
            }
        }
        return distribution;
    }

    private String serializeDistribution(Map<String, Integer> distribution) {
        try {
            return objectMapper.writeValueAsString(distribution);
        } catch (Exception e) {
            log.warn("Failed to serialize rating distribution", e);
            return "{\"1\":0,\"2\":0,\"3\":0,\"4\":0,\"5\":0}";
        }
    }
}


