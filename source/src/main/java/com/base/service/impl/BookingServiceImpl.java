package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.booking.BookingDto;
import com.base.dto.bookingHistory.BookingHistoryDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.BookingHistoryMapper;
import com.base.mapper.BookingMapper;
import com.base.model.Booking;
import com.base.model.BookingHistory;
import com.base.model.Car;
import com.base.model.CarPricing;
import com.base.model.HandoverImage;
import com.base.model.HandoverReport;
import com.base.model.User;
import com.base.model.criteria.BookingCriteria;
import com.base.model.criteria.BookingHistoryCriteria;
import com.base.repository.BookingHistoryRepository;
import com.base.repository.BookingRepository;
import com.base.repository.CarCalendarExceptionRepository;
import com.base.repository.CarPricingRepository;
import com.base.repository.CarRepository;
import com.base.repository.HandoverReportRepository;
import com.base.repository.UserRepository;
import com.base.request.booking.BookingActionRequest;
import com.base.request.booking.CompleteBookingRequest;
import com.base.request.booking.CreateBookingRequest;
import com.base.request.booking.CreateHandoverImageRequest;
import com.base.request.booking.CreateHandoverReportRequest;
import com.base.service.ABasicService;
import com.base.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl extends ABasicService implements BookingService {

    private final BookingRepository bookingRepository;
    private final BookingHistoryRepository bookingHistoryRepository;
    private final HandoverReportRepository handoverReportRepository;
    private final CarRepository carRepository;
    private final CarPricingRepository carPricingRepository;
    private final CarCalendarExceptionRepository carCalendarExceptionRepository;
    private final UserRepository userRepository;
    private final BookingMapper bookingMapper;
    private final BookingHistoryMapper bookingHistoryMapper;

    @Override
    @Transactional
    public BookingDto create(CreateBookingRequest request) {
        validateBookingDateRange(request.getStartDate(), request.getEndDate());

        Car car = carRepository.findById(request.getCarId())
                .orElseThrow(() -> new NotFoundException("Car not found", ErrorCode.CAR_NOT_FOUND));

        if (!BaseConstant.CAR_STATE_VERIFIED.equals(car.getState())) {
            throw new BadRequestException("Car is not available for booking", ErrorCode.BOOKING_ERROR_INVALID_STATE);
        }

        if (bookingRepository.findOverlaps(car.getId(), request.getStartDate(), request.getEndDate(), BaseConstant.BOOKING_STATE_CANCELLED).size() > 0) {
            throw new BadRequestException("Car has been booked for selected date range", ErrorCode.BOOKING_ERROR_TIME_CONFLICT);
        }

        if (carCalendarExceptionRepository.existsOverlap(car.getId(), request.getStartDate(), request.getEndDate())) {
            throw new BadRequestException("Car is blocked for selected date range", ErrorCode.BOOKING_ERROR_TIME_CONFLICT);
        }

        CarPricing pricing = carPricingRepository.findByCarIdAndIsDefaultTrue(car.getId())
                .orElseThrow(() -> new NotFoundException("Car pricing not found", ErrorCode.CAR_PRICING_NOT_FOUND));

        long totalDays = countDays(request.getStartDate(), request.getEndDate());
        BigDecimal totalAmount = pricing.getDailyRate().multiply(BigDecimal.valueOf(totalDays));
        BigDecimal depositAmount = pricing.getSecurityDeposit() == null ? BigDecimal.ZERO : pricing.getSecurityDeposit();

        Booking booking = bookingMapper.fromCreateRequestToEntity(request);
        booking.setCar(car);
        booking.setRenter(getCurrentSessionUser());
        booking.setState(BaseConstant.BOOKING_STATE_PENDING);
        booking.setPaymentStatus(BaseConstant.BOOKING_PAYMENT_STATUS_UNPAID);
        booking.setDepositAmount(depositAmount);
        booking.setTotalAmount(totalAmount);
        booking.setStatus(BaseConstant.STATUS_ACTIVE);

        Booking saved = bookingRepository.save(booking);
        createHistory(saved, "Tạo yêu cầu đặt xe", saved.getState());
        return bookingMapper.fromEntityToDetailDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingDto getById(Long id) {
        Booking booking = getBookingOrThrow(id);
        ensureCanRead(booking);
        return bookingMapper.fromEntityToDetailDto(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseListDto<List<BookingDto>> list(BookingCriteria criteria, Pageable pageable) {
        if (isOwner()) {
            criteria.setOwnerId(getCurrentSessionUser().getId());
        } else if (isRenter()) {
            criteria.setRenterId(getCurrentSessionUser().getId());
        }

        Page<Booking> page = bookingRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<BookingDto>>builder()
                .content(bookingMapper.fromEntityToListDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseListDto<List<BookingHistoryDto>> histories(BookingHistoryCriteria criteria, Pageable pageable) {
        if (isOwner()) {
            criteria.setOwnerId(getCurrentSessionUser().getId());
        } else if (isRenter()) {
            criteria.setRenterId(getCurrentSessionUser().getId());
        }

        Page<BookingHistory> page = bookingHistoryRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<BookingHistoryDto>>builder()
                .content(bookingHistoryMapper.fromEntityToDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    @Transactional
    public BookingDto cancel(BookingActionRequest request) {
        Booking booking = getBookingOrThrow(request.getId());
        ensureRenterAction(booking);

        if (!BaseConstant.BOOKING_STATE_PENDING.equals(booking.getState())
                && !BaseConstant.BOOKING_STATE_CONFIRMED.equals(booking.getState())) {
            throw new BadRequestException("Booking cannot be cancelled in current state", ErrorCode.BOOKING_ERROR_INVALID_STATE);
        }

        booking.setState(BaseConstant.BOOKING_STATE_CANCELLED);
        if (!BaseConstant.BOOKING_PAYMENT_STATUS_UNPAID.equals(booking.getPaymentStatus())) {
            booking.setPaymentStatus(BaseConstant.BOOKING_PAYMENT_STATUS_REFUNDED);
        }

        Booking saved = bookingRepository.save(booking);
        createHistory(saved, request.getReason() == null ? "Khach thue huy don" : request.getReason(), saved.getState());
        return bookingMapper.fromEntityToDetailDto(saved);
    }

    @Override
    @Transactional
    public BookingDto confirm(BookingActionRequest request) {
        Booking booking = getBookingOrThrow(request.getId());
        ensureOwnerAction(booking);

        if (!BaseConstant.BOOKING_STATE_PENDING.equals(booking.getState())) {
            throw new BadRequestException("Only pending booking can be confirmed", ErrorCode.BOOKING_ERROR_INVALID_STATE);
        }

        booking.setState(BaseConstant.BOOKING_STATE_CONFIRMED);
        if (BaseConstant.BOOKING_PAYMENT_STATUS_UNPAID.equals(booking.getPaymentStatus())) {
            booking.setPaymentStatus(BaseConstant.BOOKING_PAYMENT_STATUS_DEPOSIT_PAID);
        }

        Booking saved = bookingRepository.save(booking);
        createHistory(saved, request.getReason() == null ? "Chu xe xac nhan don" : request.getReason(), saved.getState());
        return bookingMapper.fromEntityToDetailDto(saved);
    }

    @Override
    @Transactional
    public BookingDto complete(CompleteBookingRequest request) {
        Booking booking = getBookingOrThrow(request.getId());
        ensureOwnerAction(booking);

        if (!BaseConstant.BOOKING_STATE_RETURNED.equals(booking.getState())) {
            throw new BadRequestException("Only returned booking can be completed", ErrorCode.BOOKING_ERROR_INVALID_STATE);
        }

        BigDecimal additionalAmount = request.getAdditionalAmount() == null ? BigDecimal.ZERO : request.getAdditionalAmount();
        booking.setTotalAmount(booking.getTotalAmount().add(additionalAmount));
        booking.setState(BaseConstant.BOOKING_STATE_COMPLETED);
        booking.setPaymentStatus(BaseConstant.BOOKING_PAYMENT_STATUS_FULLY_PAID);

        Booking saved = bookingRepository.save(booking);
        createHistory(saved, request.getReason() == null ? "Hoan tat don thue" : request.getReason(), saved.getState());
        return bookingMapper.fromEntityToDetailDto(saved);
    }

    @Override
    @Transactional
    public BookingDto handover(CreateHandoverReportRequest request) {
        Booking booking = getBookingOrThrow(request.getBookingId());
        ensureOwnerAction(booking);

        if (!BaseConstant.BOOKING_STATE_CONFIRMED.equals(booking.getState())) {
            throw new BadRequestException("Only confirmed booking can be handed over", ErrorCode.BOOKING_ERROR_INVALID_STATE);
        }

        createHandoverReport(booking, request, BaseConstant.REPORT_TYPE_PICKUP);

        booking.setState(BaseConstant.BOOKING_STATE_PICKED_UP);
        Booking saved = bookingRepository.save(booking);
        createHistory(saved, "Ban giao xe", saved.getState());
        return bookingMapper.fromEntityToDetailDto(saved);
    }

    @Override
    @Transactional
    public BookingDto doReturn(CreateHandoverReportRequest request) {
        Booking booking = getBookingOrThrow(request.getBookingId());
        ensureOwnerAction(booking);

        if (!BaseConstant.BOOKING_STATE_PICKED_UP.equals(booking.getState())) {
            throw new BadRequestException("Only picked up booking can be returned", ErrorCode.BOOKING_ERROR_INVALID_STATE);
        }

        createHandoverReport(booking, request, BaseConstant.REPORT_TYPE_RETURN);

        booking.setState(BaseConstant.BOOKING_STATE_RETURNED);
        Booking saved = bookingRepository.save(booking);
        createHistory(saved, "Nhan lai xe", saved.getState());
        return bookingMapper.fromEntityToDetailDto(saved);
    }

    private void createHandoverReport(Booking booking, CreateHandoverReportRequest request, Integer reportType) {
        HandoverReport report = new HandoverReport();
        report.setBooking(booking);
        report.setReportType(reportType);
        report.setFuelLevel(request.getFuelLevel());
        report.setOdometer(request.getOdometer());
        report.setNote(request.getNote());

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

        handoverReportRepository.save(report);
    }

    private void ensureCanRead(Booking booking) {
        if (isAdmin() || isStaff()) {
            return;
        }

        User current = getCurrentSessionUser();
        if (isOwner()) {
            if (booking.getCar() == null || booking.getCar().getOwner() == null
                    || !booking.getCar().getOwner().getId().equals(current.getId())) {
                throw new BadRequestException("Permission denied", ErrorCode.BOOKING_ERROR_PERMISSION_DENIED);
            }
            return;
        }

        if (isRenter()) {
            if (booking.getRenter() == null || !booking.getRenter().getId().equals(current.getId())) {
                throw new BadRequestException("Permission denied", ErrorCode.BOOKING_ERROR_PERMISSION_DENIED);
            }
            return;
        }

        throw new BadRequestException("Permission denied", ErrorCode.BOOKING_ERROR_PERMISSION_DENIED);
    }

    private void ensureOwnerAction(Booking booking) {
        if (isAdmin() || isStaff()) {
            return;
        }

        User current = getCurrentSessionUser();
        if (!isOwner() || booking.getCar() == null || booking.getCar().getOwner() == null
                || !booking.getCar().getOwner().getId().equals(current.getId())) {
            throw new BadRequestException("Only owner can perform this action", ErrorCode.BOOKING_ERROR_PERMISSION_DENIED);
        }
    }

    private void ensureRenterAction(Booking booking) {
        if (isAdmin() || isStaff()) {
            return;
        }

        User current = getCurrentSessionUser();
        if (!isRenter() || booking.getRenter() == null || !booking.getRenter().getId().equals(current.getId())) {
            throw new BadRequestException("Only renter can perform this action", ErrorCode.BOOKING_ERROR_PERMISSION_DENIED);
        }
    }

    private Booking getBookingOrThrow(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Booking not found", ErrorCode.BOOKING_ERROR_NOT_FOUND));
    }

    private void createHistory(Booking booking, String reason, Integer state) {
        BookingHistory history = new BookingHistory();
        history.setBooking(booking);
        history.setState(state);
        history.setReason(reason);
        history.setChangeBy(getCurrentSessionUser());
        bookingHistoryRepository.save(history);
    }

    private void validateBookingDateRange(Date startDate, Date endDate) {
        if (startDate.after(endDate)) {
            throw new BadRequestException("Start date must be before or equal to end date", ErrorCode.BOOKING_ERROR_DATE_INVALID);
        }
    }

    private long countDays(Date startDate, Date endDate) {
        LocalDate start = startDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate end = endDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return ChronoUnit.DAYS.between(start, end) + 1;
    }

    private User getCurrentSessionUser() {
        Long accountId = getCurrentUser();
        return userRepository.findFirstByAccount_Id(accountId)
                .orElseThrow(() -> new NotFoundException("User not found", ErrorCode.USER_ERROR_NOT_FOUND));
    }
}

