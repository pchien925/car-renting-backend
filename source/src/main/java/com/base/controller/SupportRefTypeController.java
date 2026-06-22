package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.ResponseListDto;
import com.base.dto.supportRefType.SupportRefTypeDto;
import com.base.model.criteria.SupportRefTypeCriteria;
import com.base.request.supportRefType.CreateSupportRefTypeRequest;
import com.base.request.supportRefType.UpdateSupportRefTypeRequest;
import com.base.service.SupportRefTypeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/support-ref-type")
@RequiredArgsConstructor
public class SupportRefTypeController extends ABasicController {
    private final SupportRefTypeService supportRefTypeService;

    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('SRT_C')")
    public ApiResponse<SupportRefTypeDto> create(@Valid @RequestBody CreateSupportRefTypeRequest request) {
        return makeSuccessResponse(supportRefTypeService.create(request), "Create support ref type successfully");
    }

    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('SRT_V')")
    public ApiResponse<SupportRefTypeDto> get(@PathVariable("id") Long id) {
        return makeSuccessResponse(supportRefTypeService.getById(id), "Get support ref type successfully");
    }

    @PutMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('SRT_U')")
    public ApiResponse<SupportRefTypeDto> update(@Valid @RequestBody UpdateSupportRefTypeRequest request) {
        return makeSuccessResponse(supportRefTypeService.update(request), "Update support ref type successfully");
    }

    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('SRT_D')")
    public ApiResponse<String> delete(@PathVariable("id") Long id) {
        supportRefTypeService.delete(id);
        return makeSuccessResponse("Delete support ref type successfully");
    }

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('SRT_L')")
    public ApiResponse<ResponseListDto<List<SupportRefTypeDto>>> list(SupportRefTypeCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(supportRefTypeService.list(criteria, pageable), "Get support ref type list successfully");
    }

    @GetMapping(value = "/auto-complete", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<SupportRefTypeDto>>> autoComplete(SupportRefTypeCriteria criteria) {
        ResponseListDto<List<SupportRefTypeDto>> listDto = supportRefTypeService.autoComplete(criteria);
        return makeSuccessResponse(listDto, "Get list support ref type successfully");
    }
}