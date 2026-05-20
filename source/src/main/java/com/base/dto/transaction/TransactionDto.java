package com.base.dto.transaction;


import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
public class TransactionDto {
    @JsonWebString
    private Long id;
    @JsonWebString
    private Long bookingId;
    private Integer type;
    private Integer direction;
    private Integer state;
    private Integer gateway;
    private BigDecimal amount;
    private String gatewayTxnRef;
    private String gatewayTxnNo;
    private String gatewayBankCode;
    private String gatewayResponseCode;
    private String gatewayOrderInfo;
    private Date createdAt;
    private Date expiredAt;
}