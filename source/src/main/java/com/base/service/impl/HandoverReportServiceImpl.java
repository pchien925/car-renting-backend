package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.HandoverReportDto;
import com.base.dto.ResponseListDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.HandoverReportMapper;
import com.base.model.Booking;
import com.base.model.Category;
import com.base.model.HandoverFee;
import com.base.model.HandoverImage;
import com.base.model.HandoverReport;
import com.base.model.User;
import com.base.model.criteria.HandoverReportCriteria;
import com.base.repository.BookingHistoryRepository;
import com.base.repository.BookingRepository;
import com.base.repository.CategoryRepository;
import com.base.repository.HandoverFeeRepository;
import com.base.repository.HandoverReportRepository;
import com.base.repository.UserRepository;
import com.base.request.handoverReport.ConfirmHandoverReportRequest;
import com.base.request.handoverReport.CreateHandoverFeeRequest;
import com.base.request.handoverReport.CreateHandoverImageRequest;
import com.base.request.handoverReport.CreateHandoverReportRequest;
import com.base.service.ABasicService;
import com.base.service.HandoverReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HandoverReportServiceImpl extends ABasicService implements HandoverReportService {
    private final HandoverReportRepository handoverReportRepository;
    private final BookingRepository bookingRepository;
    private final BookingHistoryRepository bookingHistoryRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final HandoverFeeRepository handoverFeeRepository;
    private final HandoverReportMapper handoverReportMapper;

    @Override
    @Transactional
    public HandoverReportDto create(CreateHandoverReportRequest request) {
        Booking booking = getBookingOrThrow(request.getBookingId());
        ensureOwnerAction(booking);

        // Validate booking state
        Integer reportType = request.getReportType();
        if (BaseConstant.REPORT_TYPE_PICKUP.equals(reportType)) {
            if (!BaseConstant.BOOKING_STATE_CONFIRMED.equals(booking.getState())) {
                throw new BadRequestException("Only confirmed booking can be handed over", ErrorCode.BOOKING_ERROR_INVALID_STATE);
            }
            // Check if pickup report already exists for this booking
            long pickupReportCount = handoverReportRepository.countByBookingIdAndReportType(
                    booking.getId(),
                    BaseConstant.REPORT_TYPE_PICKUP
            );
            if (pickupReportCount > 0) {
                throw new BadRequestException("Booking already has a pickup handover report", ErrorCode.BOOKING_ERROR_INVALID_STATE);
            }
        } else if (BaseConstant.REPORT_TYPE_RETURN.equals(reportType)) {
            if (!BaseConstant.BOOKING_STATE_PICKED_UP.equals(booking.getState())) {
                throw new BadRequestException("Only picked up booking can be returned", ErrorCode.BOOKING_ERROR_INVALID_STATE);
            }
            // Check if return report already exists for this booking
            long returnReportCount = handoverReportRepository.countByBookingIdAndReportType(
                    booking.getId(),
                    BaseConstant.REPORT_TYPE_RETURN
            );
            if (returnReportCount > 0) {
                throw new BadRequestException("Booking already has a return handover report", ErrorCode.BOOKING_ERROR_INVALID_STATE);
            }
        } else {
            throw new BadRequestException("Invalid report type", ErrorCode.BOOKING_ERROR_INVALID_STATE);
        }

        HandoverReport report = handoverReportMapper.fromCreateRequestToEntity(request);
        report.setBooking(booking);
        report.setReportType(reportType);
        report.setState(BaseConstant.HANDOVER_REPORT_STATE_PENDING);

        // Handle images
        List<HandoverImage> images = new ArrayList<>();
        if (request.getImages() != null) {
            for (CreateHandoverImageRequest imageRequest : request.getImages()) {
                HandoverImage image = new HandoverImage();
                image.setDescription(imageRequest.getDescription());
                image.setImageUrl(imageRequest.getImageUrl());
                images.add(image);
            }
        }
        report.setImages(images);

        // Handle fees (only for RETURN reports)
        if (BaseConstant.REPORT_TYPE_RETURN.equals(reportType) && request.getFees() != null) {
            List<HandoverFee> fees = new ArrayList<>();
            for (CreateHandoverFeeRequest feeRequest : request.getFees()) {
                HandoverFee fee = new HandoverFee();
                fee.setAmount(feeRequest.getAmount());
                fee.setDescription(feeRequest.getDescription());
                if (feeRequest.getCategoryId() != null) {
                    Category category = categoryRepository.findById(feeRequest.getCategoryId())
                            .orElseThrow(() -> new NotFoundException("Category not found", ErrorCode.CATEGORY_ERROR_NOT_FOUND));
                    fee.setCategory(category);
                }
                fee.setReport(report);
                fees.add(fee);
            }
            report.setFees(fees);
        }

        HandoverReport saved = handoverReportRepository.save(report);

        return handoverReportMapper.fromEntityToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public HandoverReportDto getById(Long id) {
        HandoverReport report = getHandoverReportOrThrow(id);
        return handoverReportMapper.fromEntityToDto(report);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseListDto<List<HandoverReportDto>> list(HandoverReportCriteria criteria, Pageable pageable) {
        if (isOwner()) {
            criteria.setOwnerId(getCurrentSessionUser().getId());
        } else if (isRenter()) {
            criteria.setRenterId(getCurrentSessionUser().getId());
        }

        Page<HandoverReport> page = handoverReportRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<HandoverReportDto>>builder()
                .content(handoverReportMapper.fromEntityToDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    @Transactional
    public HandoverReportDto confirm(ConfirmHandoverReportRequest request) {
        HandoverReport report = getHandoverReportOrThrow(request.getId());

        Booking booking = report.getBooking();
        ensureRenterAction(booking);

        if (BaseConstant.HANDOVER_REPORT_STATE_CONFIRMED.equals(report.getState())) {
            throw new BadRequestException("Handover report already confirmed", ErrorCode.HANDOVER_REPORT_ERROR_CANNOT_UPDATE_CONFIRMED);
        }

        report.setState(BaseConstant.HANDOVER_REPORT_STATE_CONFIRMED);
        HandoverReport saved = handoverReportRepository.save(report);

        if (BaseConstant.REPORT_TYPE_PICKUP.equals(report.getReportType())) {
            booking.setState(BaseConstant.BOOKING_STATE_PICKED_UP);
            createHistory(booking, BaseConstant.MSG_HISTORY_PICKED_UP, booking.getState());
        } else if (BaseConstant.REPORT_TYPE_RETURN.equals(report.getReportType())) {
            BigDecimal additionalFees = handoverFeeRepository.sumFeesByBookingIdAndReportType(
                    booking.getId(), BaseConstant.REPORT_TYPE_RETURN);
            if (additionalFees == null) additionalFees = BigDecimal.ZERO;

            if (BaseConstant.BOOKING_PAYMENT_STATUS_FULLY_PAID.equals(booking.getPaymentStatus())
                    && additionalFees.compareTo(BigDecimal.ZERO) == 0) {
                booking.setState(BaseConstant.BOOKING_STATE_COMPLETED);
                createHistory(booking, BaseConstant.MSG_HISTORY_COMPLETED, booking.getState());
            } else {
                booking.setState(BaseConstant.BOOKING_STATE_RETURNED);
                createHistory(booking, BaseConstant.MSG_HISTORY_RETURNED, booking.getState());
            }
        }
        bookingRepository.save(booking);

        return handoverReportMapper.fromEntityToDto(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        HandoverReport report = getHandoverReportOrThrow(id);

        // Only owner can delete
        Booking booking = report.getBooking();
        ensureOwnerAction(booking);

        // Cannot delete confirmed report
        if (BaseConstant.HANDOVER_REPORT_STATE_CONFIRMED.equals(report.getState())) {
            throw new BadRequestException("Cannot delete confirmed handover report", ErrorCode.HANDOVER_REPORT_ERROR_CANNOT_DELETE_CONFIRMED);
        }

        handoverReportRepository.deleteById(id);
    }

    private HandoverReport getHandoverReportOrThrow(Long id) {
        return handoverReportRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Handover report not found", ErrorCode.HANDOVER_REPORT_ERROR_NOT_FOUND));
    }

    private Booking getBookingOrThrow(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Booking not found", ErrorCode.BOOKING_ERROR_NOT_FOUND));
    }

    private void ensureRenterAction(Booking booking) {
        User current = getCurrentSessionUser();
        if (!isRenter() || booking.getRenter() == null
                || !booking.getRenter().getId().equals(current.getId())) {
            throw new BadRequestException("Access denied. Renter role required for this booking.", ErrorCode.BOOKING_ERROR_PERMISSION_DENIED);
        }
    }

    private void ensureOwnerAction(Booking booking) {
        User current = getCurrentSessionUser();
        if (!isOwner() || booking.getCar() == null || booking.getCar().getOwner() == null
                || !booking.getCar().getOwner().getId().equals(current.getId())) {
            throw new BadRequestException("Access denied. Car owner role required for this booking.", ErrorCode.BOOKING_ERROR_PERMISSION_DENIED);
        }
    }

    private User getCurrentSessionUser() {
        Long accountId = getCurrentUser();
        return userRepository.findFirstByAccount_Id(accountId)
                .orElseThrow(() -> new NotFoundException("User not found", ErrorCode.USER_ERROR_NOT_FOUND));
    }

    private void createHistory(Booking booking, String reason, Integer state) {
        com.base.model.BookingHistory history = new com.base.model.BookingHistory();
        history.setBooking(booking);
        history.setState(state);
        history.setReason(reason);
        history.setChangeBy(getCurrentSessionUser());
        bookingHistoryRepository.save(history);
    }
}