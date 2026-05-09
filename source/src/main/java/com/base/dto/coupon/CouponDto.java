package com.base.dto.coupon;

import com.base.dto.promotion.PromotionDto;
import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class CouponDto {
    @JsonWebString
    private Long id;
    private String code;
    private PromotionDto promotion;
    @JsonWebString
    private Long userId;
    private Boolean isUsed;
    private Integer status;
    private String createdBy;
    private Date createdDate;
    private String modifiedBy;
    private Date modifiedDate;
}

