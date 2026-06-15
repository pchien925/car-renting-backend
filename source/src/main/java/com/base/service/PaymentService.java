package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.payment.PaymentInitDto;
import com.base.dto.payment.RefundRequestDto;
import com.base.dto.transaction.TransactionDto;
import com.base.model.criteria.TransactionCriteria;
import com.base.request.payment.InitPaymentRequest;
import com.base.request.payment.RefundActionRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface PaymentService {
    PaymentInitDto initPayment(InitPaymentRequest request, String clientIp);
    Map<String, String> handleIpnCallback(Map<String, String> params);
    TransactionDto handleReturnCallback(Map<String, String> params);
    TransactionDto getByTxnRef(String txnRef);
    ResponseListDto<List<TransactionDto>> list(TransactionCriteria criteria, Pageable pageable);
    TransactionDto initiateRefund(Long bookingId);
    TransactionDto approveRefund(RefundActionRequest request);
    TransactionDto rejectRefund(RefundActionRequest request);
    ResponseListDto<List<RefundRequestDto>> listRefundRequests(Pageable pageable);
}
