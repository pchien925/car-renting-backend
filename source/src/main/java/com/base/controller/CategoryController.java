package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.ResponseListDto;
import com.base.dto.category.CategoryDto;
import com.base.model.criteria.CategoryCriteria;
import com.base.request.catogory.CreateCategoryRequest;
import com.base.request.catogory.UpdateCategoryRequest;
import com.base.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/category")
@RequiredArgsConstructor
public class CategoryController extends ABasicController {
    private final CategoryService categoryService;

    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAT_C')")
    public ApiResponse<CategoryDto> create(@Valid @RequestBody CreateCategoryRequest request) {
        return makeSuccessResponse(categoryService.create(request), "Create category successfully");
    }

    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAT_V')")
    public ApiResponse<CategoryDto> get(@PathVariable("id") Long id) {
        return makeSuccessResponse(categoryService.getById(id), "Get category successfully");
    }

    @PutMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAT_U')")
    public ApiResponse<CategoryDto> update(@Valid @RequestBody UpdateCategoryRequest request) {
        return makeSuccessResponse(categoryService.update(request), "Update category successfully");
    }

    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAT_D')")
    public ApiResponse<String> delete(@PathVariable("id") Long id) {
        categoryService.delete(id);
        return makeSuccessResponse("Delete category successfully");
    }

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CAT_L')")
    public ApiResponse<ResponseListDto<List<CategoryDto>>> list(CategoryCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(categoryService.list(criteria, pageable), "Get category list successfully");
    }

    @GetMapping(value = "/auto-complete", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<CategoryDto>>> autoComplete(CategoryCriteria criteria) {
        ResponseListDto<List<CategoryDto>> listDto = categoryService.autoComplete(criteria);
        return makeSuccessResponse(listDto, "Get list category successfully");
    }
}