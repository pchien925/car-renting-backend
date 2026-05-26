package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.coupon.CouponDto;
import com.base.model.criteria.CouponCriteria;
import com.base.request.coupon.CollectCouponRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CouponService {
    ResponseListDto<List<CouponDto>> list(CouponCriteria criteria, Pageable pageable);

    CouponDto collect(CollectCouponRequest request);

    ResponseListDto<List<CouponDto>> myList(CouponCriteria criteria, Pageable pageable);

    boolean checkOwnership(Long promotionId);
}

