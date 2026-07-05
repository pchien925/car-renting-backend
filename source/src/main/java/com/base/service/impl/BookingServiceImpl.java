package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.HandoverReportDto;
import com.base.dto.ResponseListDto;
import com.base.dto.booking.BookingDto;
import com.base.dto.booking.CalculatePriceDto;
import com.base.dto.booking.CalculateRemainingDto;
import com.base.dto.bookingHistory.BookingHistoryDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.BookingHistoryMapper;
import com.base.mapper.BookingMapper;
import com.base.mapper.HandoverReportMapper;
import com.base.model.*;
import com.base.model.criteria.BookingCriteria;
import com.base.model.criteria.BookingHistoryCriteria;
import com.base.model.criteria.HandoverReportCriteria;
import com.base.repository.*;
import com.base.model.Setting;
import com.base.request.booking.*;
import com.base.request.handoverReport.CreateHandoverImageRequest;
import com.base.request.handoverReport.CreateHandoverReportRequest;
import com.base.service.ABasicService;
import com.base.service.BookingService;
import com.base.service.CarPricingService;
import com.base.util.DateUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl extends ABasicService implements BookingService {
    private final BookingRepository bookingRepository;
    private final BookingHistoryRepository bookingHistoryRepository;
    private final HandoverReportRepository handoverReportRepository;
    private final CarRepository carRepository;
    private final CarPricingService carPricingService;
    private final CarCalendarExceptionRepository carCalendarExceptionRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final CouponRepository couponRepository;
    private final SettingRepository settingRepository;
    private final HandoverFeeRepository handoverFeeRepository;
    private final BookingMapper bookingMapper;
    private final BookingHistoryMapper bookingHistoryMapper;
    private final HandoverReportMapper handoverReportMapper;

    @Override
    @Transactional
    public BookingDto create(CreateBookingRequest request) {
        Date startDate = DateUtils.normalizeToStartOfDayUTC(request.getStartDate());
        Date endDate   = DateUtils.normalizeToStartOfDayUTC(request.getEndDate());

        validateBookingDateRange(startDate, endDate);

        Car car = carRepository.findById(request.getCarId())
                .orElseThrow(() -> new NotFoundException("Car not found", ErrorCode.CAR_NOT_FOUND));

        if (!BaseConstant.CAR_STATE_VERIFIED.equals(car.getState())) {
            throw new BadRequestException("Car is not available for booking", ErrorCode.BOOKING_ERROR_INVALID_STATE);
        }

        if (!bookingRepository.findOverlaps(car.getId(), startDate, endDate, BaseConstant.BOOKING_STATE_CANCELLED).isEmpty()) {
            throw new BadRequestException("Car has already been booked for the selected dates", ErrorCode.BOOKING_ERROR_TIME_CONFLICT);
        }

        if (carCalendarExceptionRepository.existsOverlap(car.getId(), startDate, endDate)) {
            throw new BadRequestException("Car is blocked for the selected date range", ErrorCode.BOOKING_ERROR_TIME_CONFLICT);
        }

        CarPricing startDayPricing = carPricingService.getPricingByDateRange(car.getId(), startDate);
        BigDecimal totalAmount = calculateTotalAmount(car.getId(), startDate, endDate);
        BigDecimal depositAmount = startDayPricing.getSecurityDeposit() == null
                ? BigDecimal.ZERO : startDayPricing.getSecurityDeposit();

        BigDecimal discountAmount = BigDecimal.ZERO;
        Coupon appliedCoupon = null;

        if (request.getCouponCode() != null && !request.getCouponCode().isBlank()) {
            appliedCoupon = validateAndApplyCoupon(request.getCouponCode(), totalAmount, getCurrentSessionUser());
            discountAmount = calculateDiscount(appliedCoupon.getPromotion(), totalAmount);
        }

        Booking booking = bookingMapper.fromCreateRequestToEntity(request);
        booking.setStartDate(startDate);
        booking.setEndDate(endDate);
        booking.setCar(car);
        booking.setOwner(car.getOwner());
        booking.setRenter(getCurrentSessionUser());
        booking.setState(BaseConstant.BOOKING_STATE_PENDING);
        booking.setPaymentStatus(BaseConstant.BOOKING_PAYMENT_STATUS_UNPAID);
        booking.setDepositAmount(depositAmount);
        booking.setTotalAmount(totalAmount);
        booking.setDiscountAmount(discountAmount);
        booking.setCoupon(appliedCoupon);
        booking.setStatus(BaseConstant.STATUS_ACTIVE);

        Booking saved = bookingRepository.save(booking);

        if (appliedCoupon != null) {
            appliedCoupon.setIsUsed(true);
            couponRepository.save(appliedCoupon);
        }

        String couponNote = (appliedCoupon != null) ? "Mã: " + appliedCoupon.getCode() : "Không dùng mã";
        createHistory(saved, String.format(BaseConstant.MSG_HISTORY_CREATE, couponNote), saved.getState());

        return bookingMapper.fromEntityToDetailDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingDto getById(Long id) {
        Booking booking = getBookingOrThrow(id);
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
    public ResponseListDto<List<BookingDto>> myList(BookingCriteria criteria, Pageable pageable) {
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
    @Transactional(readOnly = true)
    public ResponseListDto<List<HandoverReportDto>> listHandoverReports(HandoverReportCriteria criteria, Pageable pageable) {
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
    public BookingDto cancel(BookingActionRequest request) {
        Booking booking = getBookingOrThrow(request.getId());
        ensureRenterAction(booking);

        if (!BaseConstant.BOOKING_STATE_PENDING.equals(booking.getState())
                && !BaseConstant.BOOKING_STATE_CONFIRMED.equals(booking.getState())) {
            throw new BadRequestException("Booking cannot be cancelled in current state", ErrorCode.BOOKING_ERROR_INVALID_STATE);
        }

        // Check booking cancellation deadline from system settings
        validateCancelDeadline(booking);

        booking.setState(BaseConstant.BOOKING_STATE_CANCELLED);

        String reason = (request.getReason() != null && !request.getReason().isBlank()) ? request.getReason() : "Người dùng hủy";

        Integer currentPaymentStatus = booking.getPaymentStatus();

        // If payment was already made, create a refund request (pending approval)
        if (BaseConstant.BOOKING_PAYMENT_STATUS_DEPOSIT_PAID.equals(currentPaymentStatus)
                || BaseConstant.BOOKING_PAYMENT_STATUS_FULLY_PAID.equals(currentPaymentStatus)) {

            booking.setPaymentStatus(BaseConstant.BOOKING_PAYMENT_STATUS_REFUND_PENDING);

            // Create REFUND transaction in PENDING state
            BigDecimal refundAmount = BaseConstant.BOOKING_PAYMENT_STATUS_DEPOSIT_PAID.equals(currentPaymentStatus)
                    ? booking.getDepositAmount()
                    : booking.getTotalAmount().subtract(booking.getDiscountAmount());

            Transaction refundTxn = Transaction.builder()
                    .booking(booking)
                    .type(BaseConstant.TRANSACTION_TYPE_REFUND)
                    .direction(BaseConstant.TRANSACTION_DIRECTION_OUTBOUND)
                    .amount(refundAmount)
                    .state(BaseConstant.TRANSACTION_STATE_PENDING)
                    .gateway(BaseConstant.TRANSACTION_GATEWAY_VNPAY)
                    .gatewayOrderInfo("Hoan tien don #" + booking.getId() + ". " + reason)
                    .build();

            transactionRepository.save(refundTxn);
        }
        // If no payment was made, just mark as unpaid
        else {
            booking.setPaymentStatus(BaseConstant.BOOKING_PAYMENT_STATUS_UNPAID);
        }

        Booking saved = bookingRepository.save(booking);

        createHistory(saved, String.format(BaseConstant.MSG_HISTORY_CANCEL, reason), saved.getState());
        if (BaseConstant.BOOKING_PAYMENT_STATUS_REFUND_PENDING.equals(saved.getPaymentStatus())) {
            createHistory(saved, String.format(BaseConstant.MSG_HISTORY_REFUND_REQUEST, reason), saved.getState());
        }

        return bookingMapper.fromEntityToDetailDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CalculateRemainingDto calculateRemaining(Long bookingId) {
        Booking booking = getBookingOrThrow(bookingId);

        BigDecimal totalPaid = transactionRepository.sumAmountByBookingAndStateAndDirection(
                bookingId,
                BaseConstant.TRANSACTION_STATE_SUCCESS,
                BaseConstant.TRANSACTION_DIRECTION_INBOUND);

        BigDecimal additionalFees = handoverFeeRepository.sumFeesByBookingIdAndReportType(
                bookingId,
                BaseConstant.REPORT_TYPE_RETURN);

        List<HandoverReport> reports = handoverReportRepository.findByBookingIdWithFees(bookingId);
        HandoverReport returnReport = reports.stream()
                .filter(r -> BaseConstant.REPORT_TYPE_RETURN.equals(r.getReportType()))
                .reduce((first, second) -> second)
                .orElse(null);

        HandoverReportDto returnReportDto = returnReport != null
                ? handoverReportMapper.fromEntityToDto(returnReport)
                : null;

        BigDecimal discount = booking.getDiscountAmount() != null ? booking.getDiscountAmount() : BigDecimal.ZERO;
        BigDecimal totalAmount = booking.getTotalAmount().subtract(discount).add(additionalFees);
        BigDecimal remainingAmount = totalAmount.subtract(totalPaid);

        return CalculateRemainingDto.builder()
                .bookingId(booking.getId())
                .bookingTotal(booking.getTotalAmount())
                .discountAmount(discount)
                .additionalFees(additionalFees)
                .totalAmount(totalAmount)
                .totalPaid(totalPaid)
                .remainingAmount(remainingAmount)
                .returnHandoverReport(returnReportDto)
                .paymentStatus(booking.getPaymentStatus())
                .build();
    }

    @Override
    @Transactional
    public void cancelExpiredBookings() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.add(Calendar.MINUTE, -15);
        Date threshold = cal.getTime();

        List<Booking> expiredBookings = bookingRepository.findExpiredUnpaidBookings(
                BaseConstant.BOOKING_PAYMENT_STATUS_UNPAID,
                BaseConstant.BOOKING_STATE_PENDING,
                threshold,
                BaseConstant.STATUS_ACTIVE
        );

        for (Booking booking : expiredBookings) {
            booking.setState(BaseConstant.BOOKING_STATE_CANCELLED);
            bookingRepository.save(booking);

            BookingHistory history = new BookingHistory();
            history.setBooking(booking);
            history.setState(BaseConstant.BOOKING_STATE_CANCELLED);
            history.setReason("Tự động hủy do quá hạn thanh toán");
            bookingHistoryRepository.save(history);
        }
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
        createHistory(saved, BaseConstant.MSG_HISTORY_CONFIRM, saved.getState());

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
        if (!BaseConstant.BOOKING_PAYMENT_STATUS_FULLY_PAID.equals(booking.getPaymentStatus())) {
            throw new BadRequestException("Booking cannot be completed until fully paid", ErrorCode.BOOKING_ERROR_NOT_PAID_FULLY);
        }

        BigDecimal extra = request.getAdditionalAmount() == null ? BigDecimal.ZERO : request.getAdditionalAmount();
        booking.setTotalAmount(booking.getTotalAmount().add(extra));
        booking.setState(BaseConstant.BOOKING_STATE_COMPLETED);
        booking.setPaymentStatus(BaseConstant.BOOKING_PAYMENT_STATUS_FULLY_PAID);

        User owner = booking.getOwner();
        owner.setTotalBooking(owner.getTotalBooking() == null ? 1 : owner.getTotalBooking() + 1);
        userRepository.save(owner);

        Booking saved = bookingRepository.save(booking);
        String reason = (request.getReason() != null) ? request.getReason() : "Thanh toán xong";
        createHistory(saved, String.format(BaseConstant.MSG_HISTORY_COMPLETE, extra, reason), saved.getState());

        return bookingMapper.fromEntityToDetailDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CalculatePriceDto calculatePrice(CalculatePriceRequest request) {
        Date startDate = DateUtils.normalizeToStartOfDayUTC(request.getStartDate());
        Date endDate   = DateUtils.normalizeToStartOfDayUTC(request.getEndDate());

        validateBookingDateRange(startDate, endDate);

        Car car = carRepository.findById(request.getCarId())
                .orElseThrow(() -> new NotFoundException("Car not found", ErrorCode.CAR_NOT_FOUND));

        if (!BaseConstant.CAR_STATE_VERIFIED.equals(car.getState())) {
            throw new BadRequestException("Car is not available for booking", ErrorCode.BOOKING_ERROR_INVALID_STATE);
        }

        CarPricing startDayPricing = carPricingService.getPricingByDateRange(car.getId(), startDate);
        long totalDays = countDays(startDate, endDate);
        BigDecimal totalAmount = calculateTotalAmount(car.getId(), startDate, endDate);
        BigDecimal depositAmount = startDayPricing.getSecurityDeposit() == null
                ? BigDecimal.ZERO : startDayPricing.getSecurityDeposit();

        BigDecimal discountAmount = BigDecimal.ZERO;
        String couponCode = null;
        String promotionName = null;

        if (request.getCouponCode() != null && !request.getCouponCode().isBlank()) {
            Coupon appliedCoupon = validateAndApplyCoupon(request.getCouponCode(), totalAmount, getCurrentSessionUser());
            discountAmount = calculateDiscount(appliedCoupon.getPromotion(), totalAmount);
            couponCode = appliedCoupon.getCode();
            promotionName = appliedCoupon.getPromotion().getName();
        }

        return CalculatePriceDto.builder()
                .carId(car.getId())
                .totalDays(totalDays)
                .dailyRate(resolveEffectiveRate(startDayPricing, startDate))
                .totalAmount(totalAmount)
                .discountAmount(discountAmount)
                .finalAmount(totalAmount.subtract(discountAmount))
                .depositAmount(depositAmount)
                .couponCode(couponCode)
                .promotionName(promotionName)
                .build();
    }

    private void ensureOwnerAction(Booking booking) {
        User current = getCurrentSessionUser();
        if (!isOwner() || booking.getCar() == null || booking.getCar().getOwner() == null
                || !booking.getCar().getOwner().getId().equals(current.getId())) {
            throw new BadRequestException("Only owner can perform this action", ErrorCode.BOOKING_ERROR_PERMISSION_DENIED);
        }
    }

    private void ensureRenterAction(Booking booking) {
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
        LocalDate start    = startDate.toInstant().atZone(ZoneOffset.UTC).toLocalDate();
        LocalDate end      = endDate.toInstant().atZone(ZoneOffset.UTC).toLocalDate();
        LocalDate todayUTC = LocalDate.now(ZoneOffset.UTC);

        if (start.isBefore(todayUTC)) {
            throw new BadRequestException("Start date cannot be in the past",
                    ErrorCode.BOOKING_ERROR_DATE_INVALID);
        }

        if (!start.isBefore(end)) {
            throw new BadRequestException("Start date must be before end date",
                    ErrorCode.BOOKING_ERROR_DATE_INVALID);
        }
    }

    /**
     * Validates that the cancellation request is within the allowed deadline
     * configured in system settings (rental_config.booking_cancel_deadline_hours).
     * <p>
     * Calculation: time until pickup (hours) = (startDate - now) in milliseconds / (1000 * 60 * 60)
     * If the remaining hours are less than the configured deadline, cancellation is rejected.
     */
    private void validateCancelDeadline(Booking booking) {
        // Read deadline hours from settings, default to 24 if not configured
        long deadlineHours = 24;
        try {
            String val = settingRepository
                    .findFirstByGroupNameAndKeyName(
                            BaseConstant.SETTING_GROUP_NAME_RENTAL,
                            BaseConstant.SETTING_KEY_CANCEL_DEADLINE_HOURS)
                    .map(Setting::getValueData)
                    .orElse("24");
            deadlineHours = Long.parseLong(val);
            if (deadlineHours < 0) {
                deadlineHours = 0;
            }
        } catch (NumberFormatException e) {
            deadlineHours = 24;
        }

        Date now = new Date();
        long diffMs = booking.getStartDate().getTime() - now.getTime();
        long diffHours = diffMs / (1000 * 60 * 60);

        if (diffHours < deadlineHours) {
            throw new BadRequestException(
                    "Cannot cancel booking within " + deadlineHours + " hours prior to the scheduled pickup date.",
                    ErrorCode.BOOKING_ERROR_INVALID_STATE);
        }
    }

    private long countDays(Date startDate, Date endDate) {
        LocalDate start = startDate.toInstant().atZone(ZoneOffset.UTC).toLocalDate();
        LocalDate end   = endDate.toInstant().atZone(ZoneOffset.UTC).toLocalDate();
        return end.toEpochDay() - start.toEpochDay();
    }

    private BigDecimal calculateTotalAmount(Long carId, Date startDate, Date endDate) {
        LocalDate current = startDate.toInstant().atZone(ZoneOffset.UTC).toLocalDate();
        LocalDate last    = endDate.toInstant().atZone(ZoneOffset.UTC).toLocalDate();

        BigDecimal total = BigDecimal.ZERO;
        while (current.isBefore(last)) {
            Date currentAsDate = Date.from(current.atStartOfDay(ZoneOffset.UTC).toInstant());
            CarPricing pricing = carPricingService.getPricingByDateRange(carId, currentAsDate);
            total = total.add(resolveEffectiveRate(pricing, currentAsDate));
            current = current.plusDays(1);
        }
        return total;
    }

    private BigDecimal resolveEffectiveRate(CarPricing pricing, Date date) {
        boolean weekend = isWeekend(date);

        if (weekend && pricing.getWeekendRate() != null) {
            return pricing.getWeekendRate();
        }

        if (pricing.getDailyRate() != null) {
            return pricing.getDailyRate();
        }

        if (pricing.getWeekendRate() != null) {
            return pricing.getWeekendRate();
        }

        return BigDecimal.ZERO;
    }

    private boolean isWeekend(Date date) {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.setTime(date);
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
        return dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY;
    }

    private User getCurrentSessionUser() {
        Long accountId = getCurrentUser();
        return userRepository.findFirstByAccount_Id(accountId)
                .orElseThrow(() -> new NotFoundException("User not found", ErrorCode.USER_ERROR_NOT_FOUND));
    }

    private Coupon validateAndApplyCoupon(String couponCode, BigDecimal bookingAmount, User currentUser) {
        Coupon coupon = couponRepository.findByCodeAndUserId(couponCode, currentUser.getId())
                .orElseThrow(() -> new NotFoundException(
                        "Coupon not found or doesn't belong to you",
                        ErrorCode.COUPON_ERROR_NOT_FOUND));

        if (Boolean.TRUE.equals(coupon.getIsUsed())) {
            throw new BadRequestException("Coupon has already been used", ErrorCode.COUPON_ERROR_ALREADY_USED);
        }

        Promotion promotion = coupon.getPromotion();
        if (!BaseConstant.PROMOTION_STATE_ACTIVE.equals(promotion.getState())) {
            throw new BadRequestException("Promotion is not active", ErrorCode.PROMOTION_ERROR_INACTIVE);
        }

        Date today        = DateUtils.todayUTC();
        Date promoStart   = DateUtils.normalizeToStartOfDayUTC(promotion.getStartDate());
        Date promoEnd     = DateUtils.normalizeToStartOfDayUTC(promotion.getEndDate());

        if (today.before(promoStart)) {
            throw new BadRequestException("Promotion has not started yet", ErrorCode.PROMOTION_ERROR_NOT_STARTED);
        }
        if (today.after(promoEnd)) {
            throw new BadRequestException("Promotion has expired", ErrorCode.PROMOTION_ERROR_EXPIRED);
        }

        if (promotion.getMinOrderValue() != null &&
                bookingAmount.compareTo(BigDecimal.valueOf(promotion.getMinOrderValue())) < 0) {
            throw new BadRequestException(
                    "Order amount is below minimum requirement: " + promotion.getMinOrderValue(),
                    ErrorCode.BOOKING_ERROR_AMOUNT_TOO_LOW);
        }

        return coupon;
    }

    private BigDecimal calculateDiscount(Promotion promotion, BigDecimal bookingAmount) {
        BigDecimal discount = BigDecimal.ZERO;

        if (BaseConstant.PROMOTION_TYPE_FIXED.equals(promotion.getDiscountType())) {
            // FIXED: discount = min(discountValue, bookingAmount)
            discount = promotion.getDiscountValue().min(bookingAmount);
        } else if (BaseConstant.PROMOTION_TYPE_PERCENTAGE.equals(promotion.getDiscountType())) {
            // PERCENTAGE: discount = (amount * percentage / 100), capped by maxDiscount
            BigDecimal percentDiscount = bookingAmount
                    .multiply(promotion.getDiscountValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

            if (promotion.getMaxDiscount() != null) {
                discount = percentDiscount.min(promotion.getMaxDiscount());
            } else {
                discount = percentDiscount;
            }
        }

        return discount;
    }

}
