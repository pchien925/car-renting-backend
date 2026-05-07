package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.ResponseListDto;
import com.base.dto.promotion.PromotionDto;
import com.base.model.criteria.PromotionCriteria;
import com.base.request.promotion.ChangePromotionStateRequest;
import com.base.request.promotion.CreatePromotionRequest;
import com.base.request.promotion.UpdatePromotionRequest;
import com.base.service.PromotionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/promotion")
public class PromotionController extends ABasicController {
    private final PromotionService promotionService;

    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('PROM_C')")
    public ApiResponse<PromotionDto> create(@Valid @RequestBody CreatePromotionRequest request) {
        PromotionDto promotionDto = promotionService.create(request);
        return makeSuccessResponse(promotionDto, "Create promotion successfully");
    }

    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('PROM_V')")
    public ApiResponse<PromotionDto> get(@PathVariable("id") Long id) {
        PromotionDto promotionDto = promotionService.get(id);
        return makeSuccessResponse(promotionDto, "Get detail promotion successfully");
    }

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('PROM_L')")
    public ApiResponse<ResponseListDto<List<PromotionDto>>> list(PromotionCriteria criteria, Pageable pageable) {
        ResponseListDto<List<PromotionDto>> listDto = promotionService.list(criteria, pageable);
        return makeSuccessResponse(listDto, "Get list promotion successfully");
    }

    @PutMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('PROM_U')")
    public ApiResponse<PromotionDto> update(@Valid @RequestBody UpdatePromotionRequest request) {
        PromotionDto promotionDto = promotionService.update(request);
        return makeSuccessResponse(promotionDto, "Update promotion successfully");
    }

    @PutMapping(value = "/change-state", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('PROM_C_S')")
    public ApiResponse<PromotionDto> changeState(@Valid @RequestBody ChangePromotionStateRequest request) {
        PromotionDto promotionDto = promotionService.changeState(request);
        return makeSuccessResponse(promotionDto, "Change promotion state successfully");
    }

    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('PROM_D')")
    public ApiResponse<Void> delete(@PathVariable("id") Long id) {
        promotionService.delete(id);
        return makeSuccessResponse("Delete promotion successfully");
    }

    @GetMapping(value = "/public-list", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<PromotionDto>>> publicList(PromotionCriteria criteria, Pageable pageable) {
        ResponseListDto<List<PromotionDto>> listDto = promotionService.publicList(criteria, pageable);
        return makeSuccessResponse(listDto, "Get public promotion list successfully");
    }
}

