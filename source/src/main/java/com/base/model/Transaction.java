package com.base.model;

import java.math.BigDecimal;

import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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
    BigDecimal amount;
    String paymentGatewayCode;
    Integer type; // 1: DEPOSIT, 2: FULL_PAYMENT, 3: REFUND
    
}
