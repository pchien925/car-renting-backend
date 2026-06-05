package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.coupon.CouponDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.CouponMapper;
import com.base.model.Coupon;
import com.base.model.Promotion;
import com.base.model.User;
import com.base.model.criteria.CouponCriteria;
import com.base.repository.CouponRepository;
import com.base.repository.PromotionRepository;
import com.base.repository.UserRepository;
import com.base.request.coupon.CollectCouponRequest;
import com.base.service.ABasicService;
import com.base.service.CouponService;
import com.base.util.DateUtils;
import com.base.util.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl extends ABasicService implements CouponService {
    private final CouponRepository couponRepository;
    private final CouponMapper couponMapper;
    private final UserRepository userRepository;
    private final PromotionRepository promotionRepository;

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
        Promotion promotion = promotionRepository.findById(request.getPromotionId()).orElseThrow(
                () -> new BadRequestException(ErrorCode.PROMOTION_ERROR_NOT_FOUND, "Promotion not found")
        );

        if (!BaseConstant.PROMOTION_STATE_ACTIVE.equals(promotion.getState())) {
            throw new BadRequestException(ErrorCode.PROMOTION_ERROR_INACTIVE, "Promotion is not active");
        }

        Date today = DateUtils.todayUTC();
        if (today.before(promotion.getStartDate()) || today.after(promotion.getEndDate())) {
            throw new BadRequestException(ErrorCode.PROMOTION_ERROR_EXPIRED, "Promotion is not in valid date range");
        }

        long currentAccountId = getCurrentUser();
        if (currentAccountId == -1L) {
            throw new BadRequestException(ErrorCode.GENERAL_ERROR_NOT_HAS_PERMISSION, "User not authenticated");
        }

        User currentUser = userRepository.findFirstByAccount_Id(currentAccountId).orElseThrow(
                () -> new BadRequestException(ErrorCode.USER_ERROR_NOT_FOUND, "User not found")
        );

        if (couponRepository.existsByPromotion_IdAndUser_Id(promotion.getId(), currentUser.getId())) {
            throw new BadRequestException(ErrorCode.COUPON_ERROR_ALREADY_COLLECTED,
                    "You already collected a coupon for this promotion");
        }

        if (promotion.getLimitCoupon() != null) {
            long collected = couponRepository.countByPromotion_Id(promotion.getId());
            if (collected >= promotion.getLimitCoupon()) {
                throw new BadRequestException(ErrorCode.COUPON_ERROR_OUT_OF_STOCK,
                        "This promotion has run out of coupons");
            }
        }

        Coupon coupon = new Coupon();
        coupon.setPromotion(promotion);
        coupon.setUser(currentUser);
        coupon.setCode(StringUtils.generateUpperAlphanumeric(10));
        coupon.setIsUsed(false);

        Coupon savedCoupon = couponRepository.save(coupon);

        return couponMapper.fromEntityToCouponDto(savedCoupon);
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

    @Override
    public boolean checkOwnership(Long promotionId) {
        User current = getCurrentSessionUser();

        return couponRepository.existsByPromotion_IdAndUser_Id(promotionId, current.getId());
    }

    private User getCurrentSessionUser() {
        Long accountId = getCurrentUser();
        return userRepository.findFirstByAccount_Id(accountId)
                .orElseThrow(() -> new NotFoundException("User not found", ErrorCode.USER_ERROR_NOT_FOUND));
    }
}


