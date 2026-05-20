package com.base.request.promotion;

import com.base.validation.PromotionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
public class CreatePromotionRequest {
    @NotBlank(message = "Name cannot be null")
    private String name;

    private String description;

    @NotNull(message = "Discount type cannot be null")
    @PromotionType(message = "Promotion type is invalid. Valid types are: 1 (FIXED), 2 (PERCENTAGE)")
    private Integer discountType; // 1: FIXED, 2: PERCENTAGE

    @NotNull(message = "Discount value cannot be null")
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
}

