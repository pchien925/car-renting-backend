package com.base.model;

import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "handover_fee")
@Getter
@Setter
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class HandoverFee extends Auditable<String> {

    @Id
    @SnowFlakeIdGenerator
    Long id;

    @Column(name = "amount", precision = 19, scale = 2, nullable = false)
    BigDecimal amount;

    @Column(name = "description", columnDefinition = "TEXT")
    String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", nullable = false)
    HandoverReport report;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    Category category;
}
