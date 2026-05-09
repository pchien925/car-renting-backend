package com.base.dto.payment;

import lombok.*;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentInitDto {
    private String gatewayTxnRef;
    private String paymentUrl;
    private BigDecimal amount;
    private Integer paymentType;
    private Date expiredAt;
}