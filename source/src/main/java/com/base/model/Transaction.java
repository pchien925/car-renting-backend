package com.base.model;

import com.base.constant.BaseConstant;
import com.base.service.id.SnowFlakeIdGenerator;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "transaction")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction extends Auditable<String> {
    @Id
    @SnowFlakeIdGenerator
    private Long id;

    @Column(name = "amount", precision = 19, scale = 2, nullable = false)
    private BigDecimal amount;

    @Column(name = "type", nullable = false)
    private Integer type; // 1: DEPOSIT_PAYMENT, 3: FULL_PAYMENT, 2: REMAINING_PAYMENT, 4: REFUND

    @Column(name = "direction", nullable = false)
    private Integer direction = BaseConstant.TRANSACTION_DIRECTION_INBOUND; // 1: INBOUND, 2: OUTBOUND

    @Column(name = "state", nullable = false)
    private Integer state = BaseConstant.TRANSACTION_STATE_PENDING; // 1: PENDING, 2: SUCCESS, 3: FAILED, 4: CANCELLED, 5: REFUNDED

    @Column(name = "gateway", nullable = false)
    private Integer gateway = BaseConstant.TRANSACTION_GATEWAY_VNPAY; // 1: VNPAY, 2: MOMO

    @Column(name = "gateway_txn_ref", length = 100, unique = true, nullable = false)
    private String gatewayTxnRef;

    @Column(name = "gateway_transaction_no", length = 100)
    private String gatewayTxnNo;

    @Column(name = "gateway_bank_code", length = 20)
    private String gatewayBankCode;

    @Column(name = "gateway_response_code", length = 10)
    private String responseCode;

    @Column(name = "gateway_order_info", columnDefinition = "TEXT")
    private String gatewayOrderInfo;

    @Column(name = "gateway_pay_date", length = 20)
    private String gatewayPayDate;

    @Column(name = "gateway_raw_callback", columnDefinition = "TEXT")
    private String gatewayRawCallback;

    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    @Column(name = "expired_at")
    private Date expiredAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", referencedColumnName = "id", nullable = false)
    private Booking booking;
}
