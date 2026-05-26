package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.ResponseListDto;
import com.base.dto.coupon.CouponDto;
import com.base.model.criteria.CouponCriteria;
import com.base.request.coupon.CollectCouponRequest;
import com.base.service.CouponService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/coupon")
public class CouponController extends ABasicController {
    private final CouponService couponService;

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('COU_L')")
    public ApiResponse<ResponseListDto<List<CouponDto>>> list(CouponCriteria criteria, Pageable pageable) {
        ResponseListDto<List<CouponDto>> listDto = couponService.list(criteria, pageable);
        return makeSuccessResponse(listDto, "Get list coupon successfully");
    }

    @PostMapping(value = "/collect", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('COU_COL')")
    public ApiResponse<CouponDto> collect(@Valid @RequestBody CollectCouponRequest request) {
        CouponDto couponDto = couponService.collect(request);
        return makeSuccessResponse(couponDto, "Collect coupon successfully");
    }

    @GetMapping(value = "/my-list", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<CouponDto>>> myList(CouponCriteria criteria, Pageable pageable) {
        ResponseListDto<List<CouponDto>> listDto = couponService.myList(criteria, pageable);
        return makeSuccessResponse(listDto, "Get my coupon list successfully");
    }

    @GetMapping(value = "/check-ownership", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<Boolean> checkOwnership(@RequestParam("promotionId") Long promotionId) {
        boolean isCollected = couponService.checkOwnership(promotionId);
        return makeSuccessResponse(isCollected, "Check coupon ownership status successfully");
    }
}

