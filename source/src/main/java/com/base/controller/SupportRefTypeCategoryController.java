package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.supportRefTypeCategory.SupportRefTypeCategoryDto;
import com.base.request.supportRefTypeCategory.CreateSupportRefTypeCategoryRequest;
import com.base.service.SupportRefTypeCategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/support-ref-type-category")
@RequiredArgsConstructor
public class SupportRefTypeCategoryController extends ABasicController {
    private final SupportRefTypeCategoryService supportRefTypeCategoryService;

    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('SRTC_C')")
    public ApiResponse<SupportRefTypeCategoryDto> create(@Valid @RequestBody CreateSupportRefTypeCategoryRequest request) {
        return makeSuccessResponse(supportRefTypeCategoryService.create(request), "Create support ref type category successfully");
    }

    @DeleteMapping(value = "/delete-by-composite", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('SRTC_D')")
    public ApiResponse<String> deleteByComposite(
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("refTypeId") Long refTypeId) {

        supportRefTypeCategoryService.deleteByCategoryIdAndRefTypeId(categoryId, refTypeId);
        return makeSuccessResponse("Delete support ref type category successfully");
    }

    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('SRTC_D')")
    public ApiResponse<String> delete(@PathVariable("id") Long id) {
        supportRefTypeCategoryService.delete(id);
        return makeSuccessResponse("Delete support ref type category successfully");
    }
}