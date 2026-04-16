package com.base.model;

import java.math.BigDecimal;

import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.FetchType;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "transaction")
@Getter
@Setter
public class Transaction extends Auditable<String> {

    @Id
    @SnowFlakeIdGenerator
    Long id;

    @Column(name = "amount", precision = 19, scale = 2)
    BigDecimal amount;

    @Column(name = "payment_gateway_code")
    String paymentGatewayCode;

    @Column(name = "type")
    Integer type; // 1: DEPOSIT, 2: FULL_PAYMENT, 3: REFUND
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    Booking booking;
}
