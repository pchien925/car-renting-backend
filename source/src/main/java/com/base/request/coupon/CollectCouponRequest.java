package com.base.request.coupon;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class CollectCouponRequest {
    @NotNull(message = "Coupon id cannot be null")
    private Long couponId;
}

