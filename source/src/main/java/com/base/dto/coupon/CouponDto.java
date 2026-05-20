package com.base.dto.coupon;

import com.base.dto.promotion.PromotionDto;
import com.base.dto.user.UserDto;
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
    private UserDto user;
    private Boolean isUsed;
    private Integer status;
    private String createdBy;
    private Date createdDate;
    private String modifiedBy;
    private Date modifiedDate;
}

