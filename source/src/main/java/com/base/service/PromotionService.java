package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.promotion.PromotionDto;
import com.base.model.criteria.PromotionCriteria;
import com.base.request.promotion.ChangePromotionStateRequest;
import com.base.request.promotion.CreatePromotionRequest;
import com.base.request.promotion.UpdatePromotionRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PromotionService {
    PromotionDto create(CreatePromotionRequest request);

    PromotionDto get(Long id);

    PromotionDto update(UpdatePromotionRequest request);

    void delete(Long id);

    ResponseListDto<List<PromotionDto>> list(PromotionCriteria criteria, Pageable pageable);

    PromotionDto changeState(ChangePromotionStateRequest request);

    ResponseListDto<List<PromotionDto>> publicList(PromotionCriteria criteria, Pageable pageable);
}

