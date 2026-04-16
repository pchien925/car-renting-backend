package com.base.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "promotion")
@Getter
@Setter
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class Promotion extends Auditable<String> {
    
    @Id
    @SnowFlakeIdGenerator
    Long id;
    String name;
    String description;
    Integer discountType; // 1: fixed, 2: percentage 
    BigDecimal discountValue;
    BigDecimal maxDiscount;
    Integer minOrderValue;
    Integer limitCoupon;
    LocalDate startDate;
    LocalDate endDate;

    @OneToMany(mappedBy = "promotion", cascade = jakarta.persistence.CascadeType.ALL, orphanRemoval = true)
    List<Coupon> coupons;
}
