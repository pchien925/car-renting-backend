package com.base.service.impl;

import com.base.config.VNPayConfig;
import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.payment.PaymentInitDto;
import com.base.dto.payment.RefundRequestDto;
import com.base.dto.transaction.TransactionDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.BookingMapper;
import com.base.mapper.TransactionMapper;
import com.base.model.Booking;
import com.base.model.BookingHistory;
import com.base.model.Transaction;
import com.base.model.User;
import com.base.model.criteria.TransactionCriteria;
import com.base.repository.BookingHistoryRepository;
import com.base.repository.BookingRepository;
import com.base.repository.HandoverFeeRepository;
import com.base.repository.TransactionRepository;
import com.base.repository.UserRepository;
import com.base.request.payment.InitPaymentRequest;
import com.base.request.payment.RefundActionRequest;
import com.base.service.ABasicService;
import com.base.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl extends ABasicService implements PaymentService {

    private final BookingRepository bookingRepository;
    private final TransactionRepository transactionRepository;
    private final BookingHistoryRepository bookingHistoryRepository;
    private final UserRepository userRepository;
    private final VNPayConfig vnPayConfig;
    private final HandoverFeeRepository handoverFeeRepository;
    private final BookingMapper bookingMapper;
    private final TransactionMapper transactionMapper;

    @Override
    @Transactional
    public PaymentInitDto initPayment(InitPaymentRequest request, String clientIp) {
        Booking booking = getBookingOrThrow(request.getBookingId());
        User currentUser = getCurrentSessionUser();

        validateRenterOwnership(booking, currentUser);

        BigDecimal amount = resolvePaymentAmount(booking, request.getPaymentType());
        Optional<Transaction> pendingTxnOpt = transactionRepository
                .findByBooking_IdAndTypeAndState(booking.getId(), request.getPaymentType(), BaseConstant.TRANSACTION_STATE_PENDING);

        if (pendingTxnOpt.isPresent()) {
            Transaction pendingTxn = pendingTxnOpt.get();

            if (pendingTxn.getExpiredAt().after(new Date())) {
                String paymentUrl = vnPayConfig.buildPaymentUrl(
                        pendingTxn.getGatewayTxnRef(), pendingTxn.getAmount(), clientIp, pendingTxn.getGatewayOrderInfo());

                return PaymentInitDto.builder()
                        .gatewayTxnRef(pendingTxn.getGatewayTxnRef())
                        .paymentUrl(paymentUrl)
                        .amount(pendingTxn.getAmount())
                        .paymentType(pendingTxn.getType())
                        .expiredAt(pendingTxn.getExpiredAt())
                        .build();
            } else {
                pendingTxn.setState(BaseConstant.TRANSACTION_STATE_FAILED);
                pendingTxn.setGatewayRawCallback("System expired before completion");
                transactionRepository.save(pendingTxn);
            }
        }

        String gatewayTxnRef = booking.getId() + "_" + System.currentTimeMillis();
        String orderInfo = "Thanh toan don thue xe #" + booking.getId();

        Date expiredAt = addMinutes(new Date(), 15);

        Transaction transaction = Transaction.builder()
                .booking(booking)
                .type(request.getPaymentType())
                .direction(BaseConstant.TRANSACTION_DIRECTION_INBOUND)
                .amount(amount)
                .state(BaseConstant.TRANSACTION_STATE_PENDING)
                .gateway(BaseConstant.TRANSACTION_GATEWAY_VNPAY)
                .gatewayTxnRef(gatewayTxnRef)
                .gatewayOrderInfo(orderInfo)
                .ipAddress(clientIp)
                .expiredAt(expiredAt)
                .build();

        transactionRepository.save(transaction);

        String paymentUrl = vnPayConfig.buildPaymentUrl(
                gatewayTxnRef, amount, clientIp, orderInfo);

        return PaymentInitDto.builder()
                .gatewayTxnRef(gatewayTxnRef)
                .paymentUrl(paymentUrl)
                .amount(amount)
                .paymentType(request.getPaymentType())
                .expiredAt(expiredAt)
                .build();
    }

    @Override
    @Transactional
    public Map<String, String> handleIpnCallback(Map<String, String> params) {
        if (!vnPayConfig.verifySignature(params)) {
            return Map.of("RspCode", "97", "Message", "Invalid signature");
        }

        String txnRef = params.get("vnp_TxnRef");
        String responseCode = params.get("vnp_ResponseCode");
        String transactionNo = params.get("vnp_TransactionNo");
        String bankCode = params.get("vnp_BankCode");
        String payDate = params.get("vnp_PayDate");
        String rawAmount = params.get("vnp_Amount");

        Transaction txn = transactionRepository.findByGatewayTxnRef(txnRef).orElse(null);
        if (txn == null) {
            return Map.of("RspCode", "01", "Message", "Order not found");
        }

        if (!BaseConstant.TRANSACTION_STATE_PENDING.equals(txn.getState())) {
            return Map.of("RspCode", "02", "Message", "Order already confirmed");
        }

        long expectedAmount = txn.getAmount().longValue() * 100;
        long receivedAmount = Long.parseLong(rawAmount);
        if (expectedAmount != receivedAmount) {
            return Map.of("RspCode", "04", "Message", "Invalid amount");
        }

        boolean success = "00".equals(responseCode);

        txn.setResponseCode(responseCode);
        txn.setGatewayTxnNo(transactionNo);
        txn.setGatewayBankCode(bankCode);
        txn.setGatewayPayDate(payDate);
        txn.setGatewayRawCallback(params.toString());
        txn.setState(success
                ? BaseConstant.TRANSACTION_STATE_SUCCESS
                : BaseConstant.TRANSACTION_STATE_FAILED);
        transactionRepository.save(txn);

        if (success) {
            updateBookingPaymentStatus(txn);
        }

        log.info("[IPN] Processed. txnRef={}, responseCode={}, success={}", txnRef, responseCode, success);
        return Map.of("RspCode", "00", "Message", "Confirm success");
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionDto handleReturnCallback(Map<String, String> params) {
        if (!vnPayConfig.verifySignature(params)) {
            throw new BadRequestException("Invalid payment signature", ErrorCode.PAYMENT_ERROR_INVALID_SIGNATURE);
        }

        String txnRef = params.get("vnp_TxnRef");
        Transaction txn = transactionRepository.findByGatewayTxnRef(txnRef)
                .orElseThrow(() -> new NotFoundException("Transaction not found", ErrorCode.PAYMENT_ERROR_NOT_FOUND));

        return transactionMapper.toDto(txn);
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionDto getByTxnRef(String txnRef) {
        Transaction txn = transactionRepository.findByGatewayTxnRef(txnRef)
                .orElseThrow(() -> new NotFoundException("Transaction not found", ErrorCode.PAYMENT_ERROR_NOT_FOUND));

        validateRenterOwnership(txn.getBooking(), getCurrentSessionUser());

        return transactionMapper.toDto(txn);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseListDto<List<TransactionDto>> list(TransactionCriteria criteria, Pageable pageable) {
        if (isRenter()) {
            criteria.setRenterId(getCurrentSessionUser().getId());
        }

        Page<Transaction> page = transactionRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<TransactionDto>>builder()
                .content(transactionMapper.toDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    @Transactional
    public TransactionDto initiateRefund(Long bookingId) {
        Booking booking = getBookingOrThrow(bookingId);

        if (!BaseConstant.BOOKING_STATE_CANCELLED.equals(booking.getState())) {
            throw new BadRequestException("Only cancelled bookings can be refunded",
                    ErrorCode.PAYMENT_ERROR_INVALID_STATE);
        }

        BigDecimal totalPaid = transactionRepository.sumAmountByBookingAndStateAndDirection(
                bookingId,
                BaseConstant.TRANSACTION_STATE_SUCCESS,
                BaseConstant.TRANSACTION_DIRECTION_INBOUND
        );

        if (totalPaid == null || totalPaid.compareTo(BigDecimal.ZERO) == 0) {
            throw new BadRequestException("No successful payment found to refund",
                    ErrorCode.PAYMENT_ERROR_NOTHING_TO_REFUND);
        }

        if (transactionRepository.existsByBooking_IdAndTypeAndState(
                bookingId, BaseConstant.TRANSACTION_TYPE_REFUND, BaseConstant.TRANSACTION_STATE_PENDING)) {
            throw new BadRequestException("A refund is already in progress",
                    ErrorCode.PAYMENT_ERROR_DUPLICATE_PENDING);
        }

        Transaction refundTxn = Transaction.builder()
                .booking(booking)
                .type(BaseConstant.TRANSACTION_TYPE_REFUND)
                .direction(BaseConstant.TRANSACTION_DIRECTION_OUTBOUND)
                .amount(totalPaid)
                .state(BaseConstant.TRANSACTION_STATE_PENDING)
                .gateway(BaseConstant.TRANSACTION_GATEWAY_VNPAY)
                .gatewayOrderInfo("Hoan tien don #" + bookingId)
                .build();

        transactionRepository.save(refundTxn);

        booking.setPaymentStatus(BaseConstant.BOOKING_PAYMENT_STATUS_REFUND_PENDING);
        bookingRepository.save(booking);

        return transactionMapper.toDto(refundTxn);
    }

    // ======================= REFUND MANAGEMENT =======================

    @Override
    @Transactional
    public TransactionDto approveRefund(RefundActionRequest request) {
        Booking booking = getBookingOrThrow(request.getBookingId());

        if (!isAdmin() && !isStaff()) {
            throw new BadRequestException("Only admin or staff can approve refund", ErrorCode.BOOKING_ERROR_PERMISSION_DENIED);
        }

        if (!BaseConstant.BOOKING_STATE_CANCELLED.equals(booking.getState())) {
            throw new BadRequestException("Booking must be cancelled first", ErrorCode.PAYMENT_ERROR_INVALID_STATE);
        }

        if (!BaseConstant.BOOKING_PAYMENT_STATUS_REFUND_PENDING.equals(booking.getPaymentStatus())) {
            throw new BadRequestException("No pending refund request for this booking", ErrorCode.PAYMENT_ERROR_REFUND_NOT_PENDING);
        }

        Optional<Transaction> pendingRefundOpt = transactionRepository
                .findByBooking_IdAndTypeAndState(booking.getId(), BaseConstant.TRANSACTION_TYPE_REFUND, BaseConstant.TRANSACTION_STATE_PENDING);

        if (pendingRefundOpt.isEmpty()) {
            throw new BadRequestException("No pending refund transaction found", ErrorCode.PAYMENT_ERROR_REFUND_NOT_FOUND);
        }

        Transaction refundTxn = pendingRefundOpt.get();

        User currentUser = getCurrentSessionUser();
        String createdBy = currentUser.getFullName() != null ? currentUser.getFullName() : "Admin";

        Optional<Transaction> originalTxnOpt = transactionRepository
                .findByBooking_IdAndTypeAndState(booking.getId(), BaseConstant.TRANSACTION_TYPE_DEPOSIT, BaseConstant.TRANSACTION_STATE_SUCCESS);

        if (originalTxnOpt.isEmpty()) {
            originalTxnOpt = transactionRepository
                    .findByBooking_IdAndTypeAndState(booking.getId(), BaseConstant.TRANSACTION_TYPE_FULL, BaseConstant.TRANSACTION_STATE_SUCCESS);
        }

        boolean vnpayRefundSuccess = false;
        if (originalTxnOpt.isPresent()) {
            Transaction originalTxn = originalTxnOpt.get();
            try {
                vnpayRefundSuccess = vnPayConfig.processRefund(
                        refundTxn.getGatewayTxnRef() != null ? refundTxn.getGatewayTxnRef() : originalTxn.getGatewayTxnRef(),
                        refundTxn.getAmount(),
                        originalTxn.getGatewayTxnNo() != null ? originalTxn.getGatewayTxnNo() : "",
                        originalTxn.getGatewayPayDate() != null ? originalTxn.getGatewayPayDate() : "",
                        createdBy
                );
            } catch (Exception e) {
                log.error("[Refund] VNPay refund API call failed for bookingId={}", booking.getId(), e);
            }
        }

        if (vnpayRefundSuccess) {
            refundTxn.setState(BaseConstant.TRANSACTION_STATE_SUCCESS);
            transactionRepository.save(refundTxn);

            booking.setPaymentStatus(BaseConstant.BOOKING_PAYMENT_STATUS_REFUNDED);
            bookingRepository.save(booking);

            createHistory(booking, BaseConstant.MSG_HISTORY_REFUND_APPROVED, booking.getState());
            createHistory(booking, String.format(BaseConstant.MSG_HISTORY_REFUND_COMPLETED, refundTxn.getGatewayTxnRef()), booking.getState());

        } else {
            refundTxn.setState(BaseConstant.TRANSACTION_STATE_FAILED);
            refundTxn.setGatewayRawCallback("VNPay refund API call failed");
            transactionRepository.save(refundTxn);

            log.warn("[Refund] VNPay refund failed for bookingId={}. Transaction marked as FAILED for retry.", booking.getId());
            throw new BadRequestException("Refund processing failed. Please try again or contact support.",
                    ErrorCode.PAYMENT_ERROR_REFUND_NOT_PENDING);
        }

        return transactionMapper.toDto(refundTxn);
    }

    @Override
    @Transactional
    public TransactionDto rejectRefund(RefundActionRequest request) {
        Booking booking = getBookingOrThrow(request.getBookingId());

        if (!isAdmin() && !isStaff()) {
            throw new BadRequestException("Only admin or staff can reject refund", ErrorCode.BOOKING_ERROR_PERMISSION_DENIED);
        }

        if (!BaseConstant.BOOKING_STATE_CANCELLED.equals(booking.getState())) {
            throw new BadRequestException("Booking must be cancelled first", ErrorCode.PAYMENT_ERROR_INVALID_STATE);
        }

        if (!BaseConstant.BOOKING_PAYMENT_STATUS_REFUND_PENDING.equals(booking.getPaymentStatus())) {
            throw new BadRequestException("No pending refund request for this booking", ErrorCode.PAYMENT_ERROR_REFUND_NOT_PENDING);
        }

        Optional<Transaction> pendingRefundOpt = transactionRepository
                .findByBooking_IdAndTypeAndState(booking.getId(), BaseConstant.TRANSACTION_TYPE_REFUND, BaseConstant.TRANSACTION_STATE_PENDING);

        if (pendingRefundOpt.isEmpty()) {
            throw new BadRequestException("No pending refund transaction found", ErrorCode.PAYMENT_ERROR_REFUND_NOT_FOUND);
        }

        Transaction refundTxn = pendingRefundOpt.get();

        refundTxn.setState(BaseConstant.TRANSACTION_STATE_REJECTED);
        transactionRepository.save(refundTxn);

        boolean hadFullPayment = transactionRepository.existsByBooking_IdAndTypeAndState(
                booking.getId(), BaseConstant.TRANSACTION_TYPE_FULL, BaseConstant.TRANSACTION_STATE_SUCCESS)
                || transactionRepository.existsByBooking_IdAndTypeAndState(
                booking.getId(), BaseConstant.TRANSACTION_TYPE_REMAINING, BaseConstant.TRANSACTION_STATE_SUCCESS);

        booking.setPaymentStatus(hadFullPayment
                ? BaseConstant.BOOKING_PAYMENT_STATUS_FULLY_PAID
                : BaseConstant.BOOKING_PAYMENT_STATUS_DEPOSIT_PAID);
        bookingRepository.save(booking);

        String reason = (request.getReason() != null && !request.getReason().isBlank())
                ? request.getReason() : "Không có lý do";
        createHistory(booking, String.format(BaseConstant.MSG_HISTORY_REFUND_REJECTED, reason), booking.getState());

        return transactionMapper.toDto(refundTxn);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseListDto<List<RefundRequestDto>> listRefundRequests(Pageable pageable) {
        if (!isAdmin() && !isStaff()) {
            throw new BadRequestException("Only admin or staff can view refund requests", ErrorCode.BOOKING_ERROR_PERMISSION_DENIED);
        }

        Page<Transaction> transactionPage = transactionRepository.findRefundRequests(
                BaseConstant.TRANSACTION_TYPE_REFUND,
                BaseConstant.BOOKING_PAYMENT_STATUS_REFUND_PENDING,
                BaseConstant.BOOKING_STATE_CANCELLED,
                pageable);

        List<RefundRequestDto> content = transactionPage.getContent().stream()
                .map(refundTxn -> RefundRequestDto.builder()
                        .booking(bookingMapper.fromEntityToDetailDto(refundTxn.getBooking()))
                        .refundTransaction(transactionMapper.toDto(refundTxn))
                        .build())
                .toList();

        return ResponseListDto.<List<RefundRequestDto>>builder()
                .content(content)
                .totalElements(transactionPage.getTotalElements())
                .totalPages(transactionPage.getTotalPages())
                .build();
    }

    private void updateBookingPaymentStatus(Transaction txn) {
        Booking booking = txn.getBooking();
        Integer type = txn.getType();
        Integer newStatus = booking.getPaymentStatus();

        if (BaseConstant.TRANSACTION_TYPE_DEPOSIT.equals(type)) {
            newStatus = BaseConstant.BOOKING_PAYMENT_STATUS_DEPOSIT_PAID;
        } else if (BaseConstant.TRANSACTION_TYPE_REMAINING.equals(type) ||
                BaseConstant.TRANSACTION_TYPE_FULL.equals(type)) {
            newStatus = BaseConstant.BOOKING_PAYMENT_STATUS_FULLY_PAID;
        } else if (BaseConstant.TRANSACTION_TYPE_REFUND.equals(type)) {
            newStatus = BaseConstant.BOOKING_PAYMENT_STATUS_REFUNDED;
        }

        booking.setPaymentStatus(newStatus);

        if (BaseConstant.TRANSACTION_TYPE_DEPOSIT.equals(type) || BaseConstant.TRANSACTION_TYPE_FULL.equals(type)) {
            if (BaseConstant.BOOKING_STATE_PENDING.equals(booking.getState())) {
                booking.setState(BaseConstant.BOOKING_STATE_CONFIRMED);
                createHistory(booking, BaseConstant.MSG_HISTORY_CONFIRM, booking.getState());
            }
        } else if (BaseConstant.TRANSACTION_TYPE_REMAINING.equals(type)) {
            if (BaseConstant.BOOKING_STATE_RETURNED.equals(booking.getState())) {
                booking.setState(BaseConstant.BOOKING_STATE_COMPLETED);
                createHistory(booking, BaseConstant.MSG_HISTORY_COMPLETED, booking.getState());
            }
        }

        bookingRepository.save(booking);
        log.info("[Payment] Booking {} payment_status updated to {}", booking.getId(), newStatus);
    }

    private BigDecimal resolvePaymentAmount(Booking booking, Integer paymentType) {
        if (BaseConstant.TRANSACTION_TYPE_DEPOSIT.equals(paymentType)) {
            if (!BaseConstant.BOOKING_PAYMENT_STATUS_UNPAID.equals(booking.getPaymentStatus())) {
                throw new BadRequestException("Deposit already paid", ErrorCode.PAYMENT_ERROR_ALREADY_PAID);
            }
            return booking.getDepositAmount();
        } else if (BaseConstant.TRANSACTION_TYPE_REMAINING.equals(paymentType)) {
            if (!BaseConstant.BOOKING_PAYMENT_STATUS_DEPOSIT_PAID.equals(booking.getPaymentStatus())
                    && !BaseConstant.BOOKING_PAYMENT_STATUS_FULLY_PAID.equals(booking.getPaymentStatus())) {
                throw new BadRequestException("Deposit must be paid first", ErrorCode.PAYMENT_ERROR_INVALID_STATE);
            }

            BigDecimal totalPaid = transactionRepository.sumAmountByBookingAndStateAndDirection(
                    booking.getId(),
                    BaseConstant.TRANSACTION_STATE_SUCCESS,
                    BaseConstant.TRANSACTION_DIRECTION_INBOUND);
            BigDecimal additionalFees = handoverFeeRepository.sumFeesByBookingIdAndReportType(
                    booking.getId(),
                    BaseConstant.REPORT_TYPE_RETURN);

            BigDecimal discount = booking.getDiscountAmount() != null ? booking.getDiscountAmount() : BigDecimal.ZERO;
            if (additionalFees == null) additionalFees = BigDecimal.ZERO;
            if (totalPaid == null) totalPaid = BigDecimal.ZERO;

            BigDecimal effectiveTotal = booking.getTotalAmount()
                    .subtract(discount)
                    .add(additionalFees);

            return effectiveTotal.subtract(totalPaid);
        } else if (BaseConstant.TRANSACTION_TYPE_FULL.equals(paymentType)) {
            if (!BaseConstant.BOOKING_PAYMENT_STATUS_UNPAID.equals(booking.getPaymentStatus())) {
                throw new BadRequestException("Payment already made", ErrorCode.PAYMENT_ERROR_ALREADY_PAID);
            }
            return booking.getTotalAmount().subtract(booking.getDiscountAmount());
        } else {
            throw new BadRequestException("Invalid payment type", ErrorCode.PAYMENT_ERROR_INVALID_TYPE);
        }
    }

    private void validateRenterOwnership(Booking booking, User currentUser) {
        if (booking.getRenter() == null || !booking.getRenter().getId().equals(currentUser.getId())) {
            throw new BadRequestException("You do not have permission to pay for this booking",
                    ErrorCode.BOOKING_ERROR_PERMISSION_DENIED);
        }
    }

    private Booking getBookingOrThrow(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Booking not found", ErrorCode.BOOKING_ERROR_NOT_FOUND));
    }

    private User getCurrentSessionUser() {
        Long accountId = getCurrentUser();
        return userRepository.findFirstByAccount_Id(accountId)
                .orElseThrow(() -> new NotFoundException("User not found", ErrorCode.USER_ERROR_NOT_FOUND));
    }

    private Date addMinutes(Date date, int minutes) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTime(date);
        cal.add(Calendar.MINUTE, minutes);
        return cal.getTime();
    }

    private void createHistory(Booking booking, String reason, Integer state) {
        BookingHistory history = new BookingHistory();
        history.setBooking(booking);
        history.setState(state);
        history.setReason(reason);
        history.setChangeBy(booking.getRenter());
        bookingHistoryRepository.save(history);
    }
}