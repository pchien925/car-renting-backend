package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.review.ReviewDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.ReviewMapper;
import com.base.model.Booking;
import com.base.model.Review;
import com.base.model.criteria.ReviewCriteria;
import com.base.repository.BookingRepository;
import com.base.repository.ReviewRepository;
import com.base.request.review.CreateReviewRequest;
import com.base.request.review.UpdateReviewRequest;
import com.base.service.ABasicService;
import com.base.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl extends ABasicService implements ReviewService {
    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final ReviewMapper reviewMapper;

    @Override
    @Transactional
    public ReviewDto create(CreateReviewRequest request) {
        Booking booking = getBookingOrThrow(request.getBookingId());
        validateRenterBookingPermission(booking);

        Review review = reviewMapper.fromCreateRequestToEntity(request);
        review.setBooking(booking);
        review.setStatus(BaseConstant.STATUS_ACTIVE);

        return reviewMapper.fromEntityToReviewDto(reviewRepository.save(review));
    }

    @Override
    @Transactional
    public ReviewDto update(UpdateReviewRequest request) {
        Review review = reviewRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Review not found", ErrorCode.REVIEW_ERROR_NOT_FOUND));

        Booking booking = getBookingOrThrow(request.getBookingId());
        validateRenterBookingPermission(booking);
        review.setBooking(booking);

        reviewMapper.fromUpdateRequestToEntity(request, review);
        return reviewMapper.fromEntityToReviewDto(reviewRepository.save(review));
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
}


