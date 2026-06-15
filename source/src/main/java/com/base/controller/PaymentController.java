package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.payment.PaymentInitDto;
import com.base.dto.payment.RefundRequestDto;
import com.base.dto.ResponseListDto;
import com.base.dto.transaction.TransactionDto;
import com.base.model.criteria.TransactionCriteria;
import com.base.request.payment.InitPaymentRequest;
import com.base.request.payment.RefundActionRequest;
import com.base.service.PaymentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/payment")
@RequiredArgsConstructor
public class PaymentController extends ABasicController {

    private final PaymentService paymentService;

    @PostMapping(value = "/init", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('PAY_C')")
    public ApiResponse<PaymentInitDto> initPayment(
            @Valid @RequestBody InitPaymentRequest request,
            HttpServletRequest httpRequest) {
        return makeSuccessResponse(
                paymentService.initPayment(request, getClientIp(httpRequest)),
                "Payment URL created successfully"
        );
    }

    @GetMapping(value = "/vnpay-ipn")
    public Map<String, String> handleIpn(@RequestParam Map<String, String> params) {
        return paymentService.handleIpnCallback(params);
    }

    @GetMapping(value = "/vnpay-return")
    public ApiResponse<TransactionDto> handleReturn(@RequestParam Map<String, String> params) {
        return makeSuccessResponse(
                paymentService.handleReturnCallback(params),
                "Payment result retrieved"
        );
    }

    @GetMapping(value = "/transaction/{txnRef}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('PAY_V')")
    public ApiResponse<TransactionDto> getByTxnRef(@PathVariable String txnRef) {
        return makeSuccessResponse(
                paymentService.getByTxnRef(txnRef),
                "Get transaction successfully"
        );
    }

    @GetMapping(value = "/transaction/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('PAY_L')")
    public ApiResponse<ResponseListDto<List<TransactionDto>>> list(
            TransactionCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(
                paymentService.list(criteria, pageable),
                "Get transaction list successfully"
        );
    }

    @PostMapping(value = "/refund/{bookingId}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('PAY_REF')")
    public ApiResponse<TransactionDto> refund(@PathVariable Long bookingId) {
        return makeSuccessResponse(
                paymentService.initiateRefund(bookingId),
                "Refund initiated successfully"
        );
    }

    @PutMapping(value = "/refund/approve", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('PAY_REF_A')")
    public ApiResponse<TransactionDto> approveRefund(@Valid @RequestBody RefundActionRequest request) {
        return makeSuccessResponse(
                paymentService.approveRefund(request),
                "Refund approved successfully"
        );
    }

    @PutMapping(value = "/refund/reject", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('PAY_REF_R')")
    public ApiResponse<TransactionDto> rejectRefund(@Valid @RequestBody RefundActionRequest request) {
        return makeSuccessResponse(
                paymentService.rejectRefund(request),
                "Refund rejected successfully"
        );
    }

    @GetMapping(value = "/refund/requests", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('PAY_REF_L')")
    public ApiResponse<ResponseListDto<List<RefundRequestDto>>> listRefundRequests(Pageable pageable) {
        return makeSuccessResponse(
                paymentService.listRefundRequests(pageable),
                "Get refund requests successfully"
        );
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isBlank()) return ip.split(",")[0].trim();
        ip = request.getHeader("X-Real-IP");
        if (ip != null && !ip.isBlank()) return ip.trim();
        return request.getRemoteAddr();
    }
}

