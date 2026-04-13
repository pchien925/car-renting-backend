package com.base.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.hibernate.annotations.ColumnDefault;

import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "car_pricing")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class CarPricing extends Auditable<String> {
    
    @Id
    @SnowFlakeIdGenerator
    Long id;

    BigDecimal dailyRate;
    BigDecimal weekendRate;
    BigDecimal securityDeposit;

    LocalDate startDate;

    @ColumnDefault("true")
    Boolean isActive;

}
