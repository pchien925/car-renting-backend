package com.base.dto.booking;

import com.base.dto.HandoverReportDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalculateRemainingDto {
    private Long bookingId;
    private BigDecimal bookingTotal;
    private BigDecimal discountAmount;
    private BigDecimal additionalFees;
    private BigDecimal totalAmount;
    private BigDecimal totalPaid;
    private BigDecimal remainingAmount;
    private HandoverReportDto returnHandoverReport;
    private Integer paymentStatus;
}
