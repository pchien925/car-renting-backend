package com.base.request.promotion;

import com.base.validation.PromotionType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
public class UpdatePromotionRequest {
    @NotNull(message = "Id cannot be null")
    private Long id;

    private String name;

    private String description;

    @PromotionType(message = "Promotion type is invalid. Valid types are: 1 (FIXED), 2 (PERCENTAGE)")
    private Integer discountType; // 1: FIXED, 2: PERCENTAGE

    @Positive(message = "Discount value must be greater than 0")
    private BigDecimal discountValue;

    @Positive(message = "Max discount must be greater than 0")
    private BigDecimal maxDiscount;

    @Positive(message = "Min order value must be greater than 0")
    private Integer minOrderValue;

    @Positive(message = "Limit coupon must be greater than 0")
    private Integer limitCoupon;

    private Date startDate;

    private Date endDate;

    private String bannerUrl;

    private Integer status;
}

