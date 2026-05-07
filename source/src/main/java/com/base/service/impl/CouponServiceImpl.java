package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.coupon.CouponDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.mapper.CouponMapper;
import com.base.model.Coupon;
import com.base.model.User;
import com.base.model.criteria.CouponCriteria;
import com.base.repository.CouponRepository;
import com.base.repository.UserRepository;
import com.base.request.coupon.CollectCouponRequest;
import com.base.service.ABasicService;
import com.base.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl extends ABasicService implements CouponService {
    private final CouponRepository couponRepository;
    private final CouponMapper couponMapper;
    private final UserRepository userRepository;

    @Override
    public ResponseListDto<List<CouponDto>> list(CouponCriteria criteria, Pageable pageable) {
        Page<Coupon> coupons = couponRepository.findAll(criteria.getCriteria(), pageable);

        return ResponseListDto.<List<CouponDto>>builder()
                .content(couponMapper.fromEntitiesToCouponDtoList(coupons.getContent()))
                .totalElements(coupons.getTotalElements())
                .totalPages(coupons.getTotalPages())
                .build();
    }

    @Transactional
    @Override
    public CouponDto collect(CollectCouponRequest request) {
        Coupon coupon = couponRepository.findById(request.getCouponId()).orElseThrow(
                () -> new BadRequestException(ErrorCode.COUPON_ERROR_NOT_FOUND, "Coupon not found")
        );

        long currentAccountId = getCurrentUser();
        if (currentAccountId == -1L) {
            throw new BadRequestException(ErrorCode.GENERAL_ERROR_NOT_HAS_PERMISSION, "User not authenticated");
        }

        User currentUser = userRepository.findFirstByAccount_Id(currentAccountId).orElseThrow(
                () -> new BadRequestException(ErrorCode.COUPON_ERROR_NOT_FOUND, "User not found")
        );

        if (coupon.getUser() != null) {
            throw new BadRequestException(ErrorCode.COUPON_ERROR_ALREADY_COLLECTED, "Coupon already collected");
        }

        coupon.setUser(currentUser);

        return couponMapper.fromEntityToCouponDto(couponRepository.save(coupon));
    }

    @Override
    public ResponseListDto<List<CouponDto>> myList(CouponCriteria criteria, Pageable pageable) {
        long currentAccountId = getCurrentUser();
        User currentUser = userRepository.findFirstByAccount_Id(currentAccountId).orElseThrow(
                () -> new BadRequestException(ErrorCode.COUPON_ERROR_NOT_FOUND, "User not found")
        );
        criteria.setUserId(currentUser.getId());
        Page<Coupon> coupons = couponRepository.findAll(criteria.getCriteria(), pageable);

        return ResponseListDto.<List<CouponDto>>builder()
                .content(couponMapper.fromEntitiesToCouponDtoList(coupons.getContent()))
                .totalElements(coupons.getTotalElements())
                .totalPages(coupons.getTotalPages())
                .build();
    }
}


