package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.HandoverFeeDto;
import com.base.dto.ResponseListDto;
import com.base.model.criteria.HandoverFeeCriteria;
import com.base.service.HandoverFeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/handover-fees")
@RequiredArgsConstructor
public class HandoverFeeController extends ABasicController {

    private final HandoverFeeService handoverFeeService;

    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('HAN_FEE_R')")
    public ApiResponse<HandoverFeeDto> get(@PathVariable("id") Long id) {
        return makeSuccessResponse(handoverFeeService.getById(id), "Get handover fee successfully");
    }

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('HAN_FEE_L')")
    public ApiResponse<ResponseListDto<List<HandoverFeeDto>>> list(HandoverFeeCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(handoverFeeService.list(criteria, pageable), "Get handover fees successfully");
    }
}
