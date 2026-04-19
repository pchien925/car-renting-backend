package com.base.model;

import java.math.BigDecimal;
import java.util.Date;

import lombok.*;
import org.hibernate.annotations.ColumnDefault;

import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.FetchType;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "car_pricing")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarPricing extends Auditable<String> {
    
    @Id
    @SnowFlakeIdGenerator
    Long id;

    @Column(name = "daily_rate", precision = 19, scale = 2)
    BigDecimal dailyRate;
    
    @Column(name = "weekend_rate", precision = 19, scale = 2)
    BigDecimal weekendRate;
    
    @Column(name = "security_deposit", precision = 19, scale = 2)
    BigDecimal securityDeposit;

    @Column(name = "start_date")
    Date startDate;

    @Column(name = "end_date")
    Date endDate;

    @Column(name = "is_default")
    @ColumnDefault("false")
    Boolean isDefault;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_id")
    Car car;

}
