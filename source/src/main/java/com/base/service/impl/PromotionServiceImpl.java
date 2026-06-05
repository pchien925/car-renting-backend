package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.promotion.PromotionDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.mapper.PromotionMapper;
import com.base.model.Promotion;
import com.base.model.criteria.PromotionCriteria;
import com.base.repository.PromotionRepository;
import com.base.request.promotion.ChangePromotionStateRequest;
import com.base.request.promotion.CreatePromotionRequest;
import com.base.request.promotion.UpdatePromotionRequest;
import com.base.service.ABasicService;
import com.base.service.PromotionService;
import com.base.util.DateUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PromotionServiceImpl extends ABasicService implements PromotionService {
    private final PromotionRepository promotionRepository;
    private final PromotionMapper promotionMapper;

    private void validatePromotion(Promotion promotion) {
        // Check startDate before endDate
        if (promotion.getStartDate() != null && promotion.getEndDate() != null) {
            if (promotion.getStartDate().getTime() >= promotion.getEndDate().getTime()) {
                throw new BadRequestException(ErrorCode.PROMOTION_ERROR_INVALID_DATE_RANGE,
                    "Start date must be before end date");
            }
        }

        // Check if discountType is PERCENTAGE (2), discountValue cannot exceed 100
        if (promotion.getDiscountType() != null && promotion.getDiscountType().equals(BaseConstant.PROMOTION_TYPE_PERCENTAGE)) {
            if (promotion.getDiscountValue() != null && promotion.getDiscountValue().compareTo(BigDecimal.valueOf(100)) > 0) {
                throw new BadRequestException(ErrorCode.PROMOTION_ERROR_DISCOUNT_EXCEEDS_LIMIT,
                    "Discount value cannot exceed 100 for PERCENTAGE type");
            }
        }
    }

    @Transactional
    @Override
    public PromotionDto create(CreatePromotionRequest request) {
        if (promotionRepository.existsByName(request.getName())) {
            throw new BadRequestException(ErrorCode.PROMOTION_ERROR_ALREADY_EXIST, "Promotion already exists");
        }

        Promotion promotion = promotionMapper.fromCreatePromotionRequestToPromotion(request);
        
        validatePromotion(promotion);
        
        promotion.setStatus(BaseConstant.STATUS_ACTIVE);
        promotion.setState(BaseConstant.PROMOTION_STATE_PENDING);

        return promotionMapper.fromEntityToPromotionDto(promotionRepository.save(promotion));
    }

    @Override
    public PromotionDto get(Long id) {
        Promotion promotion = promotionRepository.findById(id).orElseThrow(
                () -> new BadRequestException(ErrorCode.PROMOTION_ERROR_NOT_FOUND, "Promotion not found")
        );

        return promotionMapper.fromEntityToPromotionDto(promotion);
    }

    @Transactional
    @Override
    public PromotionDto update(UpdatePromotionRequest request) {
        Promotion promotion = promotionRepository.findById(request.getId()).orElseThrow(
                () -> new BadRequestException(ErrorCode.PROMOTION_ERROR_NOT_FOUND, "Promotion not found")
        );

        if (request.getName() != null && !request.getName().equals(promotion.getName()) 
                && promotionRepository.existsByName(request.getName())) {
            throw new BadRequestException(ErrorCode.PROMOTION_ERROR_ALREADY_EXIST, "Promotion already exists");
        }

        // Check if promotion is ACTIVE (state 2), prevent changing discountType and discountValue
        if (promotion.getState() != null && promotion.getState().equals(BaseConstant.PROMOTION_STATE_ACTIVE)) {
            if (request.getDiscountType() != null && !request.getDiscountType().equals(promotion.getDiscountType())) {
                throw new BadRequestException(ErrorCode.PROMOTION_ERROR_CANNOT_MODIFY_ACTIVE,
                    "Cannot change discount type for ACTIVE promotion");
            }
            if (request.getDiscountValue() != null && !request.getDiscountValue().equals(promotion.getDiscountValue())) {
                throw new BadRequestException(ErrorCode.PROMOTION_ERROR_CANNOT_MODIFY_ACTIVE,
                    "Cannot change discount value for ACTIVE promotion");
            }
        }

        promotionMapper.fromUpdatePromotionRequestToPromotion(request, promotion);
        
        validatePromotion(promotion);

        return promotionMapper.fromEntityToPromotionDto(promotionRepository.save(promotion));
    }

    @Transactional
    @Override
    public void delete(Long id) {
        Promotion promotion = promotionRepository.findById(id).orElseThrow(
                () -> new BadRequestException(ErrorCode.PROMOTION_ERROR_NOT_FOUND, "Promotion not found")
        );

        promotionRepository.delete(promotion);
    }

    @Override
    public ResponseListDto<List<PromotionDto>> list(PromotionCriteria criteria, Pageable pageable) {
        Page<Promotion> promotions = promotionRepository.findAll(criteria.getCriteria(), pageable);

        return ResponseListDto.<List<PromotionDto>>builder()
                .content(promotionMapper.fromEntitiesToPromotionDtoList(promotions.getContent()))
                .totalElements(promotions.getTotalElements())
                .totalPages(promotions.getTotalPages())
                .build();
    }

    @Transactional
    @Override
    public PromotionDto changeState(ChangePromotionStateRequest request) {
        Promotion promotion = promotionRepository.findById(request.getId()).orElseThrow(
                () -> new BadRequestException(ErrorCode.PROMOTION_ERROR_NOT_FOUND, "Promotion not found")
        );

        if (promotion.getState() != null && promotion.getState().equals(BaseConstant.PROMOTION_STATE_FINISHED) 
                && request.getState().equals(BaseConstant.PROMOTION_STATE_PENDING)) {
            throw new BadRequestException(ErrorCode.PROMOTION_ERROR_INVALID_STATE_TRANSITION, 
                "Cannot change state to PENDING for FINISHED promotion");
        }

        promotion.setState(request.getState());

        return promotionMapper.fromEntityToPromotionDto(promotionRepository.save(promotion));
    }

    @Override
    public ResponseListDto<List<PromotionDto>> publicList(PromotionCriteria criteria, Pageable pageable) {
        criteria.setState(BaseConstant.PROMOTION_STATE_ACTIVE);
        criteria.setStatus(BaseConstant.STATUS_ACTIVE);
        criteria.setCurrentDate(DateUtils.todayUTC()); // Set current date to filter promotions within date range
        Page<Promotion> promotions = promotionRepository.findAll(criteria.getCriteria(), pageable);

        return ResponseListDto.<List<PromotionDto>>builder()
                .content(promotionMapper.fromEntitiesToPromotionDtoList(promotions.getContent()))
                .totalElements(promotions.getTotalElements())
                .totalPages(promotions.getTotalPages())
                .build();
    }
}

