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

    BigDecimal dailyRate;
    BigDecimal weekendRate;
    BigDecimal securityDeposit;

    @Column(name = "start_date")
    Date startDate;

    @ColumnDefault("true")
    Boolean isActive;

}
