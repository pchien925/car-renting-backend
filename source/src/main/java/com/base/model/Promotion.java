package com.base.model;

import java.math.BigDecimal;
import java.util.Date;

import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.*;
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

    @Column(name = "discount_type")
    Integer discountType; // 1: FIXED, 2: PERCENTAGE
    
    @Column(name = "discount_value", precision = 19, scale = 2)
    BigDecimal discountValue;
    
    @Column(name = "max_discount", precision = 19, scale = 2)
    BigDecimal maxDiscount;
    
    @Column(name = "min_order_value")
    Integer minOrderValue;

    @Column(name = "limit_coupon")
    Integer limitCoupon;

    @Column(name = "start_date")
    Date startDate;

    @Column(name = "end_date")
    Date endDate;

    @Column(name = "banner_url")
    String bannerUrl;

    @Column(name = "state")
    Integer state; // 1: PENDING, 2: ACTIVE, 3: PAUSED, 4: OUT_OF_STOCK, 5: FINISHED
}
