package com.base.dto.promotion;

import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
public class PromotionDto {
    @JsonWebString
    private Long id;
    private String name;
    private String description;
    private Integer discountType; // 1: FIXED, 2: PERCENTAGE
    private BigDecimal discountValue;
    private BigDecimal maxDiscount;
    private Integer minOrderValue;
    private Integer limitCoupon;
    private Date startDate;
    private Date endDate;
    private String bannerUrl;
    private Integer state; // 1: PENDING, 2: ACTIVE, 3: PAUSED, 4: OUT_OF_STOCK, 5: FINISHED
    private Integer status;
    private String createdBy;
    private Date createdDate;
    private String modifiedBy;
    private Date modifiedDate;
}

